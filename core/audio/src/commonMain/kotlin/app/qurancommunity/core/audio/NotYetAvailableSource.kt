package app.qurancommunity.core.audio

import app.qurancommunity.core.common.AppError
import app.qurancommunity.core.common.AppResult
import app.qurancommunity.core.model.SurahRecitation

/**
 * The recitation source until the backend proxy is deployed (ADR 0007: the Quran Foundation secret lives only in
 * Firebase Secret Manager, read by our Cloud Function). Every request fails, and the reader says listening is not
 * available yet.
 */
internal class NotYetAvailableSource : RecitationSource {
    override suspend fun surah(surah: Int): AppResult<SurahRecitation> =
        AppResult.Failure(AppError.Remote(SERVICE_UNAVAILABLE, "the recitation proxy is not deployed yet"))

    private companion object {
        const val SERVICE_UNAVAILABLE = 503
    }
}
