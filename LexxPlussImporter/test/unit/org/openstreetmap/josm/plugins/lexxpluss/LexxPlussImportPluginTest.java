// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.plugins.lexxpluss;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.actions.ExtensionFileFilter;
import org.openstreetmap.josm.plugins.PluginInformation;
import org.openstreetmap.josm.plugins.lexxpluss.io.LexxPlussImporter;
import org.openstreetmap.josm.testutils.annotations.BasicPreferences;
import org.openstreetmap.josm.testutils.annotations.Main;
import org.openstreetmap.josm.testutils.annotations.Projection;

/**
 * Loads the plugin in a headless JOSM, as JOSM does at startup.
 */
@BasicPreferences
@Main
@Projection
class LexxPlussImportPluginTest {
    @Test
    void testRegistersImporter() throws Exception {
        new LexxPlussImportPlugin(pluginInformation());

        assertTrue(ExtensionFileFilter.getImporters().stream().anyMatch(LexxPlussImporter.class::isInstance));
        assertTrue(false, "Deliberate failure: shows that a failed test fails the check");
    }

    /** Reads the manifest of the built jar, so that the test also covers it. */
    private static PluginInformation pluginInformation() throws Exception {
        var jar = new File(LexxPlussImportPlugin.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        return new PluginInformation(jar, "lexxpluss_importer");
    }
}
