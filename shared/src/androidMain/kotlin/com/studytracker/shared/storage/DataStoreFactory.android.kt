package com.studytracker.shared.storage

import android.content.Context
import androidx.datastore.dataStoreFile

public class DataStoreFactory(
    private val context: Context,
) : AppPrefsFactory {

    override fun create(fileName: String): AppPrefs =
        createDataStore(
            producePath = { context.dataStoreFile("$fileName$DATASTORE_FILE_EXT").absolutePath },
        )
}
