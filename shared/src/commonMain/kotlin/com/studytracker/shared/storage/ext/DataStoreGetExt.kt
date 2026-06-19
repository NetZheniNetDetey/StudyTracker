package com.studytracker.shared.storage.ext

import androidx.datastore.preferences.core.Preferences
import com.studytracker.shared.storage.AppPrefs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

public fun <T> AppPrefs.getFlow(
    key: Preferences.Key<T>,
): Flow<T?> =
    data.map { it[key] }

public fun <T> AppPrefs.getFlow(
    key: Preferences.Key<T>,
    default: T,
): Flow<T> =
    data.map { it[key] ?: default }

public suspend fun <T> AppPrefs.get(
    key: Preferences.Key<T>,
): T? = data.first()[key]
