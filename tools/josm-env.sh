# Shared settings for the scripts in tools/. Source it; do not run it.

# Versions the plugins are built and tested against. BUILD.md describes
# how to raise them.
JOSM_REV=19700
# josm-plugins commit of build-common.xml (2026-11-10, after the Java 17 move).
PLUGINS_COMMIT=c3733a004405436e166944ee1d4f120bc7f674e0
PICLAYER_VERSION=v275

repo=$(cd "$(dirname "$0")/.." && pwd -P)
tree=${JOSM_TREE:-$HOME/workspace/josm}
# ant resolves a relative -D path against the plugin directory, which is
# in this repository. ANT_OPTS is split on spaces by the ant launcher.
case $tree in /*) ;; *) tree=$PWD/$tree ;; esac
case $tree in *[[:space:]]*) echo "the JOSM tree path must not contain spaces: $tree" >&2; exit 1 ;; esac
versions_file=$tree/versions
# ant runs with user.home here, so the ivy cache and ~/.ant/lib are in the tree.
ant_home=$tree/.ant-home
versions="josm=$JOSM_REV josm-plugins=$PLUGINS_COMMIT PicLayer=$PICLAYER_VERSION"

fetch() { # url dest
    [ -s "$2" ] && return 0
    echo "fetch $1"
    mkdir -p "$(dirname "$2")"
    curl -sSfL -o "$2.part" "$1"
    mv "$2.part" "$2"
}

# A tree made for other versions, or by hand, would build against its old
# files without any error, so the scripts stop instead.
check_tree_versions() {
    [ -f "$versions_file" ] || {
        echo "$tree has no versions file, so its JOSM version is unknown." >&2
        echo "Create a new tree with tools/setup-josm-tree.sh <empty dir> and set JOSM_TREE." >&2
        exit 1
    }
    [ "$(cat "$versions_file")" = "$versions" ] || {
        echo "$tree was made for: $(cat "$versions_file")" >&2
        echo "tools/josm-env.sh expects:  $versions" >&2
        echo "Create a new tree with tools/setup-josm-tree.sh <empty dir> and set JOSM_TREE." >&2
        exit 1
    }
}

# The tree links each plugin to one checkout. Building from another
# checkout (a worktree) would silently build the first one's sources.
check_plugin_link() { # plugin
    linked=$(cd "$tree/plugins/$1" && pwd -P)
    [ "$linked" = "$repo/$1" ] || {
        echo "$tree/plugins/$1 points to $linked, not to this checkout ($repo)." >&2
        echo "Use one JOSM tree per checkout (set JOSM_TREE)." >&2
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
