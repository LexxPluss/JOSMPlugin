# 7. Allow one open map per JOSM so that map ids stay as in the file

- Status: Accepted
- Date: 2026-12-12
- Deciders: JOSMPlugin maintainers
- Context: IOP-3795

## Context

LexxConfig keeps the map `.osm` files in git, and reviewers read the diff of each re-saved map. All
elements in a map have negative ids, because the maps are never uploaded to OpenStreetMap.

JOSM keeps one id counter per primitive type (node, way, relation) for the whole process. The counter
only moves down, and nothing in JOSM resets it. On load, JOSM keeps a negative id from the file only
if it is below the counter. Otherwise it gives the element a new id. So a map opened after another
map, in the same JOSM process, can get new ids for many of its elements. Closing the first map does
not help, because the counter stays where it was. The next save writes the new ids, and the real
change is hidden among id changes in the diff.

Evidence: a headless harness (not in the repository) against JOSM r19700 on 2026-12-10, with maps at
LexxConfig 8aa1351b. It loads `suzuka.osm`, writes it back and compares the result with the file
(1673 lines):
- Loaded alone: 0 lines changed.
- Loaded after `xfrontier_east.osm`: 609 lines changed.
- Loaded after `xfrontier_east.osm`, with the id counters set back to 0 before the load: 0 lines
  changed. The result was the same with JOSM's reader and with LexxPlussReader.
- In a small file with ids -1 and -2, with the counters set back to 0 while that file was still
  loaded, the next new node got id -1, and JOSM refused to add it to the dataset
  (`DataIntegrityProblemException`).
- Two JVMs: the data that JOSM's Copy puts on the system clipboard (one way, its two nodes and its
  tags) was read back whole by the other JVM.
- Comparing two versions with each id replaced by its position in the file: the renumbered
  `suzuka.osm` was the same as the file. When one node reference of a way was also pointed at
  another node, that line differed. Masking ids and refs instead hid that change.
- With the guard of lexxpluss_tools registered on JOSM's layer manager (headless, no GUI): a second
  map added while the first was open was removed. After the first map was closed, the counters were
  0, and `suzuka.osm` opened next was written back with 0 lines changed. A new empty data layer
  added while the first map was open was kept, and a layer with one node and no associated file was
  removed.
- A session file holding two copies of a file with nodes -1 and -2, loaded in JOSM's order: the layer
  added first had nodes -3 and -4. With the session refused, no layer was added; a session with one
  of them opened with -1 and -2.
  With a map open, a session with one data layer was refused before its data was read, and the open
  map stayed.
- Loading JOSM's map paint styles after the last map was closed moved the node counter to -3. A
  small file with nodes -1 and -2 opened next was written back as -4 and -5. With the counters set
  back after the style load, it was written back as -1 and -2.
- The same file was read, the counters were set back to 0 by a style load, and then its layer was
  added. Without further action, the next new node got id -1, and JOSM refused to add it. With the
  counters moved below the ids of the added layer, it got -3.

Checked in the JOSM GUI on 2026-12-12 (JOSM r19700, lexxpluss_tools 1.8.0 built from the
implementation, by a maintainer):
- A map opened, closed, then another opened and saved: no id-only changes, also with a map paint
  style reload between the two.
- A second map opened with File > Open, drag and drop, SFTP and Open Location while one was open: not
  kept, with a notification. Before a fix, JOSM also reported "No data found" for it, because removing
  a layer clears its data.
- A new layer and Download along track into a new layer while a map was open: the open map was not
  changed.
- A session file with two data layers: JOSM showed an error for its data layers and opened none, and
  Save Session afterwards did not overwrite the file.
- Copy in one JOSM and Paste in a second one: the elements were pasted. Between two maps with
  different scales, they came out at a different size.
- GPX conversion was not checked.

## Decision

- When no OSM data layer is open, the id counters start again from 0, so the next map keeps the ids
  in its file. They are set back again when JOSM uses up ids while no data layer is open, as it does
  when a map paint style loads. The counters are never set back while a data layer is open, because
  new elements would then get ids that the open map already uses.
- When a data layer is added, the counters move below every id in it. A reset can run after a file
  was read and before its layer was added, and new elements must not reuse the ids of that file.
- While an OSM data layer is open, a second one that has data is not kept. It is removed, and the
  user is told to close the open data layer first. This covers every way a data layer with data is
  added (open, open location, SFTP, drag and drop, session file, copied layer, layer converted from
  GPX). JOSM does not mark all data layers that come from a file (a map from a URL or inside a session
  file has no associated file), so the guard tells them apart by their content, not by their file.
- A session file with more than one data layer is refused before its data is read. JOSM reads all
  layers of a session before it adds them, in reverse order, so the layer kept would be the one read
  last, whose ids were renumbered. A session file is also refused while a data layer is open. JOSM
  records a loaded session file as the current one, and Save Session would write the open map into
  it. A refused session file is not kept as the current one.
- An empty data layer is kept: it has no ids to keep. JOSM adds one before it downloads into a new
  layer, and removing it would merge the download into the open map.
- If the counters cannot be set back, no further data layer is kept until JOSM restarts. The ids are
  not renumbered without notice.
- To copy elements between two maps, the user runs a second JOSM. Copy and paste go through the
  system clipboard, and the pasted elements get new ids in the target map.
- In review, an id-only change is an element whose own id changed while its tags, its position and
  the elements it refers to stayed the same. A reference that now points to a different element is
  a real change. After this decision, id-only changes in a LexxConfig map mean that it was saved
  outside this guard, for example with an older plugin or through a load path the guard misses. The
  reviewer asks for the edit to be made again from the committed file.

