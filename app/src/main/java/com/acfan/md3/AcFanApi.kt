package com.acfan.md3

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.*
import java.io.IOException
import java.util.concurrent.TimeUnit

class AcFanApi {
    private val client = OkHttpClient.Builder().callTimeout(15, TimeUnit.SECONDS).build()
    @Volatile var baseUrl = "https://acFGKFw9.ailbf9c3.work"

    fun get(path: String, params: Map<String, String> = emptyMap(), callback: (Result<JsonObject>) -> Unit) {
        val query = if (params.isEmpty()) "" else "?" + params.entries.joinToString("&") { "\${it.key}=\${java.net.URLEncoder.encode(it.value, "UTF-8")}" }
        val url = baseUrl.trimEnd('/') + "/api/" + path + query
        val req = Request.Builder().url(url).header("Accept", "application/json").get().build()
        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = callback(Result.failure(e))
            override fun onResponse(call: Call, response: Response) {
                response.use {
                    val body = it.body?.string().orEmpty()
                    try { callback(Result.success(JsonParser.parseString(body).asJsonObject)) }
                    catch (e: Exception) { callback(Result.failure(e)) }
                }
            }
        })
    }
}
