package com.studytracker.shared.storage

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import okio.Path.Companion.toPath

internal const val DATASTORE_FILE_EXT = ".preferences_pb"

internal fun createDataStore(
    producePath: () -> String,
): AppPrefs =
    PreferenceDataStoreFactory.createWithPath(
        corruptionHandler = null,
        migrations = emptyList(),
        produceFile = { producePath().toPath() },
    )