## Not decided here

- Maps already committed with renumbered ids. They stay as they are.
- A check in LexxConfig CI that finds id-only changes. The reviewer rule above is manual.
- Other ways in which JOSM uses up ids while no map is open. At startup, JOSM loads the map paint
  styles before it loads lexxpluss_tools (read from JOSM's source; in the GUI check, the first map
  kept its ids). A way that is not found renumbers the first ids of the next map.
- Pasting between maps with different scales. Pasted elements keep their coordinates, so they come
  out at a different size against the other floor image (read from JOSM's source, the same as
  pasting between two layers in one JOSM).

## Consequences

Positive:
- A map opened, edited and saved in this JOSM keeps the ids of the elements that were not changed.
  The diff shows only the real change.
- The rule needs no discipline from the user. The plugin enforces it for every load path.

Negative / trade-offs:
- Only one map can be open per JOSM. Copying between maps needs a second JOSM, which uses the same
  preference directory as the first (two at once showed no problem in the GUI check).
- Setting the counters back reaches a private field of JOSM. A JOSM release that renames or removes
  it breaks the reset. The guard then refuses further maps, so the failure is visible and not
  silent.
- The guard acts after the second layer has been read. The read is wasted, and it has already moved
  the counters down. This is harmless while the first map stays open, and the counters are set back
  when it closes.
- Converting a GPX layer to a data layer while a map is open loses both: JOSM removes the GPX layer,
  and the guard removes the converted one. A GPX file can be opened again; a track recorded in JOSM
  and not saved is lost.
- A session file with more than one data layer cannot be opened in a guarded JOSM. Its data layers can
  be read only by unpacking the session file.
- If the user picks Cancel instead of Skip in JOSM's error dialog for a refused session, JOSM still
  records the file as the current session, as it does for any canceled session load. Save Session
  would then overwrite it without its maps. No hook runs after Cancel, so this is left to the user.
- The guard is in lexxpluss_tools. A user who has the other plugins but not lexxpluss_tools gets no
  guard.

## Confirmation

None in the repository: there are no unit tests. The harness above checks the id behaviour. The
implementation was checked by hand in the JOSM GUI (Context): open a map, close it, open another, save, and
compare; reload the map paint styles between the two; and try to open a second map while one is
open. A reviewer can find id-only changes by
replacing each id with its position in the file in both versions and comparing them. This works
while no element was deleted, because a deletion moves the positions of the elements after it.

## Revisit when

- JOSM gets a way to reset the id counters, or keeps the ids of a file on load in all cases.
- Users need two maps in one JOSM, for example to merge layers.
- Copy and Paste between two JOSMs stop working. Then a preference that allows a second map, at the
  cost of renumbered ids while it is on, is the fallback.

## Alternatives considered

- **A rule to open one map per JOSM, with no code.** Rejected: a rule that depends on the user is
  broken by mistake, and closing the first map is not enough, which is easy to miss.
- **LexxPlussReader keeps the ids of the file.** Rejected: by JOSM's source, its own reader, not
  LexxPlussReader, opens `.osm` files unless the user picks the LexxPluss format (not checked in the
  GUI). Making LexxPlussReader the default changes which reader opens every `.osm` file.
- **The exporter renumbers ids on save.** Rejected: deleting one element changes the ids of all
  elements after it, which is the same noise in the diff.
- **A diff in LexxConfig that ignores ids.** Rejected as the fix: the noise stays in the files, and
  masking ids also hides a reference that is pointed at another element.
- **Ask before loading whether to close the open map.** Rejected: it needs an importer in front of
  JOSM's own for `.osm` files, and it does not cover session files.

## 日本語

マップは1つの JOSM で1つだけ開けるようにする。JOSM の id 生成器はプロセス全体で共有され、下がる一方なので、2つ目に開いたマップは id が振り直される。
地図データのレイヤが1つも無いときは id 生成器を 0 に戻し、次に開くマップがファイルの id を保てるようにする。描画スタイルの読み込みなど、レイヤが無い間に JOSM が id を使ったときも戻す。
レイヤが加わったときは、そのレイヤの id より下までカウンタを進める（読み込み中のリセットで id が重複しないように）。
レイヤがあるときに中身のある2つ目のデータレイヤ（コピー・GPX からの変換も含む）が加わったら取り除き、先に閉じるよう伝える。URL やセッションから読んだマップは元ファイルを持たないので、元ファイルではなく中身で区別する。空のレイヤは id を持たず、新しいレイヤへのダウンロードが使うので残す。
0 に戻せなかったときは、JOSM を再起動するまで次のデータレイヤを受け付けない。マップ間のコピーは JOSM を2つ起動して行う。
レビューでは、タグ・位置・参照先が同じまま自分の id だけ変わった要素を「id だけの変更」とみなし、編集のやり直しを求める。参照先が別の要素に替わったものは本当の変更。
2026-12-12 に JOSM の GUI で確かめた（GPX の変換は未確認）。縮尺の違うマップ間で貼ると大きさが変わるのは、ここでは決めない。
代償: マップ間のコピーに JOSM がもう1つ要る。マップを開いたまま GPX を変換すると、GPX も変換結果も消える。データレイヤが2つ以上あるセッションは開けない（JOSM は読んでから逆順に加えるので、残るのが振り直された方になるため、読む前に拒む）。マップを開いたままのセッションも拒む。拒んだときのエラーで Cancel を選ぶと、そのファイルが現在のセッションに残り、セッション保存で上書きされうる。JOSM の private フィールドに依存する。
