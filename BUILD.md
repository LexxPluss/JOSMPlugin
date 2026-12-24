# Building the plugins

The three plugins (`lexxpluss_tools`, `LexxPlussExporter`, `LexxPlussImporter`) are built with ant against a JOSM build tree.
Each `build.xml` imports `../build-common.xml` from that tree, so a plugin cannot be built from this repository alone.

## Supported versions

| | Value | Where it is set |
|---|---|---|
| Java target | 17 (class file version 61) | `java.lang.version` in each `build.xml` |
| Minimum Java to run | Same as the Java target | `plugin.minimum.java.version` in each `build.xml` |
| Minimum JOSM | 19000 (`lexxpluss_tools`), 14384 (Exporter, Importer) | `plugin.main.version` in each `build.xml` |
| JOSM the build was tested with | r19700 | `JOSM_REV` in `tools/josm-env.sh` |

The minimum JOSM values are declared, not tested. Only the revision in the last row has been tested.

JOSM checks `plugin.main.version` and `plugin.minimum.java.version` when it loads a plugin.
With `plugin.minimum.java.version` set, JOSM on an older Java tells the user to update Java instead of failing with a class version error.

## Requirements

- Linux (tested on Ubuntu 22.04)
- JDK 17 or later (tested with 21): `sudo apt install openjdk-21-jdk-headless`
  JOSM r19680 and later is Java 17 bytecode, so an older javac cannot compile against it.
- ant 1.10: `sudo apt install ant`
- curl, tar, zip and unzip. git and svn are not needed for the tree.
- Network access. The first build downloads Error Prone and other tools through ivy, which takes 15-20 minutes. Later builds take seconds. When the JOSM servers are down, the build can fail; retry later.

## Create the JOSM tree

```sh
tools/setup-josm-tree.sh ~/workspace/josm
```

The directory defaults to `$JOSM_TREE`, then `~/workspace/josm`. It must be empty, or a tree that this script made; the path must not contain spaces.
The script can be run again; it skips what already exists.
Use one tree per checkout: the tree links to the checkout that created it, and `tools/josm-ant` stops when run from another one.
It creates this layout, which matches the JOSM SVN layout that `build-common.xml` expects.
The versions come from `tools/josm-env.sh`.

| Path | Content |
|---|---|
| `core/ivy.xml`, `core/ivysettings.xml`, `core/tools/ivy.xml` | From the GitHub mirror `JOSM/josm`, tag `<JOSM_REV>-tested`. These are the only source files `build-common.xml` reads |
| `core/dist/josm-custom.jar` | `josm-snapshot-<JOSM_REV>.jar` with its signature removed. The plugins compile against it, so JOSM itself is not built |
| `core/test/unit`, `core/test/config` | JOSM's test sources and test preferences, from the same tag. `tools/josm-test` compiles the test utilities into `core/test/build/unit` |
| `plugins/build-common.xml` | From `JOSM/josm-plugins` at `PLUGINS_COMMIT` |
| `plugins/00_core_tools` | Symlink to `../core/tools` |
| `plugins/00_tools/jaxb-ri/lib` | Empty. `build-common.xml` only requires it to exist |
| `plugins/00_core_test_config` | Symlink to `../core/test/config` |
| `plugins/<plugin>` | Symlinks to the plugin directories in this repository |
| `dist/PicLayer.jar` | PicLayer `PICLAYER_VERSION`. `lexxpluss_tools` and `LexxPlussExporter` compile against it |
| `josm-home/` | A JOSM profile for testing, separate from `~/.josm` |
| `versions` | The versions the tree was made for. The scripts stop when it is missing or differs from `tools/josm-env.sh` |

## Build

```sh
tools/josm-ant lexxpluss_tools clean dist     # -> <tree>/dist/lexxpluss_tools.jar
tools/josm-ant LexxPlussExporter clean dist   # -> <tree>/dist/lexxpluss.jar
tools/josm-ant LexxPlussImporter clean dist   # -> <tree>/dist/lexxpluss_importer.jar
```

`tools/josm-ant` reads `JOSM_TREE` and `JOSM_JDK` (defaults in `tools/josm-env.sh`; the JDK defaults to `$JAVA_HOME`).
It writes classes and javadoc under `<tree>/build/`, so the build leaves nothing in this repository.

