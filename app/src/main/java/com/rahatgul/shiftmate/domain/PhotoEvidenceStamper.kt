package com.rahatgul.shiftmate.domain

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Burns a visible timestamp + location stamp into the photo and hashes
 * the result, so evidence is tamper-evident:
 *  1. Stamp drawn onto the pixels (not just EXIF, which is easy to edit).
 *  2. SHA-256 of the stamped file stored with the incident record.
 *  3. Each record chains to the previous hash (see PhotoEvidence),
 *     so deleting/reordering photos is detectable.
 * Verification = recompute the hash and compare. Any edit breaks it.
 */
object PhotoEvidenceStamper {

    data class StampedPhoto(
        val jpegBytes: ByteArray,
        val sha256: String,
        val capturedAt: Long
    )

    fun stamp(
        original: Bitmap,
        officerName: String,
        siteName: String,
        lat: Double?,
        lng: Double?,
        capturedAt: Long = System.currentTimeMillis()
    ): StampedPhoto {
        val stamped = original.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(stamped)
        val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.UK)
            .format(Date(capturedAt))
        val location = if (lat != null && lng != null)
            "%.5f, %.5f".format(lat, lng) else "location unavailable"
        val lines = listOf(
            "ShiftMate evidence",
            "$siteName · $officerName",
            "$time · $location"
        )
        val textPaint = Paint().apply {
            color = Color.WHITE
            textSize = (stamped.width * 0.032f).coerceAtLeast(28f)
            isAntiAlias = true
        }
        val bgPaint = Paint().apply { color = Color.argb(170, 0, 0, 0) }
        val lineHeight = textPaint.textSize * 1.35f
        val barHeight = lineHeight * lines.size + 24f
        canvas.drawRect(
            0f, stamped.height - barHeight,
            stamped.width.toFloat(), stamped.height.toFloat(), bgPaint
        )
        lines.forEachIndexed { i, line ->
            canvas.drawText(
                line, 20f,
                stamped.height - barHeight + lineHeight * (i + 1),
                textPaint
            )
        }
        val out = ByteArrayOutputStream()
        stamped.compress(Bitmap.CompressFormat.JPEG, 90, out)
        val bytes = out.toByteArray()
        return StampedPhoto(bytes, sha256Hex(bytes), capturedAt)
    }

    fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }

    /** True only if the file is byte-for-byte the one that was stamped. */
    fun verify(bytes: ByteArray, expectedSha256: String): Boolean =
        sha256Hex(bytes).equals(expectedSha256, ignoreCase = true)
}
