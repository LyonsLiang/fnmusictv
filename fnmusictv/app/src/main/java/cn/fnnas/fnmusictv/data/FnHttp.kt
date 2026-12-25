package cn.fnnas.fnmusictv.data

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.Buffer
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

object FnSession {
    @Volatile var baseUrl: String = "http://192.168.1.100:5666"
    @Volatile var token: String? = null
    @Volatile var userName: String? = null
    @Volatile var serverName: String? = null
    @Volatile var serverVersion: String? = null
    @Volatile var deviceId: String = "0123456789abcdef0123456789abcdef"

    /** NAS 访问码（未启用时为空）；非空时按参考客户端的约定随请求发送。 */
    @Volatile var accessCode: String? = null
}

object FnCrypto {
    private const val API_SECRET = "NDzZTVxnRKP8Z0jXg1VAMonaG8akvh"
    private const val API_KEY = "6D5602D4-A342-4799-A0F0-BB795E7167D0"

    private fun hex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            val v = b.toInt() and 0xFF
            if (v < 0x10) sb.append('0')
            sb.append(Integer.toHexString(v))
        }
        return sb.toString()
    }

    fun md5(value: String): String = hex(MessageDigest.getInstance("MD5").digest(value.toByteArray(Charsets.UTF_8)))

    fun sha256(value: String): String =
        hex(MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8)))

    fun authx(pathname: String, method: String, queryString: String, body: String?): String {
        val source = if (method.equals("GET", true)) queryString else (body ?: "")
        val bodyHash = md5(source)
        val nonce = (100000 + (Math.random() * 899999).toInt()).toString()
        val timestamp = System.currentTimeMillis().toString()
        val sign = md5(listOf(API_SECRET, pathname, nonce, timestamp, bodyHash, API_KEY).joinToString("_"))
        return "nonce=$nonce&timestamp=$timestamp&sign=$sign"
    }
}

/** 所有请求统一签名 + 自动带 Cookie，供 API、封面（Coil）与音频流（ExoPlayer）共用。 */
object FnHttp {
    private val signer = Interceptor { chain ->
        val original = chain.request()
        val url = original.url
        if (!url.encodedPath.startsWith("/music/api/v1/")) return@Interceptor chain.proceed(original)

        val bodyText = original.body?.let { body ->
            val buffer = Buffer()
            body.writeTo(buffer)
            buffer.readUtf8()
        }
        val query = if (original.method.equals("GET", true)) {
            url.queryParameterNames.sorted().joinToString("&") { name ->
                "$name=${url.queryParameter(name).orEmpty()}"
            }
        } else ""
        val builder = original.newBuilder()
            .header("authx", FnCrypto.authx(url.encodedPath, original.method, query, bodyText))
        if (url.encodedPath.contains("/static/")) {
            builder.header("Accept", "image/*")
        } else if (!url.encodedPath.contains("/track/stream")) {
            builder.header("Accept", "application/json")
        }
        FnSession.token?.let { builder.header("Cookie", "music-token=$it") }
        FnSession.accessCode?.takeIf { it.isNotBlank() }?.let { code ->
            val encoded = android.util.Base64.encodeToString(code.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
            builder.header("x-access-code", encoded)
            builder.header("x-access-source", "app")
        }
        chain.proceed(builder.build())
    }

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(signer)
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    fun apiUrl(path: String, params: Map<String, String?> = emptyMap()): String {
        val sb = StringBuilder(FnSession.baseUrl.trimEnd('/')).append(path)
        val pairs = params.filterValues { it != null }
        if (pairs.isNotEmpty()) {
            sb.append('?')
            var first = true
            for ((k, v) in pairs) {
                if (!first) sb.append('&')
                first = false
                sb.append(URLEncoder.encode(k, "UTF-8")).append('=')
                    .append(URLEncoder.encode(v, "UTF-8"))
            }
        }
        return sb.toString()
    }

    fun jsonBody(json: String): RequestBody = json.toRequestBody("application/json; charset=utf-8".toMediaType())

    fun coverUrl(coverId: String?, size: Int = 600): String? {
        if (coverId.isNullOrBlank()) return null
        return FnSession.baseUrl.trimEnd('/') + "/music/api/v1/static/cover?coverId=" +
            URLEncoder.encode(coverId, "UTF-8") + "&size=$size"
    }

    fun streamUrl(trackGuid: String): String =
        FnSession.baseUrl.trimEnd('/') + "/music/api/v1/track/stream?guid=" +
            URLEncoder.encode(trackGuid, "UTF-8")
}