Do not run plain `ant`, in this repository or in the symlinked directory.
ant opens `build.xml` by its real path, so `../build-common.xml` is looked up next to this repository and is not found.
`tools/josm-ant` passes the symlinked path with `-f`.

The build log shows `Cannot run program "svn"`. `build-common.xml` tries to read the core revision with svn and continues without it.

## CI

`.github/workflows/build.yml` runs on every pull request, on pushes to `master`, and by hand (`workflow_dispatch`).
It creates the tree with `tools/setup-josm-tree.sh`, builds with `tools/josm-ant` and runs the unit tests with `tools/josm-test`, so CI uses the versions in `tools/josm-env.sh`.

It builds and tests only the plugins whose directory the change touches, so that a jar of an unchanged plugin is not taken for a new version.
A failed test fails the check.

| Change | Plugins built and tested |
|---|---|
| Files under a plugin directory | That plugin |
| `tools/` or the workflow file | All three |
| Anything else only (docs, `BUILD.md`) | None; the check passes |
| Manual run, or a push to `master` whose diff cannot be computed (force push) | All three |

When a file that affects every plugin is added outside the plugin directories (for example a shared properties file), add its path to the pattern in the workflow.

The job summary lists the changed files and the plugins it built.
Each built jar is uploaded as its own workflow artifact (`lexxpluss_tools.jar`, `lexxpluss.jar`, `lexxpluss_importer.jar`), not zipped.
These artifacts are build output for review, not releases.
The test counts are in the job summary, and the test reports are uploaded as the artifact `test-reports`.

The ivy cache is kept between runs, keyed on `tools/josm-env.sh` and the test scripts (`tools/josm-test`, `tools/josm-test-classes.xml`). Only a successful run saves it, and a pull request can restore the one saved on `master`. Without the cache, a run downloads Error Prone and the other ivy dependencies again (15-20 minutes locally).

## Unit tests

Each plugin has unit tests under `<plugin>/test/unit`, run with JUnit 5 and JOSM's test annotations (`@Main`, `@BasicPreferences`, ...).
Each plugin has a smoke test: it constructs the plugin class in a headless JOSM and checks what it registers (menu items, validator test, file importer or exporter).
`CustomTagTestTest` in `lexxpluss_tools` checks the tag values that the validator accepts.

```sh
tools/josm-test lexxpluss_tools
tools/josm-test LexxPlussExporter
tools/josm-test LexxPlussImporter
```

`tools/josm-test` runs the `test` target of `build-common.xml` and prints the counts, for example `lexxpluss_tools: 1 tests, 0 failures, 0 skipped, 0 aborted`.
It exits non-zero when a test fails, is skipped or aborted, or when no test ran. The `test` target alone does not fail on a failed test, so do not use `tools/josm-ant <plugin> test` to check the result.
An aborted test also fails, because JOSM's `@Main` aborts the test (a failed assumption) when JMockit does not work.
Reports are written to `<tree>/build/<plugin>/test/report/` (plain text and JUnit XML), not into this repository.

The first run takes longer: it builds the plugin, resolves JOSM's test libraries through ivy (about 10 minutes), downloads `ant-junitlauncher` for the installed ant from Maven Central (the Ubuntu ant packages do not include it), and compiles JOSM's test utilities.

Notes for writing tests:

- A test class name must end in `Test`; `build-common.xml` runs only `**/*Test.class`.
- `@Main` creates empty menus. Call `MainApplication.getMenu().initialize()` first when the plugin changes existing menu items, as JOSM does before it loads plugins.
- Test data goes in `<plugin>/test/data`. It is on the classpath, and its path is in the system property `josm.test.data`.

## Release

JOSM's plugin list downloads the three jars from the latest release on GitHub (`releases/latest/download/<jar>`).
The latest release must therefore hold all three: `lexxpluss_tools.jar`, `lexxpluss.jar` and `lexxpluss_importer.jar`.

A release is made for one plugin (ADR 0005).
`.github/workflows/release.yml` runs when a tag `<plugin directory>/v<plugin.version>` is pushed.
It builds that plugin, copies the other two jars unchanged from the latest release, and creates a **draft** release with the three jars.
It fails without leaving a draft when:

