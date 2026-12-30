package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey val id: String,
    val type: String,
    val documentNumber: String,
    val linkedQuotationNumber: String,
    val issueDate: String,
    val validUntilOrPaymentDate: String,
    val issueTimestampIso: String,
    val sellerName: String,
    val sellerVatNumber: String,
    val sellerCrNumber: String,
    val sellerAddress: String,
    val sellerPhone: String,
    val clientName: String,
    val clientVatNumber: String,
    val clientAddress: String,
    val clientPhone: String,
    val itemsJson: String,
    val vatMode: String,
    val vatRatePercent: Double,
    val discountType: String,
    val discountText: String,
    val paymentMethod: String,
    val paymentReference: String,
    val notes: String,
    val language: String,
    val showZatcaQr: Boolean,
    val qrPlaceholderWhenEmpty: Boolean,
    val showSignatureLines: Boolean,
    val grandTotalSar: String,
    val updatedAtMillis: Long
)
