# StudyTracker — интеграция бэкенда в Android-приложение

Полный бриф для подключения REST-бэкенда StudyTracker к этому приложению (`com.studytracker`,
classic Views + coroutines, minSdk 24). Самодостаточный: по нему можно сделать всю интеграцию
с нуля в отдельной сессии. Бэкенд: Ktor, JWT (access + refresh с ротацией), Postgres, MinIO.

Интерактивная спека: `https://studytracker-api.disspear574.ru/swagger` (Swagger UI).

---

## 0. Базовые факты

| | |
|---|---|
| Base URL (prod) | `https://studytracker-api.disspear574.ru` |
| Base URL (local) | `http://10.0.2.2:8080` (эмулятор → localhost хоста) |
| API префикс | `/api/v1` → Retrofit baseUrl = `https://studytracker-api.disspear574.ru/api/v1/` (со слешем в конце!) |
| Контент | JSON (`Content-Type: application/json`) |
| Auth | `Authorization: Bearer <accessToken>` на защищённых ручках |
| Время | даты `YYYY-MM-DD`, время `HH:mm`, timestamp — ISO-8601 UTC с `Z` |

Уже есть в манифесте: `INTERNET`, `POST_NOTIFICATIONS`. Для локального `http://` (не prod) нужен
`android:usesCleartextTraffic` или network-security-config (см. §11).

---

## 1. Что добавить в стек (app/build.gradle, Groovy)

Сейчас сетевого слоя нет. Минимально:

```groovy
plugins {
    id 'com.android.application'
    id 'org.jetbrains.kotlin.android'
    id 'org.jetbrains.kotlin.plugin.serialization' version '<совпадает с версией kotlin в корневом build.gradle>'
}

dependencies {
    // network
    implementation 'com.squareup.retrofit2:retrofit:2.11.0'
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'
    implementation 'com.squareup.okhttp3:logging-interceptor:4.12.0'
    implementation 'org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3'
    implementation 'com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter:1.0.0'
    // безопасное хранение токенов
    implementation 'androidx.security:security-crypto:1.1.0-alpha06'
}
```

Альтернатива конвертеру: Moshi/Gson — проще, но `kotlinx.serialization` 1:1 ложится на DTO бэка.
DI можно не тащить (приложение классическое) — хватит ручного синглтона `Network` (§8).

Предлагаемый пакетный layout:
```
com.studytracker.data.remote
  ├─ ApiClient.kt          // OkHttp + Retrofit + Json
  ├─ TokenStore.kt         // EncryptedSharedPreferences
  ├─ AuthInterceptor.kt    // Bearer
  ├─ TokenAuthenticator.kt // refresh при 401 (single-flight!)
  ├─ api/ AuthApi.kt UserApi.kt TaskApi.kt
  └─ dto/ (модели ниже)
```

---

## 2. Модель аутентификации (ВАЖНО — тут главные грабли)

- **accessToken** — JWT, живёт ~1 час. Кладётся в `Authorization: Bearer`.
- **refreshToken** — непрозрачный, живёт ~30 дней. Хранится у клиента, шлётся только в `/auth/refresh` и `/auth/logout`.
- На каждом `/auth/refresh` сервер делает **ротацию**: старый refresh отзывается, выдаётся новая пара.
- **Детект переиспользования:** если предъявить УЖЕ отозванный refresh — сервер считает это компрометацией и **отзывает всю цепочку токенов** → пользователя разлогинит.

### Правила клиента (соблюдать строго)
1. После `register`/`login` сохранить **обе** строки (`accessToken`, `refreshToken`).
2. К защищённым запросам добавлять `Authorization: Bearer <access>`.
3. На `401` → дёрнуть `/auth/refresh` с текущим refresh → сохранить новую пару → повторить запрос.
4. **Single-flight refresh (критично!):** при параллельных запросах несколько 401 могут одновременно
   попытаться обновиться одним и тем же старым refresh. Второй такой запрос сервер расценит как
   *reuse* и **убьёт все токены**. Поэтому refresh должен идти **под мьютексом**: первый поток
   рефрешит, остальные ждут и берут уже новый access. Реализуется через OkHttp `Authenticator` с `synchronized` (§8).
