package io.jadu.nstream.presentation.screens

import io.jadu.nstream.domain.model.TrailerPlaybackResult
import io.jadu.nstream.domain.model.TrailerPlayerRequest

interface TrailerPlayer {
    val modeName: String
    val supportsInLinePlayBack: Boolean
    suspend fun openTrailer(request: TrailerPlayerRequest): TrailerPlaybackResult
}

class FallBackTrailerPlayer(
    override val modeName: String,
    override val supportsInLinePlayBack: Boolean,
    private val fallbackMessage: String
) : TrailerPlayer {
    override suspend fun openTrailer(request: TrailerPlayerRequest): TrailerPlaybackResult {
        return TrailerPlaybackResult(fallbackMessage, isSupported = supportsInLinePlayBack)
    }
}