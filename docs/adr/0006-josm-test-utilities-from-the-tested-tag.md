# 6. Take JOSM's test utilities from the source of the tested revision

- Status: Accepted
- Date: 2026-12-11
- Deciders: JOSMPlugin maintainers
- Context: IOP-3798

## Context

Plugin unit tests need JOSM's test utilities: the JUnit annotations
(`@Main`, `@BasicPreferences`, ...), `TestUtils` and `JOSMFixture`. The
josm-plugins `build-common.xml` expects them compiled in the JOSM tree, as
the SVN checkout of JOSM core provides.

The plugins build against JOSM r19700, a released jar (ADR 0003). As of
2026-12-10 the josm-nexus repository had JOSM's test classes
(`josm-unittest`) only as `1.5-SNAPSHOT`, which follows trunk. No copy is
published for a fixed revision.

The released jar is signed. On 2026-12-10 the tests failed with a
`SecurityException`: JOSM's test utilities are unsigned classes in the same
packages as the signed jar.

Evidence: on 2026-12-11 the smoke test of each plugin passed in a tree made
from an empty directory, with the test utilities compiled from the
`19700-tested` tag and the jar signature removed.

## Decision

The test utilities come from the JOSM source at the same tag as the jar the
plugins build against, and are compiled in the tree. The tests therefore
run against one JOSM revision, and a change on JOSM trunk does not change
them. The jar's signature is removed in the tree so that those classes can
load next to it.

## Not decided here

- Which JOSM revision the plugins build against (`tools/josm-env.sh`, BUILD.md).
- Which plugins CI tests for a change: it follows the build selection of IOP-3796.

## Consequences

Positive:
- Tests and build use the same JOSM revision; raising the revision moves both.
- No dependency on a SNAPSHOT that can change between two runs.

Negative / trade-offs:
- Creating a tree downloads the JOSM source archive (about 43 MB) for a few
  directories, and the first test run compiles the utilities.
- The tree's JOSM jar is no longer the signed release file. Only the build
  and tests use it; the released plugin jars do not contain it.
- Test utilities that need JOSM sources outside `test/unit` and `test/config`
  would need the extraction widened.

## Confirmation

CI runs `tools/josm-test` for the plugins a change touches; it fails when no
test ran or a test fails, is skipped or aborted. `tools/setup-josm-tree.sh`
takes the source from the tag named by `JOSM_REV`.

## Revisit when

JOSM publishes its test classes per revision, or the plugins move to
building against JOSM trunk.

## Alternatives considered

- **The `josm-unittest` SNAPSHOT from josm-nexus.** No compile step and no
  source download. Rejected: it follows trunk, so the test utilities would
  not match the r19700 jar and could change between runs.

## 日本語

プラグインのユニットテストが使う JOSM のテスト補助（アノテーション・TestUtils など）は、
ビルドに使う JOSM の jar と同じタグのソースから取り、ツリーでコンパイルする。
同じパッケージに無署名のクラスを置くため、ツリーの JOSM jar から署名を外す。
josm-nexus の josm-unittest は trunk 追従の SNAPSHOT しか無く、r19700 と合わないので採らなかった。
代償は、ツリー作成時のソースのダウンロード（約43MB）と、署名を外した jar を使うこと。