5. Если сам `/auth/refresh` вернул `401` → refresh мёртв → очистить токены и отправить на экран входа.
6. `logout`: вызвать `POST /auth/logout {refreshToken}` (отзовёт refresh на сервере) → очистить локально.
7. `accessExpiresAt` (UTC ISO с `Z`) можно использовать для проактивного refresh, но реактивный (по 401) обязателен в любом случае.
8. Хранить токены в **EncryptedSharedPreferences** (не в обычных prefs).

---

## 3. Device info (статистика)

Шлётся в `register` и `login`. Поля:

| поле | значение на Android |
|---|---|
| `uuid` | стабильный install-id: один раз сгенерить `UUID.randomUUID()` и сохранить в prefs (НЕ хардварные id) |
| `os` | `"ANDROID"` |
| `osVersion` | `Build.VERSION.RELEASE` |
| `appVersion` | `BuildConfig.VERSION_NAME` |
| `model` | `Build.MODEL` (nullable) |

---

## 4. Эндпоинты (полный справочник)

Все под `/api/v1`. 🔒 = требует `Authorization: Bearer`.

### Auth
| Метод | Путь | Тело | Ответ | Коды |
|---|---|---|---|---|
| POST | `/auth/register` | RegisterRequest | 201 AuthResponse | 201 · 400 валидация · 409 email занят |
| POST | `/auth/login` | LoginRequest | 200 AuthResponse | 200 · 400 · 401 неверные данные |
| POST | `/auth/refresh` | `{refreshToken}` | 200 TokenPairResponse | 200 · 401 |
| POST | `/auth/logout` | `{refreshToken}` | 204 (пусто) | 204 |
| POST | `/auth/forgot-password` | `{email}` | 200 (заглушка) | 200 |

### Profile 🔒
| Метод | Путь | Тело | Ответ | Коды |
|---|---|---|---|---|
| GET | `/me` | — | UserResponse | 200 · 401 |
| PATCH | `/me` | UpdateProfileRequest (любые поля) | UserResponse | 200 · 400 · 401 · 409 |
| DELETE | `/me` | — | 204 (каскад: задачи/токены/сессии) | 204 · 401 |
| POST | `/me/avatar/upload-url` | `{contentType}` | AvatarUploadUrlResponse | 200 · 400 · 401 |
| PUT | `/me/avatar` | `{objectKey}` | UserResponse | 200 · 400 · 401 · 403 |

### Tasks 🔒 (всё скоупится владельцем — чужое → 404)
| Метод | Путь | Тело | Ответ | Коды |
|---|---|---|---|---|
| GET | `/tasks?date=YYYY-MM-DD` | — | TaskListResponse | 200 · 400 · 401 |
| POST | `/tasks` | TaskRequest | 201 TaskResponse | 201 · 400 · 401 |
| GET | `/tasks/{id}` | — | TaskResponse | 200 · 401 · 404 |
| PATCH | `/tasks/{id}` | TaskRequest (полное содержимое) | TaskResponse | 200 · 400 · 401 · 404 |
| PATCH | `/tasks/{id}/complete` | `{isCompleted}` | TaskResponse | 200 · 401 · 404 |
| DELETE | `/tasks/{id}` | — | 204 | 204 · 401 · 404 |

Прогресс «3/7» на главном = `TaskListResponse.completed` / `.total` (считается сервером, отдельной ручки нет).

---

## 5. Модели (Kotlin, kotlinx.serialization)

> Все nullable-поля в **ответах** имеют `= null` по умолчанию — сервер опускает null-поля в JSON,
> без дефолта десериализация упадёт.

