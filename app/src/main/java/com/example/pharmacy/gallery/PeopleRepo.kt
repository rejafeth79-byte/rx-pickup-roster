package com.example.pharmacy.gallery

import android.content.Context
import android.graphics.Bitmap
import com.facesdk.facerecognitionsdk.kit.EnrollOutcome
import com.facesdk.facerecognitionsdk.kit.FaceGallery
import com.facesdk.facerecognitionsdk.kit.IdentifyOutcome

/** Small wrapper over the on-device gallery for customers. Background thread only. */
class PeopleRepo(context: Context) {
    private val gallery = FaceGallery.get(context.applicationContext)

    fun enrol(name: String, note: String, photo: Bitmap): String =
        when (val outcome = gallery.enroll(name, note, photo, Policy.limits)) {
            is EnrollOutcome.Enrolled -> "enrolled as #${outcome.record.id}"
            is EnrollOutcome.Rejected -> "not enrolled: ${outcome.reason}"
        }

    fun whoIs(photo: Bitmap): String =
        when (val outcome = gallery.identify(photo, Policy.limits, livenessOn = true)) {
            is IdentifyOutcome.Done -> {
                val best = outcome.result.primary?.best
                if (best != null && Policy.limits.matches(best.similarity)) {
                    "%s (%.2f)".format(best.name, best.similarity)
                } else {
                    "no match"
                }
            }
            is IdentifyOutcome.Rejected -> "rejected: ${outcome.reason}"
        }

    fun count(): Int = gallery.count()

    fun clear(): Int = gallery.deleteAll()
}
