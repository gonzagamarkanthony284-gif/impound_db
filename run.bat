@echo off
setlocal

set "JAVA_EXE=C:\Users\User\.jdk\jdk-21.0.8(1)\bin\java.exe"
if not exist "%JAVA_EXE%" (
  echo Java 21 not found at %JAVA_EXE%.
  echo Please edit run.bat and point JAVA_EXE to your installed Java 21 and run again.
  exit /b 1
)

set "JAR_PATH=%~dp0target\vehicle-impoundment-1.0.0-jar-with-dependencies.jar"
if not exist "%JAR_PATH%" (
  echo Fat jar not found at %JAR_PATH%.
  echo Run mvn -q clean package first, then retry.
  exit /b 1
)

"%JAVA_EXE%" -jar "%JAR_PATH%"

endlocal
