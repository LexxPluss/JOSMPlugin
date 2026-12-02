#!/bin/sh
# Create the JOSM build tree that the plugins' build.xml files expect.
# Usage: tools/setup-josm-tree.sh [tree-dir]   (default: $JOSM_TREE or ~/workspace/josm)
# Running it again skips the parts that already exist.
set -eu
[ $# -ge 1 ] && JOSM_TREE=$1
. "$(dirname "$0")/josm-env.sh"
mkdir -p "$tree"
# The versions are written first, so that an interrupted run can be
# resumed, while a tree made without this script is refused.
if [ -f "$versions_file" ]; then
    check_tree_versions
elif [ -n "$(ls -A "$tree")" ]; then
    echo "$tree is not empty and was not made by this script. Use an empty directory." >&2
    exit 1
else
    echo "$versions" > "$versions_file"
fi

fetch() { # url dest
    [ -s "$2" ] && return 0
    echo "fetch $1"
    mkdir -p "$(dirname "$2")"
    curl -sSfL -o "$2.part" "$1"
    mv "$2.part" "$2"
}

# build-common.xml reads only these files from core, besides the jar.
# Plugins compile against the released jar of the same revision, so the
# JOSM source is not needed.
josm_raw=https://raw.githubusercontent.com/JOSM/josm/$JOSM_REV-tested
for f in ivy.xml ivysettings.xml tools/ivy.xml; do
    fetch "$josm_raw/$f" "$tree/core/$f"
done
fetch "https://josm.openstreetmap.de/download/josm-snapshot-$JOSM_REV.jar" "$tree/core/dist/josm-custom.jar"

fetch "https://raw.githubusercontent.com/JOSM/josm-plugins/$PLUGINS_COMMIT/build-common.xml" \
    "$tree/plugins/build-common.xml"
# The JOSM SVN layout provides these two through externals.
[ -e "$tree/plugins/00_core_tools" ] || ln -s ../core/tools "$tree/plugins/00_core_tools"
mkdir -p "$tree/plugins/00_tools/jaxb-ri/lib"

for p in lexxpluss_tools LexxPlussExporter LexxPlussImporter; do
    [ -e "$tree/plugins/$p" ] || ln -s "$repo/$p" "$tree/plugins/$p"
    check_plugin_link "$p"
done

# lexxpluss_tools and LexxPlussExporter compile against PicLayer.jar in dist/.
fetch "https://github.com/JOSM/PicLayer/releases/download/$PICLAYER_VERSION/PicLayer.jar" "$tree/dist/PicLayer.jar"
mkdir -p "$tree/josm-home/plugins"
[ -e "$tree/josm-home/plugins/PicLayer.jar" ] || cp "$tree/dist/PicLayer.jar" "$tree/josm-home/plugins/"

echo "JOSM tree ready: $tree"
