#!/bin/bash
# Serverni ishga tushiradi. Port: ./run-server.sh 5050
cd "$(dirname "$0")"
./build.sh || exit 1
java --enable-native-access=ALL-UNNAMED -cp "out:lib/*" uz.inha.library.server.ServerMain "$@"
