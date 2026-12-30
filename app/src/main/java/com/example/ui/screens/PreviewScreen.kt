package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DocumentLanguage
import com.example.data.model.DocumentRecord
import com.example.data.model.DocumentTotals
import com.example.data.model.DocumentType
import com.example.data.model.VatMode
import com.example.data.model.ZatcaTlvData
import com.example.domain.BidiHelper
import com.example.domain.LocalizedStrings
import com.example.domain.VatCalculator
import com.example.ui.components.AmountInWordsBox
import com.example.ui.components.ZatcaQrBox
import com.example.ui.theme.ArchivalCanvas
import com.example.ui.theme.HairlineRule
import com.example.ui.theme.HairlineStrong
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSlate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.alignedTextStyle
import com.example.ui.theme.fontFamilyFor

private val ReceiptDeepGreen = Color(0xFF0F5132)
private val ReceiptTintBg = Color(0xFFECFDF5)
private val ReceiptTintBorder = Color(0xFFA7F3D0)

private val QuotationDeepNavy = Color(0xFF1B365D)
private val QuotationTintBg = Color(0xFFEFF4FA)
private val QuotationTintBorder = Color(0xFFBFDBFE)

private val SoftCardBg = Color(0xFFF8FAFC)
private val ZebraTint = Color(0xFFF8FAFC)
private val GridBorderOuter = Color(0xFF334155)
private val GridBorderInner = Color(0xFF94A3B8)
private val HeaderGridLine = Color(0x55FFFFFF)

