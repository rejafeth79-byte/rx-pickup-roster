package com.example.pharmacy.gallery

import com.facesdk.facerecognitionsdk.kit.FaceLimits

/**
 * Prescription pickup: the numbers that decide what counts as a pass.
 * These are starting points. Tune them on photos from the devices you will really use.
 */
object Policy {
    const val MATCH = 0.85f
    const val LIVENESS = 0.60f
    const val COOLDOWN_SEC = 12
    const val MAX_FAILS = 2
    const val FRAME_GAP_MS = 600L
    const val NOUN = "customer"
    const val ID_LABEL = "script ref"

    val limits = FaceLimits(match = MATCH, liveness = LIVENESS)
}
