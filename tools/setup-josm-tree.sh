#!/bin/sh
# Create the JOSM build tree that the plugins' build.xml files expect.
# Usage: tools/setup-josm-tree.sh [tree-dir]   (default: $JOSM_TREE or ~/workspace/josm)
# Running it again skips the parts that already exist.
set -eu

# Versions the plugins were last built and tested against. Change them
# together; BUILD.md describes how.
JOSM_REV=19700
JOSM_TAG=19700-tested
# josm-plugins commit of build-common.xml (2026-11-10, after the Java 17 move).
PLUGINS_COMMIT=c3733a004405436e166944ee1d4f120bc7f674e0
PICLAYER_VERSION=v275

repo=$(cd "$(dirname "$0")/.." && pwd)
tree=${1:-${JOSM_TREE:-$HOME/workspace/josm}}
mkdir -p "$tree"
tree=$(cd "$tree" && pwd)

fetch() { # url dest
    [ -s "$2" ] && return 0
    echo "fetch $1"
    curl -sSfL -o "$2.part" "$1"
    mv "$2.part" "$2"
}

# build-common.xml reads core/ivy.xml, core/ivysettings.xml and core/tools/ivy.xml.
if [ ! -d "$tree/core/.git" ]; then
    echo "clone JOSM $JOSM_TAG into $tree/core"
    git -c advice.detachedHead=false clone -q --depth 1 --branch "$JOSM_TAG" https://github.com/JOSM/josm.git "$tree/core" || {
        echo "clone failed. If git rewrites https://github.com/ to SSH, check your SSH agent." >&2
        exit 1
    }
fi
# Plugins compile against the released jar of the same revision, so core is
# not built here.
mkdir -p "$tree/core/dist"
fetch "https://josm.openstreetmap.de/download/josm-snapshot-$JOSM_REV.jar" "$tree/core/dist/josm-custom.jar"

mkdir -p "$tree/plugins" "$tree/dist" "$tree/josm-home/plugins"
fetch "https://raw.githubusercontent.com/JOSM/josm-plugins/$PLUGINS_COMMIT/build-common.xml" \
    "$tree/plugins/build-common.xml"
# The JOSM SVN layout provides these two through externals.
[ -e "$tree/plugins/00_core_tools" ] || ln -s ../core/tools "$tree/plugins/00_core_tools"
mkdir -p "$tree/plugins/00_tools/jaxb-ri/lib"

for p in lexxpluss_tools LexxPlussExporter LexxPlussImporter; do
    [ -e "$tree/plugins/$p" ] || ln -s "$repo/$p" "$tree/plugins/$p"
done

# lexxpluss_tools and LexxPlussExporter compile against PicLayer.jar in dist/.
fetch "https://github.com/JOSM/PicLayer/releases/download/$PICLAYER_VERSION/PicLayer.jar" "$tree/dist/PicLayer.jar"
[ -e "$tree/josm-home/plugins/PicLayer.jar" ] || cp "$tree/dist/PicLayer.jar" "$tree/josm-home/plugins/"

echo "JOSM tree ready: $tree"
