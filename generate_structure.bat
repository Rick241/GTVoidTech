@echo off
setlocal EnableDelayedExpansion

set "REPO_ROOT=%~dp0"
set "OUTPUT=%REPO_ROOT%structure.txt"
set "BASE_URL=https://github.com/Rick241/GTVoidTech/blob/main/"

echo GTVoidTech Repository Structure > "%OUTPUT%"
echo Generated: %DATE% %TIME% >> "%OUTPUT%"
echo. >> "%OUTPUT%"
echo ============================================================ >> "%OUTPUT%"
echo src/ >> "%OUTPUT%"
echo ============================================================ >> "%OUTPUT%"

cd /d "%REPO_ROOT%src"

for /f "delims=" %%D in ('dir /s /b /ad ^| sort') do (
    set "FULL=%%D"
    set "REL=!FULL:%REPO_ROOT%=!"
    set "REL=!REL:\=/!"
    
    :: Считаем глубину для отступов
    set "DEPTH=0"
    set "TEMP=!REL!"
    :count_depth
    if "!TEMP!" neq "!TEMP:/=!" (
        set /a DEPTH+=1
        set "TEMP=!TEMP:*/=!"
        goto count_depth
    )
    
    set "INDENT="
    for /l %%I in (1,1,!DEPTH!) do set "INDENT=!INDENT!  "
    
    echo !INDENT!%%~nxD/ >> "%OUTPUT%"
)

echo. >> "%OUTPUT%"
echo ============================================================ >> "%OUTPUT%"
echo Java classes (Name = Link) >> "%OUTPUT%"
echo ============================================================ >> "%OUTPUT%"

for /f "delims=" %%F in ('dir /s /b *.java ^| sort') do (
    set "FULL=%%F"
    set "REL=!FULL:%REPO_ROOT%=!"
    set "REL=!REL:\=/!"
    set "NAME=%%~nF"
    set "LINK=%BASE_URL%!REL!"
    
    echo !NAME!=!LINK! >> "%OUTPUT%"
)

echo. >> "%OUTPUT%"
echo Done. >> "%OUTPUT%"

echo.
echo Structure saved to: %OUTPUT%
pause