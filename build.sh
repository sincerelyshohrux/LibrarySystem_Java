#!/bin/bash
# Loyihani kompilyatsiya qiladi -> out/
cd "$(dirname "$0")"
rm -rf out
javac -encoding UTF-8 --release 17 -d out -cp "lib/*" $(find src -name '*.java') && echo "✅ Build tayyor"
