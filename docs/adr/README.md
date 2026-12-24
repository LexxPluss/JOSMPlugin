# Architecture Decision Records

Decisions that shape this repository and would otherwise live only in Jira tickets or PR
descriptions are recorded here, one file per decision, numbered in order
(`NNNN-short-title.md`). A record is never edited to say something different — supersede it
with a new one and link both.

| # | Title | Status |
|---|-------|--------|
| [0001](0001-strip-duplicate-transform-matrix-ways.md) | Remove duplicate transform matrix ways from the saved file, not from the dataset | Accepted; which matrix way the readers pick decided by [0002](0002-readers-pick-the-exported-matrix-way.md) |
| [0002](0002-readers-pick-the-exported-matrix-way.md) | Readers pick the transform matrix way that the exporter keeps | Accepted |
| [0003](0003-target-java-17.md) | Target Java 17 in all three plugins | Accepted |
| [0004](0004-guard-java-with-minimum-java-version.md) | Guard the Java requirement with the minimum Java version, not the minimum JOSM version | Accepted |
| [0005](0005-release-per-plugin-and-copy-the-others.md) | Release one plugin per tag, and copy the other two jars into the release | Accepted |
| [0006](0006-stop-the-save-when-the-image-scale-is-unknown.md) | Stop the save when the image scale cannot be read | Accepted |
| [0007](0007-one-map-per-josm.md) | Allow one open map per JOSM so that map ids stay as in the file | Accepted |
| [0008](0008-josm-test-utilities-from-the-tested-tag.md) | Take JOSM's test utilities from the source of the tested revision | Accepted |
| [0009](0009-accept-yes-no-before-writing-it.md) | Accept yes/no in the validator before the tools write it | Accepted |
