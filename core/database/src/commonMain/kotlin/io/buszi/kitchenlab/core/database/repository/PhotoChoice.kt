package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.entity.PhotoEntity
import io.buszi.kitchenlab.core.database.entity.PhotoOfDish

/** The main photo of each item: the one the user picked, or else its first. Needs the photos in their order. */
internal fun List<PhotoOfDish>.mainPhotos(): Map<String, PhotoEntity> =
    groupBy { it.itemId }.mapValues { (_, photos) -> (photos.find { it.photo.isMain } ?: photos.first()).photo }

/**
 * The picture of each plan or recipe: the one the user picked, or else the main photo of the latest finished item that has
 * any, in the order of the archive, or else its own first photo.
 */
internal fun List<PhotoOfDish>.pictures(): Map<String, PhotoEntity> {
    val mainPhotos = mainPhotos()
    return filter { it.sourceId != null && (it.isOfSource || it.finishedAtEpochMillis != null) }
        .groupBy { it.sourceId!! }
        .mapValues { (_, photos) ->
            photos.find { it.photo.isPicture }?.photo
                ?: photos.filterNot { it.isOfSource }.maxWithOrNull(byCookedAt)?.let { mainPhotos.getValue(it.itemId) }
                ?: photos.first().photo
        }
}

/**
 * All photos of what was made from one plan or recipe, the latest first, each time with its main photo first. Then come
 * those of the plan or recipe itself.
 */
internal fun List<PhotoOfDish>.galleryOf(sourceId: String): List<PhotoOfDish> {
    val mainPhotos = mainPhotos()
    return filter { it.sourceId == sourceId && it.finishedAtEpochMillis != null }
        .groupBy { it.itemId }
        .values
        .sortedWith { one, other -> byCookedAt.compare(other.first(), one.first()) }
        .flatMap { photos -> photos.sortedByDescending { it.photo == mainPhotos[it.itemId] } } + filter { it.isOfSource && it.sourceId == sourceId }
}

/** When something finished was made: when it was planned for, unless it was finished before that. */
internal val PhotoOfDish.cookedAtEpochMillis: Long get() = minOf(plannedForEpochMillis, finishedAtEpochMillis!!)

private val byCookedAt = compareBy<PhotoOfDish>({ it.cookedAtEpochMillis }, { it.finishedAtEpochMillis })
