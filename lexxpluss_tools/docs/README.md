# LexxPluss tools plugin for JOSM

## Install

Search for and install lexxpluss_tools from the JOSM plugin configuration screen.

![pluging](images/00plugin.png)

## Features

1. Insertion of templated AGV lines.
2. Insertion of templated parking areas.
3. Precise movement at 5 cm, 20 cm.
4. Conversion of Way to intermediate goals.
5. Conversion of Way to AMR goals.
6. Conversion of Area to movable area.
7. Conversion of Area to sync area.
8. Conversion of Area to safety area.
9. Conversion of Area to non-stop area.
10. Tag checking of LexxPluss specifications.
11. One map per JOSM, so that a map keeps the ids in its file.

The plugin's functionality automatically sets the Tag and unique ID; manual setting of the Tag is not required.

## AGV Line

Select AGV Line Mode on the left of the application screen and click on the map to insert a templated AGV line.

![agvline](images/01agvline.gif)

## Parking Area

Select Parking Area Mode on the left of the application screen and click on the map to insert a templated parking area.

![parking](images/02parkingarea.gif)

## Precise Movement

Select a node or Way in Select Mode on the left of the application screen, then select Key Move Mode and press the cursor key to move the node or Way 20 cm in that direction.
Pressing the cursor key while holding down the Shift key moves the node or Way by 5 cm.

![precisemove](images/03precisemove.gif)

## Way to Intermediate Goals

Selecting a Way that has already been drawn in Draw nodes mode and choosing Set Intermediate Goal from the More tools menu will convert the Way to an Intermediate Goal.

![tointermediate](images/04intermediategoal.gif)

## Way to AMR Goals

Selecting a Way that has already been drawn in Draw nodes mode and choosing Set AMR Goal from the More tools menu will convert the Way into an AMR Goal.

![amrgoal](images/05amrgoal.gif)

## Area to Movable Area

Select an Area that has already been drawn in Draw nodes mode and choose Set Movable Area from the More tools menu to convert the Area into a Movable Area.

![movablearea](images/06movablearea.gif)

## Area to Sync Area

Select an Area that has already been drawn in Draw nodes mode and choose Set Sync Area from the More tools menu to convert the Area into a Sync Area.

![syncarea](images/07syncarea.gif)

## Area to Safety Area

Select an Area that has already been drawn in Draw nodes mode and choose Set Safety Area from the More tools menu to convert the Area into a Safety Area.

![safetyarea](images/08safetyarea.gif)

## Area to Non-Stop Area

Select an Area that has already been drawn in Draw nodes mode and choose Set Non-Stop Area from the More tools menu to convert the Area into a Non-Stop Area.

![nonstoparea](images/09nonstoparea.gif)

## Tag Checking

When the Validation window is displayed and the Validation button is clicked, a LexxPluss specification tag check is carried out and the results are displayed.

Items checked by the Tag check in the LexxPluss specification include.

1. a Tag that is not used by LexxPluss is set.
2. a non-numeric value is set for a Tag that requires a numerical value.
3. wrong Value is set.
4. wrong Tag combination is set.
5. wrong combination of Tags for Node and Way
6. duplicated Tag values (ID)

![tagchecking](images/10tagchecking.gif)

Validation of the JOSM standard, which is not related to the LexxPluss specification, is also carried out, so it is advisable to uncheck unnecessary items in the Validator settings window. (The last item displayed is the LexxPluss specification Tag check.)

![tagchecksetting](images/11tagchecksetting.png)

By double-clicking on a node in the Validation windows and selecting Zoom to selection from the View menu, the error node can be displayed.

![zoomtoselection](images/12jumptoerror.gif)

## One Map per JOSM

JOSM can open only one map at a time. If a data layer is open, a second one that has data (a map, a copied layer or a layer converted from GPX) is closed right after it opens, and a notification tells you to close the open data layer first. An empty new layer stays open. Converting a GPX layer while a map is open therefore loses both the GPX layer and the converted layer: open the GPX file again after you close the map. A track recorded in JOSM and not saved is lost, so save it first. A session file with more than one data layer, or any session file while a data layer is open, is refused: JOSM shows an error for each of its data layers and opens none of them. In that error, choose "Skip layer and continue", not Cancel. After Cancel, JOSM still treats the file as the current session, and Save Session would overwrite it without its maps.

JOSM gives a map new ids when it is opened after another map, even after that map was closed. The new ids show up as changes in the map diff. With one map per JOSM, the ids in the file stay as they are.

To copy elements from one map to another, start a second JOSM, open the other map there, and copy and paste between the two windows.
