# 5. Release one plugin per tag, and copy the other two jars into the release

- Status: Accepted
- Date: 2026-12-04
- Deciders: JOSMPlugin maintainers
- Context: IOP-3797

## Context

JOSM's plugin list (PluginsSource, checked 2026-11-27) downloads the three
plugins from
`https://github.com/LexxPluss/JOSMPlugin/releases/latest/download/{lexxpluss,lexxpluss_importer,lexxpluss_tools}.jar`.
The latest release must therefore hold all three jars under these names. A
release without one of them breaks that plugin for every user.

Up to 2026/01/20, releases were made by hand under date tags (`2026/01/20`,
`2025_08_21`), each with all three jars. The 2026/01/20 release changed only
`lexxpluss_tools`; its `lexxpluss.jar` and `lexxpluss_importer.jar` are
byte-identical to those of 2026/01/13 (sha256, checked 2026-12-04). Building
a plugin again changes its jar's `Plugin-Date` and, after the Java 17 move
(ADR 0003), its Java target, even when its source did not change. CI
(IOP-3796) builds only the plugins a change touches for the same reason.

Evidence: a local run of the workflow's steps on 2026-12-04 copied
`lexxpluss.jar` from 2026/01/20 with the same sha256.

## Decision

A release is made for one plugin, by pushing a tag
`<plugin directory>/v<plugin.version>`, for example `lexxpluss_tools/v1.7.2`.
The release workflow builds that plugin and copies the other two jars, byte
for byte, from the latest release. It creates a draft. A maintainer checks
the draft and publishes it as the latest release.

Only one draft may be open at a time.

## Not decided here

- Changing the JOSM plugin list entries. The URLs stay the same.
- Releasing two plugins at once. It takes two releases, one after the other.

## Consequences

Positive:
- A plugin that did not change keeps the same jar and version. That JOSM then
  offers no update for it is inferred, not checked.
- The workflow succeeds only when the draft holds all three jars. It deletes
  a partial draft; when it cannot, it fails and says so. That the published
  latest release holds all three rests on the maintainer's check before
  publishing.
- The tag names the plugin and version. The workflow refuses a tag whose
  version differs from `plugin.version` in `build.xml`, or is not newer than
  the plugin's jar in the latest release.

Negative / trade-offs:
- A plugin keeps the jar of its last release, so the three jars in one
  release can target different Java versions (Exporter and Importer stay on
  Java 11 until they are next released).
- Two drafts at once would both copy the same latest release. Publishing the
  second would put back the first one's old jar. The workflow refuses a
  second draft, and the procedure says to publish one draft at a time.
- A plugin's jar can only be replaced by releasing that plugin. A bad jar
  cannot be fixed by releasing another plugin.

## Confirmation

The workflow checks the built jar's `Plugin-Version` and class file version
against `build.xml`, and that the copied jars exist. The release body lists
the three plugin versions read from the jars it holds.

## Revisit when

The JOSM plugin list starts to accept per-release URLs, or releasing the
plugins together becomes the normal case.

## Alternatives considered

- **Build all three jars for each release under a date tag.** Rejected:
  plugins that did not change get a new jar, with a new date and possibly a
  new Java target. The manual 2026/01/20 release already avoided this by
  reusing two jars.
- **One jar per release, and change the plugin list URLs.** Rejected: the
  latest release would hold one jar, and the list would need editing on
  every release. Changing the list is out of scope of IOP-3797.

## 日本語

リリースはプラグインごとのタグ（`lexxpluss_tools/v1.7.2` など）で作り、そのプラグインだけをビルドする。
JOSM のプラグイン一覧は latest のリリースから3つの jar を取るので、残り2つは latest から同一バイトで持ち越す。
ワークフローはドラフトを作り、メンテナが確認して公開する。ドラフトは同時に1つまで。
変えていないプラグインの jar は変わらない。代わりに、3つの jar の Java 版が揃わないことがある。
毎回3つともビルドする案は、変えていない jar を作り直すので採らなかった。1 jar のリリースで一覧の URL を変える案は、範囲外なので採らなかった。
