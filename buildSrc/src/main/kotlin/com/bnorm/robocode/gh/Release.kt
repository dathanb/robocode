package com.bnorm.robocode.gh

import com.fasterxml.jackson.annotation.JsonProperty

internal data class Release (
    val url: String,
    @JsonProperty("created_at")
    val createdAt: String,
    val assets: List<Asset>
)
