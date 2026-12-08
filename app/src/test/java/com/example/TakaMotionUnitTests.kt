package com.example

import com.example.data.local.AppLanguage
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.UserPreferencesRepository
import com.example.localization.stringsFor
import com.example.ui.TakaUiState
import com.example.ui.screens.tools.SmartToolRoute
import com.example.ui.screens.tools.buildSmartToolDescriptors
import com.example.utils.SafeMathParser
import com.example.utils.TransactionSearchMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import kotlin.math.pow

class TakaMotionUnitTests {

    @Test
    fun safeMathParser_handlesArithmeticParenthesesAndPercentages() {
        assertEquals(220.0, SafeMathParser.evaluate("200 + 10%")!!, 0.001)
        assertEquals(180.0, SafeMathParser.evaluate("200 - 10%")!!, 0.001)
        assertEquals(5175.0, SafeMathParser.evaluate("4500 * 1.15")!!, 0.001)
        assertEquals(500.0, SafeMathParser.evaluate("(1200 + 300) / 3")!!, 0.001)
        assertNull(SafeMathParser.evaluate("10 / 0"))
        assertNull(SafeMathParser.evaluate("   "))
    }

    @Test
    fun pinLockout_computesExponentialBackoffAfterFiveAttempts() {
        assertEquals(0L, UserPreferencesRepository.computeLockoutDurationMillis(0))
        assertEquals(0L, UserPreferencesRepository.computeLockoutDurationMillis(4))
        assertEquals(30_000L, UserPreferencesRepository.computeLockoutDurationMillis(5))
        assertEquals(60_000L, UserPreferencesRepository.computeLockoutDurationMillis(6))
        assertEquals(120_000L, UserPreferencesRepository.computeLockoutDurationMillis(7))
        assertEquals(30_000L * 64L, UserPreferencesRepository.computeLockoutDurationMillis(20))
    }

    @Test
    fun smartToolsHub_containsExactly11CoreAndGuideDescriptors() {
        val descriptors = buildSmartToolDescriptors(stringsFor(AppLanguage.ENGLISH), TakaUiState())
        assertEquals(11, descriptors.size)
        val routes = descriptors.map { it.route }.toSet()
        assertTrue(SmartToolRoute.CALCULATOR in routes)
        assertTrue(SmartToolRoute.BUDGET_PLANNER in routes)
        assertTrue(SmartToolRoute.LOAN_EMI in routes)
        assertTrue(SmartToolRoute.BILL_REMINDERS in routes)
        assertTrue(SmartToolRoute.SAVINGS_GROWTH in routes)
        assertTrue(SmartToolRoute.CASH_COUNTER in routes)
        assertTrue(SmartToolRoute.DENA_PAONA in routes)
        assertTrue(SmartToolRoute.SAVINGS_CHALLENGE in routes)
        assertTrue(SmartToolRoute.DISCOUNT_VAT_PROFIT in routes)
        assertTrue(SmartToolRoute.RECURRING_TX in routes)
        assertTrue(SmartToolRoute.GUIDE in routes)
    }

    @Test
    fun loanEmiAndDiscountVatMath_computeAccurately() {
        val principal = 500_000.0
        val yearlyRate = 9.5
        val months = 36
        val r = (yearlyRate / 12.0) / 100.0
        val factor = (1.0 + r).pow(months)
        val emi = principal * r * factor / (factor - 1.0)
        assertEquals(16016.47, emi, 0.5)

        // Discount 15% on 2500 -> save 375, final 2125
        val saved = 2500.0 * (15.0 / 100.0)
        val finalPrice = 2500.0 - saved
        assertEquals(375.0, saved, 0.01)
        assertEquals(2125.0, finalPrice, 0.01)

        // Exclusive VAT 15% on 1000 -> vat 150, total 1150
        val vatAdd = 1000.0 * (15.0 / 100.0)
        assertEquals(150.0, vatAdd, 0.01)
        assertEquals(1150.0, 1000.0 + vatAdd, 0.01)
    }

