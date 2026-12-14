#!/bin/sh
# Kompilasi lalu jalankan Sistem Inventaris Toko (Linux / macOS)
cd "$(dirname "$0")" || exit 1
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes -cp "lib/*" $(find src -name '*.java') || { echo "Kompilasi gagal."; exit 1; }
java -cp "build/classes:lib/*" inventaris.Main
