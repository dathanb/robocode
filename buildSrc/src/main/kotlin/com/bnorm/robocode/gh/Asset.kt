package com.bnorm.robocode.gh

import com.fasterxml.jackson.annotation.JsonProperty

internal data class Asset (
    val url: String,
    val id: String,
    val name: String,
    @JsonProperty("created_at")
    val createdAt: String,
    @JsonProperty("browser_download_url")
    val browserDownloadUrl: String,
)
