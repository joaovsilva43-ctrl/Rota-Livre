#!/bin/sh
set -e
cd "$(dirname "$0")"
rm -rf build dist
mkdir -p build/classes dist
javac -encoding UTF-8 --release 17 -d build/classes $(find src -name '*.java')
cp -r web build/classes/web
jar --create --file dist/rotalivre.jar --main-class rotalivre.App -C build/classes .
echo "JAR gerado em dist/rotalivre.jar"