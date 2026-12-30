package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode

object AmountInWords {

    private val enUnits = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )

    private val enTens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    private val bnZeroTo99 = arrayOf(
        "শূন্য", "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়",
        "দশ", "এগারো", "বারো", "তেরো", "চৌদ্দ", "পনেরো", "ষোল", "সতেরো", "আঠারো", "উনিশ",
        "বিশ", "একুশ", "বাইশ", "তেইশ", "চব্বিশ", "পঁচিশ", "ছাব্বিশ", "সাতাশ", "আটাশ", "ঊনত্রিশ",
        "ত্রিশ", "একত্রিশ", "বত্রিশ", "তেত্রিশ", "চৌত্রিশ", "পঁয়ত্রিশ", "ছত্রিশ", "সাঁইত্রিশ", "আটত্রিশ", "ঊনচল্লিশ",
        "চল্লিশ", "একচল্লিশ", "বিয়াল্লিশ", "তেতাল্লিশ", "চুয়াল্লিশ", "পঁয়তাল্লিশ", "ছেচল্লিশ", "সাতচল্লিশ", "আটচল্লিশ", "ঊনপঞ্চাশ",
        "পঞ্চাশ", "একান্ন", "বায়ান্ন", "তিপ্পান্ন", "চুয়ান্ন", "পঞ্চান্ন", "ছাপ্পান্ন", "সাতান্ন", "আটান্ন", "ঊনষাট",
        "ষাট", "একষট্টি", "বাষট্টি", "তেষট্টি", "চৌষট্টি", "পঁয়ষট্টি", "ছেষট্টি", "সাতষট্টি", "আটষট্টি", "ঊনসত্তর",
        "সত্তর", "একাত্তর", "বাহাত্তর", "তিয়াত্তর", "চুয়াত্তর", "পঁচাত্তর", "ছিয়াত্তর", "সাতাত্তর", "আটাত্তর", "ঊনআশি",
        "আশি", "একাশি", "বিরাশি", "তিরাশি", "চুরাশি", "পঁচাশি", "ছিয়াশি", "সাতাশি", "আটাশি", "ঊননব্বই",
        "নব্বই", "একানব্বই", "বিরানব্বই", "তিরানব্বই", "চুরানব্বই", "পঁচানব্বই", "ছিয়ানব্বই", "সাতানব্বই", "আটানব্বই", "নিরানব্বই"
    )

    private val arOnes = arrayOf(
        "", "واحد", "اثنان", "ثلاثة", "أربعة", "خمسة", "ستة", "سبعة", "ثمانية", "تسعة",
        "عشرة", "أحد عشر", "اثنا عشر", "ثلاثة عشر", "أربعة عشر", "خمسة عشر", "ستة عشر",
        "سبعة عشر", "ثمانية عشر", "تسعة عشر"
    )

    private val arTens = arrayOf(
        "", "", "عشرون", "ثلاثون", "أربعون", "خمسون", "ستون", "سبعون", "ثمانون", "تسعون"
    )

    private val arHundreds = arrayOf(
        "", "مائة", "مائتان", "ثلاثمائة", "أربعمائة", "خمسمائة",
        "ستمائة", "سبعمائة", "ثمانمائة", "تسعمائة"
    )

    fun toEnglishSar(amount: BigDecimal): String {
        val scaled = amount.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP)
        val riyals = scaled.toLong()
        val halalas = scaled.remainder(BigDecimal.ONE).multiply(BigDecimal(100)).toInt()

        val riyalWords = if (riyals == 0L) "Zero" else convertEn(riyals)
        val riyalUnit = if (riyals == 1L) "Saudi Riyal" else "Saudi Riyals"

        return if (halalas == 0) {
            "$riyalWords $riyalUnit Only"
        } else {
            val halalaWords = convertEn(halalas.toLong())
            val halalaUnit = if (halalas == 1) "Halala" else "Halalas"
            "$riyalWords $riyalUnit and $halalaWords $halalaUnit Only"
        }
    }

    fun toBengaliSar(amount: BigDecimal): String {
        val scaled = amount.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP)
        val riyals = scaled.toLong()
        val halalas = scaled.remainder(BigDecimal.ONE).multiply(BigDecimal(100)).toInt()

        val riyalWords = if (riyals == 0L) "শূন্য" else convertBn(riyals)
        return if (halalas == 0) {
            "$riyalWords সৌদি রিয়াল মাত্র"
        } else {
            val halalaWords = bnZeroTo99[halalas.coerceIn(0, 99)]
            "$riyalWords সৌদি রিয়াল এবং $halalaWords হালালা মাত্র"
        }
    }

    private val arOnesFeminine = arrayOf(
        "", "واحدة", "اثنتان", "ثلاث", "أربع", "خمس", "ست", "سبع", "ثمان", "تسع",
        "عشر", "إحدى عشرة", "اثنتا عشرة", "ثلاث عشرة", "أربع عشرة", "خمس عشرة", "ست عشرة",
        "سبع عشرة", "ثماني عشرة", "تسع عشرة"
    )

    fun toArabicSar(amount: BigDecimal): String {
        val scaled = amount.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP)
        val riyals = scaled.toLong()
        val halalas = scaled.remainder(BigDecimal.ONE).multiply(BigDecimal(100)).toInt()

        val riyalPhrase = when {
            riyals == 0L -> "صفر ريال سعودي"
            riyals == 1L -> "ريال سعودي واحد"
            riyals == 2L -> "ريالان سعوديان"
            riyals in 3L..10L -> "${convertAr(riyals)} ريالات سعودية"
            else -> "${convertAr(riyals)} ريالاً سعودياً"
        }

        return if (halalas == 0) {
            "فقط $riyalPhrase لا غير"
        } else {
            val halalaPhrase = when (halalas) {
                1 -> "هللة واحدة"
                2 -> "هللتان"
                in 3..10 -> "${arOnesFeminine[halalas]} هللات"
                else -> "${convertArFeminineUnder100(halalas)} هللة"
            }
            "فقط $riyalPhrase و$halalaPhrase لا غير"
        }
    }

    private fun convertArFeminineUnder100(n: Int): String {
        return when {
            n < 20 -> arOnesFeminine[n]
            n % 10 == 0 -> arTens[n / 10]
            else -> "${arOnesFeminine[n % 10]} و${arTens[n / 10]}"
        }
    }

    private fun convertEn(n: Long): String {
        return when {
            n < 20 -> enUnits[n.toInt()]
            n < 100 -> enTens[(n / 10).toInt()] + if (n % 10 != 0L) " " + enUnits[(n % 10).toInt()] else ""
            n < 1_000 -> enUnits[(n / 100).toInt()] + " Hundred" + if (n % 100 != 0L) " " + convertEn(n % 100) else ""
            n < 1_000_000 -> convertEn(n / 1_000) + " Thousand" + if (n % 1_000 != 0L) " " + convertEn(n % 1_000) else ""
            n < 1_000_000_000 -> convertEn(n / 1_000_000) + " Million" + if (n % 1_000_000 != 0L) " " + convertEn(n % 1_000_000) else ""
            else -> convertEn(n / 1_000_000_000) + " Billion" + if (n % 1_000_000_000 != 0L) " " + convertEn(n % 1_000_000_000) else ""
        }.trim()
    }

    private fun convertBn(n: Long): String {
        if (n < 100) return bnZeroTo99[n.toInt()]
        val parts = mutableListOf<String>()
        var rem = n

        val crore = rem / 10_000_000L
        if (crore > 0) {
            parts.add("${convertBn(crore)} কোটি")
            rem %= 10_000_000L
        }

        val lakh = rem / 100_000L
        if (lakh > 0) {
            parts.add("${bnZeroTo99[lakh.toInt()]} লক্ষ")
            rem %= 100_000L
        }

        val thousand = rem / 1_000L
        if (thousand > 0) {
            parts.add("${bnZeroTo99[thousand.toInt()]} হাজার")
            rem %= 1_000L
        }

        val hundred = rem / 100L
        if (hundred > 0) {
            parts.add("${bnZeroTo99[hundred.toInt()]} শত")
            rem %= 100L
        }

        if (rem > 0) {
            parts.add(bnZeroTo99[rem.toInt()])
        }

        return parts.joinToString(" ")
    }

    private fun convertAr(n: Long): String {
        if (n == 0L) return "صفر"
        val parts = mutableListOf<String>()

        val billions = n / 1_000_000_000L
        val millions = (n % 1_000_000_000L) / 1_000_000L
        val thousands = (n % 1_000_000L) / 1_000L
        val rest = n % 1_000L

        if (billions > 0) {
            val bText = when (billions) {
                1L -> "مليار"
                2L -> "ملياران"
                in 3L..10L -> "${convertArUnder1000(billions.toInt())} مليارات"
                else -> "${convertArUnder1000(billions.toInt())} مليار"
            }
            parts.add(bText)
        }
        if (millions > 0) {
            val mText = when (millions) {
                1L -> "مليون"
                2L -> "مليونان"
                in 3L..10L -> "${convertArUnder1000(millions.toInt())} ملايين"
                else -> "${convertArUnder1000(millions.toInt())} مليون"
            }
            parts.add(mText)
        }
        if (thousands > 0) {
            val tText = when (thousands) {
                1L -> "ألف"
                2L -> "ألفان"
                in 3L..10L -> "${convertArUnder1000(thousands.toInt())} آلاف"
                else -> "${convertArUnder1000(thousands.toInt())} ألف"
            }
            parts.add(tText)
        }
        if (rest > 0) {
            parts.add(convertArUnder1000(rest.toInt()))
        }

        return parts.joinToString(" و")
    }

    private fun convertArUnder1000(n: Int): String {
        val parts = mutableListOf<String>()
        val h = n / 100
        val rem = n % 100
        if (h > 0) parts.add(arHundreds[h])
        if (rem > 0) {
            when {
                rem < 20 -> parts.add(arOnes[rem])
                rem % 10 == 0 -> parts.add(arTens[rem / 10])
                else -> parts.add("${arOnes[rem % 10]} و${arTens[rem / 10]}")
            }
        }
        return parts.joinToString(" و")
    }
}
