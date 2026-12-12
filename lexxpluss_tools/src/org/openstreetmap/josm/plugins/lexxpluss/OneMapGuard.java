/**
 * Copyright (c) 2026, LexxPluss Inc.
 * All rights reserved.
 * License: GPL. For details, see LICENSE file.
 */

package org.openstreetmap.josm.plugins.lexxpluss;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;

import javax.swing.SwingUtilities;

import org.openstreetmap.josm.actions.SessionSaveAction;
import org.openstreetmap.josm.data.osm.DataSet;
import org.openstreetmap.josm.data.osm.OsmPrimitive;
import org.openstreetmap.josm.data.osm.OsmPrimitiveType;
import org.openstreetmap.josm.data.osm.UniqueIdGenerator;
import org.openstreetmap.josm.gui.MainApplication;
import org.openstreetmap.josm.gui.Notification;
import org.openstreetmap.josm.gui.layer.Layer;
import org.openstreetmap.josm.gui.layer.LayerManager.LayerAddEvent;
import org.openstreetmap.josm.gui.layer.LayerManager.LayerChangeListener;
import org.openstreetmap.josm.gui.layer.LayerManager.LayerOrderChangeEvent;
import org.openstreetmap.josm.gui.layer.LayerManager.LayerRemoveEvent;
import org.openstreetmap.josm.gui.layer.OsmDataLayer;
import org.openstreetmap.josm.gui.mappaint.MapPaintStyles;
import org.openstreetmap.josm.gui.mappaint.MapPaintStyles.MapPaintStylesUpdateListener;
import org.openstreetmap.josm.gui.progress.ProgressMonitor;
import org.openstreetmap.josm.io.IllegalDataException;
import org.openstreetmap.josm.io.session.OsmDataSessionImporter;
import org.openstreetmap.josm.io.session.SessionReader;
import org.openstreetmap.josm.io.session.SessionReader.ImportSupport;
import org.openstreetmap.josm.tools.ImageProvider;
import org.openstreetmap.josm.tools.Logging;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/**
 * Keeps one map (an OSM data layer with data) per JOSM, so that a map keeps the ids in its file
 * (docs/adr/0007-one-map-per-josm.md).
 * JOSM keeps a negative id on load only if it is below its id counter, and the counter never goes back.
 */
public class OneMapGuard implements LayerChangeListener, MapPaintStylesUpdateListener {

    /**
     * Set when the counters could not be set back to 0. Every later map would be renumbered, so none is kept.
     */
    private volatile boolean countersStale;

    /**
     * Registers the guard. The plugin can be loaded at runtime with a map open: the counters are then reset
     * when that map is closed.
     */
    public static void install() {
        var guard = new OneMapGuard();
        guard.resetIfNoDataLayer();
        MainApplication.getLayerManager().addLayerChangeListener(guard);
        MapPaintStyles.addMapPaintStylesUpdateListener(guard);
        SessionReader.registerSessionLayerImporter("osm-data", OneMapSessionImporter.class);
    }

    /**
     * Refuses a session file with more than one OSM data layer. JOSM reads all its layers before it adds them,
     * in reverse order, so the guard would keep a layer whose ids were renumbered. Also refuses a session while
     * a data layer is open: the guard would remove its layer, and JOSM would still record the session as current.
     */
    public static class OneMapSessionImporter extends OsmDataSessionImporter {
        @Override
        public Layer load(Element elem, ImportSupport support, ProgressMonitor progressMonitor)
                throws IOException, IllegalDataException {
            int dataLayers = 0;
            for (Node n = elem.getParentNode().getFirstChild(); n != null; n = n.getNextSibling()) {
                if (n instanceof Element && "layer".equals(((Element) n).getTagName())
                        && "osm-data".equals(((Element) n).getAttribute("type"))) {
                    dataLayers++;
                }
            }
            String reason = null;
            if (dataLayers > 1) {
                reason = "The session has " + dataLayers + " data layers.";
            } else if (dataLayerCount() > 0) {
                reason = "A data layer is open. Close it before you open the session.";
            }
            if (reason != null) {
                // JOSM still records the file as the current session. Save Session would write it without its maps.
                // If the user picks Cancel in JOSM's error dialog, this task does not run (ADR 0007).
                support.addPostLayersTask(() -> SessionSaveAction.setCurrentSession(null, false));
                throw new IllegalDataException(reason
                        + " JOSM can open only one map, because a second map gets new ids.");
            }
            return super.load(elem, support, progressMonitor);
        }
    }

