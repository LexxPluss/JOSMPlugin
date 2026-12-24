/**
 * Copyright (c) 2026, LexxPluss Inc.
 * All rights reserved.
 * License: GPL. For details, see LICENSE file.
 */

package org.openstreetmap.josm.plugins.lexxpluss;

import java.util.Set;

/**
 * Values written to and accepted for boolean-like LexxPluss tags.
 * The written values stay legacy until the robots in the field run a LexxAuto
 * release that reads yes/no (ADR 0009). Older ones read front_safety=no as on.
 */
final class BooleanTagValues {
    // Actions may write these only for tags that every LexxAuto release in the
    // field reads as yes/no, such as oneway on a line.
    static final String YES = "yes";
    static final String NO = "no";

    /** Written by the action. LexxAuto's non-stop area visualizer shows only "true". */
    static final String NON_STOP_AREA_ON = "true";
    /** Written by the action. LexxAuto turns a safety zone off only for "off". */
    static final String SAFETY_OFF = "off";

    // CustomTagTest accepts yes/no and the legacy value. Existing maps carry the
    // legacy values, so keep them after the written values switch to yes/no.
    static final Set<String> NON_STOP_AREA_VALUES = Set.of(YES, NO, "true");
    static final Set<String> SAFETY_VALUES = Set.of(YES, NO, "off");

    private BooleanTagValues() {
    }
}