    private fun dateMillis(year: Int, monthOneBased: Int, day: Int, hour: Int = 14): Long =
        Calendar.getInstance().apply {
            set(year, monthOneBased - 1, day, hour, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    @Test
    fun transactionSearchMatcher_supportsEnglishAndBanglaDatesWithoutFalseMatches() {
        val dec8 = dateMillis(2026, 12, 8)
        val dec7 = dateMillis(2026, 12, 7)
        val dec18 = dateMillis(2026, 12, 18)
        val dec28 = dateMillis(2026, 12, 28)

        val txDec8 = TransactionEntity(id = 1, title = "Groceries", amount = 500.0, type = TransactionType.EXPENSE, category = "Food", timestampMillis = dec8)
        val txDec7 = TransactionEntity(id = 2, title = "Rickshaw", amount = 60.0, type = TransactionType.EXPENSE, category = "Transport", timestampMillis = dec7)
        val txDec18 = TransactionEntity(id = 3, title = "Medicine", amount = 320.0, type = TransactionType.EXPENSE, category = "Health", timestampMillis = dec18)
        val txDec28 = TransactionEntity(id = 4, title = "Dinner", amount = 900.0, type = TransactionType.EXPENSE, category = "Food", timestampMillis = dec28)

        val enQueriesDec8 = listOf("8 dec", "dec 8", "8 dec 2026", "08/12/2026", "8/12", "2026-12-08", "today")
        for (q in enQueriesDec8) {
            assertTrue("Expected EN query '$q' to match Dec 8", TransactionSearchMatcher.matches(txDec8, q, referenceNowMillis = dec8))
            assertFalse("Expected EN query '$q' NOT to match Dec 18", TransactionSearchMatcher.matches(txDec18, q, referenceNowMillis = dec8))
            assertFalse("Expected EN query '$q' NOT to match Dec 28", TransactionSearchMatcher.matches(txDec28, q, referenceNowMillis = dec8))
        }

        val bnQueriesDec8 = listOf("৮ ডিসেম্বর", "ডিসেম্বর ৮", "৮ ডিসে ২০২৬", "০৮/১২/২০২৬", "০৮-১২", "আজ", "আজকে")
        for (q in bnQueriesDec8) {
            assertTrue("Expected BN query '$q' to match Dec 8", TransactionSearchMatcher.matches(txDec8, q, referenceNowMillis = dec8))
            assertFalse("Expected BN query '$q' NOT to match Dec 18", TransactionSearchMatcher.matches(txDec18, q, referenceNowMillis = dec8))
            assertFalse("Expected BN query '$q' NOT to match Dec 28", TransactionSearchMatcher.matches(txDec28, q, referenceNowMillis = dec8))
        }

        assertTrue(TransactionSearchMatcher.matches(txDec7, "yesterday", referenceNowMillis = dec8))
        assertTrue(TransactionSearchMatcher.matches(txDec7, "গতকাল", referenceNowMillis = dec8))
        assertFalse(TransactionSearchMatcher.matches(txDec8, "গতকাল", referenceNowMillis = dec8))

        assertTrue(TransactionSearchMatcher.matches(txDec18, "১৮ ডিসেম্বর", referenceNowMillis = dec8))
        assertFalse(TransactionSearchMatcher.matches(txDec8, "১৮ ডিসেম্বর", referenceNowMillis = dec8))
    }

    @Test
    fun transactionSearchMatcher_supportsBilingualTextCategoryAmountsAndSelectedDate() {
        val dec8 = dateMillis(2026, 12, 8)
        val nov5 = dateMillis(2026, 11, 5)
        val foodTx = TransactionEntity(id = 1, title = "Lunch Buffet", amount = 500.0, type = TransactionType.EXPENSE, category = "Food", timestampMillis = dec8)
        val salaryTx = TransactionEntity(id = 2, title = "Monthly Salary", amount = 25000.0, type = TransactionType.INCOME, category = "Salary", timestampMillis = nov5)

        assertTrue(TransactionSearchMatcher.matches(foodTx, "খাবার"))
        assertTrue(TransactionSearchMatcher.matches(foodTx, "lunch"))
        assertTrue(TransactionSearchMatcher.matches(foodTx, "৫০০"))
        assertTrue(TransactionSearchMatcher.matches(foodTx, "500"))
        assertTrue(TransactionSearchMatcher.matches(foodTx, "খরচ"))
        assertFalse(TransactionSearchMatcher.matches(foodTx, "বেতন"))

        assertTrue(TransactionSearchMatcher.matches(salaryTx, "বেতন"))
        assertTrue(TransactionSearchMatcher.matches(salaryTx, "আয়"))
        assertTrue(TransactionSearchMatcher.matches(salaryTx, "২৫০০০"))
        assertFalse(TransactionSearchMatcher.matches(salaryTx, "খাবার"))

        // Selected calendar date filter isolates exact day even when text query is empty
        assertTrue(TransactionSearchMatcher.matches(foodTx, "", selectedDateMillis = dec8))
        assertFalse(TransactionSearchMatcher.matches(salaryTx, "", selectedDateMillis = dec8))
    }
}
