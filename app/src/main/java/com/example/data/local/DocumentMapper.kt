package com.example.data.local

import com.example.data.model.DiscountType
import com.example.data.model.DocumentLanguage
import com.example.data.model.DocumentRecord
import com.example.data.model.DocumentType
import com.example.data.model.LineItem
import com.example.data.model.PaymentMethod
import com.example.data.model.VatMode
import com.example.domain.VatCalculator
import org.json.JSONArray
import org.json.JSONObject

object DocumentMapper {

    fun toEntity(record: DocumentRecord): DocumentEntity {
        val totals = VatCalculator.calculate(record)
        return DocumentEntity(
            id = record.id,
            type = record.type.name,
            documentNumber = record.documentNumber,
            linkedQuotationNumber = record.linkedQuotationNumber,
            issueDate = record.issueDate,
            validUntilOrPaymentDate = record.validUntilOrPaymentDate,
            issueTimestampIso = record.issueTimestampIso,
            sellerName = record.sellerName,
            sellerVatNumber = record.sellerVatNumber,
            sellerCrNumber = record.sellerCrNumber,
            sellerAddress = record.sellerAddress,
            sellerPhone = record.sellerPhone,
            clientName = record.clientName,
            clientVatNumber = record.clientVatNumber,
            clientAddress = record.clientAddress,
            clientPhone = record.clientPhone,
            itemsJson = encodeItems(record.items),
            vatMode = record.vatMode.name,
            vatRatePercent = record.vatRatePercent,
            discountType = record.discountType.name,
            discountText = record.discountText,
            paymentMethod = record.paymentMethod.name,
            paymentReference = record.paymentReference,
            notes = record.notes,
            language = record.language.name,
            showZatcaQr = record.showZatcaQr,
            qrPlaceholderWhenEmpty = record.qrPlaceholderWhenEmpty,
            showSignatureLines = record.showSignatureLines,
            grandTotalSar = VatCalculator.formatPlainDecimal(totals.grandTotal),
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    fun toRecord(entity: DocumentEntity): DocumentRecord {
        return DocumentRecord(
            id = entity.id,
            type = safeEnum(entity.type, DocumentType.QUOTATION),
            documentNumber = entity.documentNumber,
            linkedQuotationNumber = entity.linkedQuotationNumber,
            issueDate = entity.issueDate,
            validUntilOrPaymentDate = entity.validUntilOrPaymentDate,
            issueTimestampIso = entity.issueTimestampIso,
            sellerName = entity.sellerName,
            sellerVatNumber = entity.sellerVatNumber,
            sellerCrNumber = entity.sellerCrNumber,
            sellerAddress = entity.sellerAddress,
            sellerPhone = entity.sellerPhone,
            clientName = entity.clientName,
            clientVatNumber = entity.clientVatNumber,
            clientAddress = entity.clientAddress,
            clientPhone = entity.clientPhone,
            items = decodeItems(entity.itemsJson),
            vatMode = safeEnum(entity.vatMode, VatMode.EXCLUSIVE),
            vatRatePercent = entity.vatRatePercent,
            discountType = safeEnum(entity.discountType, DiscountType.FIXED_SAR),
            discountText = entity.discountText,
            paymentMethod = safeEnum(entity.paymentMethod, PaymentMethod.MADA),
            paymentReference = entity.paymentReference,
            notes = entity.notes,
            language = safeEnum(entity.language, DocumentLanguage.ENGLISH),
            showZatcaQr = entity.showZatcaQr,
            qrPlaceholderWhenEmpty = entity.qrPlaceholderWhenEmpty,
            showSignatureLines = entity.showSignatureLines,
            updatedAtMillis = entity.updatedAtMillis
        )
    }

    private fun encodeItems(items: List<LineItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
                .put("id", item.id)
                .put("description", item.description)
                .put("unit", item.unit)
                .put("quantityText", item.quantityText)
                .put("unitPriceText", item.unitPriceText)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeItems(raw: String): List<LineItem> {
        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<LineItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    LineItem(
                        id = obj.optString("id"),
                        description = obj.optString("description"),
                        unit = obj.optString("unit", "Pcs"),
                        quantityText = obj.optString("quantityText", "1"),
                        unitPriceText = obj.optString("unitPriceText", "")
                    )
                )
            }
            if (result.isEmpty()) listOf(LineItem()) else result
        } catch (_: Exception) {
            listOf(LineItem())
        }
    }

    private inline fun <reified T : Enum<T>> safeEnum(value: String, fallback: T): T {
        return try {
            enumValueOf<T>(value)
        } catch (_: Exception) {
            fallback
        }
    }
}
