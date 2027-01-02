package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Contactless
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CalculatedLine
import com.example.data.model.CatalogProduct
import com.example.data.model.DiscountType
import com.example.data.model.DocumentLanguage
import com.example.data.model.DocumentRecord
import com.example.data.model.DocumentTotals
import com.example.data.model.DocumentType
import com.example.data.model.LineItem
import com.example.data.model.PaymentMethod
import com.example.data.model.VatMode
import com.example.data.model.ZatcaTlvData
import com.example.domain.LocalizedStrings
import com.example.domain.VatCalculator
import com.example.ui.DocumentViewModel
import com.example.ui.components.AmountInWordsBox
import com.example.ui.components.CatalogLineItemPicker
import com.example.ui.components.DocumentTypeSegmentedToggle
import com.example.ui.components.PaperTextField
import com.example.ui.components.SectionHeader
import com.example.ui.components.VatModeSegmentedToggle
import com.example.ui.components.ZatcaQrBox
import com.example.ui.theme.ArchivalCanvas
import com.example.ui.theme.DangerInk
import com.example.ui.theme.HairlineRule
import com.example.ui.theme.HairlineStrong
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSlate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.QuotationAccent
import com.example.ui.theme.ReceiptBorder
import com.example.ui.theme.ReceiptContainer
import com.example.ui.theme.ReceiptEmerald
import com.example.ui.theme.fontFamilyFor

