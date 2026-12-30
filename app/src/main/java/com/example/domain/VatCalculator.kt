package com.example.domain

import com.example.data.model.CalculatedLine
import com.example.data.model.DiscountType
import com.example.data.model.DocumentRecord
import com.example.data.model.DocumentTotals
import com.example.data.model.VatMode
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object VatCalculator {
    private val HUNDRED = BigDecimal("100")
    private val ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)

    private val moneyFormatter: DecimalFormat
        get() = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))

    private val qtyFormatter: DecimalFormat
        get() = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US))

    fun parseDecimal(raw: String): BigDecimal {
        val cleaned = raw
            .replace(",", "")
            .replace(" ", "")
            .replace("SAR", "", ignoreCase = true)
            .toEnglishDigits()
            .trim()
        if (cleaned.isEmpty() || cleaned == ".") return BigDecimal.ZERO
        return try {
            val value = BigDecimal(cleaned)
            if (value < BigDecimal.ZERO) BigDecimal.ZERO else value
        } catch (_: NumberFormatException) {
            BigDecimal.ZERO
        }
    }

    private fun String.toEnglishDigits(): String {
        val builder = StringBuilder(length)
        for (ch in this) {
            val mapped = when (ch) {
                '০' -> '0'; '১' -> '1'; '২' -> '2'; '৩' -> '3'; '৪' -> '4'
                '৫' -> '5'; '৬' -> '6'; '৭' -> '7'; '৮' -> '8'; '৯' -> '9'
                '٠' -> '0'; '١' -> '1'; '٢' -> '2'; '٣' -> '3'; '٤' -> '4'
                '٥' -> '5'; '٦' -> '6'; '٧' -> '7'; '٨' -> '8'; '٩' -> '9'
                else -> ch
            }
            builder.append(mapped)
        }
        return builder.toString()
    }

    fun calculate(doc: DocumentRecord): DocumentTotals {
        val rateDecimal = BigDecimal.valueOf(doc.vatRatePercent.coerceIn(0.0, 100.0))
            .divide(HUNDRED, 6, RoundingMode.HALF_UP)
        val divisor = BigDecimal.ONE.add(rateDecimal)

        var rawItemsSum = BigDecimal.ZERO
        val rawLineAmounts = doc.items.mapIndexed { idx, item ->
            val qty = parseDecimal(item.quantityText)
            val price = parseDecimal(item.unitPriceText)
            val enteredTotal = qty.multiply(price).setScale(2, RoundingMode.HALF_UP)
            rawItemsSum = rawItemsSum.add(enteredTotal)
            Triple(idx + 1, item, enteredTotal)
        }

        val discountInput = parseDecimal(doc.discountText)
        val discountAmount = when (doc.discountType) {
            DiscountType.FIXED_SAR -> discountInput.min(rawItemsSum).setScale(2, RoundingMode.HALF_UP)
            DiscountType.PERCENT -> {
                val pct = discountInput.min(HUNDRED)
                rawItemsSum.multiply(pct).divide(HUNDRED, 2, RoundingMode.HALF_UP)
            }
        }

        val baseAfterDiscount = rawItemsSum.subtract(discountAmount).max(BigDecimal.ZERO)
            .setScale(2, RoundingMode.HALF_UP)

        val calculatedLines = rawLineAmounts.map { (lineNo, item, enteredLineTotal) ->
            val qty = parseDecimal(item.quantityText)
            val unitPrice = parseDecimal(item.unitPriceText)
            when (doc.vatMode) {
                VatMode.EXCLUSIVE -> {
                    val net = enteredLineTotal
                    val vat = net.multiply(rateDecimal).setScale(2, RoundingMode.HALF_UP)
                    val gross = net.add(vat).setScale(2, RoundingMode.HALF_UP)
                    CalculatedLine(
                        id = item.id,
                        index = lineNo,
                        description = item.description,
                        unit = item.unit,
                        quantity = qty,
                        enteredUnitPrice = unitPrice,
                        lineNetBeforeVat = net,
                        lineVatAmount = vat,
                        lineGrossTotal = gross
                    )
                }

                VatMode.INCLUSIVE -> {
                    val gross = enteredLineTotal
                    val net = if (rateDecimal.compareTo(BigDecimal.ZERO) == 0) {
                        gross
                    } else {
                        gross.divide(divisor, 2, RoundingMode.HALF_UP)
                    }
                    val vat = gross.subtract(net).setScale(2, RoundingMode.HALF_UP)
                    CalculatedLine(
                        id = item.id,
                        index = lineNo,
                        description = item.description,
                        unit = item.unit,
                        quantity = qty,
                        enteredUnitPrice = unitPrice,
                        lineNetBeforeVat = net,
                        lineVatAmount = vat,
                        lineGrossTotal = gross
                    )
                }
            }
        }

        val taxableSubtotal: BigDecimal
        val vatAmount: BigDecimal
        val grandTotal: BigDecimal

        when (doc.vatMode) {
            VatMode.EXCLUSIVE -> {
                taxableSubtotal = baseAfterDiscount
                vatAmount = taxableSubtotal.multiply(rateDecimal).setScale(2, RoundingMode.HALF_UP)
                grandTotal = taxableSubtotal.add(vatAmount).setScale(2, RoundingMode.HALF_UP)
            }

            VatMode.INCLUSIVE -> {
                grandTotal = baseAfterDiscount
                taxableSubtotal = if (rateDecimal.compareTo(BigDecimal.ZERO) == 0) {
                    grandTotal
                } else {
                    grandTotal.divide(divisor, 2, RoundingMode.HALF_UP)
                }
                vatAmount = grandTotal.subtract(taxableSubtotal).setScale(2, RoundingMode.HALF_UP)
            }
        }

        return DocumentTotals(
            lines = calculatedLines,
            itemsEnteredSubtotal = rawItemsSum.setScale(2, RoundingMode.HALF_UP),
            discountAmount = discountAmount,
            taxableSubtotal = if (taxableSubtotal.compareTo(BigDecimal.ZERO) == 0) ZERO else taxableSubtotal,
            vatAmount = if (vatAmount.compareTo(BigDecimal.ZERO) == 0) ZERO else vatAmount,
            grandTotal = if (grandTotal.compareTo(BigDecimal.ZERO) == 0) ZERO else grandTotal,
            amountInWordsEn = AmountInWords.toEnglishSar(grandTotal),
            amountInWordsBn = AmountInWords.toBengaliSar(grandTotal),
            amountInWordsAr = AmountInWords.toArabicSar(grandTotal)
        )
    }

    fun formatSar(amount: BigDecimal, includeSymbol: Boolean = true): String {
        val formatted = moneyFormatter.format(amount.setScale(2, RoundingMode.HALF_UP))
        return if (includeSymbol) "SAR $formatted" else formatted
    }

    fun formatPlainDecimal(amount: BigDecimal): String {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString()
    }

    fun formatQty(qty: BigDecimal): String {
        return qtyFormatter.format(qty)
    }
}
