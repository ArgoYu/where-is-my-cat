#!/bin/sh
set -eu
cd "$(dirname "$0")"
./build.sh
mkdir -p build/test
javac --release 21 -cp build/classes -d build/test test/cat/*.java
java -Djava.awt.headless=true -cp build/classes:build/test cat.SearchTest
java -Djava.awt.headless=true -cp build/classes:build/test cat.GameTest
java -Djava.awt.headless=true -cp build/classes:build/test cat.SoundtrackTest
java -Djava.awt.headless=true -cp build/classes:build/test cat.TeachingTest
