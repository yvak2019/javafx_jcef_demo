$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$outDir = Join-Path $root "out\classes"
$resourcesDir = Join-Path $root "src\main\resources"
$javaDir = Join-Path $root "src\main\java"
$libDir = Join-Path $root "lib"

Push-Location $root

if (!(Test-Path $libDir)) {
    throw "Missing lib directory. Expected vendored jars under $libDir."
}

New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$sources = Get-ChildItem -Path $javaDir -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if ($sources.Count -eq 0) {
    throw "No Java sources found under $javaDir."
}

$classpath = "$libDir\*"
& javac "-encoding" "UTF-8" "-cp" $classpath "-d" $outDir $sources

Copy-Item -Path (Join-Path $resourcesDir "*") -Destination $outDir -Recurse -Force

Write-Host "Standalone build complete: $outDir"
Pop-Location
