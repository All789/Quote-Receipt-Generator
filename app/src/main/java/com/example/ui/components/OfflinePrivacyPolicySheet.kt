package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.VerifiedUser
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.DocumentLanguage
import com.example.domain.LocalizedStrings
import com.example.ui.theme.ArchivalCanvas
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

private data class PolicySection(
    val heading: String,
    val body: String
)

private object OfflinePolicyContent {
    const val EFFECTIVE_DATE = "December 31, 2026"
    const val PACKAGE_NAME = "com.ismailth.quotereceiptgenerator"

    fun sectionsFor(language: DocumentLanguage): List<PolicySection> = when (language) {
        DocumentLanguage.ENGLISH -> englishSections
        DocumentLanguage.BENGALI -> bengaliSections
        DocumentLanguage.ARABIC -> arabicSections
    }

    fun subtitleFor(language: DocumentLanguage): String = when (language) {
        DocumentLanguage.ENGLISH -> "Effective Date: $EFFECTIVE_DATE • 100% Offline App"
        DocumentLanguage.BENGALI -> "কার্যকর তারিখ: ৩১ ডিসেম্বর ২০২৬ • সম্পূর্ণ অফলাইন অ্যাপ"
        DocumentLanguage.ARABIC -> "تاريخ السريان: 31 ديسمبر 2026 • تطبيق يعمل بدون إنترنت"
    }

    private val englishSections = listOf(
        PolicySection(
            heading = "1. Overview",
            body = "Quote Receipt Generator ($PACKAGE_NAME) is developed by ${AppInfoConstants.DEVELOPER_NAME} (${AppInfoConstants.DEVELOPER_COUNTRY}). This Privacy Policy explains how the app handles information on your device. This app works completely offline and does not collect, sell, rent, or transmit your personal or business data to any external server."
        ),
        PolicySection(
            heading = "2. Data Stored Locally on Your Device",
            body = "Any details you type into quotations or money receipts—such as seller name, VAT registration number, CR number, phone number, address, client details, item descriptions, prices, payment references, and notes—are saved exclusively in a local database on your device so you can reopen, edit, convert, or print them later. We do not have access to this data."
        ),
        PolicySection(
            heading = "3. No Internet, No Ads, No Tracking",
            body = "Quote Receipt Generator does not request the INTERNET permission. It contains no advertising SDKs, no analytics trackers, no user accounts, no cloud databases, and no hidden background data collection."
        ),
        PolicySection(
            heading = "4. ZATCA QR Code Generation",
            body = "When seller name and VAT registration number are entered, the ZATCA Phase 1 TLV Base64 QR code is generated strictly offline on your device using an embedded library. No invoice details leave your device during QR generation."
        ),
        PolicySection(
            heading = "5. PDF Export, Printing & Sharing",
            body = "When you tap Print / PDF or Share PDF, the file is created temporarily inside the app's private cache directory and passed directly to Android's built-in Print Manager or Share Sheet only at your request. You choose where to save, print, or share the PDF."
        ),
        PolicySection(
            heading = "6. Permissions & Device Backup",
            body = "The app does not request camera, microphone, location, contacts, or storage permissions. Depending on your Android device settings, standard Android Auto Backup may back up your local app database to your own Google account."
        ),
        PolicySection(
            heading = "7. External Website Links",
            body = "The Settings menu includes optional links to the developer website (${AppInfoConstants.WEBSITE_URL}) and the online version of this Privacy Policy (${AppInfoConstants.PRIVACY_POLICY_URL}). These links open in your external web browser only when you tap them. External websites operate under their own privacy policies."
        ),
        PolicySection(
            heading = "8. Data Control & Deletion",
            body = "You control all data stored inside the app. You may delete any saved quotation or receipt inside the Saved tab at any time. Uninstalling the app or clearing app storage permanently removes all locally stored documents."
        ),
        PolicySection(
            heading = "9. Children's Privacy",
            body = "This business utility app does not knowingly collect any personal information from children or anyone else."
        ),
        PolicySection(
            heading = "10. Changes to This Policy",
            body = "Any future updates to this Privacy Policy will be included in app updates and published at ${AppInfoConstants.PRIVACY_POLICY_URL}."
        ),
        PolicySection(
            heading = "11. Developer Contact",
            body = "Developer: ${AppInfoConstants.DEVELOPER_NAME}\nCountry: ${AppInfoConstants.DEVELOPER_COUNTRY}\nWebsite: ${AppInfoConstants.WEBSITE_URL}\nApp Version: ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
        )
    )

