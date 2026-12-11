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

# build-common.xml reads only these files from core, besides the jar.
# Plugins compile against the released jar of the same revision, so the
# JOSM source is not needed.
josm_raw=https://raw.githubusercontent.com/JOSM/josm/$JOSM_REV-tested
for f in ivy.xml ivysettings.xml tools/ivy.xml; do
    fetch "$josm_raw/$f" "$tree/core/$f"
done
fetch "https://josm.openstreetmap.de/download/josm-snapshot-$JOSM_REV.jar" "$tree/core/dist/josm-custom.jar"
# The released jar is signed, and the JVM refuses unsigned test classes in
# its packages (JOSM's test utilities). A josm-custom.jar built from source
# is unsigned, so the signature is removed.
if unzip -l "$tree/core/dist/josm-custom.jar" 'META-INF/*.SF' > /dev/null 2>&1; then
    zip -q -d "$tree/core/dist/josm-custom.jar" 'META-INF/*.SF' 'META-INF/*.RSA'
fi

fetch "https://raw.githubusercontent.com/JOSM/josm-plugins/$PLUGINS_COMMIT/build-common.xml" \
    "$tree/plugins/build-common.xml"
# The JOSM SVN layout provides these two through externals.
[ -e "$tree/plugins/00_core_tools" ] || ln -s ../core/tools "$tree/plugins/00_core_tools"
mkdir -p "$tree/plugins/00_tools/jaxb-ri/lib"

for p in lexxpluss_tools LexxPlussExporter LexxPlussImporter; do
    [ -e "$tree/plugins/$p" ] || ln -s "$repo/$p" "$tree/plugins/$p"
    check_plugin_link "$p"
done

# Unit tests need JOSM's test utilities, which are not released as a jar
# for a fixed revision, and the test preferences template. tools/josm-test
# compiles the utilities. 00_core_test_config is an SVN external too.
if [ ! -d "$tree/core/test/unit" ]; then
    fetch "https://codeload.github.com/JOSM/josm/tar.gz/refs/tags/$JOSM_REV-tested" "$tree/josm-src.tar.gz"
    # Extracted aside and moved in at the end: a partial core/test after an
    # interrupted run would pass the check above.
    rm -rf "$tree/josm-src"
    mkdir "$tree/josm-src"
    tar -xzf "$tree/josm-src.tar.gz" -C "$tree/josm-src" --strip-components=1 --wildcards '*/test/unit/*' '*/test/config/*'
    rm -rf "$tree/core/test"
    mv "$tree/josm-src/test" "$tree/core/test"
    rm -r "$tree/josm-src" "$tree/josm-src.tar.gz"
fi
[ -e "$tree/plugins/00_core_test_config" ] || ln -s ../core/test/config "$tree/plugins/00_core_test_config"

# lexxpluss_tools and LexxPlussExporter compile against PicLayer.jar in dist/.
fetch "https://github.com/JOSM/PicLayer/releases/download/$PICLAYER_VERSION/PicLayer.jar" "$tree/dist/PicLayer.jar"
mkdir -p "$tree/josm-home/plugins"
[ -e "$tree/josm-home/plugins/PicLayer.jar" ] || cp "$tree/dist/PicLayer.jar" "$tree/josm-home/plugins/"

echo "JOSM tree ready: $tree"
