package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CatalogProduct
import com.example.data.model.DocumentLanguage
import com.example.data.model.ProductCategory
import com.example.domain.LocalizedStrings
import com.example.ui.theme.ArchivalCanvas
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerInk
import com.example.ui.theme.HairlineRule
import com.example.ui.theme.HairlineStrong
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSlate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.QuotationAccent
import com.example.ui.theme.QuotationContainer
import com.example.ui.theme.ReceiptBorder
import com.example.ui.theme.ReceiptContainer
import com.example.ui.theme.ReceiptEmerald
import com.example.ui.theme.fontFamilyFor
import java.util.UUID

private fun categoryIcon(categoryKey: String): ImageVector = when (ProductCategory.fromKey(categoryKey)) {
    ProductCategory.CAMERA_IP -> Icons.Outlined.Videocam
    ProductCategory.CAMERA_ANALOG -> Icons.Outlined.CameraAlt
    ProductCategory.NVR -> Icons.Outlined.Dns
    ProductCategory.DVR -> Icons.Outlined.Memory
    ProductCategory.STORAGE -> Icons.Outlined.Storage
    ProductCategory.CABLE -> Icons.Outlined.Cable
    ProductCategory.POWER -> Icons.Outlined.Power
    ProductCategory.NETWORK -> Icons.Outlined.Router
    ProductCategory.ACCESSORIES -> Icons.Outlined.Inventory2
    ProductCategory.OTHER, null -> if (categoryKey.equals("CAMERA", ignoreCase = true)) {
        Icons.Outlined.Videocam
    } else {
        Icons.Outlined.Category
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductCatalogSheet(
    products: List<CatalogProduct>,
    language: DocumentLanguage,
    onSaveProduct: (CatalogProduct) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalizedStrings.of(language)
    val font = fontFamilyFor(language)
    val layoutDir = if (language == DocumentLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedFilterKey by remember { mutableStateOf("ALL") }
    var showForm by remember { mutableStateOf(products.isEmpty()) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var formCategoryKey by remember { mutableStateOf(ProductCategory.CAMERA_IP.name) }
    var customCategoryName by remember { mutableStateOf("") }
    var modelName by remember { mutableStateOf("") }
    var serialNumber by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("Pcs") }
    var defaultPriceText by remember { mutableStateOf("") }
    var showModelError by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CatalogProduct?>(null) }

    // Combine preset categories with any user-defined custom categories
    val customKeys = remember(products) {
        products.map { it.normalizedKey() }
            .filter { ProductCategory.fromKey(it) == null && it.isNotBlank() }
            .distinct()
            .sorted()
    }

    val filteredProducts = remember(products, selectedFilterKey) {
        if (selectedFilterKey == "ALL") products
        else products.filter { it.normalizedKey().equals(selectedFilterKey, ignoreCase = true) }
    }

    fun resetForm(defaultCategory: String = ProductCategory.CAMERA_IP.name) {
        editingId = null
        formCategoryKey = defaultCategory
        customCategoryName = ""
        modelName = ""
        serialNumber = ""
        unit = ProductCategory.fromKey(defaultCategory)?.defaultUnit ?: "Pcs"
        defaultPriceText = ""
        showModelError = false
    }

    fun startEdit(product: CatalogProduct) {
        val preset = ProductCategory.fromKey(product.categoryKey)
        editingId = product.id
        if (preset != null) {
            formCategoryKey = preset.name
            customCategoryName = ""
        } else {
            formCategoryKey = ProductCategory.OTHER.name
            customCategoryName = product.categoryKey
        }
        modelName = product.modelName
        serialNumber = product.serialNumber
        unit = product.unit
        defaultPriceText = product.defaultPriceText
        showModelError = false
        showForm = true
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PaperWhite,
        contentColor = InkBlack,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(QuotationContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = s.productCatalogTitle,
                                tint = QuotationAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = s.productCatalogTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = font,
                                    fontWeight = FontWeight.Bold,
                                    color = InkBlack
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = s.productCatalogSubtitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = font,
                                    color = InkMuted,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ArchivalCanvas,
                        border = BorderStroke(1.dp, HairlineRule)
                    ) {
                        Text(
                            text = products.size.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Add toggle button when form is hidden
                if (!showForm) {
                    Button(
                        onClick = {
                            resetForm(
                                if (selectedFilterKey != "ALL") selectedFilterKey
                                else ProductCategory.CAMERA_IP.name
                            )
                            showForm = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = InkBlack,
                            contentColor = PaperWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("catalog_add_open_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = s.addProductBtn,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.addProductBtn,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = font,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 520.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Add / Edit Product Form
                    AnimatedVisibility(visible = showForm) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ArchivalCanvas.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, HairlineStrong),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (editingId == null) s.addProductBtn else s.editProductTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = font,
                                        fontWeight = FontWeight.Bold,
                                        color = InkBlack
                                    )
                                )

                                // Category chips
                                Text(
                                    text = s.categoryLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = font,
                                        color = InkSlate,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ProductCategory.entries.forEach { cat ->
                                        val selected = formCategoryKey.equals(cat.name, ignoreCase = true)
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                formCategoryKey = cat.name
                                                if (editingId == null) {
                                                    unit = cat.defaultUnit
                                                }
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = categoryIcon(cat.name),
                                                    contentDescription = cat.label(language),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = cat.label(language),
                                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = font)
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = QuotationAccent,
                                                selectedLabelColor = PaperWhite,
                                                selectedLeadingIconColor = PaperWhite,
                                                containerColor = PaperWhite,
                                                labelColor = InkSlate
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = selected,
                                                borderColor = HairlineRule,
                                                selectedBorderColor = QuotationAccent
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("catalog_cat_chip_${cat.name.lowercase()}")
                                        )
                                    }
                                }

                                // Optional custom category name when "Other" is selected
                                AnimatedVisibility(visible = formCategoryKey == ProductCategory.OTHER.name) {
                                    PaperTextField(
                                        value = customCategoryName,
                                        onValueChange = { customCategoryName = it },
                                        label = s.customCategoryLabel,
                                        language = language,
                                        placeholder = s.customCategoryPlaceholder,
                                        testTag = "catalog_custom_category_input"
                                    )
                                }

                                PaperTextField(
                                    value = modelName,
                                    onValueChange = {
                                        modelName = it
                                        if (it.isNotBlank()) showModelError = false
                                    },
                                    label = s.modelNameLabel,
                                    language = language,
                                    placeholder = s.modelNamePlaceholder,
                                    testTag = "catalog_model_input"
                                )
                                if (showModelError) {
                                    Text(
                                        text = s.modelRequiredHint,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = font,
                                            color = DangerInk
                                        )
                                    )
                                }

                                PaperTextField(
                                    value = serialNumber,
                                    onValueChange = { serialNumber = it },
                                    label = s.serialNumberLabel,
                                    language = language,
                                    placeholder = s.serialPlaceholder,
                                    isMono = true,
                                    testTag = "catalog_serial_input"
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PaperTextField(
                                        value = unit,
                                        onValueChange = { unit = it },
                                        label = s.unitLabel,
                                        language = language,
                                        placeholder = "Pcs",
                                        modifier = Modifier.weight(0.8f)
                                    )
                                    PaperTextField(
                                        value = defaultPriceText,
                                        onValueChange = { defaultPriceText = it },
                                        label = s.defaultPriceLabel,
                                        language = language,
                                        placeholder = "0.00",
                                        isMono = true,
                                        keyboardType = KeyboardType.Decimal,
                                        modifier = Modifier.weight(1.2f),
                                        testTag = "catalog_price_input"
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            resetForm()
                                            showForm = false
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, HairlineStrong),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text(
                                            text = s.cancelBtn,
                                            color = InkBlack,
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = font)
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            if (modelName.trim().isEmpty()) {
                                                showModelError = true
                                                return@Button
                                            }
                                            val finalCategory = if (
                                                formCategoryKey == ProductCategory.OTHER.name &&
                                                customCategoryName.trim().isNotEmpty()
                                            ) {
                                                customCategoryName.trim()
                                            } else {
                                                formCategoryKey
                                            }
                                            onSaveProduct(
                                                CatalogProduct(
                                                    id = editingId ?: UUID.randomUUID().toString(),
                                                    categoryKey = finalCategory,
                                                    modelName = modelName.trim(),
                                                    serialNumber = serialNumber.trim(),
                                                    unit = unit.trim().ifBlank { "Pcs" },
                                                    defaultPriceText = defaultPriceText.trim(),
                                                    updatedAtMillis = System.currentTimeMillis()
                                                )
                                            )
                                            resetForm(finalCategory)
                                            showForm = false
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ReceiptEmerald,
                                            contentColor = PaperWhite
                                        ),
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .heightIn(min = 48.dp)
                                            .testTag("catalog_save_btn")
                                    ) {
                                        Text(
                                            text = if (editingId == null) s.saveProductBtn else s.updateProductBtn,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = font,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Filter chips by category
                    if (products.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedFilterKey == "ALL",
                                onClick = { selectedFilterKey = "ALL" },
                                label = {
                                    Text(
                                        "${s.allCategoriesLabel} (${products.size})",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = font)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = InkBlack,
                                    selectedLabelColor = PaperWhite,
                                    containerColor = PaperWhite,
                                    labelColor = InkSlate
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )

                            val presentPresetKeys = ProductCategory.entries
                                .filter { cat -> products.any { it.normalizedKey().equals(cat.name, ignoreCase = true) } }
                            presentPresetKeys.forEach { cat ->
                                val count = products.count { it.normalizedKey().equals(cat.name, ignoreCase = true) }
                                val selected = selectedFilterKey.equals(cat.name, ignoreCase = true)
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedFilterKey = cat.name },
                                    label = {
                                        Text(
                                            "${cat.label(language)} ($count)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = font)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = QuotationAccent,
                                        selectedLabelColor = PaperWhite,
                                        containerColor = PaperWhite,
                                        labelColor = InkSlate
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }

                            customKeys.forEach { key ->
                                val count = products.count { it.normalizedKey().equals(key, ignoreCase = true) }
                                val selected = selectedFilterKey.equals(key, ignoreCase = true)
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedFilterKey = key },
                                    label = {
                                        Text(
                                            "$key ($count)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = font)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = QuotationAccent,
                                        selectedLabelColor = PaperWhite,
                                        containerColor = PaperWhite,
                                        labelColor = InkSlate
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    // Saved product rows or empty state
                    if (filteredProducts.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ArchivalCanvas.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, HairlineRule),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Inventory2,
                                    contentDescription = s.emptyCatalogTitle,
                                    tint = InkMuted,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = s.emptyCatalogTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = font,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkBlack
                                    )
                                )
                                Text(
                                    text = s.emptyCatalogSubtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = font,
                                        color = InkMuted
                                    )
                                )
                            }
                        }
                    } else {
                        filteredProducts.forEach { product ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PaperWhite,
                                border = BorderStroke(1.dp, HairlineRule),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(QuotationContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(product.categoryKey),
                                            contentDescription = product.categoryLabel(language),
                                            tint = QuotationAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = product.categoryLabel(language),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = font,
                                                color = QuotationAccent,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                        Text(
                                            text = product.modelName,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = font,
                                                fontWeight = FontWeight.SemiBold,
                                                color = InkBlack,
                                                textDirection = TextDirection.Content
                                            ),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (product.serialNumber.isNotBlank()) {
                                                Text(
                                                    text = "S/N: ${product.serialNumber}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        color = InkSlate,
                                                        fontSize = 10.5.sp,
                                                        textDirection = TextDirection.Ltr
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (product.defaultPriceText.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = ReceiptContainer,
                                                    border = BorderStroke(0.5.dp, ReceiptBorder)
                                                ) {
                                                    Text(
                                                        text = "${product.defaultPriceText} SAR",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            color = ReceiptEmerald,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            textDirection = TextDirection.Ltr
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    IconButton(onClick = { startEdit(product) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = s.editProductTitle,
                                            tint = InkSlate,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { pendingDelete = product }) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = s.deleteBtn,
                                            tint = DangerInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = HairlineRule)
                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HairlineStrong),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = s.closeBtn,
                        color = InkBlack,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = font,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = PaperWhite,
            icon = {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DangerContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = s.deleteBtn,
                        tint = DangerInk
                    )
                }
            },
            title = {
                Text(
                    text = s.deleteProductTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = font, color = InkBlack)
                )
            },
            text = {
                Text(
                    text = "${target.modelName}\n${s.deleteProductMessage}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = font, color = InkSlate)
                )
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(s.cancelBtn, color = InkBlack, style = MaterialTheme.typography.labelLarge.copy(fontFamily = font))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(target.id)
                        if (editingId == target.id) resetForm()
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerInk, contentColor = PaperWhite),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(s.deleteBtn, style = MaterialTheme.typography.labelLarge.copy(fontFamily = font))
                }
            }
        )
    }
}

/**
 * Compact cascading Category → Model/Serial dropdown bar embedded inside every Line Item card.
 * Selecting a Category filters the Model dropdown to that category (Camera -> Camera models,
 * NVR -> NVR models, etc.). Picking a model auto-fills Description, Unit, and optional Default Price.
 */
@Composable
fun CatalogLineItemPicker(
    lineIndex: Int,
    catalogProducts: List<CatalogProduct>,
    language: DocumentLanguage,
    onSelectProduct: (CatalogProduct) -> Unit,
    onOpenCatalog: () -> Unit
) {
    val s = LocalizedStrings.of(language)
    val font = fontFamilyFor(language)

    // Available categories ordered with presets first, then any custom categories
    val availableCategories = remember(catalogProducts) {
        val keys = catalogProducts.map { it.normalizedKey() }.distinct()
        val presetOrder = ProductCategory.entries.map { it.name }
        keys.sortedWith(compareBy({ val idx = presetOrder.indexOf(it); if (idx >= 0) idx else 100 }, { it }))
    }

    var selectedCategoryKey by remember(availableCategories) {
        mutableStateOf(availableCategories.firstOrNull() ?: ProductCategory.CAMERA_IP.name)
    }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var modelMenuExpanded by remember { mutableStateOf(false) }

    val modelsInCategory = remember(catalogProducts, selectedCategoryKey) {
        catalogProducts.filter { it.normalizedKey().equals(selectedCategoryKey, ignoreCase = true) }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Category Dropdown
        Box(modifier = Modifier.weight(0.95f)) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ArchivalCanvas,
                border = BorderStroke(1.dp, HairlineRule),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable {
                        if (catalogProducts.isEmpty()) onOpenCatalog()
                        else categoryMenuExpanded = true
                    }
                    .testTag("item_cat_dropdown_$lineIndex")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = categoryIcon(selectedCategoryKey),
                            contentDescription = s.pickCategoryLabel,
                            tint = QuotationAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (catalogProducts.isEmpty()) s.pickCategoryLabel
                            else ProductCategory.displayLabel(selectedCategoryKey, language),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = font,
                                color = InkBlack,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        tint = InkSlate,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = categoryMenuExpanded,
                onDismissRequest = { categoryMenuExpanded = false },
                containerColor = PaperWhite
            ) {
                availableCategories.forEach { catKey ->
                    val count = catalogProducts.count { it.normalizedKey().equals(catKey, ignoreCase = true) }
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(catKey),
                                contentDescription = null,
                                tint = QuotationAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        text = {
                            Text(
                                text = "${ProductCategory.displayLabel(catKey, language)} ($count)",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = font,
                                    color = InkBlack
                                )
                            )
                        },
                        onClick = {
                            selectedCategoryKey = catKey
                            categoryMenuExpanded = false
                            modelMenuExpanded = true
                        }
                    )
                }
                HorizontalDivider(color = HairlineRule)
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = ReceiptEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    text = {
                        Text(
                            text = s.manageCatalogBtn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = font,
                                color = ReceiptEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    },
                    onClick = {
                        categoryMenuExpanded = false
                        onOpenCatalog()
                    }
                )
            }
        }

        // Model / Serial Dropdown
        Box(modifier = Modifier.weight(1.25f)) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (modelsInCategory.isNotEmpty()) QuotationContainer.copy(alpha = 0.7f) else ArchivalCanvas,
                border = BorderStroke(1.dp, if (modelsInCategory.isNotEmpty()) QuotationAccent.copy(alpha = 0.35f) else HairlineRule),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable {
                        if (catalogProducts.isEmpty()) onOpenCatalog()
                        else modelMenuExpanded = true
                    }
                    .testTag("item_model_dropdown_$lineIndex")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (catalogProducts.isEmpty()) s.manageCatalogBtn else s.pickModelLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = font,
                            color = if (modelsInCategory.isNotEmpty()) QuotationAccent else InkMuted,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (modelsInCategory.isNotEmpty()) QuotationAccent else InkSlate,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = modelMenuExpanded,
                onDismissRequest = { modelMenuExpanded = false },
                containerColor = PaperWhite
            ) {
                if (modelsInCategory.isEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = s.noSavedModelsInCategory,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = font, color = InkMuted)
                            )
                        },
                        onClick = { modelMenuExpanded = false }
                    )
                } else {
                    modelsInCategory.forEach { product ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = product.modelName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = font,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkBlack
                                        )
                                    )
                                    val subParts = buildList {
                                        if (product.serialNumber.isNotBlank()) add("S/N: ${product.serialNumber}")
                                        if (product.defaultPriceText.isNotBlank()) add("${product.defaultPriceText} SAR")
                                    }
                                    if (subParts.isNotEmpty()) {
                                        Text(
                                            text = subParts.joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                color = InkSlate,
                                                fontSize = 10.5.sp,
                                                textDirection = TextDirection.Ltr
                                            )
                                        )
                                    }
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            onClick = {
                                onSelectProduct(product)
                                modelMenuExpanded = false
                            }
                        )
                    }
                }
                HorizontalDivider(color = HairlineRule)
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = ReceiptEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    text = {
                        Text(
                            text = s.manageCatalogBtn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = font,
                                color = ReceiptEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    },
                    onClick = {
                        modelMenuExpanded = false
                        onOpenCatalog()
                    }
                )
            }
        }
    }
}
