@echo off
rem Kompilasi lalu jalankan Sistem Inventaris Toko
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
javac -encoding UTF-8 -d build\classes -cp "lib\*" src\inventaris\*.java src\inventaris\koneksi\*.java src\inventaris\model\*.java src\inventaris\dao\*.java src\inventaris\util\*.java src\inventaris\view\*.java src\inventaris\laporan\*.java || goto :error
java -cp "build\classes;lib\*" inventaris.Main
goto :eof
:error
echo Kompilasi gagal.
pause
