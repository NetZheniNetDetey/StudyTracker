package com.studytracker.shared.storage

import kotlinx.coroutines.flow.Flow

public interface TokenStore {

    public val accessToken: Flow<String?>
    public val refreshToken: Flow<String?>

    public val isLoggedIn: Flow<Boolean>

    public suspend fun currentAccess(): String?
    public suspend fun currentRefresh(): String?

    public suspend fun deviceId(): String

    public suspend fun setTokens(accessToken: String, refreshToken: String)

    public suspend fun clear()
}
