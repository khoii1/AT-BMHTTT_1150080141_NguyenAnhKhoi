@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul

set "M2=%USERPROFILE%\.m2\repository"
set "JDBC=%M2%\com\microsoft\sqlserver\mssql-jdbc\12.8.1.jre11\mssql-jdbc-12.8.1.jre11.jar"
set "BCPROV=%M2%\org\bouncycastle\bcprov-jdk18on\1.78.1\bcprov-jdk18on-1.78.1.jar"
set "BCPKIX=%M2%\org\bouncycastle\bcpkix-jdk18on\1.78.1\bcpkix-jdk18on-1.78.1.jar"
set "BCUTIL=%M2%\org\bouncycastle\bcutil-jdk18on\1.78.1\bcutil-jdk18on-1.78.1.jar"
set "JBC=%M2%\org\mindrot\jbcrypt\0.4\jbcrypt-0.4.jar"

if not exist "%BCPKIX%" (
    where mvn >nul 2>&1
    if not errorlevel 1 (
        echo [INFO] Dang tai thu vien Maven: mssql-jdbc, BouncyCastle, jBCrypt...
        pushd "%~dp0"
        call mvn dependency:resolve -q
        popd
    )
)

set "CP=%JDBC%;%BCPROV%;%BCPKIX%;%BCUTIL%;%JBC%"
set "CLASSES_DIR=%~dp0target\classes"
if not exist "%CLASSES_DIR%" mkdir "%CLASSES_DIR%"

set "SRC_LIST=%TEMP%\lab5_sources_%RANDOM%.txt"
(for /r "%~dp0src\main\java" %%f in (*.java) do @if %%~zf GTR 0 echo %%~f) > "%SRC_LIST%"

for %%A in ("%SRC_LIST%") do if %%~zA GTR 0 (
    javac -encoding UTF-8 --release 17 -cp "%CP%" -d "%CLASSES_DIR%" @"%SRC_LIST%"
    if errorlevel 1 (
        del "%SRC_LIST%" >nul 2>&1
        exit /b 1
    )
)
del "%SRC_LIST%" >nul 2>&1

set "TARGET=%~1"
if "%TARGET%"=="" set "TARGET=frm_Menu"

java -Dfile.encoding=UTF-8 -cp "%CLASSES_DIR%;%CP%" week_05.%TARGET% %2 %3 %4 %5
endlocal
