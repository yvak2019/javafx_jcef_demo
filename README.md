# Demo

Standalone JavaFX desktop app with:

- a JCEF-based native browser window launched from JavaFX
- a document viewer for `.pdf` and `.txt`
- `.txt` files converted to PDF in memory with PDFBox before rendering

## Requirements

- Windows x64
- JDK 17 available on `PATH`

## Run

PowerShell:

```powershell
.\build-standalone.ps1
.\run-standalone.ps1
```

Command Prompt:

```cmd
build-standalone.cmd
run-standalone.cmd
```

## What The App Does

### Browser view

- Opens web pages in a separate native JCEF window
- Uses a custom native window title: `Secure Browser`
- Disables the browser context menu
- Blocks common shortcuts such as copy and print
- Cancels the print dialog

### Document view

- Opens `.pdf` files and renders them page-by-page as images
- Opens `.txt` files by converting them into an in-memory PDF first, then rendering them the same way
- Supports previous/next page navigation

## Project Layout

- [src/main/java](/E:/intelliJWKS/demo/src/main/java)
- [src/main/resources](/E:/intelliJWKS/demo/src/main/resources)
- [lib](/E:/intelliJWKS/demo/lib): vendored runtime jars
- [build-standalone.ps1](/E:/intelliJWKS/demo/build-standalone.ps1): compiles sources to `out/classes`
- [run-standalone.ps1](/E:/intelliJWKS/demo/run-standalone.ps1): rebuilds and launches the app

## Notes

- This project no longer uses Maven.
- JCEF extracts its runtime files into [jcef-bundle](/E:/intelliJWKS/demo/jcef-bundle) on first launch.
- Browser and document restrictions are UI-level restrictions, not DRM. They do not prevent screenshots, OCR, or access to the original files outside the app.
