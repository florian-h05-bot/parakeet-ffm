@echo off
setlocal EnableDelayedExpansion

if not "%1"=="" set "AARCH=%1"
if "%AARCH%"=="" set "AARCH=x86-64"
if "%AARCH%"=="x86_64" set "AARCH=x86-64"
if "%AARCH%"=="amd64" set "AARCH=x86-64"
if "%AARCH%"=="arm64" set "AARCH=aarch64"

rem Optional build variant (env VARIANT): empty for the CPU library bundled with parakeet-ffm,
rem or "baseline" for the x86-64 SSE4.2 baseline library bundled with the
rem parakeet-ffm-cpu-baseline add-on.
set "SOURCE_DIR=src\main\native"
set "VARIANT_ARGS="
if "%VARIANT%"=="" (
    set "BUILD_DIR=target\native-build"
    set "TARGET_DIR=parakeet-ffm\src\main\resources\io\github\jvoiceproject\parakeet\native\windows-%AARCH%"
) else if "%VARIANT%"=="baseline" (
    if not "%AARCH%"=="x86-64" (
        echo The baseline variant is only supported on x86_64
        exit /b 1
    )
    set "BUILD_DIR=target\native-build-baseline"
    set "TARGET_DIR=parakeet-ffm-cpu-baseline\src\main\resources\io\github\jvoiceproject\parakeet\cpu\baseline\native\windows-%AARCH%"
    set "VARIANT_ARGS=-DPARAKEET_X86_64_V3=OFF"
) else (
    echo Unsupported variant: %VARIANT%
    exit /b 1
)

if not exist "src\main\native\parakeet\CMakeLists.txt" (
    git submodule update --init --recursive
)

cmake -S %SOURCE_DIR% ^
      -B %BUILD_DIR% ^
      -DCMAKE_INSTALL_PREFIX="%TARGET_DIR%" ^
      %VARIANT_ARGS% ^
      %2 %3 %4 %5 %6 %7 %8 %9
if errorlevel 1 exit /b 1

cmake --build %BUILD_DIR% --config Release -j %NUMBER_OF_PROCESSORS%
if errorlevel 1 exit /b 1
cmake --install %BUILD_DIR%
