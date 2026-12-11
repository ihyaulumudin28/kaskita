@echo off
rem Wrapper sederhana: mengunduh Apache Maven sekali saja ke folder .mvn\maven lalu menjalankannya.
rem Pemakaian:  mvnw.cmd spring-boot:run
setlocal
set "MAVEN_VERSION=3.9.9"
set "MAVEN_DIR=%~dp0.mvn\maven"
set "MVN_CMD=%MAVEN_DIR%\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd"
if exist "%MVN_CMD%" goto jalan
echo Mengunduh Apache Maven %MAVEN_VERSION% (hanya sekali, butuh internet)...
mkdir "%MAVEN_DIR%" 2>nul
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -UseBasicParsing -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile '%MAVEN_DIR%\maven.zip'; Expand-Archive -Force '%MAVEN_DIR%\maven.zip' '%MAVEN_DIR%'"
if errorlevel 1 (
    echo Gagal mengunduh Maven. Pasang Maven secara manual lalu jalankan: mvn spring-boot:run
    exit /b 1
)
del "%MAVEN_DIR%\maven.zip" 2>nul
:jalan
call "%MVN_CMD%" %*
exit /b %ERRORLEVEL%
