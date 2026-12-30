package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.data.model.DocumentType
import com.example.domain.LocalizedStrings
import com.example.domain.VatCalculator
import com.example.ui.ArchiveFilter
import com.example.ui.theme.ArchivalCanvas
import com.example.ui.theme.DangerInk
import com.example.ui.theme.HairlineRule
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkHint
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSlate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.QuotationAccent
import com.example.ui.theme.QuotationContainer
import com.example.ui.theme.ReceiptBorder
import com.example.ui.theme.ReceiptContainer
import com.example.ui.theme.ReceiptEmerald
import com.example.ui.theme.alignedTextStyle
import com.example.ui.theme.fontFamilyFor

@Composable
fun ArchiveScreen(
    documents: List<DocumentRecord>,
    language: DocumentLanguage,
    filter: ArchiveFilter,
    onFilterChange: (ArchiveFilter) -> Unit,
    onOpenDocument: (DocumentRecord) -> Unit,
    onConvertToReceipt: (DocumentRecord) -> Unit,
    onPrintDocument: (DocumentRecord) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onCreateNew: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalizedStrings.of(language)
    val font = fontFamilyFor(language)
    val direction = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }

    val filtered = remember(documents, filter) {
        when (filter) {
            ArchiveFilter.ALL -> documents
            ArchiveFilter.QUOTATIONS -> documents.filter { it.type == DocumentType.QUOTATION }
            ArchiveFilter.RECEIPTS -> documents.filter { it.type == DocumentType.MONEY_RECEIPT }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(ArchivalCanvas)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PaperWhite)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val chips = listOf(
                    ArchiveFilter.ALL to "${s.allFilter} (${documents.size})",
                    ArchiveFilter.QUOTATIONS to s.quotationsFilter,
                    ArchiveFilter.RECEIPTS to s.receiptsFilter
                )
                chips.forEach { (chipFilter, label) ->
                    val selected = filter == chipFilter
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterChange(chipFilter) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = font)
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
            HorizontalDivider(color = HairlineRule)

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = s.emptyArchiveTitle,
                            tint = InkHint,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = s.emptyArchiveTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = font, color = InkBlack)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = s.emptyArchiveSubtitle,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = font, color = InkMuted),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = onCreateNew,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = InkBlack,
                                contentColor = PaperWhite
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("archive_new_blank_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = s.createBlankBtn, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.createBlankBtn, style = MaterialTheme.typography.labelLarge.copy(fontFamily = font))
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered, key = { it.id }) { doc ->
                        val totals = remember(doc) { VatCalculator.calculate(doc) }
                        val isReceipt = doc.type == DocumentType.MONEY_RECEIPT
                        val badgeBg = if (isReceipt) ReceiptContainer else QuotationContainer
                        val badgeFg = if (isReceipt) ReceiptEmerald else QuotationAccent
                        val docLangStrings = LocalizedStrings.of(doc.language)
                        val rateStr = LocalizedStrings.vatRateDisplay(doc.vatRatePercent)

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PaperWhite,
                            border = BorderStroke(1.dp, if (isReceipt) ReceiptBorder else HairlineRule),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDocument(doc) }
                                .testTag("archive_item_${doc.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(badgeBg, RoundedCornerShape(5.dp))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = LocalizedStrings.docTypeTabTitle(doc.type, language),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = font,
                                                    color = badgeFg,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.5.sp
                                                )
                                            )
                                        }
                                        Text(
                                            text = doc.documentNumber.ifBlank { s.noNumber },
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                color = InkBlack,
                                                textDirection = TextDirection.Ltr
                                            )
                                        )
                                    }
                                    Text(
                                        text = doc.issueDate,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            color = InkMuted,
                                            fontSize = 11.sp,
                                            textDirection = TextDirection.Ltr
                                        )
                                    )
                                }

                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = doc.clientName.ifBlank { s.blankClient },
                                            style = alignedTextStyle(
                                                base = MaterialTheme.typography.titleSmall.copy(
                                                    color = if (doc.clientName.isBlank()) InkMuted else InkBlack,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                language = language,
                                                sampleText = doc.clientName
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        val meta = buildString {
                                            append(docLangStrings.vatShortMode(doc.vatMode, rateStr))
                                            if (isReceipt) {
                                                append(" • ${LocalizedStrings.paymentMethodLabel(doc.paymentMethod, doc.language)}")
                                            }
                                        }
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = fontFamilyFor(doc.language),
                                                color = InkMuted
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = VatCalculator.formatSar(totals.grandTotal),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontFeatureSettings = "tnum",
                                            fontWeight = FontWeight.Bold,
                                            color = badgeFg,
                                            textDirection = TextDirection.Ltr
                                        )
                                    )
                                }

                                HorizontalDivider(
                                    color = HairlineRule,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!isReceipt) {
                                        TextButton(
                                            onClick = { onConvertToReceipt(doc) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.SwapHoriz,
                                                contentDescription = s.convertShort,
                                                tint = ReceiptEmerald,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                s.convertShort,
                                                color = ReceiptEmerald,
                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = font)
                                            )
                                        }
                                    } else {
                                        Spacer(Modifier.width(8.dp))
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onPrintDocument(doc) }) {
                                            Icon(
                                                Icons.Outlined.Print,
                                                contentDescription = s.printPdfBtn,
                                                tint = InkSlate,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(onClick = { pendingDeleteId = doc.id }) {
                                            Icon(
                                                Icons.Outlined.DeleteOutline,
                                                contentDescription = s.deleteBtn,
                                                tint = DangerInk,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        pendingDeleteId?.let { idToDelete ->
            AlertDialog(
                onDismissRequest = { pendingDeleteId = null },
                containerColor = PaperWhite,
                title = { Text(s.deleteDialogTitle, style = MaterialTheme.typography.titleMedium.copy(fontFamily = font)) },
                text = { Text(s.deleteDialogMessage, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = font)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDeleteDocument(idToDelete)
                            pendingDeleteId = null
                        }
                    ) {
                        Text(s.deleteBtn, color = DangerInk, style = MaterialTheme.typography.labelLarge.copy(fontFamily = font))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDeleteId = null }) {
                        Text(s.cancelBtn, color = InkSlate, style = MaterialTheme.typography.labelLarge.copy(fontFamily = font))
                    }
                }
            )
        }
    }
}