    @Override
    public void layerAdded(LayerAddEvent e) {
        if (!(e.getAddedLayer() instanceof OsmDataLayer)) {
            return;
        }
        var layer = (OsmDataLayer) e.getAddedLayer();
        keepCountersBelow(layer.getDataSet());
        // An empty layer has no ids to keep. JOSM adds one before a download into a new layer;
        // removing it would merge the download into the open map. The test is the content, not the
        // associated file, because a map from a URL or inside a session file has no associated file.
        if (layer.getDataSet().isEmpty()) {
            return;
        }
        String reason;
        if (dataLayerCount() > 1) {
            reason = "Close the open data layer before you open another one."
                    + " A second map in the same JOSM gets new ids, which show up in the map diff."
                    + " To copy between maps, start a second JOSM.";
        } else if (countersStale) {
            reason = "Restart JOSM before you open a map. The ids of the map would be renumbered.";
        } else {
            return;
        }
        // JOSM hooks the layer up to the map view and makes it active after this event, so remove it afterwards.
        SwingUtilities.invokeLater(() -> {
            if (MainApplication.getLayerManager().containsLayer(layer)) {
                // Removing a layer clears its data unless the data is locked. OsmImporter checks the data after
                // this runs and would then report "No data found in file".
                layer.getDataSet().lock();
                MainApplication.getLayerManager().removeLayer(layer);
            }
            new Notification(layer.getName() + " was not opened. " + reason)
                    .setIcon(ImageProvider.get("data/error"))
                    .setDuration(Notification.TIME_LONG)
                    .show();
        });
    }

    @Override
    public void layerRemoving(LayerRemoveEvent e) {
        if (e.getRemovedLayer() instanceof OsmDataLayer) {
            resetIfNoDataLayer();
        }
    }

    @Override
    public void layerOrderChanged(LayerOrderChangeEvent e) {
    }

    // Loading a map paint style creates primitives (MapCSSStyleSource, DefaultStyles) and so uses up ids.
    @Override
    public void mapPaintStylesUpdated() {
        resetIfNoDataLayer();
    }

    @Override
    public void mapPaintStyleEntryUpdated(int index) {
        resetIfNoDataLayer();
    }

    /**
     * Moves the counters below every id in the dataset. A reset can run while a file is read in the background,
     * before its layer is added; new elements would then reuse the ids of that file.
     */
    private static void keepCountersBelow(DataSet ds) {
        for (OsmPrimitiveType type : OsmPrimitiveType.dataValues()) {
            var generator = type.getIdGenerator();
            ds.allPrimitives().stream()
                    .filter(p -> p.getType() == type)
                    .mapToLong(OsmPrimitive::getUniqueId)
                    .min()
                    .ifPresent(min -> {
                        // AbstractReader takes this lock when it advances the counter after a read, so the two cannot
                        // interleave. Per element it takes no lock: the counter can drop below min, and then this throws.
                        synchronized (type.getDataClass()) {
                            try {
                                if (min < generator.currentUniqueId()) {
                                    generator.advanceUniqueId(min);
                                }
                            } catch (IllegalArgumentException alreadyBelow) {
                                Logging.trace(alreadyBelow);
                            }
                        }
                    });
        }
    }

    private static int dataLayerCount() {
        return MainApplication.getLayerManager().getLayersOfType(OsmDataLayer.class).size();
    }

    private synchronized void resetIfNoDataLayer() {
        if (dataLayerCount() == 0) {
            resetIdCounters();
        }
    }

    /**
     * Sets the node, way and relation id counters back to 0. Only safe while no OSM data layer is open:
     * new primitives would otherwise get ids that an open dataset already uses.
     */
    private void resetIdCounters() {
        try {
            // JOSM has no API for this. Its own tests reset the same field (ResetUniquePrimitiveIdCounters).
            Field idCounter = UniqueIdGenerator.class.getDeclaredField("idCounter");
            idCounter.setAccessible(true);
            for (OsmPrimitiveType type : OsmPrimitiveType.dataValues()) {
                ((AtomicLong) idCounter.get(type.getIdGenerator())).set(0);
            }
        } catch (ReflectiveOperationException | RuntimeException ex) {
            Logging.log(Level.WARNING, "Could not reset the primitive id counters.", ex);
        }
        countersStale = !countersAtZero();
    }

    private static boolean countersAtZero() {
        for (OsmPrimitiveType type : OsmPrimitiveType.dataValues()) {
            if (type.getIdGenerator().currentUniqueId() != 0) {
                return false;
            }
        }
        return true;
    }
}
