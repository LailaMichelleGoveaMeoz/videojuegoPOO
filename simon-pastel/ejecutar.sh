#!/usr/bin/env sh

cd "$(dirname "$0")" || exit 1

if ! command -v javac >/dev/null 2>&1; then
    echo
    echo "No se encontró Java. Instala un JDK 17 o superior y vuelve a intentarlo."
    echo
    exit 1
fi

mkdir -p out
find src -name "*.java" > sources.txt
if ! javac -encoding UTF-8 -d out @sources.txt; then
    echo
    echo "No se pudo compilar el juego. Revisa que tengas un JDK 17 o superior."
    echo
    exit 1
fi

java -cp out com.simonpastel.Main
