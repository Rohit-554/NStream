package io.jadu.nstream.domain.model

import io.jadu.nstream.core.content.TrailerSourceResponse

data class TrailerPlayerRequest(
    val titleId: Long,
    val title: String,
    val source: TrailerSourceResponse
)

data class TrailerPlaybackResult(
    val message: String,
    val isSupported: Boolean
)