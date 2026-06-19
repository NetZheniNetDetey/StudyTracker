package com.studytracker.shared.data.auth.mapper

import com.studytracker.shared.data.auth.remote.dto.DeviceDto
import com.studytracker.shared.data.auth.remote.dto.LoginRequest
import com.studytracker.shared.data.auth.remote.dto.OsType
import com.studytracker.shared.data.auth.remote.dto.RegisterRequest
import com.studytracker.shared.domain.auth.model.RegisterParams
import com.studytracker.shared.platform.PlatformInfo

internal fun PlatformInfo.toDeviceDto(deviceId: String): DeviceDto = DeviceDto(
    uuid = deviceId,
    os = OsType.ANDROID,
    osVersion = osVersion,
    appVersion = appVersion,
    model = deviceModel,
)

internal fun RegisterParams.toRequest(device: DeviceDto): RegisterRequest = RegisterRequest(
    email = email,
    password = password,
    firstName = firstName,
    lastName = lastName,
    middleName = middleName,
    device = device,
)

internal fun loginRequest(email: String, password: String, device: DeviceDto): LoginRequest =
    LoginRequest(email = email, password = password, device = device)
