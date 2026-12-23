// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.plugins.lexxpluss;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.Arrays;

import javax.swing.Action;
import javax.swing.JMenu;
import javax.swing.JMenuItem;

import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.actions.DuplicateAction;
import org.openstreetmap.josm.actions.PasteAction;
import org.openstreetmap.josm.data.validation.OsmValidator;
import org.openstreetmap.josm.gui.MainApplication;
import org.openstreetmap.josm.plugins.PluginInformation;
import org.openstreetmap.josm.testutils.annotations.BasicPreferences;
import org.openstreetmap.josm.testutils.annotations.Main;
import org.openstreetmap.josm.testutils.annotations.Projection;

/**
 * Loads the plugin in a headless JOSM, as JOSM does at startup.
 */
@BasicPreferences
@Main
@Projection
class ToolsPluginTest {
    @Test
    void testRegistersMenusAndValidator() throws Exception {
        var menu = MainApplication.getMenu();
        // @Main leaves the menus empty. JOSM fills them before it loads
        // plugins, and the plugin replaces the Paste and Duplicate items.
        menu.initialize();

        new ToolsPlugin(pluginInformation());

        assertTrue(hasAction(menu.fileMenu, SftpAction.class));
        assertTrue(hasAction(menu.editMenu, PasteAndRenumberAction.class));
        assertTrue(hasAction(menu.editMenu, DuplicateAndRenumberAction.class));
        assertFalse(hasAction(menu.editMenu, PasteAction.class));
        assertFalse(hasAction(menu.editMenu, DuplicateAction.class));
        for (var action : Arrays.asList(IntermediateGoalAction.class, AMRGoalAction.class, MovableAreaAction.class,
                SyncAreaAction.class, SafetyAreaAction.class, NonStopAreaAction.class, CSVAMRGoalCaptureAction.class,
                CSVPGVTapeCaptureAction.class, CoordChangeListenerAction.class)) {
            assertTrue(hasAction(menu.moreToolsMenu, action), action.getSimpleName());
        }
        assertTrue(OsmValidator.getAllAvailableTestClasses().contains(CustomTagTest.class));
    }

    /** Reads the manifest of the built jar, so that the test also covers it. */
    private static PluginInformation pluginInformation() throws Exception {
        var jar = new File(ToolsPlugin.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        return new PluginInformation(jar, "lexxpluss_tools");
    }

    private static boolean hasAction(JMenu menu, Class<? extends Action> type) {
        for (int i = 0; i < menu.getItemCount(); i++) {
            JMenuItem item = menu.getItem(i);
            if (item != null && type.isInstance(item.getAction())) {
                return true;
            }
        }
        return false;
    }
}
