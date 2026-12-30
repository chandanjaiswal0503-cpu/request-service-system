@echo off
REM ============================================================
REM  Service & Request Tracking System — Startup Script
REM ============================================================

REM Set JAVA_HOME to the installed Java 25 LTS runtime
set "JAVA_HOME=%LOCALAPPDATA%\jdks\jdk-25.0.2"

echo Starting Spring Boot Service Request Application...
echo JAVA_HOME is set to %JAVA_HOME%
echo.

call ".\maven\apache-maven-3.9.6\bin\mvn.cmd" spring-boot:run
