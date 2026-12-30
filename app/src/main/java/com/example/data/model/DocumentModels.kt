package com.example.data.model

import java.math.BigDecimal
import java.util.UUID

enum class DocumentType(
    val code: String,
    val titleEn: String,
    val titleBn: String,
    val titleAr: String
) {
    QUOTATION("QT", "QUOTATION", "কোটেশন", "عرض سعر"),
    MONEY_RECEIPT("MR", "MONEY RECEIPT", "মানি রিসিট", "سند قبض")
}

enum class VatMode {
    EXCLUSIVE,
    INCLUSIVE
}

enum class DiscountType(val symbol: String) {
    FIXED_SAR("SAR"),
    PERCENT("%")
}

enum class PaymentMethod(
    val titleEn: String,
    val titleBn: String,
    val titleAr: String
) {
    MADA("Mada", "মাদা", "مدى"),
    BANK_TRANSFER("Bank Transfer", "ব্যাংক ট্রান্সফার", "تحويل بنكي"),
    CASH("Cash", "নগদ", "نقداً"),
    STC_PAY("STC Pay", "এসটিসি পে", "إس تي سي باي"),
    APPLE_PAY("Apple Pay", "অ্যাপল পে", "آبل باي"),
    CREDIT_CARD("Credit Card", "ক্রেডিট কার্ড", "بطاقة ائتمان")
}

enum class DocumentLanguage(val label: String, val isRtl: Boolean) {
    ENGLISH("English", false),
    BENGALI("বাংলা", false),
    ARABIC("العربية", true)
}

data class LineItem(
    val id: String = UUID.randomUUID().toString(),
    val description: String = "",
    val unit: String = "Pcs",
    val quantityText: String = "1",
    val unitPriceText: String = ""
)

data class DocumentRecord(
    val id: String = UUID.randomUUID().toString(),
    val type: DocumentType = DocumentType.QUOTATION,
    val documentNumber: String = "",
    val linkedQuotationNumber: String = "",
    val issueDate: String = "",
    val validUntilOrPaymentDate: String = "",
    val issueTimestampIso: String = "",
    // Intentionally blank by default — no brand name
    val sellerName: String = "",
    val sellerVatNumber: String = "",
    val sellerCrNumber: String = "",
    val sellerAddress: String = "",
    val sellerPhone: String = "",
    // Client fields
    val clientName: String = "",
    val clientVatNumber: String = "",
    val clientAddress: String = "",
    val clientPhone: String = "",
    // Line items & pricing
    val items: List<LineItem> = listOf(LineItem()),
    val vatMode: VatMode = VatMode.EXCLUSIVE,
    val vatRatePercent: Double = 15.0,
    val discountType: DiscountType = DiscountType.FIXED_SAR,
    val discountText: String = "",
    // Receipt payment info
    val paymentMethod: PaymentMethod = PaymentMethod.MADA,
    val paymentReference: String = "",
    val notes: String = "",
    // Strict single-language mode (never mixes languages)
    val language: DocumentLanguage = DocumentLanguage.ENGLISH,
    val showZatcaQr: Boolean = true,
    val qrPlaceholderWhenEmpty: Boolean = true,
    val showSignatureLines: Boolean = true,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class CalculatedLine(
    val id: String,
    val index: Int,
    val description: String,
    val unit: String,
    val quantity: BigDecimal,
    val enteredUnitPrice: BigDecimal,
    val lineNetBeforeVat: BigDecimal,
    val lineVatAmount: BigDecimal,
    val lineGrossTotal: BigDecimal
)

data class DocumentTotals(
    val lines: List<CalculatedLine>,
    val itemsEnteredSubtotal: BigDecimal,
    val discountAmount: BigDecimal,
    val taxableSubtotal: BigDecimal,
    val vatAmount: BigDecimal,
    val grandTotal: BigDecimal,
    val amountInWordsEn: String,
    val amountInWordsBn: String,
    val amountInWordsAr: String
)

data class ZatcaTlvEntry(
    val tag: Int,
    val label: String,
    val value: String,
    val byteLength: Int
)

data class ZatcaTlvData(
    val entries: List<ZatcaTlvEntry>,
    val base64Payload: String,
    val isCompleteForLiveQr: Boolean
)
