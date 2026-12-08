package com.example.utils

import com.example.data.local.AppLanguage
import com.example.data.local.BillReminderEntity
import com.example.data.local.DebtDirection
import com.example.data.local.DebtRecordEntity
import com.example.data.local.EffectsLevel
import com.example.data.local.RecurringRuleEntity
import com.example.data.local.RepeatFrequency
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.ThemeMode
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.UserPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BackupPayload(
    val transactions: List<TransactionEntity>,
    val goals: List<SavingsGoalEntity>,
    val bills: List<BillReminderEntity>,
    val debts: List<DebtRecordEntity>,
    val recurringRules: List<RecurringRuleEntity>,
    val categoryBudgets: Map<String, Double>,
    val favouriteTools: Set<String>,
    val userName: String?,
    val language: AppLanguage?,
    val themeMode: ThemeMode?,
    val effectsLevel: EffectsLevel? = null
)

object BackupSerializer {

    fun toCsv(transactions: List<TransactionEntity>): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("ID,Date,Title,Type,Category,Amount_BDT,ReferenceCode,Note")
        transactions.filter { it.deletedAtMillis == null }.forEach { tx ->
            sb.append(tx.id).append(',')
                .append(csvEscape(fmt.format(Date(tx.timestampMillis)))).append(',')
                .append(csvEscape(tx.title)).append(',')
                .append(csvEscape(tx.type.name)).append(',')
                .append(csvEscape(tx.category)).append(',')
                .append(tx.amount).append(',')
                .append(csvEscape(tx.referenceCode)).append(',')
                .append(csvEscape(tx.note))
                .appendLine()
        }
        return sb.toString()
    }

    fun toJson(
        transactions: List<TransactionEntity>,
        goals: List<SavingsGoalEntity>,
        bills: List<BillReminderEntity>,
        debts: List<DebtRecordEntity>,
        recurringRules: List<RecurringRuleEntity>,
        prefs: UserPreferences
    ): String {
        val root = JSONObject()
        root.put("app", "Taka Motion")
        root.put("version", 4)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val prefObj = JSONObject().apply {
            put("userName", prefs.userName)
            put("language", prefs.language.name)
            put("themeMode", prefs.themeMode.name)
            put("effectsLevel", prefs.effectsLevel.name)
            put("categoryBudgets", JSONObject().apply {
                prefs.categoryBudgets.forEach { (k, v) -> put(k, v) }
            })
            put("favouriteTools", JSONArray().apply {
                prefs.favouriteTools.forEach { put(it) }
            })
        }
        root.put("preferences", prefObj)

        root.put("transactions", JSONArray().apply {
            transactions.forEach { tx ->
                put(JSONObject().apply {
                    put("title", tx.title)
                    put("amount", tx.amount)
                    put("type", tx.type.name)
                    put("category", tx.category)
                    put("note", tx.note)
                    put("counterparty", tx.counterparty)
                    put("referenceCode", tx.referenceCode)
                    if (tx.denominationHint != null) put("denominationHint", tx.denominationHint)
                    put("timestampMillis", tx.timestampMillis)
                    if (tx.deletedAtMillis != null) put("deletedAtMillis", tx.deletedAtMillis)
                })
            }
        })

        root.put("savingsGoals", JSONArray().apply {
            goals.forEach { g ->
                put(JSONObject().apply {
                    put("name", g.name)
                    put("targetAmount", g.targetAmount)
                    put("savedAmount", g.savedAmount)
                    put("iconKey", g.iconKey)
                    put("deadlineMillis", g.deadlineMillis)
                    put("createdAtMillis", g.createdAtMillis)
                })
            }
        })

        root.put("billReminders", JSONArray().apply {
            bills.forEach { b ->
                put(JSONObject().apply {
                    put("name", b.name)
                    put("amount", b.amount)
                    put("dueDayOfMonth", b.dueDayOfMonth)
                    put("lastPaidYearMonth", b.lastPaidYearMonth)
                    put("createdAtMillis", b.createdAtMillis)
                })
            }
        })

        root.put("debts", JSONArray().apply {
            debts.forEach { d ->
                put(JSONObject().apply {
                    put("personName", d.personName)
                    put("direction", d.direction.name)
                    put("totalAmount", d.totalAmount)
                    put("paidAmount", d.paidAmount)
                    put("dueDateMillis", d.dueDateMillis)
                    put("note", d.note)
                    put("isSettled", d.isSettled)
                    put("createdAtMillis", d.createdAtMillis)
                })
            }
        })

        root.put("recurringRules", JSONArray().apply {
            recurringRules.forEach { r ->
                put(JSONObject().apply {
                    put("title", r.title)
                    put("amount", r.amount)
                    put("type", r.type.name)
                    put("category", r.category)
                    put("frequency", r.frequency.name)
                    put("nextRunMillis", r.nextRunMillis)
                    put("isPaused", r.isPaused)
                    put("createdAtMillis", r.createdAtMillis)
                })
            }
        })

        return root.toString(2)
    }

    fun fromJson(raw: String): BackupPayload? {
        return runCatching {
            val root = JSONObject(raw)
            val txArr = root.optJSONArray("transactions") ?: JSONArray()
            val txs = buildList {
                for (i in 0 until txArr.length()) {
                    val o = txArr.getJSONObject(i)
                    val amount = o.optDouble("amount", Double.NaN)
                    if (amount.isNaN() || !amount.isFinite() || amount <= 0.0) continue
                    val deletedAt = if (o.has("deletedAtMillis") && !o.isNull("deletedAtMillis")) {
                        o.optLong("deletedAtMillis")
                    } else null
                    add(
                        TransactionEntity(
                            title = o.optString("title", "Transaction").ifBlank { "Transaction" },
                            amount = amount,
                            type = runCatching { TransactionType.valueOf(o.optString("type")) }
                                .getOrDefault(TransactionType.EXPENSE),
                            category = o.optString("category", "Other").ifBlank { "Other" },
                            note = o.optString("note", ""),
                            counterparty = o.optString("counterparty", ""),
                            referenceCode = o.optString("referenceCode", ""),
                            denominationHint = if (o.has("denominationHint") && !o.isNull("denominationHint")) {
                                o.optInt("denominationHint")
                            } else null,
                            timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                            deletedAtMillis = deletedAt
                        )
                    )
                }
            }

            val goalArr = root.optJSONArray("savingsGoals") ?: JSONArray()
            val goals = buildList {
                for (i in 0 until goalArr.length()) {
                    val o = goalArr.getJSONObject(i)
                    val target = o.optDouble("targetAmount", 1000.0)
                    val saved = o.optDouble("savedAmount", 0.0)
                    if (!target.isFinite() || target <= 0.0 || !saved.isFinite() || saved < 0.0) continue
                    add(
                        SavingsGoalEntity(
                            name = o.optString("name", "Goal"),
                            targetAmount = target,
                            savedAmount = saved,
                            iconKey = o.optString("iconKey", "emergency"),
                            deadlineMillis = o.optLong("deadlineMillis", System.currentTimeMillis()),
                            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }

            val billArr = root.optJSONArray("billReminders") ?: JSONArray()
            val bills = buildList {
                for (i in 0 until billArr.length()) {
                    val o = billArr.getJSONObject(i)
                    val amount = o.optDouble("amount", 0.0)
                    if (!amount.isFinite() || amount <= 0.0) continue
                    add(
                        BillReminderEntity(
                            name = o.optString("name", "Bill"),
                            amount = amount,
                            dueDayOfMonth = o.optInt("dueDayOfMonth", 1).coerceIn(1, 31),
                            lastPaidYearMonth = o.optString("lastPaidYearMonth", ""),
                            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }

            val debtArr = root.optJSONArray("debts") ?: JSONArray()
            val debts = buildList {
                for (i in 0 until debtArr.length()) {
                    val o = debtArr.getJSONObject(i)
                    val total = o.optDouble("totalAmount", 0.0)
                    val paid = o.optDouble("paidAmount", 0.0).coerceIn(0.0, total.coerceAtLeast(0.0))
                    if (!total.isFinite() || total <= 0.0) continue
                    add(
                        DebtRecordEntity(
                            personName = o.optString("personName", "Person"),
                            direction = runCatching { DebtDirection.valueOf(o.optString("direction")) }
                                .getOrDefault(DebtDirection.TO_RECEIVE),
                            totalAmount = total,
                            paidAmount = paid,
                            dueDateMillis = o.optLong("dueDateMillis", System.currentTimeMillis()),
                            note = o.optString("note", ""),
                            isSettled = o.optBoolean("isSettled", false),
                            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }

            val ruleArr = root.optJSONArray("recurringRules") ?: JSONArray()
            val rules = buildList {
                for (i in 0 until ruleArr.length()) {
                    val o = ruleArr.getJSONObject(i)
                    val amount = o.optDouble("amount", 0.0)
                    if (!amount.isFinite() || amount <= 0.0) continue
                    add(
                        RecurringRuleEntity(
                            title = o.optString("title", "Recurring"),
                            amount = amount,
                            type = runCatching { TransactionType.valueOf(o.optString("type")) }
                                .getOrDefault(TransactionType.EXPENSE),
                            category = o.optString("category", "Bills"),
                            frequency = runCatching { RepeatFrequency.valueOf(o.optString("frequency")) }
                                .getOrDefault(RepeatFrequency.MONTHLY),
                            nextRunMillis = o.optLong("nextRunMillis", System.currentTimeMillis()),
                            isPaused = o.optBoolean("isPaused", false),
                            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }

            val prefObj = root.optJSONObject("preferences")
            val budgets = mutableMapOf<String, Double>()
            prefObj?.optJSONObject("categoryBudgets")?.let { bObj ->
                bObj.keys().forEach { k ->
                    val v = bObj.optDouble(k, Double.NaN)
                    if (v.isFinite() && v >= 0.0) budgets[k] = v
                }
            }
            val favs = buildSet {
                prefObj?.optJSONArray("favouriteTools")?.let { fArr ->
                    for (i in 0 until fArr.length()) add(fArr.getString(i))
                }
            }

            val lang = prefObj?.optString("language")?.let {
                runCatching { AppLanguage.valueOf(it) }.getOrNull()
            }
            val theme = prefObj?.optString("themeMode")?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            }
            val effects = prefObj?.optString("effectsLevel")?.let {
                runCatching { EffectsLevel.valueOf(it) }.getOrNull()
            }

            BackupPayload(
                transactions = txs,
                goals = goals,
                bills = bills,
                debts = debts,
                recurringRules = rules,
                categoryBudgets = budgets,
                favouriteTools = favs,
                userName = prefObj?.optString("userName")?.takeIf { it.isNotBlank() },
                language = lang,
                themeMode = theme,
                effectsLevel = effects
            )
        }.getOrNull()
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
