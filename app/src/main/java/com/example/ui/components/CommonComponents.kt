package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DocumentLanguage
import com.example.data.model.DocumentRecord
import com.example.data.model.DocumentTotals
import com.example.data.model.DocumentType
import com.example.data.model.VatMode
import com.example.data.model.ZatcaTlvData
import com.example.domain.LocalizedStrings
import com.example.domain.ZatcaQrGenerator
import com.example.ui.theme.ArchivalCanvas
import com.example.ui.theme.HairlineRule
import com.example.ui.theme.HairlineStrong
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkHint
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSlate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.QuotationAccent
import com.example.ui.theme.ReceiptBorder
import com.example.ui.theme.ReceiptContainer
import com.example.ui.theme.ReceiptEmerald
import com.example.ui.theme.alignedTextStyle
import com.example.ui.theme.fontFamilyFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PaperTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    language: DocumentLanguage,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    isMono: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String? = null
) {
    val labelFamily = fontFamilyFor(language)
    val inputStyle = if (isMono) {
        MaterialTheme.typography.bodyMedium.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontFeatureSettings = "tnum",
            fontSize = 13.5.sp,
            textDirection = TextDirection.Ltr
        )
    } else {
        alignedTextStyle(
            base = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 20.sp),
            language = language,
            sampleText = value
        )
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = labelFamily),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        placeholder = if (placeholder.isNotEmpty()) {
            {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = labelFamily,
                        color = InkHint
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else null,
        singleLine = singleLine,
        minLines = minLines,
        textStyle = inputStyle,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = InkBlack,
            unfocusedBorderColor = HairlineRule,
            focusedContainerColor = PaperWhite,
            unfocusedContainerColor = PaperWhite,
            focusedLabelColor = InkBlack,
            unfocusedLabelColor = InkMuted,
            cursorColor = InkBlack
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    )
}

@Composable
fun SectionHeader(
    title: String,
    language: DocumentLanguage,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = fontFamilyFor(language),
                fontWeight = FontWeight.SemiBold,
                color = InkBlack,
                letterSpacing = 0.2.sp
            ),
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}

