#!/usr/bin/env python3
"""Public APK UI continuity smoke test; no instrumentation or private save access."""
import pathlib
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

root = pathlib.Path(sys.argv[1])
root.mkdir(parents=True, exist_ok=True)
old, new = sys.argv[2:4]
baseline = pathlib.Path(old).stem
assert baseline in ("beta3", "beta4-build33", "beta4-build34"), baseline
pkg = "com.playereden.gridmates.sudoku.beta"

def adb(*args):
    return subprocess.check_output(["adb", *args], text=True, timeout=30)

parents = {}

def snapshot(label):
    # Never read an old dump if Android fails to produce a fresh hierarchy.
    remote = "/sdcard/gridmates-rehearsal.xml"
    for attempt in range(6):
        try:
            adb("shell", "rm", "-f", remote)
            adb("shell", "uiautomator", "dump", remote)
            data = adb("shell", "cat", remote)
            tree = ET.fromstring(data)
            if not list(tree.iter("node")):
                raise ValueError("Empty Android hierarchy")
            break
        except (subprocess.CalledProcessError, subprocess.TimeoutExpired, ET.ParseError, ValueError) as exc:
            print(f"Transient UI capture failure {label} attempt {attempt + 1}: {exc}", flush=True)
            time.sleep(2)
    else:
        raise AssertionError("Unable to capture fresh UI hierarchy: " + label)
    (root / (label + ".xml")).write_text(data)
    parents.clear()
    parents.update({child: parent for parent in tree.iter() for child in parent})
    return list(tree.iter("node"))

def wait(label, predicate):
    deadline = time.monotonic() + 60
    while time.monotonic() < deadline:
        nodes = snapshot(label)
        found = [n for n in nodes if predicate(n)]
        if found:
            return found
        time.sleep(1)
    raise AssertionError("UI target missing: " + label)

def named(name):
    return lambda n: name in (n.get("text"), n.get("content-desc"))

def tap(node):
    assert node.get('enabled') == 'true'
    while node.get('clickable') != 'true' and node in parents:
        node = parents[node]
    assert node.get('clickable') == 'true' and node.get('enabled') == 'true', node.attrib
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds", "")))
    assert x2 > x1 and y2 > y1
    adb("shell", "input", "tap", str((x1+x2)//2), str((y1+y2)//2))

def cell(n):
    return re.match(r"Row (\d+) column (\d+), (.*)", n.get("content-desc", ""))

def board(label):
    nodes = wait(label, lambda n: cell(n) is not None)
    result = {}
    for n in nodes:
        m = cell(n)
        result[(m[1], m[2])] = m[3]
    assert len(nodes) == len(result) == 81, (label, len(nodes), len(result))
    return result

def resume(label):
    # Retry only while the known non-destructive Continue action is visible.
    # Startup/layout transitions can swallow the first tap; never start a fresh puzzle.
    for attempt in range(3):
        nodes = snapshot(f"{label}-attempt-{attempt}")
        if any(cell(n) for n in nodes):
            return
        candidates = [n for n in nodes if named("Continue")(n) and n.get("enabled") == "true"]
        if candidates:
            tap(candidates[0])
        time.sleep(3)
    wait(label, lambda n: cell(n) is not None)

def phase(name):
    subprocess.run(["bash", "scripts/run_beta4_public_upgrade_phase.sh", name, old, new], check=True)
    time.sleep(5)

phase("seed")
tap(wait(f"{baseline}-home", named("New puzzle"))[0])
before = board(f"{baseline}-board-initial")
target = wait(f"{baseline}-empty", lambda n: bool(cell(n) and cell(n)[3] == "empty"))[0]
m = cell(target)
key = (m[1], m[2])
tap(target)
tap(wait(f"{baseline}-keypad", lambda n: n.get("content-desc", "").startswith("Number 1,") and n.get("enabled") == "true")[0])
wait(f"{baseline}-entered", lambda n: bool(cell(n) and (cell(n)[1], cell(n)[2]) == key and cell(n)[3].startswith("value 1")))
seeded = board(f"{baseline}-board-seeded")
assert before != seeded
tap(wait(f"{baseline}-home-control", named("Home"))[0])
wait(f"{baseline}-continue", named("Continue"))
phase("upgrade")
wait("build35-continue", named("Continue"))
resume("build35-resume")
assert board("build35-board-resumed") == seeded, "Board differs after upgrade"
tap(wait("build35-home-control", named("Home"))[0])
wait("build35-home-saved", named("Continue"))
adb("shell", "am", "force-stop", pkg)
adb("shell", "am", "start", "-n", pkg + "/com.playereden.sudokutogether.MainActivity")
wait("build35-restart-continue", named("Continue"))
resume("build35-restart-resume")
assert board("build35-board-restarted") == seeded, "Board differs after restart"
(root / "public-ui-result.txt").write_text("PASS: all 81 accessible cell descriptions preserved after upgrade and restart; one entered value seeded. Other progress categories not covered.\n")
print("PASS: public signed Solo board continuity and restart")
