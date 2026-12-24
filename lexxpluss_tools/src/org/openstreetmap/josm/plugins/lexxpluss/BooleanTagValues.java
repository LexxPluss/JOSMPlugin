/**
 * Copyright (c) 2026, LexxPluss Inc.
 * All rights reserved.
 * License: GPL. For details, see LICENSE file.
 */

package org.openstreetmap.josm.plugins.lexxpluss;

import java.util.Set;

/**
 * Values written to and accepted for boolean-like LexxPluss tags.
 * Actions write yes/no. LexxAuto releases without AMRSW-3982 read
 * front_safety=no as on (ADR 0009).
 */
final class BooleanTagValues {
    static final String YES = "yes";
    static final String NO = "no";

    // CustomTagTest accepts yes/no and the legacy value. Existing maps carry the
    // legacy values and are not converted.
    static final Set<String> NON_STOP_AREA_VALUES = Set.of(YES, NO, "true");
    static final Set<String> SAFETY_VALUES = Set.of(YES, NO, "off");

    private BooleanTagValues() {
    }
}
