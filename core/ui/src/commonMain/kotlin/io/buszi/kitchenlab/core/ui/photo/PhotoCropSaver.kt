package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import io.buszi.kitchenlab.core.model.photo.PhotoCopy
import io.buszi.kitchenlab.core.model.photo.PhotoCrop

internal val PhotoCropSaver: Saver<PhotoCrop, Any> = listSaver(save = { it.toList() }, restore = ::cropOf)

internal val PhotoCopiesSaver: Saver<List<PhotoCopy>, Any> = listSaver(
    save = { photos -> photos.flatMap { listOf<Any>(it.id) + (it.crop ?: PhotoCrop()).toList() } },
    restore = { saved -> saved.chunked(6).map { PhotoCopy(it.first() as String, cropOf(it.drop(1)).orNull()) } },
)

/** Null if all of the photo is shown just as it is. */
internal fun PhotoCrop.orNull(): PhotoCrop? = takeUnless { it.isWhole }

private fun PhotoCrop.toList(): List<Any> = listOf(left, top, right, bottom, quarterTurns)

private fun cropOf(saved: List<Any>) = PhotoCrop(saved[0] as Float, saved[1] as Float, saved[2] as Float, saved[3] as Float, saved[4] as Int)
