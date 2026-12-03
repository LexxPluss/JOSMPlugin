# 1. Target Java 17 in all three plugins

- Status: Accepted
- Date: 2026-12-02
- Deciders: JOSMPlugin maintainers
- Context: IOP-3769

## Context

JOSM moved to Java 17 bytecode in r19680 (2026-11-10). The josm-plugins
`build-common.xml` defaults `java.lang.version` to 17 from the same time.

As of 2026-12-01 the three plugins did not agree. `lexxpluss_tools` set
`java.lang.version=11`. `LexxPlussExporter` and `LexxPlussImporter` set
nothing and got the default, 17. Released jars up to 2026-01-20 were Java 11.

Evidence: on 2026-12-02 all three plugins built against JOSM r19700 from an
empty tree and an empty ivy cache. All plugin classes were class file
version 61 (Java 17).

## Decision

All three plugins target Java 17, the same version as JOSM itself. Each
`build.xml` sets the target explicitly, so a later change of the
`build-common.xml` default does not change it.

## Not decided here

- The minimum JOSM version and how old Java runtimes are kept out: ADR 0004.
- When the next release is cut and its `plugin.version`.

## Consequences

Positive:
- One target for the three plugins and JOSM; the build no longer depends on
  the `build-common.xml` default.

Negative / trade-offs:
- The jars do not load on a Java 11 runtime. Users who run JOSM on Java 11
  must move to Java 17 or later.
- Building needs JDK 17 or later.

## Confirmation

`BUILD.md` lists the target. A build check: `javap -v` on the classes in each
jar shows `major version: 61`.

## Revisit when

JOSM raises its own Java target again.

## Alternatives considered

- **Java 11 in all three plugins.** Same as the released jars and loads on
  older JOSM. Rejected: it moves against JOSM and the `build-common.xml`
  default, and two of the three plugins already built as 17.

## 日本語

3プラグインの Java 対象版を 17 に揃え、各 build.xml で明示する。JOSM 本体（r19680 以降）と
build-common.xml の既定に合わせるため。これまでのリリースどおり 11 に揃える案は採らなかった。
代償として、Java 11 で動かす JOSM では読み込めず、ビルドに JDK 17 以上が要る。
