$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$outDir = Join-Path $root "out\classes"
$libDir = Join-Path $root "lib"

Push-Location $root
& (Join-Path $root "build-standalone.ps1")

$classpath = "$outDir;$libDir\*"
& java "-cp" $classpath "com.example.demo.Launcher"
Pop-Location
