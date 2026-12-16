"""Collect isolated QA launch and memory evidence via an explicitly selected ADB device."""
import argparse
import json
import re
import subprocess
import time
from pathlib import Path

PACKAGE = "com.playereden.gridmates.sudoku.qa.v1rc1"
COMPONENT = PACKAGE + "/com.playereden.sudokutogether.MainActivity"

def parse_launch(text):
    if not re.search(r"^Status:\s*ok\s*$", text, re.M):
        raise ValueError("Launch did not report success")
    fields = {k: int(v) for k, v in re.findall(r"^(ThisTime|TotalTime|WaitTime):\s*(\d+)\s*$", text, re.M)}
    if "TotalTime" not in fields or fields["TotalTime"] <= 0:
        raise ValueError("Missing measurable launch time")
    return fields

def parse_memory(text):
    values = {}
    for key in ("PSS", "RSS", "SWAP PSS"):
        match = re.search(r"\bTOTAL " + key + r":\s*(\d+)", text)
        if match:
            values[key] = int(match.group(1))
    if "PSS" not in values:
        raise ValueError("Missing process PSS; inspect raw dump")
    return values

def collect(serial, output, repeats, settle):
    output.mkdir(parents=True, exist_ok=False)
    def adb(*args):
        return subprocess.check_output(["adb", "-s", serial, *args], text=True, stderr=subprocess.STDOUT, timeout=120)
    def capture(name, *args):
        value = adb(*args)
        (output / (name + ".txt")).write_text(value)
        return value
    package = capture("package", "shell", "dumpsys", "package", PACKAGE)
    if "Package [" + PACKAGE + "]" not in package:
        raise ValueError("Isolated QA package not installed")
    capture("device", "shell", "getprop")
    capture("device-memory", "shell", "cat", "/proc/meminfo")
    report = {"package": PACKAGE, "serial": serial, "settle_seconds": settle, "samples": []}
    for i in range(repeats):
        adb("shell", "am", "force-stop", PACKAGE)
        launch = capture(f"cold-{i}", "shell", "am", "start", "-W", "-n", COMPONENT)
        row = {"cold_launch_ms": parse_launch(launch)}
        time.sleep(settle)
        row["foreground_kib"] = parse_memory(capture(f"foreground-{i}", "shell", "dumpsys", "meminfo", PACKAGE))
        adb("shell", "input", "keyevent", "KEYCODE_HOME")
        time.sleep(settle)
        row["background_kib"] = parse_memory(capture(f"background-{i}", "shell", "dumpsys", "meminfo", PACKAGE))
        report["samples"].append(row)
        (output / "report.json").write_text(json.dumps(report, indent=2) + "\n")
    return report

if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--serial", required=True)
    p.add_argument("--output", type=Path, required=True)
    p.add_argument("--repeats", type=int, default=5, choices=range(1, 21))
    p.add_argument("--settle", type=int, default=10, choices=range(1, 61))
    a = p.parse_args()
    collect(a.serial, a.output, a.repeats, a.settle)
