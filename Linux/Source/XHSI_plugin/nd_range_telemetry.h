/*
 * XHSI XP12 Community Edition - ND-RANGE-001, R1
 * Additive read-only EFIS range telemetry.
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
#ifndef XHSI_ND_RANGE_TELEMETRY_H
#define XHSI_ND_RANGE_TELEMETRY_H
#include <math.h>
#include <stddef.h>
#include "XPLMDataAccess.h"

enum { ND_RANGE_FIRST_ID = 227, ND_RANGE_MAX_STEPS = 8,
       ND_RANGE_FIELD_COUNT = 13 };

typedef struct {
    XPLMDataRef pilot_index, pilot_nm, copilot_index, copilot_nm, steps;
} NdRangeRefs;

static XPLMDataRef nd_range_ref(const char *name, XPLMDataTypeID type) {
    XPLMDataRef ref = XPLMFindDataRef(name);
    return ref && (XPLMGetDataRefTypes(ref) & type) ? ref : NULL;
}

static void nd_range_init(NdRangeRefs *r) {
    r->pilot_index = nd_range_ref("sim/cockpit2/EFIS/map_range", xplmType_Int);
    r->pilot_nm = nd_range_ref("sim/cockpit2/EFIS/map_range_nm", xplmType_Float);
    r->copilot_index = nd_range_ref("sim/cockpit2/EFIS/map_range_copilot", xplmType_Int);
    r->copilot_nm = nd_range_ref("sim/cockpit2/EFIS/map_range_nm_copilot", xplmType_Float);
    r->steps = nd_range_ref("sim/cockpit2/EFIS/map_range_steps", xplmType_IntArray);
}

static float nd_range_index(XPLMDataRef ref) {
    int v = ref ? XPLMGetDatai(ref) : -1;
    return v >= 0 && v < ND_RANGE_MAX_STEPS ? (float)v : -1.0f;
}

static float nd_range_nm(XPLMDataRef ref) {
    float v = ref ? XPLMGetDataf(ref) : -1.0f;
    return isfinite(v) && v > 0.0f ? v : -1.0f;
}

/* IDs 227: captain index, 228: captain NM, 229: FO index,
 * 230: FO NM, 231: step count, 232..239: steps.
 * -1 means unavailable, count 0 means unsupported/invalid table.
 * Does not change the existing pilot or independent XHSI copilot controls.
 */
static void nd_range_read(const NdRangeRefs *r, float out[ND_RANGE_FIELD_COUNT]) {
    int steps[ND_RANGE_MAX_STEPS];
    int n, j;
    out[0] = nd_range_index(r->pilot_index);
    out[1] = nd_range_nm(r->pilot_nm);
    out[2] = nd_range_index(r->copilot_index);
    out[3] = nd_range_nm(r->copilot_nm);
    out[4] = 0.0f;
    for (j = 0; j < ND_RANGE_MAX_STEPS; ++j) out[5+j] = -1.0f;
    if (!r->steps) return;
    n = XPLMGetDatavi(r->steps, NULL, 0, 0);
    if (n < 1 || n > ND_RANGE_MAX_STEPS) return;
    if (XPLMGetDatavi(r->steps, steps, 0, n) != n) return;
    for (j = 0; j < n; ++j) {
        if (steps[j] <= 0 || (j && steps[j] <= steps[j-1])) return;
    }
    out[4] = (float)n;
    for (j = 0; j < n; ++j) out[5+j] = (float)steps[j];
}
#endif
