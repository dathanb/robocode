package com.bnorm.robocode.gh

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.BufferedSource

internal object GitHub {
    private val client = OkHttpClient()
    private val mapper = ObjectMapper().apply {
        disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        registerModule(KotlinModule())
    }

    private const val GITHUB_ROBOCODE_RELEASES = "https://api.github.com/repos/robo-code/robocode/releases"
    private val ROBOCODE_FILE_REGEX = "robocode-([0-9.]+)-setup.jar".toRegex()

    fun download(url: String): BufferedSource {
        val request = Request.Builder().get().url(url).build()
        val response = client.newCall(request).execute()
        if (!response.isSuccessful) error("")
        return response.body!!.source()
    }

    fun getDownloadUrlForLatestSetupJar(): String {
        val request = Request.Builder().get().url(GITHUB_ROBOCODE_RELEASES).build()
        val response = client.newCall(request).execute()
        if (!response.isSuccessful) error("")
        val typeRef: TypeReference<List<Release>> = object : TypeReference<List<Release>>() {}
        val releases: List<Release> = mapper.readValue(response.body!!.string(), typeRef)
        // assume the first release is the right one
        val latestRelease = releases[0]
        // the asset we want is whichever one's name matches the regex
        val asset = latestRelease.assets.firstOrNull { ROBOCODE_FILE_REGEX.matches(it.name) } ?: error("Could not find download url for latest release")
        return asset.browserDownloadUrl
    }
}