@echo off
setlocal
cd /d "%~dp0"

echo [1/2] Compiling project...
if not exist out mkdir out

dir /s /b src\main\java\*.java > sources.txt
cmd /c "javac -cp lib/*;src/main/resources -d out @sources.txt"
if %errorlevel% neq 0 (
  echo.
  echo Compile failed. Please check errors above.
  del sources.txt >nul 2>nul
  exit /b 1
)

del sources.txt >nul 2>nul
echo [2/2] Running Banking Application...
echo.
cmd /c "java -cp out;src/main/resources;lib/* main.BankingApplication"

endlocal
