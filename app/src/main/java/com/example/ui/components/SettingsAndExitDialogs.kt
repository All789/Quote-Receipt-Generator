package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.model.DocumentLanguage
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
import com.example.ui.theme.fontFamilyFor

object AppInfoConstants {
    const val DEVELOPER_NAME = "ISMAIL NURUL ISLAM"
    const val DEVELOPER_COUNTRY = "BANGLADESH"
    const val WEBSITE_URL = "https://ismailtgdeveloper.blogspot.com"
    const val PRIVACY_POLICY_URL =
        "https://ismailtgdeveloper.blogspot.com/p/privacy-policy-quote-receipt-generator.html"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    language: DocumentLanguage,
    catalogCount: Int,
    onDismiss: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenOfflinePrivacy: () -> Unit,
    onRequestExit: () -> Unit,
    onLinkError: (String) -> Unit
) {
    val context = LocalContext.current
    val s = LocalizedStrings.of(language)
    val font = fontFamilyFor(language)
    val layoutDir = if (language == DocumentLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Text(
                    text = s.settingsTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = font,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                )

                // App Identity & Version Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ArchivalCanvas,
                    border = BorderStroke(1.dp, HairlineRule),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo_badge),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = font,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkBlack
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VersionBadge(
                                    label = s.appVersionLabel,
                                    value = BuildConfig.VERSION_NAME,
                                    font = font
                                )
                                VersionBadge(
                                    label = s.buildNumberLabel,
                                    value = BuildConfig.VERSION_CODE.toString(),
                                    font = font
                                )
                            }
                        }
                    }
                }

                // Product Catalog Quick Entry (Models & Serial Numbers)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PaperWhite,
                    border = BorderStroke(1.dp, QuotationAccent.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .clickable(onClick = onOpenCatalog)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("settings_catalog_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(QuotationContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = s.productCatalogTitle,
                                tint = QuotationAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.productCatalogTitle,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = font,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkBlack
                                )
                            )
                            Spacer(Modifier.height(2.dp))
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
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = QuotationContainer,
                            border = BorderStroke(0.5.dp, HairlineStrong)
                        ) {
                            Text(
                                text = catalogCount.toString(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = QuotationAccent,
                                    textDirection = TextDirection.Ltr
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Developer & Legal Section
                Text(
                    text = s.developerSectionTitle,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = font,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSlate
                    )
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PaperWhite,
                    border = BorderStroke(1.dp, HairlineRule),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsInfoRow(
                            icon = Icons.Outlined.Person,
                            label = s.developerNameLabel,
                            value = AppInfoConstants.DEVELOPER_NAME,
                            font = font,
                            isLtrValue = true
                        )
                        HorizontalDivider(color = HairlineRule)
                        SettingsInfoRow(
                            icon = Icons.Outlined.Public,
                            label = s.countryLabel,
                            value = AppInfoConstants.DEVELOPER_COUNTRY,
                            font = font,
                            isLtrValue = true
                        )
                        HorizontalDivider(color = HairlineRule)
                        SettingsLinkRow(
                            icon = Icons.Outlined.Language,
                            label = s.websiteLabel,
                            url = AppInfoConstants.WEBSITE_URL,
                            font = font,
                            testTag = "settings_website_row",
                            onClick = {
                                openExternalUrl(context, AppInfoConstants.WEBSITE_URL) {
                                    onLinkError(s.openLinkErrorToast)
                                }
                            }
                        )
                        HorizontalDivider(color = HairlineRule)
                        SettingsLinkRow(
                            icon = Icons.Outlined.VerifiedUser,
                            label = s.offlinePrivacyLabel,
                            url = s.offlinePrivacySubtitle,
                            font = font,
                            testTag = "settings_offline_privacy_row",
                            isUrlMono = false,
                            onClick = onOpenOfflinePrivacy
                        )
                        HorizontalDivider(color = HairlineRule)
                        SettingsLinkRow(
                            icon = Icons.Outlined.Policy,
                            label = s.privacyPolicyLabel,
                            url = AppInfoConstants.PRIVACY_POLICY_URL,
                            font = font,
                            testTag = "settings_privacy_row",
                            onClick = {
                                openExternalUrl(context, AppInfoConstants.PRIVACY_POLICY_URL) {
                                    onLinkError(s.openLinkErrorToast)
                                }
                            }
                        )
                        HorizontalDivider(color = HairlineRule)
                        SettingsInfoRow(
                            icon = Icons.Outlined.Info,
                            label = "${s.appVersionLabel} / ${s.buildNumberLabel}",
                            value = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            font = font,
                            isLtrValue = true
                        )
                    }
                }

                // Exit App button
                OutlinedButton(
                    onClick = onRequestExit,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DangerInk.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DangerContainer,
                        contentColor = DangerInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("settings_exit_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ExitToApp,
                        contentDescription = s.exitAppBtn,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = s.exitAppBtn,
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

@Composable
private fun VersionBadge(
    label: String,
    value: String,
    font: androidx.compose.ui.text.font.FontFamily
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = QuotationContainer,
        border = BorderStroke(0.5.dp, HairlineStrong)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = font,
                    fontSize = 11.sp,
                    color = QuotationAccent
                )
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = InkBlack,
                    textDirection = TextDirection.Ltr
                )
            )
        }
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    font: androidx.compose.ui.text.font.FontFamily,
    isLtrValue: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ArchivalCanvas),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = InkSlate,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = font,
                    color = InkMuted,
                    fontSize = 11.sp
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = font,
                    fontWeight = FontWeight.Medium,
                    color = InkBlack,
                    textDirection = if (isLtrValue) TextDirection.Ltr else TextDirection.Content
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsLinkRow(
    icon: ImageVector,
    label: String,
    url: String,
    font: androidx.compose.ui.text.font.FontFamily,
    testTag: String,
    isUrlMono: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(QuotationContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = QuotationAccent,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = font,
                    fontWeight = FontWeight.Medium,
                    color = InkBlack
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = url,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = if (isUrlMono) JetBrainsMonoFontFamily else font,
                    color = if (isUrlMono) QuotationAccent else InkMuted,
                    fontSize = if (isUrlMono) 10.5.sp else 11.sp,
                    textDirection = if (isUrlMono) TextDirection.Ltr else TextDirection.Content
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isUrlMono) {
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = label,
                tint = InkMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ExitConfirmationDialog(
    language: DocumentLanguage,
    onConfirmExit: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalizedStrings.of(language)
    val font = fontFamilyFor(language)
    val layoutDir = if (language == DocumentLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PaperWhite,
        titleContentColor = InkBlack,
        textContentColor = InkSlate,
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DangerContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ExitToApp,
                    contentDescription = s.exitDialogTitle,
                    tint = DangerInk,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        title = {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Text(
                    text = s.exitDialogTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = font,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                )
            }
        },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Text(
                    text = s.exitDialogMessage,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = font,
                        color = InkSlate
                    )
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HairlineStrong),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = InkBlack),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("exit_dialog_no_btn")
            ) {
                Text(
                    text = s.noBtn,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = font,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmExit,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DangerInk,
                    contentColor = PaperWhite
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("exit_dialog_yes_btn")
            ) {
                Text(
                    text = s.yesBtn,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = font,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    )
}

fun openExternalUrl(context: Context, url: String, onError: () -> Unit) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        onError()
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
