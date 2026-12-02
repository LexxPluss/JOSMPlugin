# Shared settings for the scripts in tools/. Source it; do not run it.

# Versions the plugins are built and tested against. BUILD.md describes
# how to raise them.
JOSM_REV=19700
# josm-plugins commit of build-common.xml (2026-11-10, after the Java 17 move).
PLUGINS_COMMIT=c3733a004405436e166944ee1d4f120bc7f674e0
PICLAYER_VERSION=v275

tree=${JOSM_TREE:-$HOME/workspace/josm}
versions_file=$tree/versions
versions="josm=$JOSM_REV josm-plugins=$PLUGINS_COMMIT PicLayer=$PICLAYER_VERSION"

# A tree made for other versions would build against its old files without
# any error, so a mismatch stops the scripts.
check_tree_versions() {
    [ -f "$versions_file" ] || return 0
    [ "$(cat "$versions_file")" = "$versions" ] || {
        echo "$tree was made for: $(cat "$versions_file")" >&2
        echo "tools/josm-env.sh expects:  $versions" >&2
        echo "Create a new tree (set JOSM_TREE) with tools/setup-josm-tree.sh." >&2
        exit 1
    }
}

# JOSM r19680+ is Java 17 bytecode. An older javac cannot compile against
# it, and an older java cannot run it.
require_jdk() {
    jdk=${JOSM_JDK:-${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}}
    [ -x "$jdk/bin/javac" ] || { echo "no javac in $jdk: install JDK 17+ or set JOSM_JDK" >&2; exit 1; }
    major=$("$jdk/bin/javac" -version 2>&1 | sed -n 's/^javac \([0-9]*\).*/\1/p')
    [ "${major:-0}" -ge 17 ] || { echo "javac in $jdk is $major; JDK 17+ is required" >&2; exit 1; }
    export JAVA_HOME="$jdk"
}
