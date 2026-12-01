#!/bin/bash
# Client (Swing oyna) ni ishga tushiradi. Bir nechta oyna uchun bir necha marta ishga tushiring.
cd "$(dirname "$0")"
[ -d out ] || ./build.sh || exit 1
java --enable-native-access=ALL-UNNAMED -cp "out:lib/*" uz.inha.library.client.ClientMain &