- the tagged commit is not on `master`;
- the tag's version differs from `plugin.version` in the plugin's `build.xml`;
- the tag's version is not newer than that plugin's jar in the latest release (`plugin.version` was not bumped);
- the built jar's `Plugin-Version` or Java target differs from `build.xml` (checked with `tools/check-jar`);
- a jar cannot be copied from the latest release;
- another draft release exists;
- a release for the tag already exists. Do not delete that release: bump `plugin.version` and tag the new version.

When the upload of a jar fails, the job deletes the partial draft and keeps the tag. Re-run the failed job.
If the error says the draft could not be deleted, delete only the draft (`gh release delete <tag> --yes`, without `--cleanup-tag`) and re-run the job.
If the error says the release could not be read, check it on the Releases page: the draft may be complete or partial.
If the error says no draft was made, re-run the job.
If the error says the release is not a draft, do not delete it: another release with this tag was published. Check it on the Releases page.

A draft holds the jars of the release that was latest when it was made.
Two drafts would copy the same latest release, so publishing the second would put back the first one's old jar.
Publish or delete a draft before tagging the next plugin, and do not make releases outside this workflow.
Only one run waits at a time: if a third tag is pushed while one run is going and another waits, the waiting run is cancelled and its tag gets no draft.
A cancelled run is shown as cancelled, not failed. Delete that tag and push it again, as below.

Procedure:

1. Bump `plugin.version` in the plugin's `build.xml` in a pull request, and merge it.
2. Tag the merge commit on `master` and push the tag:

   ```sh
   git fetch origin && git tag lexxpluss_tools/v1.7.2 origin/master
   git push origin lexxpluss_tools/v1.7.2
   ```

3. Wait for the `release` workflow, then open the draft on the Releases page. Check that:
   - it has the three jars;
   - the first three lines of the body list the expected versions;
   - the release named in "copied unchanged from ..." is still the latest release (`gh release view --json tagName`). If not, delete the draft and the tag as below, and tag again.
4. Publish it as the latest release:

   ```sh
   gh release edit lexxpluss_tools/v1.7.2 --draft=false --latest
   ```

   `--latest` sets it as the latest release explicitly, instead of leaving the choice to GitHub's defaults.
   On the web page, edit the draft, tick "Set as the latest release", and publish.

The jars of the plugins not released stay as they were, including their Java target.

For the other failures, or when a draft must be discarded, delete the draft and the tag, fix the cause, and tag again.
The tag must be deleted first: pushing a tag that already exists starts no run.

```sh
gh release delete lexxpluss_tools/v1.7.2 --cleanup-tag --yes   # when a draft was created
git push origin --delete lexxpluss_tools/v1.7.2                # when no draft was created
git tag -d lexxpluss_tools/v1.7.2
```

## Install for testing

```sh
tools/josm-ant lexxpluss_tools install   # copies the jar to <tree>/josm-home/plugins
tools/josm-dev                           # JOSM from the tree, with the profile in <tree>/josm-home
```

`tools/josm-dev` runs JOSM with `-Djosm.home=<tree>/josm-home`, so your settings in `~/.josm` are not touched.
Enable the plugins once in Preferences > Plugins of that profile. To test with another JOSM jar, set `JOSM_JAR`.

Plain `ant install` copies the jar to `~/.local/share/JOSM/plugins`. JOSM on Linux ignores that directory while `~/.josm` exists, so the installed jar may not load.

To use a jar in your normal JOSM, copy it from `<tree>/dist/` to `~/.josm/plugins/` (or the plugins directory of your JOSM profile).

## Raising the versions

- To build against a newer JOSM, change `JOSM_REV` and `PLUGINS_COMMIT` in `tools/josm-env.sh` (take a josm-plugins commit from the same period), and create a new tree.
  Update "JOSM the build was tested with" above after testing.
- When a plugin starts to use a newer JOSM API, raise its `plugin.main.version` to the JOSM revision that added that API.
- To change the Java target, change `java.lang.version` in all three plugins. `plugin.minimum.java.version` follows it.
