@echo off
REM Script de ejecucion local — fija JAVA_HOME a Java 11 (Adoptium)
REM Uso: run-tests.bat [tag] [environment]
REM   run-tests.bat                    -> suite completa en qa
REM   run-tests.bat @RC18-E2E          -> solo tag RC18-E2E en qa
REM   run-tests.bat @RC18-E2E dev      -> tag RC18-E2E en dev

set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-11.0.31.11-hotspot
set TAG=%1
set ENV=%2
if "%ENV%"=="" set ENV=qa

if "%TAG%"=="" (
    echo Ejecutando suite completa en %ENV%...
    gradlew.bat clean test aggregate -Denvironment=%ENV% -Dheadless=false --no-daemon
) else (
    echo Ejecutando tag %TAG% en %ENV%...
    gradlew.bat clean test aggregate -Ptag="%TAG%" -Denvironment=%ENV% -Dheadless=false --no-daemon
)