```kotlin
import kotlinx.serialization.Serializable

// ---- enums ----
@Serializable enum class OsType { ANDROID, IOS }
@Serializable enum class TaskColor { BLUE, RED, ORANGE, GRAY, GREEN, YELLOW, TEAL, PURPLE }
@Serializable enum class NotificationOffset { TEN_MINUTES, ONE_HOUR, ONE_DAY }

// ---- shared ----
@Serializable data class DeviceDto(
    val uuid: String, val os: OsType, val osVersion: String,
    val appVersion: String, val model: String? = null,
)
@Serializable data class FieldError(val field: String, val message: String)
@Serializable data class ErrorBody(val code: String, val message: String, val details: List<FieldError> = emptyList())
@Serializable data class ErrorResponse(val error: ErrorBody)

// ---- auth ----
@Serializable data class RegisterRequest(
    val email: String, val password: String, val firstName: String,
    val lastName: String, val middleName: String? = null, val device: DeviceDto,
)
@Serializable data class LoginRequest(val email: String, val password: String, val device: DeviceDto)
@Serializable data class RefreshRequest(val refreshToken: String)
@Serializable data class ForgotPasswordRequest(val email: String)
@Serializable data class TokenPairResponse(val accessToken: String, val refreshToken: String, val accessExpiresAt: String)
@Serializable data class AuthResponse(val tokens: TokenPairResponse, val user: UserResponse)

// ---- user ----
@Serializable data class UserResponse(
    val id: String, val email: String, val firstName: String, val lastName: String,
    val middleName: String? = null, val avatarUrl: String? = null,
)
@Serializable data class UpdateProfileRequest(
    val firstName: String? = null, val lastName: String? = null,
    val middleName: String? = null, val email: String? = null,
)
@Serializable data class AvatarUploadUrlRequest(val contentType: String)
@Serializable data class AvatarUploadUrlResponse(val uploadUrl: String, val objectKey: String, val expiresAt: String)
@Serializable data class ConfirmAvatarRequest(val objectKey: String)

// ---- tasks ----
@Serializable data class TaskRequest(
    val title: String, val description: String? = null, val date: String, val startTime: String,
    val intervalStart: String? = null, val intervalEnd: String? = null,
    val color: TaskColor, val notificationOffset: NotificationOffset? = null,
)
@Serializable data class CompleteRequest(val isCompleted: Boolean)
@Serializable data class TaskResponse(
    val id: String, val title: String, val description: String? = null,
    val date: String, val startTime: String, val intervalStart: String? = null, val intervalEnd: String? = null,
    val color: TaskColor, val notificationOffset: NotificationOffset? = null,
    val isCompleted: Boolean, val createdAt: String, val updatedAt: String,
)
@Serializable data class TaskListResponse(val items: List<TaskResponse>, val completed: Int, val total: Int)
```

Цвет хранится как enum — **hex-маппинг владеет клиент** (подгони под Figma):
```kotlin
val TaskColor.hex: String get() = when (this) {
    TaskColor.BLUE -> "#2F6BFF"; TaskColor.RED -> "#FF3B30"; TaskColor.ORANGE -> "#FF9500"
    TaskColor.GRAY -> "#8E8E93"; TaskColor.GREEN -> "#34C759"; TaskColor.YELLOW -> "#FFCC00"
    TaskColor.TEAL -> "#30C0C6"; TaskColor.PURPLE -> "#AF52DE"
}
```

---

## 6. Retrofit-интерфейсы

```kotlin
import retrofit2.http.*

interface AuthApi {
    @POST("auth/register") suspend fun register(@Body body: RegisterRequest): AuthResponse
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): AuthResponse
    @POST("auth/refresh") suspend fun refresh(@Body body: RefreshRequest): TokenPairResponse
    @POST("auth/logout") suspend fun logout(@Body body: RefreshRequest)
    @POST("auth/forgot-password") suspend fun forgotPassword(@Body body: ForgotPasswordRequest)
}

interface UserApi {
    @GET("me") suspend fun me(): UserResponse
    @PATCH("me") suspend fun updateProfile(@Body body: UpdateProfileRequest): UserResponse
    @DELETE("me") suspend fun deleteAccount()
    @POST("me/avatar/upload-url") suspend fun avatarUploadUrl(@Body body: AvatarUploadUrlRequest): AvatarUploadUrlResponse
    @PUT("me/avatar") suspend fun confirmAvatar(@Body body: ConfirmAvatarRequest): UserResponse
}

interface TaskApi {
    @GET("tasks") suspend fun list(@Query("date") date: String): TaskListResponse
    @POST("tasks") suspend fun create(@Body body: TaskRequest): TaskResponse
    @GET("tasks/{id}") suspend fun get(@Path("id") id: String): TaskResponse
    @PATCH("tasks/{id}") suspend fun update(@Path("id") id: String, @Body body: TaskRequest): TaskResponse
    @PATCH("tasks/{id}/complete") suspend fun complete(@Path("id") id: String, @Body body: CompleteRequest): TaskResponse
    @DELETE("tasks/{id}") suspend fun delete(@Path("id") id: String)
}
```

