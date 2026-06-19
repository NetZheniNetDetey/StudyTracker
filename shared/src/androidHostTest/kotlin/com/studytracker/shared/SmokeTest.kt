package com.studytracker.shared

import com.studytracker.shared.data.auth.remote.DefaultAuthApi
import com.studytracker.shared.data.auth.repository.AuthRepositoryImpl
import com.studytracker.shared.data.network.studyTrackerHttpClient
import com.studytracker.shared.data.task.remote.DefaultTaskApi
import com.studytracker.shared.data.task.repository.TaskRepositoryImpl
import com.studytracker.shared.data.user.remote.DefaultUserApi
import com.studytracker.shared.data.user.repository.UserRepositoryImpl
import com.studytracker.shared.domain.auth.model.RegisterParams
import com.studytracker.shared.domain.task.model.NewTask
import com.studytracker.shared.domain.task.model.NotificationOffset
import com.studytracker.shared.domain.task.model.TaskColor
import com.studytracker.shared.foundation.Either
import com.studytracker.shared.platform.PlatformInfo
import com.studytracker.shared.storage.TokenStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class SmokeTest {

    @OptIn(ExperimentalUuidApi::class, ExperimentalTime::class)
    @Test
    fun fullFlowAgainstProd() = runBlocking {
        val tokens = FakeTokenStore()
        val client = studyTrackerHttpClient(isDebug = true, tokenStore = tokens)

        val authRepo = AuthRepositoryImpl(DefaultAuthApi(client), tokens, FakePlatformInfo())
        val userRepo = UserRepositoryImpl(DefaultUserApi(client))
        val taskRepo = TaskRepositoryImpl(DefaultTaskApi(client))

        val email = "smoke-${Uuid.random()}@example.com"
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

        val register = authRepo.register(
            RegisterParams(
                email = email,
                password = "Passw0rd!23",
                firstName = "Smoke",
                lastName = "Tester",
            ),
        )
        println("register -> $register")
        assertTrue(register.isRight, "register failed: $register")
        assertTrue(tokens.currentAccess() != null, "access token not saved")

        val me = userRepo.getMe()
        println("me -> $me")
        assertTrue(me.isRight, "getMe failed: $me")

        val emptyList = taskRepo.list(today)
        println("list(today) -> $emptyList")
        assertTrue(emptyList.isRight, "list failed: $emptyList")

        val created = taskRepo.create(
            NewTask(
                title = "Smoke task",
                description = "created by SmokeTest",
                date = today,
                startTime = "09:00",
                color = TaskColor.BLUE,
                notificationOffset = NotificationOffset.ONE_HOUR,
            ),
        )
        println("create -> $created")
        assertTrue(created.isRight, "create failed: $created")
        val taskId = (created as Either.Right).b.id

        val fetched = taskRepo.get(taskId)
        println("get -> $fetched")
        assertTrue(fetched.isRight, "get failed: $fetched")

        val completed = taskRepo.setCompleted(taskId, true)
        println("complete -> $completed")
        assertTrue(completed.isRight, "complete failed: $completed")
        assertTrue((completed as Either.Right).b.isCompleted, "task not marked completed")

        val deleted = taskRepo.delete(taskId)
        println("delete -> $deleted")
        assertTrue(deleted.isRight, "delete failed: $deleted")

        val cleanup = userRepo.deleteAccount()
        println("deleteAccount -> $cleanup")
        assertTrue(cleanup.isRight, "deleteAccount failed: $cleanup")

        client.close()
    }
}

private class FakeTokenStore : TokenStore {
    private val access = MutableStateFlow<String?>(null)
    private val refresh = MutableStateFlow<String?>(null)

    override val accessToken: Flow<String?> = access
    override val refreshToken: Flow<String?> = refresh
    override val isLoggedIn: Flow<Boolean> = refresh.map { !it.isNullOrBlank() }

    override suspend fun currentAccess(): String? = access.value
    override suspend fun currentRefresh(): String? = refresh.value
    override suspend fun deviceId(): String = "smoke-test-device"

    override suspend fun setTokens(accessToken: String, refreshToken: String) {
        access.value = accessToken
        refresh.value = refreshToken
    }

    override suspend fun clear() {
        access.value = null
        refresh.value = null
    }
}

private class FakePlatformInfo : PlatformInfo {
    override val isDebug: Boolean = true
    override val osVersion: String = "14"
    override val appVersion: String = "1.0-smoke"
    override val deviceModel: String? = "JVM-HostTest"
}
