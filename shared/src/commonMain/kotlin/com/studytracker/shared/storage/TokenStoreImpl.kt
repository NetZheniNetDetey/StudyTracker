package com.studytracker.shared.storage

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.studytracker.shared.storage.ext.get
import com.studytracker.shared.storage.ext.getFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

internal class TokenStoreImpl(
    prefsFactory: AppPrefsFactory,
) : TokenStore {

    private val prefs: AppPrefs = prefsFactory.create(PREFS_FILE)

    override val accessToken: Flow<String?> = prefs.getFlow(ACCESS_KEY)
    override val refreshToken: Flow<String?> = prefs.getFlow(REFRESH_KEY)
    override val isLoggedIn: Flow<Boolean> = prefs.getFlow(REFRESH_KEY).map { !it.isNullOrBlank() }

    override suspend fun currentAccess(): String? = prefs.get(ACCESS_KEY)
    override suspend fun currentRefresh(): String? = prefs.get(REFRESH_KEY)

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun deviceId(): String {
        prefs.get(DEVICE_KEY)?.let { return it }
        val generated = Uuid.random().toString()
        prefs.edit { it[DEVICE_KEY] = generated }
        return generated
    }

    override suspend fun setTokens(accessToken: String, refreshToken: String) {
        prefs.edit {
            it[ACCESS_KEY] = accessToken
            it[REFRESH_KEY] = refreshToken
        }
    }

    override suspend fun clear() {
        prefs.edit {
            it.remove(ACCESS_KEY)
            it.remove(REFRESH_KEY)
        }
    }

    private companion object {
        const val PREFS_FILE = "auth"
        val ACCESS_KEY = stringPreferencesKey("access_token")
        val REFRESH_KEY = stringPreferencesKey("refresh_token")
        val DEVICE_KEY = stringPreferencesKey("device_id")
    }
}