@Composable
fun PreviewScreen(
    doc: DocumentRecord,
    totals: DocumentTotals,
    tlv: ZatcaTlvData,
    onConvertToReceipt: () -> Unit,
    onPrintPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onInspectQr: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = doc.language
    val s = LocalizedStrings.of(lang)
    val font = fontFamilyFor(lang)
    val isReceipt = doc.type == DocumentType.MONEY_RECEIPT
    val accent = if (isReceipt) ReceiptDeepGreen else QuotationDeepNavy
    val softBg = if (isReceipt) ReceiptTintBg else QuotationTintBg
    val softBorder = if (isReceipt) ReceiptTintBorder else QuotationTintBorder
    val rateStr = LocalizedStrings.vatRateDisplay(doc.vatRatePercent)
    val direction = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArchivalCanvas)
    ) {
        // Action Bar above A4 white sheet
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PaperWhite)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isReceipt) {
                    OutlinedButton(
                        onClick = onConvertToReceipt,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ReceiptTintBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ReceiptTintBg,
                            contentColor = ReceiptDeepGreen
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("preview_convert_receipt_btn")
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = s.convertShort, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.convertShort, maxLines = 1, style = MaterialTheme.typography.labelLarge.copy(fontFamily = font))
                    }
                }

                Button(
                    onClick = onPrintPdf,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = InkBlack,
                        contentColor = PaperWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("preview_print_pdf_btn")
                ) {
                    Icon(Icons.Outlined.Print, contentDescription = s.printPdfBtn, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.printPdfBtn, maxLines = 1, style = MaterialTheme.typography.labelLarge.copy(fontFamily = font))
                }

                OutlinedButton(
                    onClick = onSharePdf,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, InkBlack),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("preview_share_pdf_btn")
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = s.sharePdfBtn, tint = InkBlack, modifier = Modifier.size(16.dp))
                }
            }
        }
        HorizontalDivider(color = HairlineRule)

        // Executive Pure White A4 Paper Sheet Preview
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = PaperWhite,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, HairlineRule),
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Architectural double top accent rule
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(accent)
                        )
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(
                            color = HairlineRule,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Header: Optional Seller (blank if empty) | Title, Badge & Meta Card
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (doc.sellerName.isNotBlank()) {
                                        Text(
                                            text = doc.sellerName,
                                            style = alignedTextStyle(
                                                base = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = InkBlack,
                                                    fontSize = 15.sp
                                                ),
                                                language = lang,
                                                sampleText = doc.sellerName
                                            )
                                        )
                                    }
                                    if (doc.sellerAddress.isNotBlank()) {
                                        Text(
                                            text = doc.sellerAddress,
                                            style = alignedTextStyle(
                                                base = MaterialTheme.typography.bodySmall.copy(color = InkSlate),
                                                language = lang,
                                                sampleText = doc.sellerAddress
                                            )
                                        )
                                    }
                                    if (doc.sellerPhone.isNotBlank()) {
                                        Text(
                                            text = "${s.phoneLabel}: ${BidiHelper.isolateLtr(doc.sellerPhone)}",
                                            style = alignedTextStyle(
                                                base = MaterialTheme.typography.bodySmall.copy(color = InkSlate),
                                                language = lang
                                            )
                                        )
                                    }
                                    if (doc.sellerVatNumber.isNotBlank()) {
                                        Text(
                                            text = "${s.vatRegNoLabel}: ${BidiHelper.isolateLtr(doc.sellerVatNumber)}",
                                            style = alignedTextStyle(
                                                base = MaterialTheme.typography.labelSmall.copy(
                                                    color = InkBlack,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                language = lang
                                            )
                                        )
                                    }
                                    if (doc.sellerCrNumber.isNotBlank()) {
                                        Text(
                                            text = "${s.crNoLabel}: ${BidiHelper.isolateLtr(doc.sellerCrNumber)}",
                                            style = alignedTextStyle(
                                                base = MaterialTheme.typography.labelSmall.copy(color = InkMuted),
                                                language = lang
                                            )
                                        )
                                    }
                                }

                                Spacer(Modifier.width(10.dp))

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.widthIn(min = 165.dp, max = 210.dp)
                                ) {
                                    Text(
                                        text = LocalizedStrings.docTypeTitle(doc.type, lang),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = font,
                                            color = accent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 19.sp
                                        ),
                                        textAlign = TextAlign.End
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(softBg)
                                            .border(1.dp, softBorder, RoundedCornerShape(10.dp))
                                            .padding(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (isReceipt) s.paidReceiptBadge else s.officialQuotationBadge,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = font,
                                                color = accent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 8.5.sp
                                            )
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SoftCardBg,
                                        border = BorderStroke(1.dp, HairlineRule),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            MetaLine(
                                                label = if (isReceipt) s.receiptNoLabel else s.quoteNoLabel,
                                                value = doc.documentNumber.ifBlank { "—" },
                                                lang = lang
                                            )
                                            MetaLine(s.issueDateLabel, doc.issueDate.ifBlank { "—" }, lang)
                                            if (doc.validUntilOrPaymentDate.isNotBlank()) {
                                                MetaLine(
                                                    if (isReceipt) s.paymentDateLabel else s.validUntilLabel,
                                                    doc.validUntilOrPaymentDate,
                                                    lang
                                                )
                                            }
                                            if (isReceipt && doc.linkedQuotationNumber.isNotBlank()) {
                                                MetaLine(s.refQuoteLabel, doc.linkedQuotationNumber, lang)
                                            }
                                            MetaLine(s.vatModeLabel, s.vatShortMode(doc.vatMode, rateStr), lang, isMonoValue = false)
                                        }
                                    }
                                }
                            }

                            // Two-Column Info Cards (Client + Payment/Currency)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = SoftCardBg,
                                    border = BorderStroke(1.dp, HairlineRule),
                                    modifier = Modifier.weight(1.4f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (isReceipt) s.receivedFromTitle else s.billToTitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = font,
                                                color = accent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 8.5.sp
                                            )
                                        )
                                        if (doc.clientName.isNotBlank()) {
                                            Text(
                                                text = doc.clientName,
                                                style = alignedTextStyle(
                                                    base = MaterialTheme.typography.titleSmall.copy(
                                                        color = InkBlack,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    language = lang,
                                                    sampleText = doc.clientName
                                                )
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(0.8f)
                                                    .padding(vertical = 8.dp)
                                                    .height(1.dp)
                                                    .background(HairlineStrong)
                                            )
                                        }
                                        if (doc.clientAddress.isNotBlank()) {
                                            Text(
                                                doc.clientAddress,
                                                style = alignedTextStyle(
                                                    base = MaterialTheme.typography.bodySmall.copy(color = InkSlate, fontSize = 10.sp),
                                                    language = lang,
                                                    sampleText = doc.clientAddress
                                                )
                                            )
                                        }
                                        if (doc.clientPhone.isNotBlank()) {
                                            Text(
                                                "${s.phoneLabel}: ${BidiHelper.isolateLtr(doc.clientPhone)}",
                                                style = alignedTextStyle(
                                                    base = MaterialTheme.typography.bodySmall.copy(color = InkSlate, fontSize = 10.sp),
                                                    language = lang
                                                )
                                            )
                                        }
                                        if (doc.clientVatNumber.isNotBlank()) {
                                            Text(
                                                "${s.vatRegNoLabel}: ${BidiHelper.isolateLtr(doc.clientVatNumber)}",
                                                style = alignedTextStyle(
                                                    base = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontSize = 9.5.sp),
                                                    language = lang
                                                )
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = softBg,
                                    border = BorderStroke(1.dp, softBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = if (isReceipt) s.paymentMethodTitle else s.currencyLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = font,
                                                color = accent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 8.5.sp
                                            )
                                        )
                                        Text(
                                            text = if (isReceipt) {
                                                LocalizedStrings.paymentMethodLabel(doc.paymentMethod, lang)
                                            } else {
                                                s.saudiRiyalName
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = font,
                                                color = if (isReceipt) accent else InkBlack,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        )
                                        Text(
                                            text = if (isReceipt) {
                                                doc.paymentReference.ifBlank { s.saudiRiyalName }
                                            } else {
                                                s.vatShortMode(doc.vatMode, rateStr)
                                            },
                                            style = alignedTextStyle(
                                                base = MaterialTheme.typography.labelSmall.copy(
                                                    color = InkSlate,
                                                    fontSize = 9.5.sp
                                                ),
                                                language = lang,
                                                sampleText = doc.paymentReference
                                            )
                                        )
                                    }
                                }
                            }

                            // Ruled Executive Line Items Table (Full Scale Grid Borders)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, GridBorderOuter)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                        .background(if (isReceipt) ReceiptDeepGreen else InkBlack),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        s.thNo,
                                        style = tableHeaderStyle(font),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .width(26.dp)
                                            .padding(vertical = 7.dp, horizontal = 2.dp)
                                    )
                                    VerticalDivider(color = HeaderGridLine, modifier = Modifier.fillMaxHeight())
                                    Text(
                                        s.thDescription,
                                        style = tableHeaderStyle(font),
                                        modifier = Modifier
                                            .weight(1.9f)
                                            .padding(vertical = 7.dp, horizontal = 6.dp)
                                    )
                                    VerticalDivider(color = HeaderGridLine, modifier = Modifier.fillMaxHeight())
                                    Text(
                                        s.thQty,
                                        style = tableHeaderStyle(font),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier
                                            .weight(0.58f)
                                            .padding(vertical = 7.dp, horizontal = 4.dp)
                                    )
                                    VerticalDivider(color = HeaderGridLine, modifier = Modifier.fillMaxHeight())
                                    Text(
                                        if (doc.vatMode == VatMode.EXCLUSIVE) s.thRateExcl else s.thRateIncl,
                                        style = tableHeaderStyle(font),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier
                                            .weight(0.85f)
                                            .padding(vertical = 7.dp, horizontal = 4.dp)
                                    )
                                    VerticalDivider(color = HeaderGridLine, modifier = Modifier.fillMaxHeight())
                                    Text(
                                        s.thVat,
                                        style = tableHeaderStyle(font),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier
                                            .weight(0.75f)
                                            .padding(vertical = 7.dp, horizontal = 4.dp)
                                    )
                                    VerticalDivider(color = HeaderGridLine, modifier = Modifier.fillMaxHeight())
                                    Text(
                                        s.thTotal,
                                        style = tableHeaderStyle(font),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier
                                            .weight(0.95f)
                                            .padding(vertical = 7.dp, horizontal = 5.dp)
                                    )
                                }
                                HorizontalDivider(thickness = 1.dp, color = GridBorderOuter)

                                totals.lines.forEachIndexed { idx, line ->
                                    if (idx > 0) {
                                        HorizontalDivider(thickness = 0.85.dp, color = GridBorderInner)
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min)
                                            .background(if (idx % 2 == 1) ZebraTint else PaperWhite),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = line.index.toString().padStart(2, '0'),
                                            style = tableMonoStyle(InkMuted),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .width(26.dp)
                                                .padding(vertical = 8.dp, horizontal = 2.dp)
                                        )
                                        VerticalDivider(thickness = 0.8.dp, color = GridBorderInner, modifier = Modifier.fillMaxHeight())
                                        Text(
                                            text = line.description.ifBlank { "—" },
                                            style = alignedTextStyle(
                                                base = MaterialTheme.typography.bodySmall.copy(
                                                    color = InkBlack,
                                                    fontSize = 11.sp,
                                                    lineHeight = 16.sp
                                                ),
                                                language = lang,
                                                sampleText = line.description
                                            ),
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .weight(1.9f)
                                                .padding(vertical = 8.dp, horizontal = 6.dp)
                                        )
                                        VerticalDivider(thickness = 0.8.dp, color = GridBorderInner, modifier = Modifier.fillMaxHeight())
                                        Text(
                                            text = VatCalculator.formatQty(line.quantity),
                                            style = tableMonoStyle(InkSlate),
                                            textAlign = TextAlign.End,
                                            modifier = Modifier
                                                .weight(0.58f)
                                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                        VerticalDivider(thickness = 0.8.dp, color = GridBorderInner, modifier = Modifier.fillMaxHeight())
                                        Text(
                                            text = VatCalculator.formatSar(line.enteredUnitPrice, false),
                                            style = tableMonoStyle(InkBlack),
                                            textAlign = TextAlign.End,
                                            modifier = Modifier
                                                .weight(0.85f)
                                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                        VerticalDivider(thickness = 0.8.dp, color = GridBorderInner, modifier = Modifier.fillMaxHeight())
                                        Text(
                                            text = VatCalculator.formatSar(line.lineVatAmount, false),
                                            style = tableMonoStyle(InkSlate),
                                            textAlign = TextAlign.End,
                                            modifier = Modifier
                                                .weight(0.75f)
                                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                        VerticalDivider(thickness = 0.8.dp, color = GridBorderInner, modifier = Modifier.fillMaxHeight())
                                        Text(
                                            text = VatCalculator.formatSar(line.lineGrossTotal, false),
                                            style = tableMonoStyle(InkBlack, FontWeight.Bold),
                                            textAlign = TextAlign.End,
                                            modifier = Modifier
                                                .weight(0.95f)
                                                .padding(vertical = 8.dp, horizontal = 5.dp)
                                        )
                                    }
                                }
                            }

                            // Ruled Totals Ledger Card + Emphasized Accent Bar
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, GridBorderOuter)
                                    .background(SoftCardBg)
                            ) {
                                SummaryLine(
                                    if (doc.vatMode == VatMode.EXCLUSIVE) s.enteredSubtotalExcl else s.enteredSubtotalIncl,
                                    VatCalculator.formatSar(totals.itemsEnteredSubtotal),
                                    lang
                                )
                                HorizontalDivider(thickness = 0.8.dp, color = GridBorderInner)
                                if (totals.discountAmount.signum() > 0) {
                                    SummaryLine(
                                        s.discountLabel,
                                        "- ${VatCalculator.formatSar(totals.discountAmount)}",
                                        lang
                                    )
                                    HorizontalDivider(thickness = 0.8.dp, color = GridBorderInner)
                                }
                                SummaryLine(s.taxableAmount, VatCalculator.formatSar(totals.taxableSubtotal), lang)
                                HorizontalDivider(thickness = 0.8.dp, color = GridBorderInner)
                                SummaryLine("${s.vatLabel} ($rateStr%)", VatCalculator.formatSar(totals.vatAmount), lang)
                                HorizontalDivider(thickness = 1.dp, color = GridBorderOuter)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(accent)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        s.grandTotal,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = font,
                                            color = PaperWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        VatCalculator.formatSar(totals.grandTotal),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = PaperWhite,
                                            textDirection = TextDirection.Ltr
                                        )
                                    )
                                }
                            }

                            // Amount in Words Box (single pure language with vertical accent stripe!)
                            AmountInWordsBox(
                                totals = totals,
                                language = lang,
                                accentColor = accent
                            )

                            if (doc.notes.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        s.notesLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = font,
                                            color = InkMuted,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        doc.notes,
                                        style = alignedTextStyle(
                                            base = MaterialTheme.typography.bodySmall.copy(color = InkSlate),
                                            language = lang,
                                            sampleText = doc.notes
                                        )
                                    )
                                }
                            }

                            HorizontalDivider(color = HairlineRule)

                            // Footer: Signature Lines + Dashed Stamp Circle + ZATCA QR Card
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                if (doc.showSignatureLines) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .drawBehind {
                                                    drawCircle(
                                                        color = HairlineStrong,
                                                        style = Stroke(
                                                            width = 2f,
                                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 6f), 0f)
                                                        )
                                                    )
                                                }
                                                .clip(CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = s.stampLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = font,
                                                    color = InkMuted,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            SignatureLine(
                                                label = if (isReceipt) s.authorizedSig else s.preparedBySig,
                                                lang = lang,
                                                modifier = Modifier.weight(1f)
                                            )
                                            SignatureLine(
                                                label = if (isReceipt) s.clientSig else s.customerAcceptanceSig,
                                                lang = lang,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }

                                if (doc.showZatcaQr) {
                                    Spacer(Modifier.width(12.dp))
                                    ZatcaQrBox(
                                        doc = doc,
                                        tlv = tlv,
                                        size = 82.dp,
                                        onClick = onInspectQr
                                    )
                                }
                            }

                            HorizontalDivider(color = HairlineRule)
                            Text(
                                text = s.pageLabel(1, 1),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = font,
                                    color = InkMuted,
                                    fontSize = 9.sp
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaLine(
    label: String,
    value: String,
    lang: DocumentLanguage,
    isMonoValue: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = fontFamilyFor(lang),
                color = InkMuted,
                fontSize = 9.sp
            )
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = if (isMonoValue) JetBrainsMonoFontFamily else fontFamilyFor(lang),
                color = InkBlack,
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.sp,
                textDirection = if (isMonoValue) TextDirection.Ltr else TextDirection.Content
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun tableHeaderStyle(font: androidx.compose.ui.text.font.FontFamily) =
    MaterialTheme.typography.labelSmall.copy(
        fontFamily = font,
        fontWeight = FontWeight.Bold,
        color = PaperWhite,
        fontSize = 8.5.sp
    )

@Composable
private fun tableMonoStyle(color: Color, weight: FontWeight = FontWeight.Normal) =
    MaterialTheme.typography.labelSmall.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontFeatureSettings = "tnum",
        fontWeight = weight,
        color = color,
        fontSize = 9.5.sp,
        textDirection = TextDirection.Ltr
    )

@Composable
private fun SummaryLine(label: String, value: String, lang: DocumentLanguage) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = fontFamilyFor(lang),
                color = InkSlate,
                fontSize = 11.sp
            ),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 7.dp)
        )
        VerticalDivider(thickness = 0.8.dp, color = GridBorderInner, modifier = Modifier.fillMaxHeight())
        Text(
            value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontFeatureSettings = "tnum",
                color = InkBlack,
                fontSize = 11.sp,
                textDirection = TextDirection.Ltr
            ),
            textAlign = TextAlign.End,
            modifier = Modifier
                .widthIn(min = 105.dp)
                .padding(horizontal = 10.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SignatureLine(label: String, lang: DocumentLanguage, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(top = 6.dp)) {
        HorizontalDivider(color = HairlineStrong)
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = fontFamilyFor(lang),
                color = InkMuted,
                fontSize = 8.8.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
