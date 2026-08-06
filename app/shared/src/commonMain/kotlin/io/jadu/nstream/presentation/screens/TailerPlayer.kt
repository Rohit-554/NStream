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
    override val supportsInLinePlayBack: Boolean
) : TrailerPlayer {
    override suspend fun openTrailer(request: TrailerPlayerRequest): TrailerPlaybackResult {
        val message =
            if (supportsInLinePlayBack) {
                "Opening trailer for ${request.title}."
            } else {
                "Trailer playback uses the platform browser on this target."
            }
        return TrailerPlaybackResult(message, isSupported = true)
    }
}