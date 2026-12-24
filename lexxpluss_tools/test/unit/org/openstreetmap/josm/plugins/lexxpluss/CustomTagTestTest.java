// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.plugins.lexxpluss;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openstreetmap.josm.data.coor.LatLon;
import org.openstreetmap.josm.data.osm.DataSet;
import org.openstreetmap.josm.data.osm.Node;
import org.openstreetmap.josm.data.osm.Way;
import org.openstreetmap.josm.data.validation.TestError;
import org.openstreetmap.josm.testutils.annotations.BasicPreferences;

/**
 * Checks which values the validator accepts for boolean-like tags.
 * LexxAuto matches them exactly, including case (AMRSW-3982).
 */
@BasicPreferences
class CustomTagTestTest {
    @ParameterizedTest
    @ValueSource(strings = {"yes", "no", "true"})
    void testAcceptsNonStopAreaValue(String value) {
        assertEquals(List.of(), validate(area("non stop", "non_stop_area", value)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"True", "YES", "off", "false"})
    void testRejectsNonStopAreaValue(String value) {
        assertEquals(List.of("Invalid tag value:non_stop_area=" + value),
                validate(area("non stop", "non_stop_area", value)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "front_safety", "front_left_safety", "front_right_safety", "side_left_safety",
        "side_right_safety", "rear_safety", "rear_left_safety", "rear_right_safety"
    })
    void testSafetyValues(String key) {
        for (var value : List.of("yes", "no", "off")) {
            assertEquals(List.of(), validate(area("warning1", key, value)), value);
        }
        for (var value : List.of("OFF", "No", "true", "false")) {
            assertEquals(List.of("Invalid tag value:" + key + "=" + value),
                    validate(area("warning1", key, value)), value);
        }
    }

    private static List<String> validate(Way way) {
        var test = new CustomTagTest();
        test.startTest(null);
        test.visit(way);
        test.endTest();
        return test.getErrors().stream().map(TestError::getMessage).collect(Collectors.toList());
    }

    private static Way area(String name, String key, String value) {
        var way = new Way();
        var first = new Node(new LatLon(0, 0));
        way.setNodes(List.of(first, new Node(new LatLon(0, 1)), new Node(new LatLon(1, 1)), first));
        way.put("area_base", "movable");
        way.put("area_name", name);
        way.put(key, value);
        var dataSet = new DataSet();
        dataSet.addPrimitiveRecursive(way);
        return way;
    }
}
