package com.example.athletiq.feature.profile.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.athletiq.feature.profile.data.local.dao.UserDao
import com.example.athletiq.feature.profile.data.local.entity.UserEntity
import com.example.athletiq.feature.profile.domain.model.PlayerLevel
import com.example.athletiq.feature.profile.domain.model.UserProfile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userDao: UserDao
) {
    private val dataStore = context.dataStore

    companion object {
        val IS_ONBOARDING_COMPLETED = booleanPreferencesKey("is_onboarding_completed")
        val USERNAME = stringPreferencesKey("username")
        val EMAIL = stringPreferencesKey("email")
        val PASSWORD = stringPreferencesKey("password")
        val FIRST_NAME = stringPreferencesKey("first_name")
        val LAST_NAME = stringPreferencesKey("last_name")
        val DOB = stringPreferencesKey("dob")
        val SPORT = stringPreferencesKey("sport")
        val SKILL_LEVEL = stringPreferencesKey("skill_level")
        val PLAYER_LEVEL = stringPreferencesKey("player_level")
        val TRAINING_AVAILABILITY = stringSetPreferencesKey("training_availability")
        val PRIMARY_GOALS = stringSetPreferencesKey("primary_goals")
        val INJURY_HISTORY = stringSetPreferencesKey("injury_history")
        val AVATAR_URI = stringPreferencesKey("avatar_uri")
    }

    val isOnboardingCompleted: Flow<Boolean> = dataStore.data.map { it[IS_ONBOARDING_COMPLETED] ?: false }

    val userProfile: Flow<UserProfile> = dataStore.data.map { prefs ->
        val rawLevel = prefs[PLAYER_LEVEL] ?: PlayerLevel.AMATEUR.name
        val level = try { PlayerLevel.valueOf(rawLevel) } catch (e: Exception) { PlayerLevel.AMATEUR }
        UserProfile(
            username = prefs[USERNAME] ?: "",
            email = prefs[EMAIL] ?: "",
            firstName = prefs[FIRST_NAME] ?: "",
            lastName = prefs[LAST_NAME] ?: "",
            dob = prefs[DOB] ?: "",
            sport = "Tenis",
            skillLevel = prefs[SKILL_LEVEL] ?: "",
            playerLevel = level,
            trainingAvailability = prefs[TRAINING_AVAILABILITY] ?: emptySet(),
            primaryGoals = prefs[PRIMARY_GOALS] ?: emptySet(),
            injuryHistory = prefs[INJURY_HISTORY] ?: emptySet(),
            avatarUri = prefs[AVATAR_URI]
        )
    }

    val allUsers: Flow<List<UserProfile>> = userDao.getAllUsers().map { entities ->
        entities.map { user ->
            UserProfile(
                username = user.username,
                email = user.email,
                firstName = user.firstName,
                lastName = user.lastName,
                dob = user.dob,
                sport = "Tenis",
                skillLevel = user.skillLevel,
                playerLevel = user.playerLevel,
                trainingAvailability = user.trainingAvailability,
                primaryGoals = user.primaryGoals,
                injuryHistory = user.injuryHistory,
                avatarUri = user.avatarUri
            )
        }
    }

    suspend fun isUsernameTaken(username: String): Boolean {
        return userDao.isUsernameTaken(username)
    }
    
    suspend fun saveOnboardingData(
        username: String,
        email: String = "",
        password: String,
        firstName: String,
        lastName: String,
        dob: String,
        sport: String = "Tenis",
        skillLevel: String,
        playerLevel: PlayerLevel = PlayerLevel.AMATEUR,
        trainingAvailability: Set<String>,
        primaryGoals: Set<String>,
        injuryHistory: Set<String>
    ) {
        val userEntity = UserEntity(
            username = username,
            email = email,
            password = password,
            firstName = firstName,
            lastName = lastName,
            dob = dob,
            sport = "Tenis",
            skillLevel = skillLevel,
            playerLevel = playerLevel,
            trainingAvailability = trainingAvailability,
            primaryGoals = primaryGoals,
            injuryHistory = injuryHistory
        )
        userDao.insertUser(userEntity)

        dataStore.edit { prefs ->
            prefs[USERNAME] = username
            prefs[EMAIL] = email
            prefs[PASSWORD] = password
            prefs[FIRST_NAME] = firstName
            prefs[LAST_NAME] = lastName
            prefs[DOB] = dob
            prefs[SPORT] = "Tenis"
            prefs[SKILL_LEVEL] = skillLevel
            prefs[PLAYER_LEVEL] = playerLevel.name
            prefs[TRAINING_AVAILABILITY] = trainingAvailability
            prefs[PRIMARY_GOALS] = primaryGoals
            prefs[INJURY_HISTORY] = injuryHistory
            prefs[IS_ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun updateProfileDetails(
        sport: String = "Tenis",
        skillLevel: String,
        playerLevel: PlayerLevel = PlayerLevel.AMATEUR,
        trainingAvailability: Set<String>,
        primaryGoals: Set<String>,
        injuryHistory: Set<String>
    ) {
        dataStore.edit { prefs ->
            prefs[SPORT] = "Tenis"
            prefs[SKILL_LEVEL] = skillLevel
            prefs[PLAYER_LEVEL] = playerLevel.name
            prefs[TRAINING_AVAILABILITY] = trainingAvailability
            prefs[PRIMARY_GOALS] = primaryGoals
            prefs[INJURY_HISTORY] = injuryHistory
        }
    }

    suspend fun updateAvatarUri(uriString: String) {
        dataStore.edit { prefs ->
            prefs[AVATAR_URI] = uriString
        }
    }

    suspend fun validateLogin(usernameInput: String, passwordInput: String): Boolean {
        val user = userDao.getUserByUsername(usernameInput.trim())
        if (user != null && user.password == passwordInput) {
            dataStore.edit { prefs ->
                prefs[USERNAME] = user.username
                prefs[EMAIL] = user.email
                prefs[PASSWORD] = user.password
                prefs[FIRST_NAME] = user.firstName
                prefs[LAST_NAME] = user.lastName
                prefs[DOB] = user.dob
                prefs[SPORT] = "Tenis"
                prefs[SKILL_LEVEL] = user.skillLevel
                prefs[PLAYER_LEVEL] = user.playerLevel.name
                prefs[TRAINING_AVAILABILITY] = user.trainingAvailability
                prefs[PRIMARY_GOALS] = user.primaryGoals
                prefs[INJURY_HISTORY] = user.injuryHistory
                prefs[IS_ONBOARDING_COMPLETED] = true
                if (!user.avatarUri.isNullOrBlank()) {
                    prefs[AVATAR_URI] = user.avatarUri
                }
            }
            return true
        }
        return false
    }

    suspend fun logout() {
        dataStore.edit { prefs ->
            prefs[IS_ONBOARDING_COMPLETED] = false
        }
    }
}