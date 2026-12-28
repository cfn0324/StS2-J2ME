@echo off
setlocal
cd /d "%~dp0"
python tools\build_game.py %*
exit /b %errorlevel%
