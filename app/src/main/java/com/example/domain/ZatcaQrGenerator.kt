package com.example.domain

import android.graphics.Bitmap
import android.graphics.Color
import android.util.Base64
import com.example.data.model.DocumentRecord
import com.example.data.model.DocumentTotals
import com.example.data.model.ZatcaTlvData
import com.example.data.model.ZatcaTlvEntry
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets

/**
 * Generates ZATCA Phase 1 e-invoicing compliant TLV (Tag-Length-Value) Base64 QR payload
 * and renders a crisp scannable QR code bitmap using ZXing.
 */
object ZatcaQrGenerator {

    fun buildTlvData(doc: DocumentRecord, totals: DocumentTotals): ZatcaTlvData {
        val seller = doc.sellerName.trim()
        val vatNo = doc.sellerVatNumber.trim()
        val timestamp = doc.issueTimestampIso.ifBlank { "2026-12-29T12:00:00Z" }
        val totalWithVat = VatCalculator.formatPlainDecimal(totals.grandTotal)
        val vatTotal = VatCalculator.formatPlainDecimal(totals.vatAmount)

        val entries = listOf(
            createEntry(1, "Seller Name", seller),
            createEntry(2, "VAT Registration No.", vatNo),
            createEntry(3, "Timestamp (ISO-8601)", timestamp),
            createEntry(4, "Invoice Total (incl. VAT)", totalWithVat),
            createEntry(5, "VAT Total (15%)", vatTotal)
        )

        val stream = ByteArrayOutputStream()
        for (entry in entries) {
            val bytes = entry.value.toByteArray(StandardCharsets.UTF_8)
            val safeLength = bytes.size.coerceAtMost(255)
            stream.write(entry.tag)
            stream.write(safeLength)
            stream.write(bytes, 0, safeLength)
        }

        val encoded = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
        val isReady = seller.isNotEmpty() || vatNo.isNotEmpty() || totals.grandTotal.signum() > 0

        return ZatcaTlvData(
            entries = entries,
            base64Payload = encoded,
            isCompleteForLiveQr = isReady
        )
    }

    private fun createEntry(tag: Int, label: String, value: String): ZatcaTlvEntry {
        val byteLen = value.toByteArray(StandardCharsets.UTF_8).size
        return ZatcaTlvEntry(tag = tag, label = label, value = value, byteLength = byteLen)
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
        if (content.isBlank()) return null
        return try {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.MARGIN to 1,
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M
            )
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val width = matrix.width
            val height = matrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (matrix.get(x, y)) Color.BLACK else Color.WHITE
                }
            }
            Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
        } catch (_: Exception) {
            null
        }
    }
}