---

## 7. Хранилище токенов

```kotlin
class TokenStore(context: Context) {
    private val prefs = EncryptedSharedPreferences.create(
        context, "auth",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )
    var access: String? get() = prefs.getString("a", null); set(v) { prefs.edit().putString("a", v).apply() }
    var refresh: String? get() = prefs.getString("r", null); set(v) { prefs.edit().putString("r", v).apply() }
    val deviceId: String get() = prefs.getString("dev", null) ?: UUID.randomUUID().toString().also { prefs.edit().putString("dev", it).apply() }
    fun save(t: TokenPairResponse) { access = t.accessToken; refresh = t.refreshToken }
    fun clear() { prefs.edit().remove("a").remove("r").apply() }
    val isLoggedIn get() = refresh != null
}
```

---

## 8. OkHttp + Retrofit (interceptor + single-flight authenticator)

```kotlin
class AuthInterceptor(private val tokens: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        // не вешаем Bearer на auth-эндпоинты и на чужие хосты (presigned MinIO)
        val skip = req.url.encodedPath.contains("/auth/") || !req.url.host.contains("studytracker-api.disspear574.ru")
        val access = tokens.access
        val out = if (!skip && access != null) req.newBuilder().header("Authorization", "Bearer $access").build() else req
        return chain.proceed(out)
    }
}

// refresh строго под локом: повторные 401 ждут и берут уже свежий токен
class TokenAuthenticator(private val tokens: TokenStore, private val authApiLazy: () -> AuthApi) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        val refresh = tokens.refresh ?: return null
        synchronized(this) {
            val current = tokens.access
            val sent = response.request.header("Authorization")?.removePrefix("Bearer ")
            // другой поток уже обновил — просто повторяем с новым access
            if (current != null && current != sent) {
                return response.request.newBuilder().header("Authorization", "Bearer $current").build()
            }
            return try {
                val pair = runBlocking { authApiLazy().refresh(RefreshRequest(refresh)) } // блокирующий вызов отдельным retrofit БЕЗ authenticator
                tokens.save(pair)
                response.request.newBuilder().header("Authorization", "Bearer ${pair.accessToken}").build()
            } catch (e: Exception) {
                tokens.clear()   // refresh мёртв → разлогин
                null
            }
        }
    }
}

object ApiClient {
    private const val BASE = "https://studytracker-api.disspear574.ru/api/v1/"
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    fun build(tokens: TokenStore): Retrofit {
        // отдельный «голый» retrofit для refresh, чтобы не зациклить authenticator
        val bare = Retrofit.Builder().baseUrl(BASE)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(OkHttpClient()).build()
        val authApi = bare.create(AuthApi::class.java)

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokens))
            .authenticator(TokenAuthenticator(tokens) { authApi })
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }) // убрать в release
            .build()

        return Retrofit.Builder().baseUrl(BASE)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(client).build()
    }
}
```
`asConverterFactory` — из `retrofit2-kotlinx-serialization-converter`. `Json { explicitNulls = false }`
важен для симметрии с сервером.

---

## 9. Аватар (3 шага, отдельный хост)

1. `POST /me/avatar/upload-url {contentType:"image/png"}` → `{uploadUrl, objectKey, expiresAt}`.
2. **PUT картинки напрямую в MinIO** по `uploadUrl` (это полный URL на `minio-api.disspear574.ru`,
   НЕ через Retrofit baseUrl, и БЕЗ `Authorization` — ссылка уже подписана). Заголовок `Content-Type`
   должен совпадать с тем, что просили:
   ```kotlin
   suspend fun putAvatar(uploadUrl: String, bytes: ByteArray, contentType: String) =
       withContext(Dispatchers.IO) {
           val req = Request.Builder().url(uploadUrl)
               .put(bytes.toRequestBody(contentType.toMediaType())).build()
           OkHttpClient().newCall(req).execute().use { check(it.isSuccessful) }
       }
   ```
3. `PUT /me/avatar {objectKey}` — сервер проверит, что объект загружен и это `image/*`, и вернёт `UserResponse` с `avatarUrl`.

`avatarUrl` в ответах — presigned GET с коротким TTL: **не кэшировать надолго**, перезапрашивать
`GET /me` когда нужно показать. (Картинку для UI грузить обычной image-либой, напр. Coil/Glide.)

