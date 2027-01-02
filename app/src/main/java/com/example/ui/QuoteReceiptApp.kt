package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Preview
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.DocumentType
import com.example.domain.LocalizedStrings
import com.example.domain.PdfExportEngine
import com.example.domain.UiStrings
import com.example.domain.VatCalculator
import com.example.ui.components.ExitConfirmationDialog
import com.example.ui.components.OfflinePrivacyPolicySheet
import com.example.ui.components.ProductCatalogSheet
import com.example.ui.components.SettingsSheet
import com.example.ui.components.ZatcaInspectorSheet
import com.example.ui.components.findActivity
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.PreviewScreen
import com.example.ui.theme.ArchivalCanvas
import com.example.ui.theme.HairlineRule
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSlate
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.ReceiptEmerald
import com.example.ui.theme.fontFamilyFor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteReceiptApp(vm: DocumentViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val lang = state.document.language
    val s = LocalizedStrings.of(lang)
    val font = fontFamilyFor(lang)
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showCatalogSheet by remember { mutableStateOf(false) }
    var showOfflinePrivacySheet by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = !showSettingsSheet && !showCatalogSheet && !showOfflinePrivacySheet && !showExitDialog && !state.showZatcaInspector) {
        if (state.currentTab != AppTab.EDITOR) {
            vm.selectTab(AppTab.EDITOR)
        } else {
            showExitDialog = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperWhite)
    ) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = PaperWhite,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = PaperWhite,
                            titleContentColor = InkBlack,
                            actionIconContentColor = InkBlack
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_logo_badge),
                                    contentDescription = "App Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = when (state.currentTab) {
                                        AppTab.EDITOR -> LocalizedStrings.docTypeTabTitle(state.document.type, lang)
                                        AppTab.PREVIEW -> s.previewTitle
                                        AppTab.ARCHIVE -> s.tabSaved
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = font,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkBlack
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { vm.newBlankDocument(state.document.type) },
                                modifier = Modifier.testTag("topbar_new_blank_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NoteAdd,
                                    contentDescription = s.newBlankDesc,
                                    tint = InkSlate
                                )
                            }
                            IconButton(
                                onClick = vm::saveCurrentDocument,
                                modifier = Modifier.testTag("topbar_save_btn")
                            ) {
                                Icon(
                                    imageVector = if (state.isSavedCurrent) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = s.saveDesc,
                                    tint = if (state.isSavedCurrent) ReceiptEmerald else InkBlack
                                )
                            }
                            IconButton(
                                onClick = { showSettingsSheet = true },
                                modifier = Modifier.testTag("topbar_settings_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = s.settingsDesc,
                                    tint = InkBlack
                                )
                            }
                        }
                    )
                    HorizontalDivider(color = HairlineRule)
                }
            },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(color = HairlineRule)
                        NavigationBar(
                            containerColor = PaperWhite,
                            tonalElevation = 0.dp
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = state.currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(tab) },
                                    icon = { TabIcon(tab, selected, s) },
                                    label = {
                                        Text(
                                            tabLabel(tab, s),
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = font),
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = InkBlack,
                                        selectedTextColor = InkBlack,
                                        indicatorColor = ArchivalCanvas,
                                        unselectedIconColor = InkMuted,
                                        unselectedTextColor = InkMuted
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = PaperWhite,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = state.currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = { TabIcon(tab, selected, s) },
                                label = {
                                    Text(
                                        tabLabel(tab, s),
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = font),
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = InkBlack,
                                    selectedTextColor = InkBlack,
                                    indicatorColor = ArchivalCanvas,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted
                                ),
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                    VerticalDivider(
                        color = HairlineRule,
                        modifier = Modifier.fillMaxHeight()
                    )
                }

                when (state.currentTab) {
                    AppTab.EDITOR -> EditorScreen(
                        doc = state.document,
                        totals = state.totals,
                        tlv = state.zatcaTlv,
                        catalogProducts = state.catalogProducts,
                        sellerExpanded = state.sellerSectionExpanded,
                        vm = vm,
                        onOpenCatalog = { showCatalogSheet = true },
                        onOpenPreview = { vm.selectTab(AppTab.PREVIEW) },
                        onPrintPdf = {
                            PdfExportEngine.printDocument(context, state.document, state.totals)
                        },
                        onSharePdf = {
                            PdfExportEngine.sharePdf(context, state.document, state.totals)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    AppTab.PREVIEW -> PreviewScreen(
                        doc = state.document,
                        totals = state.totals,
                        tlv = state.zatcaTlv,
                        onConvertToReceipt = { vm.convertQuotationToReceipt() },
                        onPrintPdf = {
                            PdfExportEngine.printDocument(context, state.document, state.totals)
                        },
                        onSharePdf = {
                            PdfExportEngine.sharePdf(context, state.document, state.totals)
                        },
                        onInspectQr = { vm.setZatcaInspectorVisible(true) },
                        modifier = Modifier.weight(1f)
                    )

                    AppTab.ARCHIVE -> ArchiveScreen(
                        documents = state.savedDocuments,
                        language = lang,
                        filter = state.archiveFilter,
                        onFilterChange = vm::setArchiveFilter,
                        onOpenDocument = { vm.loadDocument(it, openPreview = false) },
                        onConvertToReceipt = { vm.convertQuotationToReceipt(it) },
                        onPrintDocument = { doc ->
                            val totals = VatCalculator.calculate(doc)
                            PdfExportEngine.printDocument(context, doc, totals)
                        },
                        onDeleteDocument = vm::deleteDocument,
                        onCreateNew = { vm.newBlankDocument(DocumentType.QUOTATION) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (state.showZatcaInspector) {
        ZatcaInspectorSheet(
            tlv = state.zatcaTlv,
            doc = state.document,
            onDismiss = { vm.setZatcaInspectorVisible(false) },
            onCopied = {
                vm.setZatcaInspectorVisible(false)
                vm.notifyMessage(s.copiedToast)
            }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            language = lang,
            catalogCount = state.catalogProducts.size,
            onDismiss = { showSettingsSheet = false },
            onOpenCatalog = {
                showSettingsSheet = false
                showCatalogSheet = true
            },
            onOpenOfflinePrivacy = {
                showSettingsSheet = false
                showOfflinePrivacySheet = true
            },
            onRequestExit = {
                showSettingsSheet = false
                showExitDialog = true
            },
            onLinkError = { msg -> vm.notifyMessage(msg) }
        )
    }

    if (showCatalogSheet) {
        ProductCatalogSheet(
            products = state.catalogProducts,
            language = lang,
            onSaveProduct = vm::saveCatalogProduct,
            onDeleteProduct = vm::deleteCatalogProduct,
            onDismiss = { showCatalogSheet = false }
        )
    }

    if (showOfflinePrivacySheet) {
        OfflinePrivacyPolicySheet(
            language = lang,
            onDismiss = { showOfflinePrivacySheet = false },
            onLinkError = { msg -> vm.notifyMessage(msg) }
        )
    }

    if (showExitDialog) {
        ExitConfirmationDialog(
            language = lang,
            onConfirmExit = {
                showExitDialog = false
                context.findActivity()?.finishAffinity()
            },
            onDismiss = { showExitDialog = false }
        )
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean, s: UiStrings) {
    val icon = when (tab) {
        AppTab.EDITOR -> if (selected) Icons.Rounded.EditNote else Icons.Outlined.EditNote
        AppTab.PREVIEW -> if (selected) Icons.Rounded.Preview else Icons.Outlined.Preview
        AppTab.ARCHIVE -> if (selected) Icons.Rounded.FolderCopy else Icons.Outlined.FolderCopy
    }
    Icon(imageVector = icon, contentDescription = tabLabel(tab, s))
}

private fun tabLabel(tab: AppTab, s: UiStrings): String = when (tab) {
    AppTab.EDITOR -> s.tabEditor
    AppTab.PREVIEW -> s.tabPreview
    AppTab.ARCHIVE -> s.tabSaved
}
