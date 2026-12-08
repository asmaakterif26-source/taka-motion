package com.example.utils

import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.localization.toAsciiDigits
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class ParsedDateQuery(
    val dayOfMonth: Int? = null,
    val monthOneBased: Int? = null, // 1..12
    val year: Int? = null,
    val exactMillisDay: Long? = null
)

object TransactionSearchMatcher {

    private val monthNameToNumber: Map<String, Int> = mapOf(
        // English full & abbreviated
        "january" to 1, "jan" to 1,
        "february" to 2, "feb" to 2,
        "march" to 3, "mar" to 3,
        "april" to 4, "apr" to 4,
        "may" to 5,
        "june" to 6, "jun" to 6,
        "july" to 7, "jul" to 7,
        "august" to 8, "aug" to 8,
        "september" to 9, "sept" to 9, "sep" to 9,
        "october" to 10, "oct" to 10,
        "november" to 11, "nov" to 11,
        "december" to 12, "dec" to 12,
        // Bengali full & common short spellings (with both NFKC and precomposed forms)
        "জানুয়ারি" to 1, "জানুয়ারি" to 1, "জানু" to 1, "জানু." to 1,
        "ফেব্রুয়ারি" to 2, "ফেব্রুয়ারি" to 2, "ফেব্রু" to 2, "ফেব" to 2,
        "মার্চ" to 3,
        "এপ্রিল" to 4, "এপ্রি" to 4,
        "মে" to 5,
        "জুন" to 6,
        "জুলাই" to 7, "জুল" to 7,
        "আগস্ট" to 8, "অগাস্ট" to 8, "আগ" to 8,
        "সেপ্টেম্বর" to 9, "সেপ্টে" to 9, "সেপ্ট" to 9,
        "অক্টোবর" to 10, "অক্টো" to 10,
        "নভেম্বর" to 11, "নভে" to 11,
        "ডিসেম্বর" to 12, "ডিসে" to 12
    )

    private val enMonthNames = listOf(
        "january", "february", "march", "april", "may", "june",
        "july", "august", "september", "october", "november", "december"
    )

    private val bnMonthNames = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    private val enWeekdays = listOf(
        "sunday", "monday", "tuesday", "wednesday", "thursday", "friday", "saturday"
    )

    private val bnWeekdays = listOf(
        "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"
    )

    private val bilingualCategorySynonyms: Map<String, List<String>> = mapOf(
        "food" to listOf("food", "groceries", "খাবার", "খাওয়া", "বাজার", "নাস্তা"),
        "transport" to listOf("transport", "যাতায়াত", "পরিবহন", "রিকশা", "বাস", "ভাড়া"),
        "shopping" to listOf("shopping", "শপিং", "কেনাকাটা", "পোশাক"),
        "bills" to listOf("bills", "bill", "বিল", "কারেন্ট", "বিদ্যুৎ", "গ্যাস", "ইন্টারনেট", "ওয়াইফাই"),
        "health" to listOf("health", "medical", "স্বাস্থ্য", "চিকিৎসা", "ওষুধ", "ডাক্তার"),
        "education" to listOf("education", "tuition", "শিক্ষা", "পড়াশোনা", "বই", "টিউশন"),
        "entertainment" to listOf("entertainment", "fun", "বিনোদন", "সিনেমা", "ঘোরা"),
        "salary" to listOf("salary", "বেতন"),
        "business" to listOf("business", "ব্যবসা", "বিক্রি"),
        "freelance" to listOf("freelance", "ফ্রিল্যান্স", "ফ্রিল্যান্সিং"),
        "gift" to listOf("gift", "উপহার", "বোনাস"),
        "cash" to listOf("cash", "নগদ", "ক্যাশ"),
        "bank" to listOf("bank", "ব্যাংক"),
        "mobile banking" to listOf("mobile", "mobile banking", "bkash", "nagad", "বিকাশ", "নগদ", "মোবাইল ব্যাংকিং"),
        "savings" to listOf("savings", "সঞ্চয়", "জমা"),
        "loan emi" to listOf("loan", "emi", "লোন", "কিস্তি", "ইএমআই"),
        "tax & vat" to listOf("vat", "tax", "ভ্যাট", "ট্যাক্স", "কর"),
        "other" to listOf("other", "অন্যান্য")
    )