---

## 10. Форматы и обработка ошибок

- `date` = `LocalDate` `"2026-06-01"`; `startTime`/`interval*` = `"HH:mm"` (`"09:00"`); `createdAt/updatedAt/accessExpiresAt` = ISO-8601 UTC (`"...Z"`).
- На любом не-2xx тело = `ErrorResponse` `{error:{code,message,details[]}}`. Коды:

| HTTP | code | UX |
|---|---|---|
| 400 | `VALIDATION_ERROR` | показать `details[].field`/`message` под полями |
| 401 | `UNAUTHORIZED`/`TOKEN_*` | refresh → если не вышло, экран входа |
| 403 | `FORBIDDEN` | «нет доступа» |
| 404 | `NOT_FOUND` | задача/ресурс не найден |
| 409 | `CONFLICT` | email занят |
| 429 | `RATE_LIMITED` | «слишком часто, подождите» |
| 500 | `INTERNAL` | общая ошибка |

Хелпер: ловить `HttpException`, парсить `e.response()?.errorBody()?.string()` в `ErrorResponse`.

---

## 11. Привязка к экранам (из Figma) и к текущему коду

В приложении уже есть `data/repository/TaskRepository.kt` (локальный) — добавить remote-источник и
маппинг `TaskResponse` ↔ доменная модель экранов.

| Экран | Запрос |
|---|---|
| Вход | `POST /auth/login` |
| Регистрация / «Вы зарегистрированы» | `POST /auth/register` |
| Главный «Мое обучение» | `GET /tasks?date=<сегодня>` (+ прогресс `completed/total`) |
| Описание задачи | `GET /tasks/{id}`, чекбокс → `PATCH /tasks/{id}/complete` |
| Добавление/редактирование задачи (цвет/дата/время/интервал/уведомление) | `POST /tasks` / `PATCH /tasks/{id}` |
| Удаление (корзина) | `DELETE /tasks/{id}` |
| Профиль | `GET /me`, `PATCH /me`, аватар (§9), «Удалить аккаунт» → `DELETE /me`, «Выйти» → `POST /auth/logout` + clear |
| «Забыли пароль?» | `POST /auth/forgot-password` (заглушка — просто 200) |

Локальный cleartext (если тестишь по `http://10.0.2.2:8080`): добавить
`res/xml/network_security_config.xml` с `<domain>10.0.2.2</domain> cleartextTrafficPermitted="true"`
и сослаться в манифесте; prod — только HTTPS.

---

## 12. План интеграции (по шагам)
1. Добавить зависимости (§1) + serialization-плагин.
2. Положить модели (§5), api-интерфейсы (§6), `TokenStore` (§7), `ApiClient` + interceptor/authenticator (§8).
3. Репозитории: `AuthRepository` (register/login/logout, сохранение токенов), `UserRepository`, `TaskRepository` (remote) — все suspend, ошибки → sealed `Result`.
4. ViewModel'и экранов дергают репозитории; стартовый роутинг по `tokenStore.isLoggedIn`.
5. Device info (§3) подставлять в register/login.
6. Аватар-флоу (§9). Картинки — Coil/Glide.
7. Обработка ошибок (§10) + единый показ.
8. Прогон по prod (`https://studytracker-api.disspear574.ru`), сверка со Swagger.

## 13. Чеклист граблей
- [ ] **Single-flight refresh** (иначе reuse-detect разлогинит) — §2/§8.
- [ ] Refresh-retrofit БЕЗ своего authenticator (иначе рекурсия).
- [ ] `Json { explicitNulls = false; ignoreUnknownKeys = true }`; nullable-поля ответов с `= null`.
- [ ] baseUrl со слешем на конце; пути без ведущего слеша.
- [ ] Bearer НЕ вешать на presigned MinIO PUT и на `/auth/*`.
- [ ] Не слать `userId` — сервер берёт из токена; чужая задача → 404.
- [ ] email регистронезависим (сервер нормализует) — можно не лоуэркейсить, но и не ломается.
- [ ] presigned `avatarUrl`/`uploadUrl` протухают — перезапрашивать.
- [ ] токены в EncryptedSharedPreferences; на refresh-fail — clear + экран входа.
- [ ] logout: сначала `POST /auth/logout`, потом clear.
