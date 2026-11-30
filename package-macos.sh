#!/bin/sh
set -eu
cd "$(dirname "$0")"
if [ "$(uname -s)" != Darwin ]; then
    echo 'This packaging script requires macOS and JDK 21+ with jpackage.' >&2
    exit 1
fi
./build.sh
destination=${1:-build/macos}
if [ -e "$destination/Where Is My Cat.app" ]; then
    echo "App already exists at $destination/Where Is My Cat.app; choose a different destination." >&2
    exit 1
fi
mkdir -p build/package-input "$destination"
cp build/where-is-my-cat.jar build/package-input/
iconutil -c icns assets/cat.iconset -o build/cat.icns
# Build outside synced Documents folders: file-provider FinderInfo can prevent ad-hoc signing.
stage=$(mktemp -d /private/tmp/where-is-my-cat.XXXXXX)
trap 'rm -rf "$stage"' 0 HUP INT TERM
jpackage --type app-image --name 'Where Is My Cat' \
    --app-version 1.0.0 --vendor ArgoYu \
    --description 'A cozy pixel cat adventure in graph search' \
    --input build/package-input --main-jar where-is-my-cat.jar \
    --main-class cat.Game --icon build/cat.icns \
    --add-modules java.base,java.desktop \
    --mac-package-identifier io.github.argoyu.whereismycat \
    --mac-package-name 'Where Is My Cat' \
    --mac-app-category games --dest "$stage"
codesign --verify --deep --strict "$stage/Where Is My Cat.app"
ditto -c -k --norsrc --keepParent "$stage/Where Is My Cat.app" "$destination/Where Is My Cat-macOS.zip"
ditto "$stage/Where Is My Cat.app" "$destination/Where Is My Cat.app"
echo "Created $destination/Where Is My Cat.app (includes its Java runtime)."
