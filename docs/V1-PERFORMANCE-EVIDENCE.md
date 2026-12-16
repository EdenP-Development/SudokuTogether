# V1-RC-07A performance evidence staging

Base a6721fc. Independent branch to avoid superseding integrated run 49710082148. Quality run 49710082142 passed. Static APK/AAB inventory reports exact archive size, hash, raw/compressed DEX, image, audio, font, native and other entries, largest resources. Synthetic tests included; actual candidate measurement and CI integration pending. No production signing, runtime changes or publication. Archive image bytes are not decoded bitmap memory; measure PSS/RSS and startup separately on isolated devices. Do not infer Play compliance from this report. Merge only after integrated acceptance and review.

## RC07B runtime staging
ADB collector restricted to isolated RC1 QA identity, explicit device serial, new evidence directory. Five process-cold starts by default; am start -W timings and foreground/background dumpsys meminfo PSS/RSS/swap, raw receipts and device properties. No uninstall, clear, installation, production app stop or signing. Home key backgrounds device foreground; use dedicated QA device only. This is process-cold launch, not cold filesystem cache or fully drawn startup. Background sample is not proof of cached state. No bitmap-specific metric, warm launch, thermal or gameplay measurement yet. Raw device properties may contain identifiers; retain privately. Parser fixtures included; device execution and CI pending. Run python -m unittest discover -s scripts -p 'test_*footprint.py'.

## RC07C validation
Branch-only Python 3.12 CI compiles both collectors, executes synthetic fixture tests and retains test log/source SHA. No Android build, signing, device access or production deployment in this gate. Actual package/device measurement remains separate. CI result pending.
