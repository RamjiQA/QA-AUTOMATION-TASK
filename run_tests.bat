@echo off
REM HelloBooks Automation Test Execution Script for Windows
REM This script provides various options for running the test suite

setlocal enabledelayedexpansion

REM Default values
set BROWSER=chrome
set HEADLESS=false
set PARALLEL=true
set THREAD_COUNT=3
set SUITE=all
set REPORT=allure
set CLEAN=false
set DEBUG=false

REM Function to show usage
:show_usage
echo HelloBooks Automation Test Execution Script
echo.
echo Usage: %0 [OPTIONS]
echo.
echo Options:
echo   -b, --browser BROWSER     Browser to use (chrome, firefox, edge) [default: chrome]
echo   -h, --headless           Run in headless mode [default: false]
echo   -s, --suite SUITE        Test suite to run (smoke, login, signup, security, all) [default: all]
echo   -p, --parallel           Run tests in parallel [default: true]
echo   -t, --threads COUNT      Number of parallel threads [default: 3]
echo   -r, --report TYPE        Report type (allure, surefire, both) [default: allure]
echo   -c, --clean              Clean target directory before running
echo   -d, --debug              Enable debug mode
echo   --help                   Show this help message
echo.
echo Examples:
echo   %0                                    # Run all tests with default settings
echo   %0 -b firefox -h                     # Run all tests in Firefox headless mode
echo   %0 -s smoke -r both                  # Run smoke tests and generate both reports
echo   %0 -s login -p false                 # Run login tests sequentially
echo   %0 -c -d                             # Clean and run with debug mode
goto :eof

REM Function to check prerequisites
:check_prerequisites
echo [INFO] Checking prerequisites...

REM Check Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java is not installed or not in PATH
    exit /b 1
)

REM Check Maven
mvn -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Maven is not installed or not in PATH
    exit /b 1
)

REM Check .env file
if not exist ".env" (
    echo [WARNING] .env file not found, using default configuration
    if exist "env.example" (
        copy env.example .env >nul
        echo [INFO] Created .env file from env.example
    )
)

echo [SUCCESS] Prerequisites check completed
goto :eof

REM Function to clean target directory
:clean_target
echo [INFO] Cleaning target directory...
call mvn clean
echo [SUCCESS] Target directory cleaned
goto :eof

REM Function to run tests
:run_tests
echo [INFO] Running tests with configuration:
echo   Browser: %BROWSER%
echo   Headless: %HEADLESS%
echo   Suite: %SUITE%
echo   Parallel: %PARALLEL%
echo   Threads: %THREAD_COUNT%
echo   Debug: %DEBUG%

REM Set suite argument
set SUITE_ARG=
if "%SUITE%"=="smoke" set SUITE_ARG=-Dtest=LoginTest,SignupTest
if "%SUITE%"=="login" set SUITE_ARG=-Dtest=*Login*Test
if "%SUITE%"=="signup" set SUITE_ARG=-Dtest=*Signup*Test
if "%SUITE%"=="security" set SUITE_ARG=-Dtest=SecurityTest
if "%SUITE%"=="validation" set SUITE_ARG=-Dtest=*ValidationTest

REM Set parallel argument
set PARALLEL_ARG=
if "%PARALLEL%"=="true" set PARALLEL_ARG=-Dparallel=methods -DthreadCount=%THREAD_COUNT%

REM Set browser argument
set BROWSER_ARG=-DBROWSER=%BROWSER%

REM Set headless argument
set HEADLESS_ARG=
if "%HEADLESS%"=="true" set HEADLESS_ARG=-DHEADLESS=true

REM Set debug argument
set DEBUG_ARG=
if "%DEBUG%"=="true" set DEBUG_ARG=-DDEBUG_MODE=true

REM Run tests
call mvn test %SUITE_ARG% %PARALLEL_ARG% %BROWSER_ARG% %HEADLESS_ARG% %DEBUG_ARG%

if errorlevel 1 (
    echo [ERROR] Tests failed
    exit /b 1
) else (
    echo [SUCCESS] Tests completed successfully
)
goto :eof

REM Function to generate reports
:generate_reports
echo [INFO] Generating reports...

if "%REPORT%"=="allure" (
    call mvn allure:report
    echo [SUCCESS] Allure report generated: target\site\allure-maven-plugin\index.html
) else if "%REPORT%"=="surefire" (
    echo [SUCCESS] Surefire report available: target\surefire-reports\index.html
) else if "%REPORT%"=="both" (
    call mvn allure:report
    echo [SUCCESS] Allure report generated: target\site\allure-maven-plugin\index.html
    echo [SUCCESS] Surefire report available: target\surefire-reports\index.html
) else (
    echo [ERROR] Invalid report type: %REPORT%
    exit /b 1
)
goto :eof

REM Function to open reports
:open_reports
if "%REPORT%"=="allure" (
    echo [INFO] Opening Allure report...
    start target\site\allure-maven-plugin\index.html
) else if "%REPORT%"=="both" (
    echo [INFO] Opening Allure report...
    start target\site\allure-maven-plugin\index.html
)
goto :eof

REM Parse command line arguments
:parse_args
if "%~1"=="" goto :main
if "%~1"=="-b" (
    set BROWSER=%~2
    shift
    shift
    goto :parse_args
)
if "%~1"=="--browser" (
    set BROWSER=%~2
    shift
    shift
    goto :parse_args
)
if "%~1"=="-h" (
    set HEADLESS=true
    shift
    goto :parse_args
)
if "%~1"=="--headless" (
    set HEADLESS=true
    shift
    goto :parse_args
)
if "%~1"=="-s" (
    set SUITE=%~2
    shift
    shift
    goto :parse_args
)
if "%~1"=="--suite" (
    set SUITE=%~2
    shift
    shift
    goto :parse_args
)
if "%~1"=="-p" (
    set PARALLEL=true
    shift
    goto :parse_args
)
if "%~1"=="--parallel" (
    set PARALLEL=true
    shift
    goto :parse_args
)
if "%~1"=="-t" (
    set THREAD_COUNT=%~2
    shift
    shift
    goto :parse_args
)
if "%~1"=="--threads" (
    set THREAD_COUNT=%~2
    shift
    shift
    goto :parse_args
)
if "%~1"=="-r" (
    set REPORT=%~2
    shift
    shift
    goto :parse_args
)
if "%~1"=="--report" (
    set REPORT=%~2
    shift
    shift
    goto :parse_args
)
if "%~1"=="-c" (
    set CLEAN=true
    shift
    goto :parse_args
)
if "%~1"=="--clean" (
    set CLEAN=true
    shift
    goto :parse_args
)
if "%~1"=="-d" (
    set DEBUG=true
    shift
    goto :parse_args
)
if "%~1"=="--debug" (
    set DEBUG=true
    shift
    goto :parse_args
)
if "%~1"=="--help" (
    call :show_usage
    exit /b 0
)
echo [ERROR] Unknown option: %~1
call :show_usage
exit /b 1

REM Main execution
:main
echo [INFO] Starting HelloBooks Automation Test Execution
echo [INFO] ==============================================

REM Check prerequisites
call :check_prerequisites
if errorlevel 1 exit /b 1

REM Clean if requested
if "%CLEAN%"=="true" (
    call :clean_target
)

REM Run tests
call :run_tests
if errorlevel 1 exit /b 1

REM Generate reports
call :generate_reports
if errorlevel 1 exit /b 1

REM Open reports
call :open_reports

echo [SUCCESS] Test execution completed successfully!
echo [INFO] Check the reports for detailed results

goto :eof
