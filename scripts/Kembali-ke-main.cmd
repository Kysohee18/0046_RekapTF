@echo off
setlocal
cd /d "%~dp0.." || exit /b 1
set "REV=8432e551de67c0f112eec1e029aaa33ca2871a2e"
set "DEST=%CD%\..\RekapTF-main-8432e55"
if /i "%~1"=="--check" goto check
powershell.exe -NoProfile -Command "Add-Type -AssemblyName System.Windows.Forms; if ([Windows.Forms.MessageBox]::Show('Buka main 8432e55 di folder terpisah? Pekerjaan migrasi tetap tersimpan.','RekapTF - Kembali ke main','YesNo','Question') -ne 'Yes') {exit 1}"
if errorlevel 1 exit /b 0
:check
git cat-file -e "%REV%^{commit}" || goto fail
if not exist "%DEST%" (
    git worktree add --detach "%DEST%" "%REV%" || goto fail
)
if not exist "%DEST%\.git" goto fail
for /f %%H in ('git -C "%DEST%" rev-parse HEAD') do set "ACTUAL=%%H"
if not "%ACTUAL%"=="%REV%" goto fail
git -C "%DEST%" diff --quiet HEAD -- || goto fail
for /f "delims=" %%L in ('git -C "%DEST%" status --porcelain') do goto fail
echo RekapTF main %REV%
if /i not "%~1"=="--check" explorer.exe "%DEST%"
exit /b 0
:fail
echo Pemulihan dibatalkan. Periksa commit dan isi folder tujuan. Tidak ada berkas yang ditimpa.
if /i not "%~1"=="--check" pause
exit /b 1
