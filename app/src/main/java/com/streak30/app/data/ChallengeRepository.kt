package com.streak30.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.streak30.app.domain.ActivityLevel
import com.streak30.app.domain.DailyLog
import com.streak30.app.domain.DailyLogCodec
import com.streak30.app.domain.DailyTask
import com.streak30.app.domain.Gender
import com.streak30.app.domain.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.streak30DataStore: DataStore<Preferences> by preferencesDataStore(
    name = "streak30_lose5kg_prefs"
)

data class StoredChallengeData(
    val profile: UserProfile,
    val logsByDate: Map<LocalDate, DailyLog>
)

class ChallengeRepository(private val context: Context) {

    private object Keys {
        val START_DATE = stringPreferencesKey("start_date_iso")
        val START_WEIGHT_KG = doublePreferencesKey("start_weight_kg")
        val TARGET_LOSS_KG = doublePreferencesKey("target_loss_kg")
        val HEIGHT_CM = intPreferencesKey("height_cm")
        val AGE = intPreferencesKey("age")
        val GENDER = stringPreferencesKey("gender")
        val ACTIVITY_LEVEL = stringPreferencesKey("activity_level")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val DAILY_LOGS = stringPreferencesKey("daily_logs_encoded")
    }

    val dataFlow: Flow<StoredChallengeData> = context.streak30DataStore.data.map { prefs ->
        val startDate = prefs[Keys.START_DATE]
            ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: LocalDate.now()
        val gender = prefs[Keys.GENDER]
            ?.let { runCatching { Gender.valueOf(it) }.getOrNull() }
            ?: Gender.MALE
        val activity = prefs[Keys.ACTIVITY_LEVEL]
            ?.let { runCatching { ActivityLevel.valueOf(it) }.getOrNull() }
            ?: ActivityLevel.MODERATE

        val profile = UserProfile(
            startDate = startDate,
            startWeightKg = prefs[Keys.START_WEIGHT_KG] ?: 70.0,
            targetLossKg = prefs[Keys.TARGET_LOSS_KG] ?: 5.0,
            heightCm = prefs[Keys.HEIGHT_CM] ?: 170,
            age = prefs[Keys.AGE] ?: 26,
            gender = gender,
            activityLevel = activity,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 30
        )
        val logs = DailyLogCodec.decode(prefs[Keys.DAILY_LOGS])
        StoredChallengeData(profile = profile, logsByDate = logs)
    }

    suspend fun getSnapshot(): StoredChallengeData = dataFlow.first()

    suspend fun toggleTask(date: LocalDate, task: DailyTask) {
        context.streak30DataStore.edit { prefs ->
            ensureStartDateSaved(prefs)
            val logs = DailyLogCodec.decode(prefs[Keys.DAILY_LOGS]).toMutableMap()
            val existing = logs[date] ?: DailyLog(date = date)
            val updatedTasks = if (task in existing.completedTasks) {
                existing.completedTasks - task
            } else {
                existing.completedTasks + task
            }
            logs[date] = existing.copy(completedTasks = updatedTasks)
            prefs[Keys.DAILY_LOGS] = DailyLogCodec.encode(logs)
        }
    }

    suspend fun logWeight(date: LocalDate, weightKg: Double) {
        val sanitized = weightKg.coerceIn(30.0, 250.0)
        context.streak30DataStore.edit { prefs ->
            ensureStartDateSaved(prefs)
            val logs = DailyLogCodec.decode(prefs[Keys.DAILY_LOGS]).toMutableMap()
            val existing = logs[date] ?: DailyLog(date = date)
            logs[date] = existing.copy(weightKg = sanitized)
            prefs[Keys.DAILY_LOGS] = DailyLogCodec.encode(logs)
        }
    }

    suspend fun updateProfile(
        startWeightKg: Double,
        targetLossKg: Double,
        heightCm: Int,
        age: Int,
        gender: Gender,
        activityLevel: ActivityLevel
    ) {
        context.streak30DataStore.edit { prefs ->
            ensureStartDateSaved(prefs)
            prefs[Keys.START_WEIGHT_KG] = startWeightKg.coerceIn(35.0, 250.0)
            prefs[Keys.TARGET_LOSS_KG] = targetLossKg.coerceIn(1.0, 20.0)
            prefs[Keys.HEIGHT_CM] = heightCm.coerceIn(120, 230)
            prefs[Keys.AGE] = age.coerceIn(15, 90)
            prefs[Keys.GENDER] = gender.name
            prefs[Keys.ACTIVITY_LEVEL] = activityLevel.name
        }
    }

    suspend fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.streak30DataStore.edit { prefs ->
            ensureStartDateSaved(prefs)
            prefs[Keys.REMINDER_ENABLED] = enabled
            prefs[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun resetChallenge(newStartDate: LocalDate = LocalDate.now()) {
        context.streak30DataStore.edit { prefs ->
            prefs[Keys.START_DATE] = newStartDate.toString()
            prefs.remove(Keys.DAILY_LOGS)
        }
    }

    private fun ensureStartDateSaved(prefs: androidx.datastore.preferences.core.MutablePreferences) {
        if (prefs[Keys.START_DATE] == null) {
            prefs[Keys.START_DATE] = LocalDate.now().toString()
        }
    }
}
