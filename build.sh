#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/classes
javac --release 21 -d build/classes src/cat/*.java
jar --create --file build/where-is-my-cat.jar --main-class cat.Game -C build/classes .
echo 'Built build/where-is-my-cat.jar'
