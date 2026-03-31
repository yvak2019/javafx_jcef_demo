# Standalone Run

This project can be built and run without Maven.

Requirements:
- JDK 17 on `PATH`
- Windows x64

Use:

```powershell
.\build-standalone.ps1
.\run-standalone.ps1
```

Or from `cmd.exe`:

```cmd
build-standalone.cmd
run-standalone.cmd
```

Notes:
- Runtime jars are vendored under `lib/`.
- Compiled classes and copied resources go to `out/classes`.
- JCEF extracts its runtime bundle under `jcef-bundle` on first launch.
