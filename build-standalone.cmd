@echo off
pushd "%~dp0"
powershell -ExecutionPolicy Bypass -File "%~dp0build-standalone.ps1"
popd