@Composable
fun EditorScreen(
    doc: DocumentRecord,
    totals: DocumentTotals,
    tlv: ZatcaTlvData,
    catalogProducts: List<CatalogProduct>,
    sellerExpanded: Boolean,
    vm: DocumentViewModel,
    onOpenCatalog: () -> Unit,
    onOpenPreview: () -> Unit,
    onPrintPdf: () -> Unit,
    onSharePdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = doc.language
    val s = LocalizedStrings.of(lang)
    val font = fontFamilyFor(lang)
    val scrollState = rememberScrollState()
    val accentColor = if (doc.type == DocumentType.MONEY_RECEIPT) ReceiptEmerald else QuotationAccent
    val direction = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(PaperWhite)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Single-language selector (strictly separated: English | বাংলা | العربية)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DocumentLanguage.entries.forEach { option ->
                        val selected = lang == option
                        val optionFont = fontFamilyFor(option)
                        FilterChip(
                            selected = selected,
                            onClick = { vm.setLanguage(option) },
                            label = {
                                Text(
                                    option.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = optionFont,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = InkBlack,
                                selectedLabelColor = PaperWhite,
                                containerColor = PaperWhite,
                                labelColor = InkSlate
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HairlineRule,
                                selectedBorderColor = InkBlack
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("lang_${option.name.lowercase()}")
                        )
                    }

                    Spacer(Modifier.width(4.dp))

                    listOf(15.0 to s.vatRateLabel, 0.0 to s.vatExemptLabel).forEach { (rate, label) ->
                        val selected = doc.vatRatePercent == rate
                        FilterChip(
                            selected = selected,
                            onClick = { vm.setVatRate(rate) },
                            label = {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = font)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (rate == 15.0) ReceiptContainer else ArchivalCanvas,
                                selectedLabelColor = if (rate == 15.0) ReceiptEmerald else InkBlack,
                                containerColor = PaperWhite,
                                labelColor = InkMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HairlineRule,
                                selectedBorderColor = if (rate == 15.0) ReceiptBorder else InkBlack
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                // Document Type Toggle (Quotation / Money Receipt)
                DocumentTypeSegmentedToggle(
                    selected = doc.type,
                    language = lang,
                    onSelect = vm::setDocumentType
                )

                // One-Click Convert Quotation → Money Receipt
                AnimatedVisibility(visible = doc.type == DocumentType.QUOTATION) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ReceiptContainer,
                        border = BorderStroke(1.dp, ReceiptBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vm.convertQuotationToReceipt() }
                            .testTag("convert_to_receipt_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = s.convertTitle,
                                    tint = ReceiptEmerald,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = s.convertTitle,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = font,
                                            color = ReceiptEmerald
                                        )
                                    )
                                    Text(
                                        text = s.convertSubtitle,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = font,
                                            color = ReceiptEmerald.copy(alpha = 0.85f)
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = s.oneTapBadge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = font,
                                    fontWeight = FontWeight.Bold,
                                    color = ReceiptEmerald
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = HairlineRule)

                // Document Number & Dates
                SectionHeader(title = s.documentDetails, language = lang)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PaperTextField(
                        value = doc.documentNumber,
                        onValueChange = vm::updateDocumentNumber,
                        label = if (doc.type == DocumentType.QUOTATION) s.quoteNoLabel else s.receiptNoLabel,
                        language = lang,
                        placeholder = "QT-2026-0001",
                        isMono = true,
                        modifier = Modifier.weight(1f),
                        testTag = "doc_number_input"
                    )
                    PaperTextField(
                        value = doc.issueDate,
                        onValueChange = vm::updateIssueDate,
                        label = s.issueDateLabel,
                        language = lang,
                        placeholder = "YYYY-MM-DD",
                        isMono = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PaperTextField(
                        value = doc.validUntilOrPaymentDate,
                        onValueChange = vm::updateValidOrPaidDate,
                        label = if (doc.type == DocumentType.QUOTATION) s.validUntilLabel else s.paymentDateLabel,
                        language = lang,
                        placeholder = "YYYY-MM-DD",
                        isMono = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (doc.type == DocumentType.MONEY_RECEIPT) {
                        PaperTextField(
                            value = doc.linkedQuotationNumber,
                            onValueChange = vm::updateLinkedQuoteNumber,
                            label = s.refQuoteLabel,
                            language = lang,
                            placeholder = "QT-2026-...",
                            isMono = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Optional Seller Info (Blank by default — zero brand name!)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ArchivalCanvas.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, HairlineRule),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clickable { vm.toggleSellerSection() }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.sellerSectionTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = font,
                                        color = InkBlack,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = if (doc.sellerName.isBlank()) s.sellerBlankHint else doc.sellerName,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = font,
                                        color = InkMuted
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = if (sellerExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = s.sellerSectionTitle,
                                tint = InkSlate
                            )
                        }

                        AnimatedVisibility(visible = sellerExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp)
                                    .padding(bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PaperTextField(
                                    value = doc.sellerName,
                                    onValueChange = vm::updateSellerName,
                                    label = s.sellerNameLabel,
                                    language = lang,
                                    placeholder = s.sellerNamePlaceholder,
                                    testTag = "seller_name_input"
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PaperTextField(
                                        value = doc.sellerVatNumber,
                                        onValueChange = vm::updateSellerVat,
                                        label = s.vatRegNoLabel,
                                        language = lang,
                                        placeholder = "3XXXXXXXXXXXXX3",
                                        isMono = true,
                                        keyboardType = KeyboardType.Number,
                                        modifier = Modifier.weight(1f),
                                        testTag = "seller_vat_input"
                                    )
                                    PaperTextField(
                                        value = doc.sellerCrNumber,
                                        onValueChange = vm::updateSellerCr,
                                        label = s.crNoLabel,
                                        language = lang,
                                        placeholder = "1010XXXXXX",
                                        isMono = true,
                                        keyboardType = KeyboardType.Number,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PaperTextField(
                                        value = doc.sellerPhone,
                                        onValueChange = vm::updateSellerPhone,
                                        label = s.phoneLabel,
                                        language = lang,
                                        placeholder = "+966 5X XXX XXXX",
                                        isMono = true,
                                        keyboardType = KeyboardType.Phone,
                                        modifier = Modifier.weight(1f)
                                    )
                                    PaperTextField(
                                        value = doc.sellerAddress,
                                        onValueChange = vm::updateSellerAddress,
                                        label = s.addressLabel,
                                        language = lang,
                                        placeholder = s.cityAddressPlaceholder,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Client Section
                SectionHeader(
                    title = if (doc.type == DocumentType.QUOTATION) s.billToTitle else s.receivedFromTitle,
                    language = lang
                )
                PaperTextField(
                    value = doc.clientName,
                    onValueChange = vm::updateClientName,
                    label = s.clientNameLabel,
                    language = lang,
                    placeholder = s.optionalPlaceholder,
                    testTag = "client_name_input"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaperTextField(
                        value = doc.clientVatNumber,
                        onValueChange = vm::updateClientVat,
                        label = s.clientVatLabel,
                        language = lang,
                        placeholder = "15",
                        isMono = true,
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    PaperTextField(
                        value = doc.clientPhone,
                        onValueChange = vm::updateClientPhone,
                        label = s.phoneLabel,
                        language = lang,
                        placeholder = "+966...",
                        isMono = true,
                        keyboardType = KeyboardType.Phone,
                        modifier = Modifier.weight(1f)
                    )
                }
                PaperTextField(
                    value = doc.clientAddress,
                    onValueChange = vm::updateClientAddress,
                    label = s.addressLabel,
                    language = lang,
                    placeholder = s.cityAddressPlaceholder
                )

                // Saudi Payment Methods (shown on Money Receipt)
                AnimatedVisibility(visible = doc.type == DocumentType.MONEY_RECEIPT) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(color = HairlineRule)
                        SectionHeader(title = s.paymentMethodTitle, language = lang)
                        PaymentMethodSelector(
                            selected = doc.paymentMethod,
                            language = lang,
                            onSelect = vm::setPaymentMethod
                        )
                        PaperTextField(
                            value = doc.paymentReference,
                            onValueChange = vm::updatePaymentReference,
                            label = when (doc.paymentMethod) {
                                PaymentMethod.BANK_TRANSFER -> s.paymentRefIban
                                PaymentMethod.MADA -> s.paymentRefMada
                                else -> s.paymentRefGeneral
                            },
                            language = lang,
                            placeholder = if (doc.paymentMethod == PaymentMethod.BANK_TRANSFER) "SAXX XXXX..." else "#",
                            isMono = true
                        )
                    }
                }

                HorizontalDivider(color = HairlineRule)

                // Line Items & VAT Mode Toggle
                SectionHeader(title = s.itemsSectionTitle, language = lang)
                VatModeSegmentedToggle(
                    selected = doc.vatMode,
                    language = lang,
                    vatRatePercent = doc.vatRatePercent,
                    onSelect = vm::setVatMode
                )

                doc.items.forEachIndexed { idx, item ->
                    val calcLine = totals.lines.getOrNull(idx)
                    LineItemEditorCard(
                        index = idx + 1,
                        item = item,
                        calculatedLine = calcLine,
                        catalogProducts = catalogProducts,
                        vatMode = doc.vatMode,
                        vatRatePercent = doc.vatRatePercent,
                        language = lang,
                        canDelete = doc.items.size > 1,
                        onSelectCatalogProduct = { product -> vm.applyCatalogProductToLine(item.id, product) },
                        onOpenCatalog = onOpenCatalog,
                        onUpdate = { transform -> vm.updateLineItem(item.id, transform) },
                        onDelete = { vm.removeLineItem(item.id) }
                    )
                }

                OutlinedButton(
                    onClick = vm::addLineItem,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HairlineStrong),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("add_line_item_btn")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = s.addLineItem, tint = InkBlack, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = s.addLineItem,
                        color = InkBlack,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = font)
                    )
                }

                HorizontalDivider(color = HairlineRule)

                // Discount Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PaperTextField(
                        value = doc.discountText,
                        onValueChange = vm::updateDiscountText,
                        label = s.discountLabel,
                        language = lang,
                        placeholder = "0.00",
                        isMono = true,
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        DiscountType.entries.forEach { dType ->
                            val selected = doc.discountType == dType
                            FilterChip(
                                selected = selected,
                                onClick = { vm.setDiscountType(dType) },
                                label = {
                                    Text(
                                        dType.symbol,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        )
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = InkBlack,
                                    selectedLabelColor = PaperWhite,
                                    containerColor = PaperWhite,
                                    labelColor = InkSlate
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = HairlineRule,
                                    selectedBorderColor = InkBlack
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                // Live SAR Totals Box
                val rateStr = LocalizedStrings.vatRateDisplay(doc.vatRatePercent)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PaperWhite,
                    border = BorderStroke(1.dp, InkBlack.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TotalRow(
                                label = if (doc.vatMode == VatMode.EXCLUSIVE) s.enteredSubtotalExcl else s.enteredSubtotalIncl,
                                amount = VatCalculator.formatSar(totals.itemsEnteredSubtotal),
                                language = lang
                            )
                            if (totals.discountAmount.signum() > 0) {
                                TotalRow(
                                    label = s.discountLabel,
                                    amount = "- ${VatCalculator.formatSar(totals.discountAmount)}",
                                    language = lang,
                                    valueColor = DangerInk
                                )
                            }
                            TotalRow(
                                label = s.taxableAmount,
                                amount = VatCalculator.formatSar(totals.taxableSubtotal),
                                language = lang
                            )
                            TotalRow(
                                label = "${s.vatLabel} ($rateStr%)",
                                amount = VatCalculator.formatSar(totals.vatAmount),
                                language = lang,
                                valueColor = InkSlate
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(accentColor)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = s.grandTotal,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = font,
                                        color = PaperWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = s.grandTotalInclVat,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = font,
                                        color = PaperWhite.copy(alpha = 0.8f)
                                    )
                                )
                            }
                            Text(
                                text = VatCalculator.formatSar(totals.grandTotal),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold,
                                    color = PaperWhite,
                                    textDirection = TextDirection.Ltr
                                ),
                                modifier = Modifier.testTag("grand_total_sar")
                            )
                        }
                    }
                }

                // Live Amount in Words (Single pure language!)
                AmountInWordsBox(
                    totals = totals,
                    language = lang,
                    accentColor = accentColor
                )

                // Notes
                PaperTextField(
                    value = doc.notes,
                    onValueChange = vm::updateNotes,
                    label = s.notesLabel,
                    language = lang,
                    placeholder = s.notesPlaceholder,
                    singleLine = false,
                    minLines = 2
                )

                HorizontalDivider(color = HairlineRule)

                // ZATCA QR Code & Footer Print Options
                SectionHeader(title = s.zatcaSectionTitle, language = lang)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ArchivalCanvas.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, HairlineRule),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ToggleOptionRow(
                                label = s.showZatcaQr,
                                language = lang,
                                checked = doc.showZatcaQr,
                                onCheckedChange = vm::setShowZatcaQr
                            )
                            ToggleOptionRow(
                                label = s.blankFrameWhenEmpty,
                                language = lang,
                                checked = doc.qrPlaceholderWhenEmpty,
                                onCheckedChange = vm::setQrPlaceholderWhenEmpty
                            )
                            ToggleOptionRow(
                                label = s.signatureStampLines,
                                language = lang,
                                checked = doc.showSignatureLines,
                                onCheckedChange = vm::setShowSignatureLines
                            )
                        }
                        if (doc.showZatcaQr) {
                            Spacer(Modifier.width(10.dp))
                            ZatcaQrBox(
                                doc = doc,
                                tlv = tlv,
                                size = 82.dp,
                                onClick = { vm.setZatcaInspectorVisible(true) }
                            )
                        }
                    }
                }

                // Bottom Export Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenPreview,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HairlineStrong),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("editor_preview_btn")
                    ) {
                        Icon(Icons.Outlined.Visibility, contentDescription = s.previewBtn, tint = InkBlack, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.previewBtn, color = InkBlack, style = MaterialTheme.typography.labelLarge.copy(fontFamily = font), maxLines = 1)
                    }
                    Button(
                        onClick = onPrintPdf,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = InkBlack,
                            contentColor = PaperWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 48.dp)
                            .testTag("editor_print_pdf_btn")
                    ) {
                        Icon(Icons.Outlined.Print, contentDescription = s.printPdfBtn, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.printPdfBtn, style = MaterialTheme.typography.labelLarge.copy(fontFamily = font), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onSharePdf,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, InkBlack),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("editor_share_pdf_btn")
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = s.sharePdfBtn, tint = InkBlack, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun PaymentMethodSelector(
    selected: PaymentMethod,
    language: DocumentLanguage,
    onSelect: (PaymentMethod) -> Unit
) {
    val font = fontFamilyFor(language)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PaymentMethod.entries.forEach { method ->
            val isSelected = selected == method
            val icon = when (method) {
                PaymentMethod.MADA -> Icons.Outlined.CreditCard
                PaymentMethod.BANK_TRANSFER -> Icons.Outlined.AccountBalance
                PaymentMethod.CASH -> Icons.Outlined.Payments
                PaymentMethod.STC_PAY -> Icons.Outlined.PhoneAndroid
                PaymentMethod.APPLE_PAY -> Icons.Outlined.Contactless
                PaymentMethod.CREDIT_CARD -> Icons.Outlined.CreditCard
            }
            val label = LocalizedStrings.paymentMethodLabel(method, language)
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(method) },
                leadingIcon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) ReceiptEmerald else InkSlate,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = font)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ReceiptContainer,
                    selectedLabelColor = ReceiptEmerald,
                    containerColor = PaperWhite,
                    labelColor = InkSlate
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = HairlineRule,
                    selectedBorderColor = ReceiptBorder
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("payment_${method.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun LineItemEditorCard(
    index: Int,
    item: LineItem,
    calculatedLine: CalculatedLine?,
    catalogProducts: List<CatalogProduct>,
    vatMode: VatMode,
    vatRatePercent: Double,
    language: DocumentLanguage,
    canDelete: Boolean,
    onSelectCatalogProduct: (CatalogProduct) -> Unit,
    onOpenCatalog: () -> Unit,
    onUpdate: ((LineItem) -> LineItem) -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalizedStrings.of(language)
    val font = fontFamilyFor(language)
    val rateStr = LocalizedStrings.vatRateDisplay(vatRatePercent)

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = PaperWhite,
        border = BorderStroke(1.dp, HairlineRule),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${s.itemPrefix} ${index.toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = font,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted
                    )
                )
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = s.deleteBtn,
                            tint = DangerInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            CatalogLineItemPicker(
                lineIndex = index,
                catalogProducts = catalogProducts,
                language = language,
                onSelectProduct = onSelectCatalogProduct,
                onOpenCatalog = onOpenCatalog
            )

            PaperTextField(
                value = item.description,
                onValueChange = { v -> onUpdate { it.copy(description = v) } },
                label = s.descriptionLabel,
                language = language,
                placeholder = s.descriptionPlaceholder,
                singleLine = false,
                minLines = 1,
                testTag = "item_desc_$index"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaperTextField(
                    value = item.quantityText,
                    onValueChange = { v -> onUpdate { it.copy(quantityText = v) } },
                    label = s.qtyLabel,
                    language = language,
                    placeholder = "1",
                    isMono = true,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(0.75f),
                    testTag = "item_qty_$index"
                )
                PaperTextField(
                    value = item.unit,
                    onValueChange = { v -> onUpdate { it.copy(unit = v) } },
                    label = s.unitLabel,
                    language = language,
                    placeholder = "Pcs",
                    modifier = Modifier.weight(0.75f)
                )
                PaperTextField(
                    value = item.unitPriceText,
                    onValueChange = { v -> onUpdate { it.copy(unitPriceText = v) } },
                    label = if (vatMode == VatMode.EXCLUSIVE) s.priceExclLabel else s.priceInclLabel,
                    language = language,
                    placeholder = "0.00",
                    isMono = true,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1.3f),
                    testTag = "item_price_$index"
                )
            }

            if (calculatedLine != null) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ArchivalCanvas,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${s.netLabel}: ${VatCalculator.formatSar(calculatedLine.lineNetBeforeVat, false)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = font,
                                color = InkSlate
                            )
                        )
                        Text(
                            text = "${s.vatLabel} $rateStr%: ${VatCalculator.formatSar(calculatedLine.lineVatAmount, false)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = font,
                                color = InkMuted
                            )
                        )
                        Text(
                            text = "SAR ${VatCalculator.formatSar(calculatedLine.lineGrossTotal, false)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack,
                                textDirection = TextDirection.Ltr
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TotalRow(
    label: String,
    amount: String,
    language: DocumentLanguage,
    valueColor: androidx.compose.ui.graphics.Color = InkBlack
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = fontFamilyFor(language),
                color = InkSlate
            )
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Medium,
                color = valueColor,
                fontSize = 13.sp,
                textDirection = TextDirection.Ltr
            )
        )
    }
}

@Composable
private fun ToggleOptionRow(
    label: String,
    language: DocumentLanguage,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = fontFamilyFor(language),
                color = InkBlack,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PaperWhite,
                checkedTrackColor = InkBlack,
                uncheckedThumbColor = InkMuted,
                uncheckedTrackColor = PaperWhite,
                uncheckedBorderColor = HairlineStrong
            )
        )
    }
}