@Composable
fun DocumentTypeSegmentedToggle(
    selected: DocumentType,
    language: DocumentLanguage,
    onSelect: (DocumentType) -> Unit,
    modifier: Modifier = Modifier
) {
    val font = fontFamilyFor(language)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ArchivalCanvas)
            .border(1.dp, HairlineRule, RoundedCornerShape(10.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        DocumentType.entries.forEach { type ->
            val isSelected = selected == type
            val bgColor by animateColorAsState(
                targetValue = when {
                    isSelected && type == DocumentType.MONEY_RECEIPT -> ReceiptContainer
                    isSelected -> PaperWhite
                    else -> ArchivalCanvas
                },
                label = "docTypeBg"
            )
            val contentColor by animateColorAsState(
                targetValue = when {
                    isSelected && type == DocumentType.MONEY_RECEIPT -> ReceiptEmerald
                    isSelected -> QuotationAccent
                    else -> InkMuted
                },
                label = "docTypeFg"
            )
            val borderColor = when {
                isSelected && type == DocumentType.MONEY_RECEIPT -> ReceiptBorder
                isSelected -> HairlineStrong
                else -> ArchivalCanvas
            }

            Surface(
                shape = RoundedCornerShape(7.dp),
                color = bgColor,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .clickable { onSelect(type) }
                    .testTag(if (type == DocumentType.QUOTATION) "toggle_quotation" else "toggle_receipt")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (type == DocumentType.QUOTATION) Icons.Rounded.Description else Icons.Rounded.ReceiptLong,
                        contentDescription = LocalizedStrings.docTypeTabTitle(type, language),
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = LocalizedStrings.docTypeTabTitle(type, language),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = font,
                            color = contentColor,
                            fontSize = 13.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun VatModeSegmentedToggle(
    selected: VatMode,
    language: DocumentLanguage,
    vatRatePercent: Double,
    onSelect: (VatMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalizedStrings.of(language)
    val font = fontFamilyFor(language)
    val rateStr = LocalizedStrings.vatRateDisplay(vatRatePercent)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ArchivalCanvas)
            .border(1.dp, HairlineRule, RoundedCornerShape(10.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        VatMode.entries.forEach { mode ->
            val isSelected = selected == mode
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) InkBlack else ArchivalCanvas,
                label = "vatBg"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) PaperWhite else InkSlate,
                label = "vatFg"
            )
            val label = if (mode == VatMode.EXCLUSIVE) {
                s.vatExclusiveTitle.replace("15", rateStr).replace("১৫", rateStr)
            } else {
                s.vatInclusiveTitle
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(bgColor)
                    .clickable { onSelect(mode) }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag(if (mode == VatMode.EXCLUSIVE) "vat_exclusive_btn" else "vat_inclusive_btn")
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = font,
                        color = textColor,
                        fontSize = 12.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AmountInWordsBox(
    totals: DocumentTotals,
    language: DocumentLanguage,
    accentColor: androidx.compose.ui.graphics.Color = InkBlack,
    modifier: Modifier = Modifier
) {
    val s = LocalizedStrings.of(language)
    val font = fontFamilyFor(language)
    val words = when (language) {
        DocumentLanguage.ENGLISH -> totals.amountInWordsEn
        DocumentLanguage.BENGALI -> totals.amountInWordsBn
        DocumentLanguage.ARABIC -> totals.amountInWordsAr
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = ArchivalCanvas,
        border = BorderStroke(1.dp, HairlineRule)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 11.dp)
            ) {
                Text(
                    text = s.amountInWordsHeader,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = font,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    )
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = words,
                    style = alignedTextStyle(
                        base = MaterialTheme.typography.bodyMedium.copy(
                            color = InkBlack,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp
                        ),
                        language = language,
                        sampleText = words
                    )
                )
            }
        }
    }
}

@Composable
fun ZatcaQrBox(
    doc: DocumentRecord,
    tlv: ZatcaTlvData,
    size: Dp = 90.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalizedStrings.of(doc.language)
    val font = fontFamilyFor(doc.language)
    val shouldDrawLiveQr = (tlv.isCompleteForLiveQr && !doc.qrPlaceholderWhenEmpty) ||
        (doc.sellerName.isNotBlank() && doc.sellerVatNumber.isNotBlank())

    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(tlv.base64Payload, shouldDrawLiveQr) {
        qrBitmap = if (shouldDrawLiveQr) {
            withContext(Dispatchers.Default) {
                ZatcaQrGenerator.generateQrBitmap(tlv.base64Payload, 320)
            }
        } else {
            null
        }
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ArchivalCanvas,
        border = BorderStroke(1.dp, HairlineRule),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("zatca_qr_box")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp)
        ) {
            if (shouldDrawLiveQr && qrBitmap != null) {
                Box(
                    modifier = Modifier
                        .size(size)
                        .background(PaperWhite, RoundedCornerShape(4.dp))
                        .border(1.dp, HairlineRule, RoundedCornerShape(4.dp))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = qrBitmap!!.asImageBitmap(),
                        contentDescription = s.zatcaQrLiveCaption,
                        modifier = Modifier.size(size - 8.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(size)
                        .background(PaperWhite, RoundedCornerShape(4.dp))
                        .drawBehind {
                            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
                            drawRoundRect(
                                color = HairlineStrong,
                                cornerRadius = CornerRadius(10f, 10f),
                                style = Stroke(width = 2.2f, pathEffect = dash)
                            )
                        }
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = s.zatcaQrPlaceholderCaption,
                            tint = InkHint,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = s.zatcaQrSpaceTitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = font,
                                color = InkMuted,
                                fontSize = 8.5.sp,
                                lineHeight = 11.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (shouldDrawLiveQr) s.zatcaQrLiveCaption else s.zatcaQrPlaceholderCaption,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = font,
                    color = if (shouldDrawLiveQr) ReceiptEmerald else InkMuted,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Medium
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZatcaInspectorSheet(
    tlv: ZatcaTlvData,
    doc: DocumentRecord,
    onDismiss: () -> Unit,
    onCopied: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalizedStrings.of(doc.language)
    val font = fontFamilyFor(doc.language)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PaperWhite,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .background(HairlineStrong, RoundedCornerShape(2.dp))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = s.zatcaInspectorTitle,
                    tint = ReceiptEmerald,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = s.zatcaInspectorTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = font,
                        color = InkBlack
                    )
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = s.zatcaInspectorDesc,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = font, color = InkMuted)
            )
            Spacer(Modifier.height(14.dp))

            var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
            LaunchedEffect(tlv.base64Payload) {
                qrBitmap = withContext(Dispatchers.Default) {
                    ZatcaQrGenerator.generateQrBitmap(tlv.base64Payload, 420)
                }
            }

            if (qrBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PaperWhite,
                        border = BorderStroke(1.dp, HairlineRule)
                    ) {
                        Image(
                            bitmap = qrBitmap!!.asImageBitmap(),
                            contentDescription = s.zatcaQrLiveCaption,
                            modifier = Modifier
                                .size(156.dp)
                                .padding(8.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ArchivalCanvas,
                border = BorderStroke(1.dp, HairlineRule),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    tlv.entries.forEachIndexed { idx, entry ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = HairlineRule,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tag ${entry.tag} • ${entry.label}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = InkMuted)
                                )
                                Text(
                                    text = entry.value.ifBlank { "—" },
                                    style = alignedTextStyle(
                                        base = MaterialTheme.typography.bodySmall.copy(
                                            color = if (entry.value.isBlank()) InkHint else InkBlack
                                        ),
                                        language = doc.language,
                                        sampleText = entry.value
                                    )
                                )
                            }
                            Text(
                                text = "${entry.byteLength}B",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = InkSlate
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = s.zatcaPayloadLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = font, color = InkMuted)
            )
            Spacer(Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = ArchivalCanvas,
                border = BorderStroke(1.dp, HairlineRule),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = tlv.base64Payload,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        color = InkBlack,
                        textDirection = TextDirection.Ltr
                    ),
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("ZATCA TLV Base64", tlv.base64Payload))
                    onCopied()
                },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, InkBlack),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = s.copyBase64,
                    modifier = Modifier.size(16.dp),
                    tint = InkBlack
                )
                Spacer(Modifier.width(8.dp))
                Text(s.copyBase64, color = InkBlack, style = MaterialTheme.typography.labelLarge.copy(fontFamily = font))
            }

            if (doc.sellerName.isBlank() || doc.sellerVatNumber.isBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = s.zatcaTip,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = font, color = InkMuted),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
