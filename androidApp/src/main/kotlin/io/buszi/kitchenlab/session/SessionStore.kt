package io.buszi.kitchenlab.session

import android.content.Context
import androidx.core.content.edit
import io.buszi.kitchenlab.core.model.session.FermentationSession
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Remembers the running sessions, so that they survive restarts of the app and the phone. */
class SessionStore(context: Context) {
    private val preferences = context.getSharedPreferences("fermentation_session", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private val listSerializer = ListSerializer(FermentationSession.serializer())

    fun load(): List<FermentationSession> = read(KEY_SESSIONS, listSerializer) ?: loadOnlySession()

    fun save(sessions: List<FermentationSession>) = preferences.edit {
        putString(KEY_SESSIONS, json.encodeToString(listSerializer, sessions))
        putStringSet(KEY_DISMISSED, dismissed intersect sessions.map { it.planId }.toSet())
        remove(KEY_ONLY_SESSION)
        remove(KEY_ONLY_PINNED)
    }

    /** False once the user has swiped the session's Live Update away. */
    fun isPinned(planId: String): Boolean = planId !in dismissed

    fun setPinned(planId: String, isPinned: Boolean) = preferences.edit {
        putStringSet(KEY_DISMISSED, if (isPinned) dismissed - planId else dismissed + planId)
    }

    private val dismissed: Set<String> get() = preferences.getStringSet(KEY_DISMISSED, null).orEmpty()

    /** Up to version 2.8.0 there was only one session. */
    private fun loadOnlySession(): List<FermentationSession> {
        val session = read(KEY_ONLY_SESSION, FermentationSession.serializer()) ?: return emptyList()
        val isPinned = preferences.getBoolean(KEY_ONLY_PINNED, true)
        save(listOf(session))
        setPinned(session.planId, isPinned)
        return listOf(session)
    }

    private fun <T> read(key: String, serializer: KSerializer<T>): T? {
        val text = preferences.getString(key, null) ?: return null
        return try {
            json.decodeFromString(serializer, text)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private companion object {
        const val KEY_SESSIONS = "sessions"
        const val KEY_DISMISSED = "dismissed"
        const val KEY_ONLY_SESSION = "session"
        const val KEY_ONLY_PINNED = "pinned"
    }
}
