#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/classes/web
javac -encoding UTF-8 --release 17 -d build/classes src/rotalivre/*.java
cp web/* build/classes/web/
exec java -cp build/classes rotalivre.App
