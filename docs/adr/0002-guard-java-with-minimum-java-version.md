# 2. Guard the Java requirement with the minimum Java version, not the minimum JOSM version

- Status: Accepted
- Date: 2026-12-02
- Deciders: JOSMPlugin maintainers
- Context: IOP-3769

## Context

ADR 0001 makes the plugins Java 17 bytecode. A JOSM running on Java 11
cannot load them. The plugin manifest can say this in two ways:
`Plugin-Mainversion` (the minimum JOSM revision) and
`Plugin-Minimum-Java-Version`.

As of 2026-12-01 the declared minimum JOSM revisions were 19000
(`lexxpluss_tools`) and 14384 (the other two). Neither was tested. The
IOP-3769 ticket proposed raising them to 19680 or later with the Java 17
move.

Evidence: `build-common.xml` (josm-plugins c3733a0044) writes
`Plugin-Minimum-Java-Version` into the manifest; the built jars carry
`Plugin-Minimum-Java-Version: 17` (2026-12-02). Whether JOSM releases older
than r19680 honor this attribute was not checked.

## Decision

The Java requirement is declared with the minimum Java version, which always
equals the Java target. The minimum JOSM version stays where it was and is
documented as declared, not tested. Only the tested revision is stated as
supported.

## Not decided here

- Testing the declared minimum JOSM versions.
- Behavior on JOSM releases that ignore `Plugin-Minimum-Java-Version`.

## Consequences

Positive:
- Users on an older JOSM that runs on Java 17 or later can keep it.
- The minimum Java version cannot drift from the target, because it is
  derived from it.

Negative / trade-offs:
- The declared minimum JOSM versions remain untested.
- If an older JOSM ignores `Plugin-Minimum-Java-Version`, a Java 11 user gets
  a class loading error instead of a clear message.
- Differs from the ticket's proposal, so readers of the ticket must find this
  record.

## Confirmation

The `Plugin-Minimum-Java-Version` line in each jar's manifest. `BUILD.md`
lists the declared and tested versions.

## Revisit when

A user on an older JOSM gets a class loading error, or a JOSM API the plugins
use needs a newer JOSM.

## Alternatives considered

- **Raise the minimum JOSM version to 19680 (the ticket's proposal).**
  Rejected: it refuses every JOSM older than r19680, also on Java 17, to
  express a Java requirement.
- **Raise it to the tested revision, 19700.** Declaration and test would
  match. Rejected: same refusal of older JOSM installs, which have not been
  shown to fail.

## 日本語

Java 17 の要件は Plugin-Minimum-Java-Version（対象版から導出）で表し、plugin.main.version
（最小 JOSM 版）は据え置いて「宣言値・未検証」と記す。チケット案の 19680 や検証版 19700 へ
上げる案は、Java 17 で動く古い JOSM まで弾くので採らなかった。古い JOSM がこの属性を見るかは
未確認で、見なければ Java 11 の利用者には分かりにくいエラーになる。
