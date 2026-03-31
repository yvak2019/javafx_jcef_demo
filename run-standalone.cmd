@echo off
pushd "%~dp0"
powershell -ExecutionPolicy Bypass -File "%~dp0run-standalone.ps1"
popd
