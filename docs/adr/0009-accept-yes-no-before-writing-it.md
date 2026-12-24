# 9. Accept yes/no in the validator before the tools write it

- Status: Accepted
- Date: 2026-12-24
- Deciders: JOSMPlugin maintainers
- Context: IOP-1821

## Context

IOP-1821 chose `yes`/`no` as the single value set for boolean-like tags. As
of 2026-12-24 the editing tools write `off` for the safety tags and `true`
for `non_stop_area`, and the validator accepted only those values.

A map is read by the LexxAuto release on the robot. LexxAuto PR 4573
(AMRSW-3982) adds `yes`/`no`; it was open on 2026-12-24. A release without
it reads `front_safety=no` as on, so a zone meant to switch a sensor off
keeps it on. It reads `non_stop_area` by presence: `yes` works except that
the marker is not drawn, and `no` still makes a non-stop zone.

JOSM's plugin list gives every user the latest release (ADR 0005), so a
release cannot be limited to the sites whose robots are already updated.

Evidence: read from the LexxAuto code and the diff of PR 4573. Not tested on
a robot.

## Decision

The change is made in two steps:

1. The validator accepts `yes`, `no` and the legacy value. The tools keep
   writing the legacy values.
2. The tools write `yes`/`no` only after the robots in the field run a
   LexxAuto release that reads them.

The validator matches values exactly, including case, as LexxAuto does. It
keeps accepting the legacy values after step 2, because existing maps are not
converted.

## Not decided here

- How LexxAuto reads each value: LexxAuto ADR 0002 (AMRSW-3982).
- The tags that the validator does not know, such as `*_uss` and
  `use_corrector`.

## Consequences

Positive:
- Other fixes can be released from `master` while step 2 waits.
- Users who have step 1 see no false errors in maps written after step 2.

Negative / trade-offs:
- After step 1, a hand-written `no` on a safety tag or `non_stop_area` passes
  the validator even when the target robot still reads it as on.
- Until step 2, new maps still get the legacy values.
- Someone has to know which LexxAuto release each site runs before step 2.

## Confirmation

`CustomTagTestTest` checks the accepted and rejected values. Nothing checks
the LexxAuto releases in the field; that is checked by hand before step 2.

## Revisit when

A site has to stay on a LexxAuto release without `yes`/`no` for so long that
step 2 cannot wait for it.

## Alternatives considered

- **Change the validator and the written values together.** Rejected: once
  merged, no other fix of `lexxpluss_tools` could be released until the field
  robots are updated.
- **A JOSM preference that selects the written values.** Rejected: users would
  have to know the LexxAuto release of the target robot, and a wrong choice
  leaves a safety sensor on.
- **Accept `no`, but show a warning until step 2.** Rejected: the tools never
  write `no` in step 1, so it only helps with hand-written values. Users who
  stay on that version would see a warning for every safety area written
  after step 2.

## 日本語

真偽値タグを `yes`/`no` に統一する変更を、2段階で出す。先に validator が `yes`/`no` と旧値の
両方を受け付け、JOSM が書く値は旧値のままにする。書く値を切り替えるのは、`yes`/`no` を読める
LexxAuto が現場のロボットに行き渡った後にする。古い LexxAuto は `front_safety=no` を ON と読み、
JOSM プラグインのリリースは現場ごとに分けられないため。代償として、1段階目の後は、古い
LexxAuto 向けの地図に手で `no` と書いても validator が警告しない。
