# 6. Stop the save when the image scale cannot be read

- Status: Accepted
- Date: 2026-12-08
- Deciders: JOSMPlugin maintainers
- Context: IOP-3787

## Context

LexxPlussExporter converts every node to image pixel coordinates (`X_image`/`Y_image`) on save. The
conversion needs the PicLayer image scale, which the exporter reads from PicLayer internals by
reflection, because PicLayer has no public API for it. When a lookup fails (for example a PicLayer
release renames a member), the lookup logs a WARNING and returns NaN.

Before this decision, the exporter went on with the NaN scale: every node got `X_image`/`Y_image` = NaN
and the file was saved. A map with NaN image coordinates breaks the robot's map, and the only trace
was the WARNING in the JOSM log.

Evidence: a headless harness (not in the repository) on JOSM r19700 with PicLayer v275, run on
2026-12-08. With the reflection lookups forced to fail, the exporter before this decision wrote 270 NaN
values into a 134-node map. With the decision below, the save stopped, the file kept its old bytes and
the dataset kept its tags. Seven maps that save normally gave byte-identical files before and after.

## Decision

- If the image scale that the exporter computes is not a finite number, the save stops with an error
  that JOSM shows to the user. No file is written, and the dataset is not changed.
- The check covers any failure of the lookups, not only a missing member: a lookup that fails in any
  way gives a scale that is not finite.

## Not decided here

- Other ways a NaN can reach the file, such as a map view with zero size, or a scale of 0 or below.
  These existed before and are not part of IOP-3787.
- The same lookups in lexxpluss_tools (CoordChangeListenerPlugin), which recompute node positions from
  `X_image`/`Y_image` and have no such check.
- The other failures in the conversion (the transform cannot be inverted, the rescaling throws). They
  still log a WARNING and save without updating the image coordinates.

## Consequences

Positive:
- A map with NaN image coordinates is no longer written by a save.
- The user sees the failure at save time instead of on the robot.

Negative / trade-offs:
- With an incompatible PicLayer, the user cannot save in the LexxPluss format at all until PicLayer or
  this plugin is changed. Before, the save went through (with a broken file).
- JOSM keeps its backup file (`<file>~`) next to the map after the failed save.

## Confirmation

None in the repository: there are no unit tests. The harness above is the check, and the comment at
the check in LexxPlussExporter points to IOP-3787.

## Revisit when

- PicLayer offers a public API for the image scale, so the reflection and its failure mode go away.
- A user needs to save while PicLayer is incompatible; then saving without touching the image
  coordinates could be offered as an explicit choice.

## Alternatives considered

- **Save without touching `X_image`/`Y_image` and the matrix way.** Rejected: nodes moved since the last
  save keep their old image coordinates, so the file is also a wrong map, and nothing tells the user.

## 日本語

PicLayer の倍率が有限の数でないとき、エクスポーターは保存を止めてエラーを出す。ファイルは書かず、データセットも変えない。
倍率は反射で読んでおり、失敗すると NaN になる。以前は全ノードに X_image/Y_image = NaN を書いて保存し、ログに WARNING が残るだけだった。
退けた案: 画像座標と matrix way を触らずに保存する。前回から動かしたノードの座標が古いまま残り、誤った地図になるため。
代償: PicLayer の版が合わない間は LexxPluss 形式で保存できない。
