package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import kotlin.random.Random

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "taka_motion_prefs")

enum class AppLanguage {
    ENGLISH,
    BENGALI
}

enum class ThemeMode {
    AUTO,
    DARK,
    LIGHT
}

enum class EffectsLevel {
    FULL,
    BALANCED,
    OFF
}

val BUDGET_CATEGORIES = listOf("Food", "Transport", "Bills", "Shopping", "Health", "Education", "Other")

val DEFAULT_BUDGET_LIMITS: Map<String, Double> = mapOf(
    "Food" to 8000.0,
    "Transport" to 3500.0,
    "Bills" to 7000.0,
    "Shopping" to 5000.0,
    "Health" to 3000.0,
    "Education" to 4000.0,
    "Other" to 3000.0
)

data class CalcHistoryEntry(
    val expression: String,
    val result: String
)

data class UserPreferences(
    val activeProfileId: Long = 1L,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val pinEnabled: Boolean = false,
    val pinHash: String = "",
    val pinFailedAttempts: Int = 0,
    val pinLockoutUntilMillis: Long = 0L,
    val userName: String = "My Wallet",
    val walletCode: String = "TM-84K9Q2",
    val isDemoDataLoaded: Boolean = false,
    val hasUsedSampleData: Boolean = false,
    val hasSeededInitialData: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val hasSeenOpeningIntro: Boolean = false,
    val hasCompletedCoachMarks: Boolean = false,
    val lastAutoBackupMillis: Long = 0L,
    val categoryBudgets: Map<String, Double> = DEFAULT_BUDGET_LIMITS,
    val calcHistory: List<CalcHistoryEntry> = emptyList(),
    val favouriteTools: Set<String> = emptySet(),
    val challengeMode: String = "30_DAY",
    val challengeBaseAmount: Double = 100.0,
    val challengeCompletedDays: Set<Int> = emptySet(),
    val challengeLinkedGoalId: Long = 0L,
    val effectsLevel: EffectsLevel = EffectsLevel.FULL,
    val soundEffectsEnabled: Boolean = false
) {
    val reduceMotion: Boolean
        get() = effectsLevel == EffectsLevel.OFF
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ACTIVE_PROFILE_ID = longPreferencesKey("active_profile_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("app_language")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_FAILED_ATTEMPTS = intPreferencesKey("pin_failed_attempts")
        val PIN_LOCKOUT_UNTIL = longPreferencesKey("pin_lockout_until_millis")
        val USER_NAME = stringPreferencesKey("user_name")
        val WALLET_CODE = stringPreferencesKey("wallet_code")
        val IS_DEMO_LOADED = booleanPreferencesKey("is_demo_loaded")
        val HAS_USED_SAMPLE = booleanPreferencesKey("has_used_sample_data")
        val HAS_SEEDED = booleanPreferencesKey("has_seeded_initial_data")
        val HAS_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val HAS_SEEN_INTRO = booleanPreferencesKey("has_seen_opening_intro")
        val HAS_COACH_MARKS = booleanPreferencesKey("has_completed_coach_marks")
        val LAST_AUTO_BACKUP = longPreferencesKey("last_auto_backup_millis")
        val CATEGORY_BUDGETS = stringPreferencesKey("category_budgets_json")
        val CALC_HISTORY = stringPreferencesKey("calc_history_json")
        val FAVOURITE_TOOLS = stringPreferencesKey("favourite_tools_json")
        val CHALLENGE_MODE = stringPreferencesKey("challenge_mode")
        val CHALLENGE_BASE = doublePreferencesKey("challenge_base_amount")
        val CHALLENGE_DONE = stringPreferencesKey("challenge_done_json")
        val CHALLENGE_GOAL_ID = longPreferencesKey("challenge_linked_goal_id")
        val EFFECTS_LEVEL = stringPreferencesKey("effects_level")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects_enabled")

        fun scopedDemoKey(pid: Long) = if (pid <= 1L) IS_DEMO_LOADED else booleanPreferencesKey("p_${pid}_is_demo_loaded")
        fun scopedBudgetsKey(pid: Long) = if (pid <= 1L) CATEGORY_BUDGETS else stringPreferencesKey("p_${pid}_category_budgets_json")
        fun scopedChallengeModeKey(pid: Long) = if (pid <= 1L) CHALLENGE_MODE else stringPreferencesKey("p_${pid}_challenge_mode")
        fun scopedChallengeBaseKey(pid: Long) = if (pid <= 1L) CHALLENGE_BASE else doublePreferencesKey("p_${pid}_challenge_base_amount")
        fun scopedChallengeDoneKey(pid: Long) = if (pid <= 1L) CHALLENGE_DONE else stringPreferencesKey("p_${pid}_challenge_done_json")
        fun scopedChallengeGoalKey(pid: Long) = if (pid <= 1L) CHALLENGE_GOAL_ID else longPreferencesKey("p_${pid}_challenge_linked_goal_id")
        fun scopedAutoBackupKey(pid: Long) = if (pid <= 1L) LAST_AUTO_BACKUP else longPreferencesKey("p_${pid}_last_auto_backup_millis")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val pid = (prefs[Keys.ACTIVE_PROFILE_ID] ?: 1L).coerceAtLeast(1L)
        val defaultCode = prefs[Keys.WALLET_CODE] ?: generateWalletCode()
        val legacyReduce = prefs[Keys.REDUCE_MOTION] ?: false
        val parsedEffects = prefs[Keys.EFFECTS_LEVEL]?.let { raw ->
            runCatching { EffectsLevel.valueOf(raw) }.getOrNull()
        } ?: if (legacyReduce) EffectsLevel.OFF else EffectsLevel.FULL

        UserPreferences(
            activeProfileId = pid,
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name)
            }.getOrDefault(ThemeMode.DARK),
            language = runCatching {
                AppLanguage.valueOf(prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.name)
            }.getOrDefault(AppLanguage.ENGLISH),
            pinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            pinFailedAttempts = prefs[Keys.PIN_FAILED_ATTEMPTS] ?: 0,
            pinLockoutUntilMillis = prefs[Keys.PIN_LOCKOUT_UNTIL] ?: 0L,
            userName = prefs[Keys.USER_NAME] ?: "My Wallet",
            walletCode = defaultCode,
            isDemoDataLoaded = prefs[Keys.scopedDemoKey(pid)] ?: false,
            hasUsedSampleData = prefs[Keys.HAS_USED_SAMPLE] ?: false,
            hasSeededInitialData = prefs[Keys.HAS_SEEDED] ?: false,
            hasCompletedOnboarding = prefs[Keys.HAS_ONBOARDING] ?: false,
            hasSeenOpeningIntro = prefs[Keys.HAS_SEEN_INTRO] ?: false,
            hasCompletedCoachMarks = prefs[Keys.HAS_COACH_MARKS] ?: false,
            lastAutoBackupMillis = prefs[Keys.scopedAutoBackupKey(pid)] ?: 0L,
            categoryBudgets = decodeDoubleMap(prefs[Keys.scopedBudgetsKey(pid)], DEFAULT_BUDGET_LIMITS),
            calcHistory = decodeCalcHistory(prefs[Keys.CALC_HISTORY]),
            favouriteTools = decodeStringSet(prefs[Keys.FAVOURITE_TOOLS]),
            challengeMode = prefs[Keys.scopedChallengeModeKey(pid)] ?: "30_DAY",
            challengeBaseAmount = prefs[Keys.scopedChallengeBaseKey(pid)] ?: 100.0,
            challengeCompletedDays = decodeIntSet(prefs[Keys.scopedChallengeDoneKey(pid)]),
            challengeLinkedGoalId = prefs[Keys.scopedChallengeGoalKey(pid)] ?: 0L,
            effectsLevel = parsedEffects,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS] ?: false
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setPin(pin: String) {
        val hash = hashPin(pin)
        context.dataStore.edit {
            it[Keys.PIN_HASH] = hash
            it[Keys.PIN_ENABLED] = true
            it[Keys.PIN_FAILED_ATTEMPTS] = 0
            it[Keys.PIN_LOCKOUT_UNTIL] = 0L
        }
    }

    suspend fun disablePin() {
        context.dataStore.edit {
            it[Keys.PIN_ENABLED] = false
            it[Keys.PIN_HASH] = ""
            it[Keys.PIN_FAILED_ATTEMPTS] = 0
            it[Keys.PIN_LOCKOUT_UNTIL] = 0L
        }
    }

    suspend fun recordFailedPinAttempt(nowMillis: Long = System.currentTimeMillis()): Long {
        var lockoutUntil = 0L
        context.dataStore.edit { prefs ->
            val nextAttempts = (prefs[Keys.PIN_FAILED_ATTEMPTS] ?: 0) + 1
            prefs[Keys.PIN_FAILED_ATTEMPTS] = nextAttempts
            val duration = computeLockoutDurationMillis(nextAttempts)
            lockoutUntil = if (duration > 0L) nowMillis + duration else 0L
            prefs[Keys.PIN_LOCKOUT_UNTIL] = lockoutUntil
        }
        return lockoutUntil
    }

    suspend fun resetPinAttempts() {
        context.dataStore.edit {
            it[Keys.PIN_FAILED_ATTEMPTS] = 0
            it[Keys.PIN_LOCKOUT_UNTIL] = 0L
        }
    }

    suspend fun updateUserName(name: String) {
        context.dataStore.edit {
            it[Keys.USER_NAME] = name.trim().ifEmpty { "My Wallet" }
        }
    }

    suspend fun markSeeded(isDemo: Boolean) {
        context.dataStore.edit {
            it[Keys.HAS_SEEDED] = true
            it[Keys.IS_DEMO_LOADED] = isDemo
            if (isDemo) it[Keys.HAS_USED_SAMPLE] = true
            if (it[Keys.WALLET_CODE] == null) {
                it[Keys.WALLET_CODE] = generateWalletCode()
            }
        }
    }

    suspend fun setActiveProfile(profileId: Long, profileName: String, pinEnabled: Boolean, pinHash: String) {
        context.dataStore.edit {
            it[Keys.ACTIVE_PROFILE_ID] = profileId
            it[Keys.USER_NAME] = profileName.trim().ifEmpty { "My Wallet" }
            it[Keys.PIN_ENABLED] = pinEnabled
            it[Keys.PIN_HASH] = pinHash
            it[Keys.PIN_FAILED_ATTEMPTS] = 0
            it[Keys.PIN_LOCKOUT_UNTIL] = 0L
        }
    }

    suspend fun clearScopedProfileData(profileId: Long) {
        context.dataStore.edit {
            it.remove(Keys.scopedDemoKey(profileId))
            it.remove(Keys.scopedBudgetsKey(profileId))
            it.remove(Keys.scopedChallengeModeKey(profileId))
            it.remove(Keys.scopedChallengeBaseKey(profileId))
            it.remove(Keys.scopedChallengeDoneKey(profileId))
            it.remove(Keys.scopedChallengeGoalKey(profileId))
            it.remove(Keys.scopedAutoBackupKey(profileId))
        }
    }

    suspend fun setDemoLoaded(isDemo: Boolean) {
        context.dataStore.edit {
            val pid = (it[Keys.ACTIVE_PROFILE_ID] ?: 1L).coerceAtLeast(1L)
            it[Keys.scopedDemoKey(pid)] = isDemo
            if (isDemo) it[Keys.HAS_USED_SAMPLE] = true
        }
    }

    suspend fun completeOnboarding() {
        context.dataStore.edit { it[Keys.HAS_ONBOARDING] = true }
    }

    suspend fun markOpeningIntroSeen() {
        context.dataStore.edit { it[Keys.HAS_SEEN_INTRO] = true }
    }

    suspend fun setCoachMarksCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.HAS_COACH_MARKS] = completed }
    }

    suspend fun setLastAutoBackupMillis(millis: Long) {
        context.dataStore.edit {
            val pid = (it[Keys.ACTIVE_PROFILE_ID] ?: 1L).coerceAtLeast(1L)
            it[Keys.scopedAutoBackupKey(pid)] = millis
        }
    }

    suspend fun setCategoryBudget(category: String, limit: Double) {
        context.dataStore.edit { prefs ->
            val pid = (prefs[Keys.ACTIVE_PROFILE_ID] ?: 1L).coerceAtLeast(1L)
            val key = Keys.scopedBudgetsKey(pid)
            val current = decodeDoubleMap(prefs[key], DEFAULT_BUDGET_LIMITS).toMutableMap()
            current[category] = limit.coerceAtLeast(0.0)
            prefs[key] = encodeDoubleMap(current)
        }
    }

    suspend fun replaceCategoryBudgets(budgets: Map<String, Double>) {
        context.dataStore.edit { prefs ->
            val pid = (prefs[Keys.ACTIVE_PROFILE_ID] ?: 1L).coerceAtLeast(1L)
            prefs[Keys.scopedBudgetsKey(pid)] = encodeDoubleMap(budgets)
        }
    }

    suspend fun pushCalcHistory(entry: CalcHistoryEntry) {
        context.dataStore.edit { prefs ->
            val current = decodeCalcHistory(prefs[Keys.CALC_HISTORY]).toMutableList()
            current.removeAll { it.expression == entry.expression && it.result == entry.result }
            current.add(0, entry)
            prefs[Keys.CALC_HISTORY] = encodeCalcHistory(current.take(5))
        }
    }

    suspend fun clearCalcHistory() {
        context.dataStore.edit { it[Keys.CALC_HISTORY] = "[]" }
    }

    suspend fun toggleFavouriteTool(toolName: String) {
        context.dataStore.edit { prefs ->
            val current = decodeStringSet(prefs[Keys.FAVOURITE_TOOLS]).toMutableSet()
            if (toolName in current) current.remove(toolName) else current.add(toolName)
            prefs[Keys.FAVOURITE_TOOLS] = encodeStringSet(current)
        }
    }

    suspend fun setFavouriteTools(tools: Set<String>) {
        context.dataStore.edit { it[Keys.FAVOURITE_TOOLS] = encodeStringSet(tools) }
    }

    suspend fun updateChallengeConfig(mode: String, baseAmount: Double, linkedGoalId: Long) {
        context.dataStore.edit {
            val pid = (it[Keys.ACTIVE_PROFILE_ID] ?: 1L).coerceAtLeast(1L)
            val modeKey = Keys.scopedChallengeModeKey(pid)
            val prevMode = it[modeKey] ?: "30_DAY"
            it[modeKey] = mode
            it[Keys.scopedChallengeBaseKey(pid)] = baseAmount.coerceAtLeast(1.0)
            it[Keys.scopedChallengeGoalKey(pid)] = linkedGoalId
            if (prevMode != mode) {
                it[Keys.scopedChallengeDoneKey(pid)] = "[]"
            }
        }
    }

    suspend fun setChallengeCompletedDays(days: Set<Int>) {
        context.dataStore.edit {
            val pid = (it[Keys.ACTIVE_PROFILE_ID] ?: 1L).coerceAtLeast(1L)
            it[Keys.scopedChallengeDoneKey(pid)] = encodeIntSet(days)
        }
    }

    suspend fun setEffectsLevel(level: EffectsLevel) {
        context.dataStore.edit {
            it[Keys.EFFECTS_LEVEL] = level.name
            it[Keys.REDUCE_MOTION] = (level == EffectsLevel.OFF)
        }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
    }

    fun verifyPin(enteredPin: String, storedHash: String): Boolean {
        if (storedHash.isEmpty()) return true
        return hashPin(enteredPin) == storedHash
    }

    fun hashPinForProfile(pin: String): String = hashPin(pin)

    private fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(("taka_motion_salt_$pin").toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun generateWalletCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return "TM-" + (1..6).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }

    private fun decodeDoubleMap(raw: String?, defaults: Map<String, Double>): Map<String, Double> {
        val result = defaults.toMutableMap()
        if (raw.isNullOrBlank()) return result
        runCatching {
            val obj = JSONObject(raw)
            obj.keys().forEach { key ->
                val v = obj.optDouble(key, Double.NaN)
                if (!v.isNaN() && v >= 0.0) result[key] = v
            }
        }
        return result
    }

    private fun encodeDoubleMap(map: Map<String, Double>): String =
        JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

    private fun decodeCalcHistory(raw: String?): List<CalcHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(CalcHistoryEntry(o.getString("expr"), o.getString("res")))
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeCalcHistory(list: List<CalcHistoryEntry>): String =
        JSONArray().apply {
            list.forEach { item ->
                put(JSONObject().apply {
                    put("expr", item.expression)
                    put("res", item.result)
                })
            }
        }.toString()

    private fun decodeStringSet(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) add(arr.getString(i))
            }
        }.getOrDefault(emptySet())
    }

    private fun encodeStringSet(set: Set<String>): String =
        JSONArray().apply { set.forEach { put(it) } }.toString()

    private fun decodeIntSet(raw: String?): Set<Int> {
        if (raw.isNullOrBlank()) return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) add(arr.getInt(i))
            }
        }.getOrDefault(emptySet())
    }

    private fun encodeIntSet(set: Set<Int>): String =
        JSONArray().apply { set.forEach { put(it) } }.toString()

    companion object {
        fun computeLockoutDurationMillis(failedAttempts: Int): Long {
            if (failedAttempts < 5) return 0L
            val exponent = (failedAttempts - 5).coerceAtMost(6)
            return 30_000L * (1L shl exponent)
        }
    }
}
