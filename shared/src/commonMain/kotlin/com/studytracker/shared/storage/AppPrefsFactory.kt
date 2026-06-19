package com.studytracker.shared.storage

public interface AppPrefsFactory {

    public fun create(fileName: String): AppPrefs
}
