package com.studytracker.shared.platform

public interface PlatformInfo {

    public val isDebug: Boolean

    public val osVersion: String

    public val appVersion: String

    public val deviceModel: String?
}