    private val bengaliSections = listOf(
        PolicySection(
            heading = "১. পরিচিতি",
            body = "Quote Receipt Generator ($PACKAGE_NAME) অ্যাপটির ডেভেলপার ${AppInfoConstants.DEVELOPER_NAME} (${AppInfoConstants.DEVELOPER_COUNTRY})। এই প্রাইভেসি পলিসিটি ব্যাখ্যা করে অ্যাপটি কীভাবে আপনার ডিভাইসে তথ্য সংরক্ষণ ও ব্যবহার করে। এই অ্যাপটি সম্পূর্ণ অফলাইনে কাজ করে এবং আপনার কোনো ব্যক্তিগত বা ব্যবসায়িক তথ্য কোনো সার্ভারে পাঠায় না।"
        ),
        PolicySection(
            heading = "২. ডিভাইসে স্থানীয় তথ্য সংরক্ষণ",
            body = "কোটেশন বা মানি রিসিটে আপনি যেসব তথ্য লিখেন—যেমন বিক্রেতার নাম, ভ্যাট নম্বর, সিআর নম্বর, ফোন, ঠিকানা, গ্রাহকের তথ্য, পণ্যের বিবরণ, মূল্য, পেমেন্ট রেফারেন্স ও নোট—তা শুধুমাত্র আপনার নিজের ডিভাইসের লোকাল ডাটাবেজে সংরক্ষিত থাকে। আমাদের কাছে এই তথ্যের কোনো অ্যাক্সেস নেই।"
        ),
        PolicySection(
            heading = "৩. ইন্টারনেট, বিজ্ঞাপন ও ট্র্যাকিং নেই",
            body = "এই অ্যাপটি কোনো INTERNET পারমিশন ব্যবহার করে না। এতে কোনো বিজ্ঞাপন (Ads), অ্যানালিটিক্স ট্র্যাকার, লগইন অ্যাকাউন্ট বা ক্লাউড ডাটাবেজ নেই।"
        ),
        PolicySection(
            heading = "৪. ZATCA কিউআর কোড তৈরি",
            body = "বিক্রেতার নাম ও ভ্যাট নম্বর দিলে ZATCA Phase 1 TLV কিউআর কোড সম্পূর্ণ অফলাইনে আপনার ডিভাইসের ভেতরেই তৈরি হয়। এর জন্য কোনো তথ্য বাইরে পাঠানো হয় না।"
        ),
        PolicySection(
            heading = "৫. পিডিএফ প্রিন্ট ও শেয়ার",
            body = "আপনি যখন Print / PDF বা Share বাটনে চাপেন, তখন শুধু আপনার নির্দেশেই পিডিএফ ফাইলটি অ্যাপের অস্থায়ী ক্যাশে তৈরি হয়ে Android-এর নিজস্ব প্রিন্ট বা শেয়ার মেনুতে যায়। ফাইলটি কোথায় সংরক্ষণ বা পাঠাবেন তা সম্পূর্ণ আপনি নিজে নির্ধারণ করেন।"
        ),
        PolicySection(
            heading = "৬. পারমিশন ও ব্যাকআপ",
            body = "অ্যাপটি ক্যামেরা, লোকেশন, মাইক্রোফোন, কন্টাক্ট বা স্টোরেজ পারমিশন চায় না। আপনার ফোনের Android Auto Backup চালু থাকলে লোকাল ডাটা আপনার নিজস্ব Google অ্যাকাউন্টে সিস্টেম কর্তৃক ব্যাকআপ হতে পারে।"
        ),
        PolicySection(
            heading = "৭. বাহ্যিক ওয়েবসাইট লিঙ্ক",
            body = "সেটিংস অংশে ডেভেলপারের ওয়েবসাইট (${AppInfoConstants.WEBSITE_URL}) এবং অনলাইন প্রাইভেসি পলিসির লিঙ্ক (${AppInfoConstants.PRIVACY_POLICY_URL}) দেওয়া আছে। আপনি নিজে ক্লিক করলেই কেবল এগুলো আপনার ব্রাউজারে খুলবে।"
        ),
        PolicySection(
            heading = "৮. তথ্য মুছে ফেলার অধিকার",
            body = "সংরক্ষিত ট্যাব থেকে আপনি যেকোনো সময় যেকোনো কোটেশন বা রিসিট মুছে ফেলতে পারবেন। অ্যাপটি আনইনস্টল করলে বা অ্যাপ ডাটা ক্লিয়ার করলে সব স্থানীয় তথ্য স্থায়ীভাবে মুছে যাবে।"
        ),
        PolicySection(
            heading = "৯. শিশুদের গোপনীয়তা",
            body = "এই অ্যাপটি কোনো শিশু বা ব্যবহারকারীর কাছ থেকে জেনেশুনে কোনো ব্যক্তিগত তথ্য সংগ্রহ করে না।"
        ),
        PolicySection(
            heading = "১০. নীতিমালায় পরিবর্তন",
            body = "ভবিষ্যতে এই নীতিমালায় কোনো পরিবর্তন হলে অ্যাপ আপডেটের মাধ্যমে এবং ${AppInfoConstants.PRIVACY_POLICY_URL} ঠিকানায় তা প্রকাশ করা হবে।"
        ),
        PolicySection(
            heading = "১১. ডেভেলপার যোগাযোগ",
            body = "ডেভেলপার: ${AppInfoConstants.DEVELOPER_NAME}\nদেশ: ${AppInfoConstants.DEVELOPER_COUNTRY}\nওয়েবসাইট: ${AppInfoConstants.WEBSITE_URL}\nভার্সন: ${BuildConfig.VERSION_NAME} (বিল্ড ${BuildConfig.VERSION_CODE})"
        )
    )

