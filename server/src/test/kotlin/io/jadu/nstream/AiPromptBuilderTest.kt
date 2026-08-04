package io.jadu.nstream

import io.jadu.nstream.core.content.ContentDetailsResponse
import io.jadu.nstream.groq.AiAccountSignals
import io.jadu.nstream.groq.AiPromptBuilder
import io.jadu.nstream.repository.ViewingHistoryRecord
import io.jadu.nstream.repository.WatchListItemRecord
import java.time.OffsetDateTime
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse

class AiPromptBuilderTest {
    @Test fun `recommendation prompt includes only account owned library signals`() {
        val prompt =
            AiPromptBuilder().recommendations(
                AiAccountSignals(
                    watchlist = listOf(WatchListItemRecord(12, "movie", OffsetDateTime.now())),
                    history = listOf(ViewingHistoryRecord(44, "tv_series", "detail_opened", OffsetDateTime.now())),
                ),
            )

        assertContains(prompt, "titleId=12, type=movie")
        assertContains(prompt, "titleId=44, type=tv_series, activity=detail_opened")
        assertContains(prompt, "Do not claim the user watched")
    }

    @Test fun `content prompt is grounded in provided Watchmode metadata`() {
        val prompt =
            AiPromptBuilder().contentInsight(
                ContentDetailsResponse(7, "Arrival", "movie", "A linguist meets visitors.", 116, 2016),
            )

        assertContains(prompt, "title=Arrival")
        assertContains(prompt, "overview=A linguist meets visitors.")
        assertFalse(prompt.contains("cast="))
    }
}
