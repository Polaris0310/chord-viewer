@echo off
REM Run the ChordViewer Spring Boot app.
REM Requires Java 17+ and Maven on PATH.
cd /d "%~dp0"
echo Starting ChordViewer on http://localhost:8080 ...
mvn spring-boot:run
pause
