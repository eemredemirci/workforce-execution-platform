@echo off
REM BMAD skill'leri python3 cagirdiginda Windows uyumlulugu.
REM Kullanim: _bmad\scripts\python3.cmd --skill ...  (tam yol ile)
where py >nul 2>&1 && (py -3 %* & exit /b %ERRORLEVEL%)
where python >nul 2>&1 && (python %* & exit /b %ERRORLEVEL%)
where python3 >nul 2>&1 && (python3 %* & exit /b %ERRORLEVEL%)
echo Python bulunamadi 1>&2
exit /b 1
