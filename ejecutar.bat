@echo off
echo ========================================
echo Iniciando Red Social Universitaria
echo ========================================
cd /d "%~dp0"
mvn compile exec:java -Dexec.mainClass="com.ayed.redsocial.Main" -Dexec.cleanupDaemonThreads=false
pause