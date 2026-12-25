@echo off
rem Starts the local server, then opens a fresh browser page once it is ready.
rem serve.py also adds a cache-busting query so a restart never shows the old page.
cd /d "%~dp0"
python serve.py 8000
