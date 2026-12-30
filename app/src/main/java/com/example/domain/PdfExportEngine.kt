package com.example.domain

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.DocumentLanguage
import com.example.data.model.DocumentRecord
import com.example.data.model.DocumentTotals
import com.example.data.model.DocumentType
import com.example.data.model.VatMode
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * Generates an executive, print-ready, completely brandless pure-white A4 PDF (595 x 842 pt).
 * Supports strictly separated English, Bengali, and Arabic (RTL) layouts, with proper BiDi
 * text direction and uniform line-height metrics when English and Arabic are pasted together.
 */
object PdfExportEngine {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2f)

    private const val INK_BLACK = 0xFF111827.toInt()
    private const val INK_CHARCOAL = 0xFF1F2937.toInt()
    private const val INK_SLATE = 0xFF4B5563.toInt()
    private const val INK_MUTED = 0xFF6B7280.toInt()
    private const val RULE_STRONG = 0xFF334155.toInt()
    private const val RULE_GRID = 0xFF94A3B8.toInt()
    private const val RULE_LIGHT = 0xFFCBD5E1.toInt()
    private const val HEADER_DIVIDER = 0x55FFFFFF
    private const val ZEBRA_FILL = 0xFFF8FAFC.toInt()
    private const val CARD_FILL = 0xFFF8FAFC.toInt()

    private const val RECEIPT_ACCENT = 0xFF0F5132.toInt()
    private const val RECEIPT_SOFT_BG = 0xFFECFDF5.toInt()
    private const val RECEIPT_BORDER = 0xFFA7F3D0.toInt()

    private const val QUOTATION_ACCENT = 0xFF1B365D.toInt()
    private const val QUOTATION_SOFT_BG = 0xFFEFF4FA.toInt()
    private const val QUOTATION_BORDER = 0xFFBFDBFE.toInt()

    fun createPdfFile(
        context: Context,
        doc: DocumentRecord,
        totals: DocumentTotals
    ): File {
        val dir = File(context.cacheDir, "pdfs").apply { if (!exists()) mkdirs() }
        val safeNo = doc.documentNumber.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "document" }
        val prefix = if (doc.type == DocumentType.QUOTATION) "Quotation" else "Receipt"
        val file = File(dir, "${prefix}_${safeNo}.pdf")

        val pdf = renderPdfDocument(context, doc, totals)
        try {
            FileOutputStream(file).use { out ->
                pdf.writeTo(out)
            }
        } finally {
            pdf.close()
        }
        return file
    }

    fun printDocument(context: Context, doc: DocumentRecord, totals: DocumentTotals) {
        val file = createPdfFile(context, doc, totals)
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "${if (doc.type == DocumentType.QUOTATION) "Quotation" else "Receipt"}_${doc.documentNumber}"
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()
        printManager.print(jobName, adapter, attrs)
    }

    fun sharePdf(context: Context, doc: DocumentRecord, totals: DocumentTotals) {
        val file = createPdfFile(context, doc, totals)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val strings = LocalizedStrings.of(doc.language)
        val title = "${LocalizedStrings.docTypeTitle(doc.type, doc.language)} ${doc.documentNumber}"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, strings.sharePdfBtn))
    }

    private fun renderPdfDocument(
        context: Context,
        doc: DocumentRecord,
        totals: DocumentTotals
    ): PdfDocument {
        val pdf = PdfDocument()
        val lang = doc.language
        val isRtl = lang.isRtl
        val s = LocalizedStrings.of(lang)

        val enFace = ResourcesCompat.getFont(context, R.font.inter) ?: Typeface.SANS_SERIF
        val monoFace = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
        val bnFace = ResourcesCompat.getFont(context, R.font.noto_sans_bengali) ?: Typeface.SANS_SERIF
        val arFace = ResourcesCompat.getFont(context, R.font.noto_sans_arabic) ?: Typeface.SANS_SERIF

        val docFace = when (lang) {
            DocumentLanguage.ENGLISH -> enFace
            DocumentLanguage.BENGALI -> bnFace
            DocumentLanguage.ARABIC -> arFace
        }
        val docFaceBold = Typeface.create(docFace, Typeface.BOLD)
        val monoBold = Typeface.create(monoFace, Typeface.BOLD)

        val isReceipt = doc.type == DocumentType.MONEY_RECEIPT
        val accentColor = if (isReceipt) RECEIPT_ACCENT else QUOTATION_ACCENT
        val softBg = if (isReceipt) RECEIPT_SOFT_BG else QUOTATION_SOFT_BG
        val softBorder = if (isReceipt) RECEIPT_BORDER else QUOTATION_BORDER

        val lineStrong = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = RULE_STRONG; strokeWidth = 1.0f; style = Paint.Style.STROKE
        }
        val lineGrid = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = RULE_GRID; strokeWidth = 0.75f; style = Paint.Style.STROKE
        }
        val lineLight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = RULE_LIGHT; strokeWidth = 0.65f; style = Paint.Style.STROKE
        }
        val headerGridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = HEADER_DIVIDER; strokeWidth = 0.65f; style = Paint.Style.STROKE
        }
        val accentFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor; style = Paint.Style.FILL
        }
        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = CARD_FILL; style = Paint.Style.FILL
        }
        val zebraFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ZEBRA_FILL; style = Paint.Style.FILL
        }

        fun pickFaceFor(text: String, bold: Boolean = false): Typeface {
            val base = when {
                BidiHelper.containsArabic(text) -> arFace
                BidiHelper.containsBengali(text) -> bnFace
                lang == DocumentLanguage.ARABIC -> arFace
                lang == DocumentLanguage.BENGALI -> bnFace
                else -> enFace
            }
            return if (bold) Typeface.create(base, Typeface.BOLD) else base
        }

        fun drawBidiText(
            canvas: Canvas,
            text: String,
            x: Float,
            y: Float,
            maxWidth: Int,
            size: Float,
            color: Int = INK_BLACK,
            bold: Boolean = false,
            forceRightAlign: Boolean = false
        ): Float {
            if (text.isEmpty()) return y
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = pickFaceFor(text, bold)
                textSize = size
                this.color = color
            }
            val useRtlDir = isRtl || (BidiHelper.containsArabic(text) && !BidiHelper.containsBengali(text))
            val alignment = when {
                forceRightAlign -> Layout.Alignment.ALIGN_OPPOSITE
                isRtl -> Layout.Alignment.ALIGN_OPPOSITE
                else -> Layout.Alignment.ALIGN_NORMAL
            }
            val builder = StaticLayout.Builder
                .obtain(text, 0, text.length, paint, maxWidth.coerceAtLeast(16))
                .setAlignment(alignment)
                .setIncludePad(false)
                .setLineSpacing(2.2f, 1.12f)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                builder.setTextDirection(
                    if (useRtlDir) TextDirectionHeuristics.FIRSTSTRONG_RTL
                    else TextDirectionHeuristics.FIRSTSTRONG_LTR
                )
            }
            val layout = builder.build()
            canvas.save()
            canvas.translate(x, y)
            layout.draw(canvas)
            canvas.restore()
            return y + layout.height.toFloat()
        }

        fun drawMonoSingle(
            canvas: Canvas,
            text: String,
            x: Float,
            baselineY: Float,
            size: Float,
            color: Int = INK_BLACK,
            bold: Boolean = false,
            align: Paint.Align = Paint.Align.RIGHT
        ) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = if (bold) monoBold else monoFace
                textSize = size
                this.color = color
                textAlign = align
            }
            canvas.drawText(text, x, baselineY, paint)
        }

        fun drawUiLabel(
            canvas: Canvas,
            text: String,
            x: Float,
            baselineY: Float,
            size: Float,
            color: Int = INK_BLACK,
            bold: Boolean = false,
            align: Paint.Align = Paint.Align.LEFT
        ) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = if (bold) docFaceBold else docFace
                textSize = size
                this.color = color
                textAlign = align
            }
            canvas.drawText(text, x, baselineY, paint)
        }

        fun drawPageChrome(c: Canvas, pageNo: Int) {
            c.drawColor(Color.WHITE)
            // Architectural double header accent bar — crisp & low-ink
            c.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 6f, accentFill)
            c.drawLine(MARGIN, 18f, PAGE_WIDTH - MARGIN, 18f, lineLight)
            // Subtle bottom edge line
            c.drawLine(MARGIN, PAGE_HEIGHT - 26f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 26f, lineLight)
            drawUiLabel(
                c,
                s.pageLabel(pageNo, 1), // updated on final pass? Keep clean single label
                PAGE_WIDTH / 2f,
                PAGE_HEIGHT - 13f,
                7.2f,
                INK_MUTED,
                false,
                Paint.Align.CENTER
            )
        }

        // Track pages so we can stamp clean "Page X of Y" only at bottom
        val createdPages = mutableListOf<PdfDocument.Page>()
        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        var page = pdf.startPage(pageInfo)
        var canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        // Top architectural accent bar
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 6f, accentFill)
        canvas.drawLine(MARGIN, 18f, PAGE_WIDTH - MARGIN, 18f, lineLight)

        var y = 32f

        // ============== HEADER: SELLER (OPTIONAL BLANK) & TITLE + META CARD ==============
        val titleBlockWidth = 212f
        val sellerBlockWidth = CONTENT_WIDTH - titleBlockWidth - 18f
        val sellerX = if (isRtl) PAGE_WIDTH - MARGIN - sellerBlockWidth else MARGIN
        val titleX = if (isRtl) MARGIN else PAGE_WIDTH - MARGIN - titleBlockWidth

        var sellerY = y
        if (doc.sellerName.isNotBlank()) {
            sellerY = drawBidiText(canvas, doc.sellerName.trim(), sellerX, sellerY, sellerBlockWidth.toInt(), 14.5f, INK_BLACK, bold = true) + 4f
        }
        if (doc.sellerAddress.isNotBlank()) {
            sellerY = drawBidiText(canvas, doc.sellerAddress.trim(), sellerX, sellerY, sellerBlockWidth.toInt(), 8.8f, INK_SLATE) + 2f
        }
        if (doc.sellerPhone.isNotBlank()) {
            val ph = "${s.phoneLabel}: ${BidiHelper.isolateLtr(doc.sellerPhone.trim())}"
            sellerY = drawBidiText(canvas, ph, sellerX, sellerY, sellerBlockWidth.toInt(), 8.5f, INK_SLATE) + 2f
        }
        if (doc.sellerVatNumber.isNotBlank()) {
            val vn = "${s.vatRegNoLabel}: ${BidiHelper.isolateLtr(doc.sellerVatNumber.trim())}"
            sellerY = drawBidiText(canvas, vn, sellerX, sellerY, sellerBlockWidth.toInt(), 8.2f, INK_BLACK, bold = true) + 2f
        }
        if (doc.sellerCrNumber.isNotBlank()) {
            val cr = "${s.crNoLabel}: ${BidiHelper.isolateLtr(doc.sellerCrNumber.trim())}"
            sellerY = drawBidiText(canvas, cr, sellerX, sellerY, sellerBlockWidth.toInt(), 8.2f, INK_SLATE)
        }

        // Title + Badge + Structured Meta Card
        var titleY = y
        val docTitle = LocalizedStrings.docTypeTitle(doc.type, lang)
        titleY = drawBidiText(
            canvas,
            docTitle,
            titleX,
            titleY,
            titleBlockWidth.toInt(),
            17.5f,
            accentColor,
            bold = true,
            forceRightAlign = !isRtl
        ) + 4f

        // Status pill badge
        val badgeText = if (isReceipt) s.paidReceiptBadge else s.officialQuotationBadge
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = docFaceBold; textSize = 7.4f; color = accentColor; textAlign = Paint.Align.CENTER
        }
        val badgeW = (badgePaint.measureText(badgeText) + 18f).coerceAtLeast(58f)
        val badgeLeft = if (isRtl) titleX else titleX + titleBlockWidth - badgeW
        val badgeRect = RectF(badgeLeft, titleY, badgeLeft + badgeW, titleY + 15f)
        canvas.drawRoundRect(badgeRect, 7.5f, 7.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = softBg })
        canvas.drawRoundRect(badgeRect, 7.5f, 7.5f, Paint(lineStrong).apply { color = softBorder; strokeWidth = 0.7f })
        canvas.drawText(badgeText, badgeRect.centerX(), badgeRect.centerY() + 2.6f, badgePaint)
        titleY = badgeRect.bottom + 8f

        val rateStr = LocalizedStrings.vatRateDisplay(doc.vatRatePercent)
        val metaRows = buildList {
            if (doc.documentNumber.isNotBlank()) {
                add((if (isReceipt) s.receiptNoLabel else s.quoteNoLabel) to doc.documentNumber)
            }
            if (doc.issueDate.isNotBlank()) add(s.issueDateLabel to doc.issueDate)
            if (doc.validUntilOrPaymentDate.isNotBlank()) {
                add((if (isReceipt) s.paymentDateLabel else s.validUntilLabel) to doc.validUntilOrPaymentDate)
            }
            if (isReceipt && doc.linkedQuotationNumber.isNotBlank()) {
                add(s.refQuoteLabel to doc.linkedQuotationNumber)
            }
            add(s.vatModeLabel to s.vatShortMode(doc.vatMode, rateStr))
        }

        val metaCardH = 12f + metaRows.size * 13.5f
        val metaRect = RectF(titleX, titleY, titleX + titleBlockWidth, titleY + metaCardH)
        canvas.drawRoundRect(metaRect, 5f, 5f, cardFill)
        canvas.drawRoundRect(metaRect, 5f, 5f, lineLight)

        var mY = titleY + 14.5f
        for ((k, v) in metaRows) {
            if (isRtl) {
                drawUiLabel(canvas, k, metaRect.right - 9f, mY, 7.4f, INK_MUTED, false, Paint.Align.RIGHT)
                drawMonoSingle(canvas, v, metaRect.left + 9f, mY, 7.8f, INK_BLACK, true, Paint.Align.LEFT)
            } else {
                drawUiLabel(canvas, k, metaRect.left + 9f, mY, 7.4f, INK_MUTED, false, Paint.Align.LEFT)
                drawMonoSingle(canvas, v, metaRect.right - 9f, mY, 7.8f, INK_BLACK, true, Paint.Align.RIGHT)
            }
            mY += 13.5f
        }
        titleY = metaRect.bottom

        y = maxOf(sellerY, titleY, y + 72f) + 16f

        // ============== TWO-COLUMN INFO CARDS ==============
        val gap = 12f
        val leftCardW = CONTENT_WIDTH * 0.59f
        val rightCardW = CONTENT_WIDTH - leftCardW - gap
        val partyCardX = if (isRtl) PAGE_WIDTH - MARGIN - leftCardW else MARGIN
        val payCardX = if (isRtl) MARGIN else MARGIN + leftCardW + gap

        var partyInnerY = y + 10f
        val partyTitle = if (isReceipt) s.receivedFromTitle else s.billToTitle
        val partyHeaderAlign = if (isRtl) partyCardX + leftCardW - 12f else partyCardX + 12f
        drawUiLabel(
            canvas, partyTitle, partyHeaderAlign, partyInnerY + 6f, 7.4f, accentColor, true,
            if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        )
        partyInnerY += 13f

        // Measure client height cleanly first into a temp offset inside card
        val clientStartTop = partyInnerY
        val clientMaxW = (leftCardW - 24f).toInt()
        var estClientH = 0f
        if (doc.clientName.isNotBlank()) estClientH += 17f
        else estClientH += 18f
        if (doc.clientAddress.isNotBlank()) estClientH += 15f
        if (doc.clientPhone.isNotBlank()) estClientH += 13f
        if (doc.clientVatNumber.isNotBlank()) estClientH += 13f

        val infoCardH = maxOf(estClientH + 34f, 68f)
        val partyRect = RectF(partyCardX, y, partyCardX + leftCardW, y + infoCardH)
        canvas.drawRoundRect(partyRect, 5f, 5f, cardFill)
        canvas.drawRoundRect(partyRect, 5f, 5f, lineLight)
        // Redraw header inside filled card
        drawUiLabel(
            canvas, partyTitle, partyHeaderAlign, y + 15.5f, 7.4f, accentColor, true,
            if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        )
        var cY = clientStartTop + 2f
        if (doc.clientName.isNotBlank()) {
            cY = drawBidiText(canvas, doc.clientName.trim(), partyCardX + 12f, cY, clientMaxW, 10.5f, INK_BLACK, bold = true) + 3f
        } else {
            canvas.drawLine(partyCardX + 12f, cY + 13f, partyCardX + leftCardW - 16f, cY + 13f, lineStrong)
            cY += 18f
        }
        if (doc.clientAddress.isNotBlank()) {
            cY = drawBidiText(canvas, doc.clientAddress.trim(), partyCardX + 12f, cY, clientMaxW, 8.3f, INK_SLATE) + 2f
        }
        if (doc.clientPhone.isNotBlank()) {
            val cPhone = "${s.phoneLabel}: ${BidiHelper.isolateLtr(doc.clientPhone.trim())}"
            cY = drawBidiText(canvas, cPhone, partyCardX + 12f, cY, clientMaxW, 8.2f, INK_SLATE) + 2f
        }
        if (doc.clientVatNumber.isNotBlank()) {
            val cVat = "${s.vatRegNoLabel}: ${BidiHelper.isolateLtr(doc.clientVatNumber.trim())}"
            drawBidiText(canvas, cVat, partyCardX + 12f, cY, clientMaxW, 8f, INK_BLACK, bold = true)
        }

        // Right/End Info Card: Payment Method (Receipt) or Currency/Tax (Quotation)
        val payRect = RectF(payCardX, y, payCardX + rightCardW, y + infoCardH)
        canvas.drawRoundRect(payRect, 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = softBg })
        canvas.drawRoundRect(payRect, 5f, 5f, Paint(lineStrong).apply { color = softBorder; strokeWidth = 0.8f })

        val payAnchorX = if (isRtl) payRect.right - 12f else payRect.left + 12f
        val payAlign = if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        if (isReceipt) {
            drawUiLabel(canvas, s.paymentMethodTitle, payAnchorX, y + 16f, 7.4f, accentColor, true, payAlign)
            val pmLabel = LocalizedStrings.paymentMethodLabel(doc.paymentMethod, lang)
            drawUiLabel(canvas, pmLabel, payAnchorX, y + 34f, 12.2f, accentColor, true, payAlign)
            val refDisplay = if (doc.paymentReference.isNotBlank()) {
                BidiHelper.isolateLtr(doc.paymentReference.trim())
            } else {
                s.saudiRiyalName
            }
            drawUiLabel(canvas, refDisplay, payAnchorX, y + 51f, 8f, INK_SLATE, false, payAlign)
        } else {
            drawUiLabel(canvas, s.currencyLabel, payAnchorX, y + 16f, 7.4f, accentColor, true, payAlign)
            drawUiLabel(canvas, s.saudiRiyalName, payAnchorX, y + 34f, 11f, INK_BLACK, true, payAlign)
            drawUiLabel(canvas, s.vatShortMode(doc.vatMode, rateStr), payAnchorX, y + 51f, 8.2f, INK_SLATE, false, payAlign)
        }

        y = maxOf(partyRect.bottom, payRect.bottom) + 18f

        // ============== EXECUTIVE LINE ITEMS TABLE ==============
        val wNo = 28f
        val wDesc = 221f
        val wQty = 52f
        val wRate = 74f
        val wVat = 68f
        val wTotal = CONTENT_WIDTH - wNo - wDesc - wQty - wRate - wVat

        // Column start positions (mirrored cleanly for RTL Arabic)
        val xNo = if (isRtl) PAGE_WIDTH - MARGIN - wNo else MARGIN
        val xDesc = if (isRtl) xNo - wDesc else xNo + wNo
        val xQty = if (isRtl) xDesc - wQty else xDesc + wDesc
        val xRate = if (isRtl) xQty - wRate else xQty + wQty
        val xVat = if (isRtl) xRate - wVat else xRate + wRate
        val xTotal = if (isRtl) MARGIN else xVat + wVat

        // Vertical divider X positions separating every column cleanly
        val vLines = if (isRtl) {
            listOf(xNo, xDesc, xQty, xRate, xVat)
        } else {
            listOf(xDesc, xQty, xRate, xVat, xTotal)
        }

        fun drawTableHeader(topY: Float): Float {
            val h = 26f
            canvas.drawRect(MARGIN, topY, PAGE_WIDTH - MARGIN, topY + h, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isReceipt) RECEIPT_ACCENT else INK_BLACK
            })
            // Crisp vertical column separators inside dark header
            for (vx in vLines) {
                canvas.drawLine(vx, topY, vx, topY + h, headerGridPaint)
            }
            // Crisp outer border around header
            canvas.drawRect(MARGIN, topY, PAGE_WIDTH - MARGIN, topY + h, lineStrong)

            val baseY = topY + 16.5f
            val rateHeader = if (doc.vatMode == VatMode.EXCLUSIVE) s.thRateExcl else s.thRateIncl
            val vatHeader = "${s.thVat} ($rateStr%)"

            drawUiLabel(canvas, s.thNo, xNo + wNo / 2f, baseY, 7.6f, Color.WHITE, true, Paint.Align.CENTER)
            if (isRtl) {
                drawUiLabel(canvas, s.thDescription, xDesc + wDesc - 6f, baseY, 7.6f, Color.WHITE, true, Paint.Align.RIGHT)
                drawUiLabel(canvas, s.thQty, xQty + 6f, baseY, 7.6f, Color.WHITE, true, Paint.Align.LEFT)
                drawUiLabel(canvas, rateHeader, xRate + 6f, baseY, 7.6f, Color.WHITE, true, Paint.Align.LEFT)
                drawUiLabel(canvas, vatHeader, xVat + 6f, baseY, 7.6f, Color.WHITE, true, Paint.Align.LEFT)
                drawUiLabel(canvas, s.thTotal, xTotal + 6f, baseY, 7.6f, Color.WHITE, true, Paint.Align.LEFT)
            } else {
                drawUiLabel(canvas, s.thDescription, xDesc + 6f, baseY, 7.6f, Color.WHITE, true, Paint.Align.LEFT)
                drawUiLabel(canvas, s.thQty, xQty + wQty - 6f, baseY, 7.6f, Color.WHITE, true, Paint.Align.RIGHT)
                drawUiLabel(canvas, rateHeader, xRate + wRate - 6f, baseY, 7.6f, Color.WHITE, true, Paint.Align.RIGHT)
                drawUiLabel(canvas, vatHeader, xVat + wVat - 6f, baseY, 7.6f, Color.WHITE, true, Paint.Align.RIGHT)
                drawUiLabel(canvas, s.thTotal, xTotal + wTotal - 6f, baseY, 7.6f, Color.WHITE, true, Paint.Align.RIGHT)
            }
            return topY + h
        }

        y = drawTableHeader(y)

        totals.lines.forEachIndexed { idx, line ->
            val descText = line.description.ifBlank { "—" }
            val descPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = pickFaceFor(descText, false)
                textSize = 8.9f
                color = INK_BLACK
            }
            val descBuilder = StaticLayout.Builder
                .obtain(descText, 0, descText.length, descPaint, (wDesc - 12f).toInt())
                .setAlignment(if (isRtl) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(false)
                .setLineSpacing(2.2f, 1.12f)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val useRtlDesc = isRtl || (BidiHelper.containsArabic(descText) && !BidiHelper.containsBengali(descText))
                descBuilder.setTextDirection(
                    if (useRtlDesc) TextDirectionHeuristics.FIRSTSTRONG_RTL
                    else TextDirectionHeuristics.FIRSTSTRONG_LTR
                )
            }
            val descLayout = descBuilder.build()
            val rowH = maxOf(descLayout.height + 16f, 27f)

            if (y + rowH > PAGE_HEIGHT - 235f) {
                // Close bottom edge cleanly before breaking page
                canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, lineStrong)
                pdf.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                page = pdf.startPage(pageInfo)
                canvas = page.canvas
                canvas.drawColor(Color.WHITE)
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 6f, accentFill)
                y = drawTableHeader(28f)
            }

            if (idx % 2 == 1) {
                canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH, zebraFill)
            }

            val baseLineY = y + rowH / 2f + 3f
            drawMonoSingle(canvas, line.index.toString().padStart(2, '0'), xNo + wNo / 2f, baseLineY, 8f, INK_MUTED, false, Paint.Align.CENTER)

            canvas.save()
            canvas.translate(xDesc + 6f, y + (rowH - descLayout.height) / 2f)
            descLayout.draw(canvas)
            canvas.restore()

            val qtyStr = VatCalculator.formatQty(line.quantity)
            val numAlign = if (isRtl) Paint.Align.LEFT else Paint.Align.RIGHT
            val numOffset: (Float, Float) -> Float = { startX, colW -> if (isRtl) startX + 6f else startX + colW - 6f }

            drawMonoSingle(canvas, qtyStr, numOffset(xQty, wQty), baseLineY, 8.3f, INK_SLATE, false, numAlign)
            drawMonoSingle(canvas, VatCalculator.formatSar(line.enteredUnitPrice, false), numOffset(xRate, wRate), baseLineY, 8.4f, INK_BLACK, false, numAlign)
            drawMonoSingle(canvas, VatCalculator.formatSar(line.lineVatAmount, false), numOffset(xVat, wVat), baseLineY, 8.1f, INK_SLATE, false, numAlign)
            drawMonoSingle(canvas, VatCalculator.formatSar(line.lineGrossTotal, false), numOffset(xTotal, wTotal), baseLineY, 8.6f, INK_BLACK, true, numAlign)

            // Crisp full grid borders for every single item row (left, right, every column rule, bottom rule)
            for (vx in vLines) {
                canvas.drawLine(vx, y, vx, y + rowH, lineGrid)
            }
            canvas.drawLine(MARGIN, y, MARGIN, y + rowH, lineStrong)
            canvas.drawLine(PAGE_WIDTH - MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH, lineStrong)

            y += rowH
            val isLast = idx == totals.lines.lastIndex
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, if (isLast) lineStrong else lineGrid)
        }

        // Ensure room for Totals + Words + Footer
        if (y > PAGE_HEIGHT - 275f) {
            pdf.finishPage(page)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            page = pdf.startPage(pageInfo)
            canvas = page.canvas
            canvas.drawColor(Color.WHITE)
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 6f, accentFill)
            y = 32f
        }

        y += 18f

        // ============== SPLIT SUMMARY: AMOUNT IN WORDS + FINANCIAL TOTALS ==============
        val totalsW = 232f
        val wordsW = CONTENT_WIDTH - totalsW - 18f
        val totalsX = if (isRtl) MARGIN else PAGE_WIDTH - MARGIN - totalsW
        val wordsX = if (isRtl) PAGE_WIDTH - MARGIN - wordsW else MARGIN

        // Financial Summary Box
        val sumRows = buildList {
            add(
                (if (doc.vatMode == VatMode.EXCLUSIVE) s.enteredSubtotalExcl else s.enteredSubtotalIncl) to
                    VatCalculator.formatSar(totals.itemsEnteredSubtotal)
            )
            if (totals.discountAmount.signum() > 0) {
                add(s.discountLabel to "- ${VatCalculator.formatSar(totals.discountAmount)}")
            }
            add(s.taxableAmount to VatCalculator.formatSar(totals.taxableSubtotal))
            add("${s.vatLabel} ($rateStr%)" to VatCalculator.formatSar(totals.vatAmount))
        }
        val sumRowH = 19.5f
        val gtH = 31f
        val sumBoxH = sumRows.size * sumRowH + gtH
        val sumRect = RectF(totalsX, y, totalsX + totalsW, y + sumBoxH)
        canvas.drawRect(sumRect, cardFill)

        var rowTop = y
        val sumSplitX = if (isRtl) sumRect.left + 92f else sumRect.right - 92f
        for ((lbl, amt) in sumRows) {
            val midBaseY = rowTop + sumRowH / 2f + 3f
            if (isRtl) {
                drawUiLabel(canvas, lbl, sumRect.right - 10f, midBaseY, 8.1f, INK_SLATE, false, Paint.Align.RIGHT)
                drawMonoSingle(canvas, amt, sumRect.left + 10f, midBaseY, 8.5f, INK_BLACK, false, Paint.Align.LEFT)
            } else {
                drawUiLabel(canvas, lbl, sumRect.left + 10f, midBaseY, 8.1f, INK_SLATE, false, Paint.Align.LEFT)
                drawMonoSingle(canvas, amt, sumRect.right - 10f, midBaseY, 8.5f, INK_BLACK, false, Paint.Align.RIGHT)
            }
            canvas.drawLine(sumSplitX, rowTop, sumSplitX, rowTop + sumRowH, lineLight)
            rowTop += sumRowH
            canvas.drawLine(sumRect.left, rowTop, sumRect.right, rowTop, lineGrid)
        }

        // Solid Grand Total emphasized bar
        val gtRect = RectF(sumRect.left, rowTop, sumRect.right, sumRect.bottom)
        canvas.drawRect(gtRect, accentFill)
        val gtBaseY = gtRect.centerY() + 4f
        if (isRtl) {
            drawUiLabel(canvas, s.grandTotal, gtRect.right - 10f, gtBaseY, 9.2f, Color.WHITE, true, Paint.Align.RIGHT)
            drawMonoSingle(canvas, VatCalculator.formatSar(totals.grandTotal), gtRect.left + 10f, gtBaseY + 0.5f, 11.4f, Color.WHITE, true, Paint.Align.LEFT)
        } else {
            drawUiLabel(canvas, s.grandTotal, gtRect.left + 10f, gtBaseY, 9.2f, Color.WHITE, true, Paint.Align.LEFT)
            drawMonoSingle(canvas, VatCalculator.formatSar(totals.grandTotal), gtRect.right - 10f, gtBaseY + 0.5f, 11.4f, Color.WHITE, true, Paint.Align.RIGHT)
        }
        // Crisp outer frame around totals ledger box
        canvas.drawRect(sumRect, lineStrong)

        // Amount in Words Callout Card with vertical accent strip
        val wordsValue = when (lang) {
            DocumentLanguage.ENGLISH -> totals.amountInWordsEn
            DocumentLanguage.BENGALI -> totals.amountInWordsBn
            DocumentLanguage.ARABIC -> totals.amountInWordsAr
        }
        val wordsRect = RectF(wordsX, y, wordsX + wordsW, maxOf(y + 62f, sumRect.bottom - 18f))
        canvas.drawRoundRect(wordsRect, 5f, 5f, cardFill)
        canvas.drawRoundRect(wordsRect, 5f, 5f, lineLight)
        val stripeLeft = if (isRtl) wordsRect.right - 3.5f else wordsRect.left
        canvas.drawRect(stripeLeft, wordsRect.top + 1f, stripeLeft + 3.5f, wordsRect.bottom - 1f, accentFill)

        val wHeaderX = if (isRtl) wordsRect.right - 12f else wordsRect.left + 12f
        drawUiLabel(
            canvas, s.amountInWordsHeader, wHeaderX, wordsRect.top + 15f, 7.2f, accentColor, true,
            if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        )
        drawBidiText(
            canvas, wordsValue, wordsRect.left + 12f, wordsRect.top + 22f, (wordsW - 24f).toInt(), 9.2f, INK_CHARCOAL, bold = true
        )

        y = maxOf(sumRect.bottom, wordsRect.bottom) + 18f

        // ============== OPTIONAL TERMS & NOTES ==============
        if (doc.notes.isNotBlank()) {
            val notesHeaderX = if (isRtl) PAGE_WIDTH - MARGIN else MARGIN
            drawUiLabel(
                canvas, s.notesLabel, notesHeaderX, y + 8f, 7.6f, INK_MUTED, true,
                if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
            )
            y += 13f
            y = drawBidiText(canvas, doc.notes.trim(), MARGIN, y, CONTENT_WIDTH.toInt(), 8.5f, INK_SLATE) + 14f
        }

        // ============== FOOTER: SIGNATURES, STAMP GUIDE & ZATCA QR CARD ==============
        val footerTop = maxOf(y, PAGE_HEIGHT - 148f)
        canvas.drawLine(MARGIN, footerTop - 10f, PAGE_WIDTH - MARGIN, footerTop - 10f, lineLight)

        val qrCardW = 98f
        val qrCardH = 108f
        val qrCardX = if (isRtl) MARGIN else PAGE_WIDTH - MARGIN - qrCardW

        if (doc.showSignatureLines) {
            val sigAreaLeft = if (isRtl) MARGIN + qrCardW + 24f else MARGIN
            val sigW = 148f
            val sigY = footerTop + 72f

            // Signature 1
            canvas.drawLine(sigAreaLeft, sigY, sigAreaLeft + sigW, sigY, lineStrong)
            val sig1Lbl = if (isReceipt) s.authorizedSig else s.preparedBySig
            drawUiLabel(canvas, sig1Lbl, sigAreaLeft + sigW / 2f, sigY + 13f, 7.8f, INK_MUTED, true, Paint.Align.CENTER)

            // Signature 2
            val sig2Left = sigAreaLeft + sigW + 26f
            canvas.drawLine(sig2Left, sigY, sig2Left + sigW, sigY, lineStrong)
            val sig2Lbl = if (isReceipt) s.clientSig else s.customerAcceptanceSig
            drawUiLabel(canvas, sig2Lbl, sig2Left + sigW / 2f, sigY + 13f, 7.8f, INK_MUTED, true, Paint.Align.CENTER)

            // Subtle dashed Stamp guide circle between signature line and top of footer
            val stampCx = sigAreaLeft + sigW / 2f
            val stampCy = footerTop + 34f
            val stampDash = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = RULE_STRONG
                strokeWidth = 0.8f
                style = Paint.Style.STROKE
                pathEffect = DashPathEffect(floatArrayOf(3f, 3f), 0f)
            }
            canvas.drawCircle(stampCx, stampCy, 24f, stampDash)
            drawUiLabel(canvas, s.stampLabel, stampCx, stampCy + 3f, 6.8f, RULE_STRONG, true, Paint.Align.CENTER)
        }

        if (doc.showZatcaQr) {
            val qrCardRect = RectF(qrCardX, footerTop - 2f, qrCardX + qrCardW, footerTop - 2f + qrCardH)
            canvas.drawRoundRect(qrCardRect, 5f, 5f, cardFill)
            canvas.drawRoundRect(qrCardRect, 5f, 5f, lineLight)

            val qrInnerSize = 78f
            val qrLeft = qrCardRect.centerX() - qrInnerSize / 2f
            val qrTop = qrCardRect.top + 8f
            val qrRect = RectF(qrLeft, qrTop, qrLeft + qrInnerSize, qrTop + qrInnerSize)

            val tlv = ZatcaQrGenerator.buildTlvData(doc, totals)
            val drawLiveQr = (tlv.isCompleteForLiveQr && !doc.qrPlaceholderWhenEmpty) ||
                (doc.sellerName.isNotBlank() && doc.sellerVatNumber.isNotBlank())

            if (drawLiveQr) {
                val bmp = ZatcaQrGenerator.generateQrBitmap(tlv.base64Payload, 420)
                if (bmp != null) {
                    canvas.drawRect(qrRect, Paint().apply { color = Color.WHITE })
                    canvas.drawRect(qrRect, lineLight)
                    canvas.drawBitmap(bmp, null, RectF(qrLeft + 3f, qrTop + 3f, qrLeft + qrInnerSize - 3f, qrTop + qrInnerSize - 3f), null)
                    bmp.recycle()
                }
            } else {
                val dashedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = RULE_STRONG
                    strokeWidth = 0.9f
                    style = Paint.Style.STROKE
                    pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
                }
                canvas.drawRoundRect(qrRect, 4f, 4f, dashedPaint)
                val lines = s.zatcaQrSpaceTitle.split("\n")
                var ly = qrRect.centerY() - 2f
                lines.forEach { ln ->
                    drawUiLabel(canvas, ln, qrRect.centerX(), ly, 7.2f, INK_MUTED, true, Paint.Align.CENTER)
                    ly += 10f
                }
            }

            drawUiLabel(
                canvas,
                if (drawLiveQr) s.zatcaQrLiveCaption else s.zatcaQrPlaceholderCaption,
                qrCardRect.centerX(),
                qrCardRect.bottom - 7f,
                6.3f,
                if (drawLiveQr) accentColor else INK_MUTED,
                true,
                Paint.Align.CENTER
            )
        }

        // Minimal page footer (no brand name, no watermark)
        canvas.drawLine(MARGIN, PAGE_HEIGHT - 24f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 24f, lineLight)
        drawUiLabel(
            canvas,
            s.pageLabel(pageNumber, pageNumber),
            PAGE_WIDTH / 2f,
            PAGE_HEIGHT - 12f,
            7.2f,
            INK_MUTED,
            false,
            Paint.Align.CENTER
        )

        pdf.finishPage(page)
        createdPages.clear()
        return pdf
    }
}