    private val arabicSections = listOf(
        PolicySection(
            heading = "1. نظرة عامة",
            body = "تم تطوير تطبيق Quote Receipt Generator ($PACKAGE_NAME) بواسطة ${AppInfoConstants.DEVELOPER_NAME} (${AppInfoConstants.DEVELOPER_COUNTRY}). يوضح هذا المستند كيفية تعامل التطبيق مع البيانات. يعمل التطبيق بشكل كامل دون اتصال بالإنترنت ولا يجمع أو يبيع أو يرسل بياناتك إلى أي خادم خارجي."
        ),
        PolicySection(
            heading = "2. البيانات المخزنة محلياً",
            body = "جميع البيانات التي تدخلها في عروض الأسعار أو سندات القبض—مثل اسم البائع، الرقم الضريبي، السجل التجاري، رقم الهاتف، العنوان، بيانات العميل، البنود، الأسعار، ومراجع الدفع—تحفظ حصرياً داخل قاعدة بيانات محلية على جهازك فقط. لا يمكننا الوصول إلى هذه البيانات."
        ),
        PolicySection(
            heading = "3. بدون إنترنت أو إعلانات أو تتبع",
            body = "لا يطلب التطبيق إذن الإنترنت (INTERNET). كما لا يحتوي على أي إعلانات، أو أدوات تتبع وتحليل، أو حسابات مستخدمين، أو قواعد بيانات سحابية."
        ),
        PolicySection(
            heading = "4. إنشاء رمز ZATCA QR",
            body = "عند إدخال اسم البائع والرقم الضريبي، يتم إنشاء رمز ZATCA المرحلة الأولى (TLV Base64) محلياً بالكامل داخل جهازك دون إرسال أي بيانات خارج الهاتف."
        ),
        PolicySection(
            heading = "5. تصدير وطباعة ومشاركة PDF",
            body = "عند الضغط على طباعة أو مشاركة PDF، يتم إنشاء الملف مؤقتاً داخل الذاكرة المؤقتة الخاصة بالتطبيق وتمريره إلى نظام الطباعة أو المشاركة في أندرويد بناءً على طلبك فقط."
        ),
        PolicySection(
            heading = "6. الأذونات والنسخ الاحتياطي",
            body = "لا يطلب التطبيق أذونات الكاميرا أو الموقع أو الميكروفون أو جهات الاتصال أو التخزين. وفقاً لإعدادات جهازك، قد يقوم النسخ الاحتياطي التلقائي في أندرويد بحفظ البيانات المحلية في حسابك الخاص."
        ),
        PolicySection(
            heading = "7. الروابط الخارجية",
            body = "تتضمن الإعدادات روابط اختيارية لموقع المطور (${AppInfoConstants.WEBSITE_URL}) والنسخة الإلكترونية من سياسة الخصوصية (${AppInfoConstants.PRIVACY_POLICY_URL}) وتفتح فقط عند الضغط عليها في المتصفح الخارجي."
        ),
        PolicySection(
            heading = "8. التحكم في البيانات وحذفها",
            body = "يمكنك حذف أي مستند محفوظ من قسم المحفوظات في أي وقت. يؤدي حذف بيانات التطبيق أو إلغاء تثبيته إلى إزالة جميع البيانات المحلية نهائياً."
        ),
        PolicySection(
            heading = "9. خصوصية الأطفال",
            body = "لا يجمع هذا التطبيق أي معلومات شخصية عن الأطفال أو أي مستخدمين آخرين."
        ),
        PolicySection(
            heading = "10. التعديلات على السياسة",
            body = "سيتم نشر أي تحديثات مستقبلية لهذه السياسة ضمن تحديثات التطبيق وعلى الرابط ${AppInfoConstants.PRIVACY_POLICY_URL}."
        ),
        PolicySection(
            heading = "11. معلومات المطور",
            body = "المطور: ${AppInfoConstants.DEVELOPER_NAME}\nالدولة: ${AppInfoConstants.DEVELOPER_COUNTRY}\nالموقع الإلكتروني: ${AppInfoConstants.WEBSITE_URL}\nالإصدار: ${BuildConfig.VERSION_NAME} (البناء ${BuildConfig.VERSION_CODE})"
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflinePrivacyPolicySheet(
    language: DocumentLanguage,
    onDismiss: () -> Unit,
    onLinkError: (String) -> Unit
) {
    val context = LocalContext.current
    val s = LocalizedStrings.of(language)
    val font = fontFamilyFor(language)
    val layoutDir = if (language == DocumentLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    val sections = remember(language) { OfflinePolicyContent.sectionsFor(language) }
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
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 20.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ReceiptContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = s.offlinePrivacyLabel,
                            tint = ReceiptEmerald,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.offlinePrivacyLabel,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = font,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                        )
                        Text(
                            text = OfflinePolicyContent.subtitleFor(language),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = font,
                                color = ReceiptEmerald,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = HairlineRule)

                // Scrollable Policy Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Quick Trust Summary Pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ArchivalCanvas,
                        border = BorderStroke(1.dp, ReceiptBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when (language) {
                                DocumentLanguage.ENGLISH -> "Package: ${OfflinePolicyContent.PACKAGE_NAME}  •  v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
                                DocumentLanguage.BENGALI -> "প্যাকেজ: ${OfflinePolicyContent.PACKAGE_NAME}  •  v${BuildConfig.VERSION_NAME} (বিল্ড ${BuildConfig.VERSION_CODE})"
                                DocumentLanguage.ARABIC -> "الحزمة: ${OfflinePolicyContent.PACKAGE_NAME}  •  v${BuildConfig.VERSION_NAME} (البناء ${BuildConfig.VERSION_CODE})"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = InkSlate,
                                fontSize = 10.5.sp,
                                textDirection = TextDirection.Ltr
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }

                    sections.forEach { section ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = font,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkBlack
                                )
                            )
                            Text(
                                text = section.body,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = font,
                                    color = InkSlate,
                                    lineHeight = 20.sp,
                                    textDirection = TextDirection.Content
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = HairlineRule)
                Spacer(Modifier.height(12.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            openExternalUrl(context, AppInfoConstants.PRIVACY_POLICY_URL) {
                                onLinkError(s.openLinkErrorToast)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HairlineStrong),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = QuotationContainer,
                            contentColor = QuotationAccent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("offline_policy_open_online_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = s.openOnlinePolicyBtn,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.openOnlinePolicyBtn,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = font,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = InkBlack,
                            contentColor = PaperWhite
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("offline_policy_close_btn")
                    ) {
                        Text(
                            text = s.closeBtn,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = font,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
