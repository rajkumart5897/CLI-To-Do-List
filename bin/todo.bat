@echo off
rem Launcher for the CLI To-Do List app on Windows.
rem Looks for todo-cli.jar next to this script (release bundle layout:
rem   todo-cli-<version>\bin\todo.bat
rem   todo-cli-<version>\todo-cli.jar
rem ), falling back to the dev build output (build\) when run from a
rem source checkout without a packaged jar.
setlocal
where java >nul 2>nul
if errorlevel 1 (
  echo error: no 'java' found on PATH. Install a JDK/JRE 16 or newer and try again. 1>&2
  exit /b 1
)

set "DIR=%~dp0.."
if exist "%DIR%\todo-cli.jar" (
  java -jar "%DIR%\todo-cli.jar" %*
) else (
  java -cp "%DIR%\build" Main %*
)
endlocal
