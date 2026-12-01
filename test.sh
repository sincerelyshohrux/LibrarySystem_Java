#!/bin/bash
# Testlarni ishga tushiradi (vaqtinchalik bazada, asosiy bazaga tegmaydi)
cd "$(dirname "$0")"
rm -rf out-test
javac -encoding UTF-8 --release 17 -d out-test -cp "lib/*" $(find src test -name '*.java') || exit 1
DB=$(mktemp -d)/test.db
java --enable-native-access=ALL-UNNAMED -Djava.awt.headless=true -Dlibrary.db="$DB" \
     -cp "out-test:lib/*" uz.inha.library.LibraryTest