    fun sameCalendarDay(millisA: Long, millisB: Long): Boolean {
        val calA = Calendar.getInstance().apply { timeInMillis = millisA }
        val calB = Calendar.getInstance().apply { timeInMillis = millisB }
        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
            calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
    }

    fun matches(
        tx: TransactionEntity,
        rawQuery: String,
        selectedDateMillis: Long? = null,
        referenceNowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (selectedDateMillis != null && !sameCalendarDay(tx.timestampMillis, selectedDateMillis)) {
            return false
        }

        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return true

        val normalizedQuery = toAsciiDigits(trimmed).lowercase(Locale.ENGLISH)

        val parsedDate = parseFlexibleDateQuery(normalizedQuery, referenceNowMillis)
        if (parsedDate != null) {
            return matchesParsedDate(tx.timestampMillis, parsedDate)
        }

        val cal = Calendar.getInstance().apply { timeInMillis = tx.timestampMillis }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val monthOne = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)
        val dowIdx = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)

        // Direct text fields (in ASCII-digit form too so ৫০০ matches 500 and vice versa)
        val titleNorm = toAsciiDigits(tx.title).lowercase(Locale.ENGLISH)
        val catNorm = toAsciiDigits(tx.category).lowercase(Locale.ENGLISH)
        val noteNorm = toAsciiDigits(tx.note).lowercase(Locale.ENGLISH)
        if (titleNorm.contains(normalizedQuery) || catNorm.contains(normalizedQuery) || noteNorm.contains(normalizedQuery)) {
            return true
        }

        // Bilingual category synonyms & type keywords
        val catKey = tx.category.lowercase(Locale.ENGLISH)
        val aliases = bilingualCategorySynonyms[catKey].orEmpty()
        if (aliases.any { it.contains(normalizedQuery) || normalizedQuery.contains(it) }) {
            return true
        }

        val typeAliases = when (tx.type) {
            TransactionType.INCOME, TransactionType.TRANSFER_IN -> listOf("income", "আয়", "আয়")
            TransactionType.EXPENSE, TransactionType.TRANSFER_OUT -> listOf("expense", "খরচ", "ব্যয়", "ব্যয়")
            TransactionType.ADD_MONEY -> listOf("add money", "টাকা যোগ", "ক্যাশ")
        }
        if (typeAliases.any { it.contains(normalizedQuery) }) {
            return true
        }

        // Amount matching (numeric)
        val amountInt = tx.amount.toLong().toString()
        val amountDec = String.format(Locale.US, "%.2f", tx.amount)
        if (amountInt.contains(normalizedQuery) || amountDec.contains(normalizedQuery)) {
            return true
        }

        // Bilingual month name & weekday name matching
        val enMonth = enMonthNames[monthOne - 1]
        val bnMonth = bnMonthNames[monthOne - 1]
        val enDayName = enWeekdays[dowIdx]
        val bnDayName = bnWeekdays[dowIdx]

        if (enMonth.contains(normalizedQuery) ||
            bnMonth.contains(normalizedQuery) ||
            enDayName.contains(normalizedQuery) ||
            bnDayName.contains(normalizedQuery)
        ) {
            return true
        }

        // Formatted date fallback (dd MMM yyyy / yyyy-MM-dd)
        val dayStr = String.format(Locale.US, "%02d", day)
        val monthStr = String.format(Locale.US, "%02d", monthOne)
        val enDateLine = "$dayStr $enMonth $year"
        val bnDateLine = "$dayStr $bnMonth $year"
        val isoLine = "$year-$monthStr-$dayStr"
        val slashLine = "$dayStr/$monthStr/$year"

        if (enDateLine.contains(normalizedQuery) ||
            bnDateLine.contains(normalizedQuery) ||
            isoLine.contains(normalizedQuery) ||
            slashLine.contains(normalizedQuery)
        ) {
            return true
        }

        // Exact Locale("bn", "BD") SimpleDateFormat string in case OS formats slightly differently
        val bnFormatted = toAsciiDigits(
            SimpleDateFormat("dd MMMM yyyy", Locale("bn", "BD")).format(Date(tx.timestampMillis))
        ).lowercase(Locale.ENGLISH)
        return bnFormatted.contains(normalizedQuery)
    }

    fun matchesParsedDate(timestampMillis: Long, query: ParsedDateQuery): Boolean {
        query.exactMillisDay?.let { targetDayMillis ->
            return sameCalendarDay(timestampMillis, targetDayMillis)
        }
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        val dayOk = query.dayOfMonth == null || cal.get(Calendar.DAY_OF_MONTH) == query.dayOfMonth
        val monthOk = query.monthOneBased == null || (cal.get(Calendar.MONTH) + 1) == query.monthOneBased
        val yearOk = query.year == null || cal.get(Calendar.YEAR) == query.year
        return dayOk && monthOk && yearOk
    }

    fun parseFlexibleDateQuery(normalizedAsciiLower: String, referenceNowMillis: Long = System.currentTimeMillis()): ParsedDateQuery? {
        val q = normalizedAsciiLower.trim()
        if (q.isEmpty()) return null

        // 1. Relative English / Bangla words
        when (q) {
            "today", "আজ", "আজকে", "aj", "ajke" -> return ParsedDateQuery(exactMillisDay = referenceNowMillis)
            "yesterday", "গতকাল", "গত কাল", "কাল", "gotokal" -> {
                return ParsedDateQuery(exactMillisDay = referenceNowMillis - 86_400_000L)
            }
        }

        // 2. ISO yyyy-MM-dd or yyyy/MM/dd
        Regex("^(\\d{4})[-/.](\\d{1,2})[-/.](\\d{1,2})$").matchEntire(q)?.let { m ->
            val y = m.groupValues[1].toIntOrNull()
            val mo = m.groupValues[2].toIntOrNull()
            val d = m.groupValues[3].toIntOrNull()
            if (y != null && mo in 1..12 && d in 1..31) {
                return ParsedDateQuery(dayOfMonth = d, monthOneBased = mo, year = y)
            }
        }

        // 3. dd/MM/yyyy or dd-MM-yyyy or dd.MM.yyyy (2 or 4 digit year)
        Regex("^(\\d{1,2})[-/.](\\d{1,2})[-/.](\\d{2,4})$").matchEntire(q)?.let { m ->
            val d = m.groupValues[1].toIntOrNull()
            val mo = m.groupValues[2].toIntOrNull()
            val yRaw = m.groupValues[3].toIntOrNull()
            val y = if (yRaw != null && yRaw < 100) 2000 + yRaw else yRaw
            if (d in 1..31 && mo in 1..12 && y != null) {
                return ParsedDateQuery(dayOfMonth = d, monthOneBased = mo, year = y)
            }
        }

        // 4. dd/MM or dd-MM or dd.MM (day & month without year)
        Regex("^(\\d{1,2})[-/.](\\d{1,2})$").matchEntire(q)?.let { m ->
            val d = m.groupValues[1].toIntOrNull()
            val mo = m.groupValues[2].toIntOrNull()
            if (d in 1..31 && mo in 1..12) {
                return ParsedDateQuery(dayOfMonth = d, monthOneBased = mo)
            }
        }

        // 5. Named month + day (+ optional year), e.g. "8 dec", "dec 8", "08 dec 2026", "৮ ডিসেম্বর", "ডিসেম্বর ৮", "০৮ ডিসে ২০২৬"
        val tokens = q.replace(",", " ").replace("-", " ").split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.size in 2..3) {
            var monthFound: Int? = null
            val numbers = mutableListOf<Int>()
            for (tok in tokens) {
                val matchedMonth = findMonthNumber(tok)
                if (matchedMonth != null && monthFound == null) {
                    monthFound = matchedMonth
                } else {
                    val n = tok.toIntOrNull() ?: return null
                    numbers.add(n)
                }
            }
            if (monthFound != null && numbers.isNotEmpty()) {
                val firstNum = numbers[0]
                if (firstNum in 1..31) {
                    val yr = numbers.getOrNull(1)?.let { if (it in 0..99) 2000 + it else it }
                    return ParsedDateQuery(dayOfMonth = firstNum, monthOneBased = monthFound, year = yr)
                } else if (firstNum in 1900..2100 && numbers.size == 1) {
                    return ParsedDateQuery(monthOneBased = monthFound, year = firstNum)
                }
            }
        }

        return null
    }

    private fun findMonthNumber(token: String): Int? {
        val clean = token.trim().lowercase(Locale.ENGLISH)
        monthNameToNumber[clean]?.let { return it }
        if (clean.length >= 3) {
            return monthNameToNumber.entries.firstOrNull { (k, _) ->
                k.startsWith(clean) || clean.startsWith(k)
            }?.value
        }
        return null
    }
}
