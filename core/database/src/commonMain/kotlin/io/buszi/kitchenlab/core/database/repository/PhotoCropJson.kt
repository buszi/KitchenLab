package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.model.photo.PhotoCrop
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

internal object PhotoCropJson {
    private val json = Json { ignoreUnknownKeys = true }

    /** A photo that is shown whole has none. */
    fun encode(crop: PhotoCrop?): String? = crop?.takeIf { it.isValid && !it.isWhole }?.let { json.encodeToString(PhotoCrop.serializer(), it) }

    /** Damaged text shows the whole photo. */
    fun decode(text: String?): PhotoCrop? = try {
        text?.let { json.decodeFromString(PhotoCrop.serializer(), it) }?.takeIf { it.isValid }
    } catch (_: SerializationException) {
        null
    }
}
