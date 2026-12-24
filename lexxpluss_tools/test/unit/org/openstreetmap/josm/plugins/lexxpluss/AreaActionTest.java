// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.plugins.lexxpluss;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.actions.JosmAction;
import org.openstreetmap.josm.data.coor.LatLon;
import org.openstreetmap.josm.data.osm.DataSet;
import org.openstreetmap.josm.data.osm.Node;
import org.openstreetmap.josm.data.osm.Way;
import org.openstreetmap.josm.gui.MainApplication;
import org.openstreetmap.josm.gui.layer.OsmDataLayer;
import org.openstreetmap.josm.testutils.annotations.BasicPreferences;
import org.openstreetmap.josm.testutils.annotations.Main;
import org.openstreetmap.josm.testutils.annotations.Projection;

/**
 * Checks the tags that the area actions write.
 */
@BasicPreferences
@Main
@Projection
class AreaActionTest {
    @Test
    void testSafetyAreaTurnsZonesOffWithNo() {
        assertEquals(Map.of(
                "area_base", "movable",
                "area_name", "warning",
                "front_safety", "no",
                "front_left_safety", "no",
                "front_right_safety", "no",
                "side_left_safety", "no",
                "side_right_safety", "no",
                "rear_safety", "no",
                "rear_left_safety", "no",
                "rear_right_safety", "no"), tagsAfter(new SafetyAreaAction()));
    }

    @Test
    void testNonStopAreaIsYes() {
        assertEquals(Map.of(
                "area_base", "movable",
                "area_name", "non stop",
                "non_stop_area", "yes"), tagsAfter(new NonStopAreaAction()));
    }

    /** Runs the action on a selected area without tags and returns its tags. */
    private static Map<String, String> tagsAfter(JosmAction action) {
        var first = new Node(new LatLon(0, 0));
        var way = new Way();
        way.setNodes(List.of(first, new Node(new LatLon(0, 1)), new Node(new LatLon(1, 1)), first));
        var dataSet = new DataSet();
        dataSet.addPrimitiveRecursive(way);
        MainApplication.getLayerManager().addLayer(new OsmDataLayer(dataSet, "", null));
        dataSet.setSelected(way);
        action.actionPerformed(null);
        return way.getKeys();
    }
}
