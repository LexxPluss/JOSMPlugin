// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.plugins.lexxpluss;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.io.File;

import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.actions.ExtensionFileFilter;
import org.openstreetmap.josm.plugins.PluginInformation;
import org.openstreetmap.josm.plugins.lexxpluss.io.LexxPlussExporter;
import org.openstreetmap.josm.testutils.annotations.BasicPreferences;
import org.openstreetmap.josm.testutils.annotations.Main;
import org.openstreetmap.josm.testutils.annotations.Projection;

/**
 * Loads the plugin in a headless JOSM, as JOSM does at startup.
 */
@BasicPreferences
@Main
@Projection
class LexxPlussPluginTest {
    @Test
    void testRegistersExporterFirst() throws Exception {
        new LexxPlussPlugin(pluginInformation());

        // First, so that saving a .osm file goes through this exporter.
        assertInstanceOf(LexxPlussExporter.class, ExtensionFileFilter.getExporters().get(0));
    }

    /** Reads the manifest of the built jar, so that the test also covers it. */
    private static PluginInformation pluginInformation() throws Exception {
        var jar = new File(LexxPlussPlugin.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        return new PluginInformation(jar, "lexxpluss");
    }
}
