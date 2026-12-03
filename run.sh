#!/bin/sh
# Compiles everything into ./out and starts the GUI (needs JDK 17+).
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out app.AuctionMain
