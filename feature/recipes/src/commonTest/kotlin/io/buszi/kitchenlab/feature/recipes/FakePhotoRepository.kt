package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.model.photo.GalleryPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.photo.PhotoCopy
import io.buszi.kitchenlab.core.model.photo.PhotoDish
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.photo.PhotoSource
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Keeps photos in memory. The first one of an item is its main photo. [sourcePictures] are set by the
 * test, and [changes] are only remembered.
 */
class FakePhotoRepository : PhotoRepository {
    val photos = MutableStateFlow(emptyMap<PhotoOwner, List<PhotoCopy>>())
    val sourcePictures = MutableStateFlow(emptyMap<String, String>())
    val changes = mutableListOf<PhotoChange>()

    override fun observePhotos(owner: PhotoOwner): Flow<List<DishPhoto>> = photos.map { all ->
        all[owner].orEmpty().mapIndexed { index, photo -> DishPhoto(photo.id, "${photo.id}.jpg", isMain = index == 0, isPicture = false, photo.crop) }
    }

    /** Only the picture, from a dish of the same name. */
    override fun observeGallery(source: PhotoSource): Flow<List<GalleryPhoto>> = sourcePictures.map { pictures ->
        listOfNotNull(pictures[source.id]).map { GalleryPhoto(it, it, isPicture = true, PhotoDish(it, Instant.fromEpochMilliseconds(0), rating = null)) }
    }

    override fun observeBakePictures(): Flow<DishPictures> = observePictures()

    override fun observeRecipePictures(): Flow<DishPictures> = observePictures()

    private fun observePictures() = combine(photos, sourcePictures) { all, sources ->
        DishPictures(
            ofItems = all.filterValues { it.isNotEmpty() }.map { (owner, photos) -> owner.id to CroppedPhoto("${photos.first().id}.jpg", photos.first().crop) }.toMap(),
            ofSources = sources.mapValues { CroppedPhoto(it.value) },
        )
    }

    override suspend fun add(owner: PhotoOwner, photos: List<PhotoCopy>) = this.photos.update { it + (owner to it[owner].orEmpty() + photos) }

    override suspend fun replace(owner: PhotoOwner, photos: List<PhotoCopy>) = this.photos.update { it + (owner to photos) }

    override suspend fun change(change: PhotoChange) {
        changes += change
    }

    override suspend fun cleanUp() = Unit
}
