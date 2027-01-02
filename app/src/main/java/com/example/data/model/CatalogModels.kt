package com.example.data.model

import java.util.UUID

enum class ProductCategory(
    val titleEn: String,
    val titleBn: String,
    val titleAr: String,
    val defaultUnit: String = "Pcs"
) {
    CAMERA_IP("Camera (IP)", "ক্যামেরা (আইপি)", "كاميرا IP", "Pcs"),
    CAMERA_ANALOG("Camera (Analog)", "ক্যামেরা (আদি)", "كاميرا عادي", "Pcs"),
    NVR("NVR", "এনভিআর", "إن في آر", "Pcs"),
    DVR("DVR", "ডিভিআর", "دي في آر", "Pcs"),
    STORAGE("HDD / Storage", "হার্ডডিস্ক / স্টোরেজ", "قرص تخزين", "Pcs"),
    CABLE("Cable", "ক্যাবল", "كيبل", "Roll"),
    POWER("Power / UPS", "পাওয়ার / ইউপিএস", "طاقة / محول", "Pcs"),
    NETWORK("Switch / Network", "সুইচ / নেটওয়ার্ক", "سويتش / شبكة", "Pcs"),
    ACCESSORIES("Accessories", "এক্সেসরিজ", "ملحقات", "Pcs"),
    OTHER("Other", "অন্যান্য", "أخرى", "Pcs");

    fun label(language: DocumentLanguage): String = when (language) {
        DocumentLanguage.ENGLISH -> titleEn
        DocumentLanguage.BENGALI -> titleBn
        DocumentLanguage.ARABIC -> titleAr
    }

    companion object {
        fun fromKey(key: String): ProductCategory? {
            return entries.firstOrNull { it.name.equals(key.trim(), ignoreCase = true) }
        }

        fun displayLabel(categoryKey: String, language: DocumentLanguage): String {
            val trimmed = categoryKey.trim()
            if (trimmed.equals("CAMERA", ignoreCase = true)) {
                return when (language) {
                    DocumentLanguage.ENGLISH -> "Camera"
                    DocumentLanguage.BENGALI -> "ক্যামেরা"
                    DocumentLanguage.ARABIC -> "كاميرا"
                }
            }
            return fromKey(trimmed)?.label(language) ?: trimmed
        }
    }
}

data class CatalogProduct(
    val id: String = UUID.randomUUID().toString(),
    val categoryKey: String = ProductCategory.CAMERA_IP.name,
    val modelName: String = "",
    val serialNumber: String = "",
    val unit: String = "Pcs",
    val defaultPriceText: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun displayDescription(): String {
        val model = modelName.trim()
        val serial = serialNumber.trim()
        return when {
            model.isNotEmpty() && serial.isNotEmpty() -> "$model (S/N: $serial)"
            model.isNotEmpty() -> model
            else -> serial
        }
    }

    fun categoryLabel(language: DocumentLanguage): String {
        return ProductCategory.displayLabel(categoryKey, language)
    }

    fun normalizedKey(): String {
        val preset = ProductCategory.fromKey(categoryKey)
        return preset?.name ?: categoryKey.trim()
    }
}
