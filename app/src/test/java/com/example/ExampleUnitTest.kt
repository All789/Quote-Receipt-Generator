package com.example

import com.example.data.model.DiscountType
import com.example.data.model.DocumentRecord
import com.example.data.model.LineItem
import com.example.data.model.VatMode
import com.example.domain.AmountInWords
import com.example.domain.VatCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class ExampleUnitTest {

    @Test
    fun vatExclusive_15Percent_addsCorrectly() {
        val doc = DocumentRecord(
            items = listOf(LineItem(description = "Service", quantityText = "2", unitPriceText = "500")),
            vatMode = VatMode.EXCLUSIVE,
            vatRatePercent = 15.0
        )
        val totals = VatCalculator.calculate(doc)
        assertEquals(BigDecimal("1000.00"), totals.taxableSubtotal)
        assertEquals(BigDecimal("150.00"), totals.vatAmount)
        assertEquals(BigDecimal("1150.00"), totals.grandTotal)
    }

    @Test
    fun vatInclusive_15Percent_extractsCorrectly() {
        val doc = DocumentRecord(
            items = listOf(LineItem(description = "Product", quantityText = "1", unitPriceText = "1150")),
            vatMode = VatMode.INCLUSIVE,
            vatRatePercent = 15.0
        )
        val totals = VatCalculator.calculate(doc)
        assertEquals(BigDecimal("1000.00"), totals.taxableSubtotal)
        assertEquals(BigDecimal("150.00"), totals.vatAmount)
        assertEquals(BigDecimal("1150.00"), totals.grandTotal)
    }

    @Test
    fun percentDiscount_and_bengaliDigits_workCorrectly() {
        val doc = DocumentRecord(
            items = listOf(LineItem(description = "Item", quantityText = "১", unitPriceText = "১০০০")),
            vatMode = VatMode.EXCLUSIVE,
            vatRatePercent = 15.0,
            discountType = DiscountType.PERCENT,
            discountText = "10"
        )
        val totals = VatCalculator.calculate(doc)
        assertEquals(BigDecimal("100.00"), totals.discountAmount)
        assertEquals(BigDecimal("900.00"), totals.taxableSubtotal)
        assertEquals(BigDecimal("135.00"), totals.vatAmount)
        assertEquals(BigDecimal("1035.00"), totals.grandTotal)
    }

    @Test
    fun amountInWords_englishAndBengali_withHalalas() {
        assertEquals(
            "One Thousand One Hundred Fifty Saudi Riyals and Twenty Five Halalas Only",
            AmountInWords.toEnglishSar(BigDecimal("1150.25"))
        )
        assertEquals(
            "এক হাজার এক শত পঞ্চাশ সৌদি রিয়াল এবং পঁচিশ হালালা মাত্র",
            AmountInWords.toBengaliSar(BigDecimal("1150.25"))
        )
        assertEquals(
            "One Saudi Riyal Only",
            AmountInWords.toEnglishSar(BigDecimal("1.00"))
        )
        assertEquals(
            "فقط ألف ومائة وخمسون ريالاً سعودياً وخمس وعشرون هللة لا غير",
            AmountInWords.toArabicSar(BigDecimal("1150.25"))
        )
        assertEquals(
            "فقط ريال سعودي واحد لا غير",
            AmountInWords.toArabicSar(BigDecimal("1.00"))
        )
    }

    @Test
    fun bidiHelper_detectsMixedArabicAndIsolatesLtr() {
        assertEquals(true, com.example.domain.BidiHelper.containsArabic("AC Maintenance صيانة تكييف"))
        assertEquals(false, com.example.domain.BidiHelper.containsArabic("AC Maintenance 2 Ton"))
        assertEquals(true, com.example.domain.BidiHelper.containsBengali("পণ্য সেবা"))
        val isolated = com.example.domain.BidiHelper.isolateLtr("SAR 1,150.00")
        assertEquals('\u2066', isolated.first())
        assertEquals('\u2069', isolated.last())
    }

    @Test
    fun catalogProduct_formatsDescriptionAndCategoryLabels() {
        val camIp = com.example.data.model.CatalogProduct(
            categoryKey = com.example.data.model.ProductCategory.CAMERA_IP.name,
            modelName = "DS-2CD2143G2-I",
            serialNumber = "SN-849201"
        )
        assertEquals("DS-2CD2143G2-I (S/N: SN-849201)", camIp.displayDescription())
        assertEquals("Camera (IP)", camIp.categoryLabel(com.example.data.model.DocumentLanguage.ENGLISH))
        assertEquals("ক্যামেরা (আইপি)", camIp.categoryLabel(com.example.data.model.DocumentLanguage.BENGALI))
        assertEquals("كاميرا IP", camIp.categoryLabel(com.example.data.model.DocumentLanguage.ARABIC))

        val camAdi = com.example.data.model.CatalogProduct(
            categoryKey = com.example.data.model.ProductCategory.CAMERA_ANALOG.name,
            modelName = "DS-2CE56D0T-IRPF",
            serialNumber = "SN-220011"
        )
        assertEquals("Camera (Analog)", camAdi.categoryLabel(com.example.data.model.DocumentLanguage.ENGLISH))
        assertEquals("ক্যামেরা (আদি)", camAdi.categoryLabel(com.example.data.model.DocumentLanguage.BENGALI))
        assertEquals("كاميرا عادي", camAdi.categoryLabel(com.example.data.model.DocumentLanguage.ARABIC))

        val nvr = com.example.data.model.CatalogProduct(
            categoryKey = com.example.data.model.ProductCategory.NVR.name,
            modelName = "DS-7616NI-Q2",
            serialNumber = ""
        )
        assertEquals("DS-7616NI-Q2", nvr.displayDescription())

        val custom = com.example.data.model.CatalogProduct(
            categoryKey = "Intercom",
            modelName = "VTH2421FW-P"
        )
        assertEquals("Intercom", custom.categoryLabel(com.example.data.model.DocumentLanguage.ENGLISH))
    }
}
