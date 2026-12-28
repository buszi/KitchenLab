package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.dao.PhotoDao
import io.buszi.kitchenlab.core.database.dao.TrashDao
import io.buszi.kitchenlab.core.database.entity.PhotoEntity
import io.buszi.kitchenlab.core.database.entity.PhotoOfDish
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.trash.TrashBin
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.model.photo.GalleryPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.photo.PhotoCopy
import io.buszi.kitchenlab.core.model.photo.PhotoDish
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.photo.PhotoSource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [PhotoRepository::class])
internal class RoomPhotoRepository(
    private val dao: PhotoDao,
    private val files: PhotoFiles,
    private val trashDao: TrashDao,
    private val trash: TrashBin,
    private val clock: Clock,
) : PhotoRepository {

    override fun observePhotos(owner: PhotoOwner): Flow<List<DishPhoto>> {
        val all = when (owner) {
            is PhotoOwner.Bake, is PhotoOwner.Plan -> dao.observeOfBakes()
            is PhotoOwner.PlannedRecipe, is PhotoOwner.Recipe -> dao.observeOfPlannedRecipes()
        }
        return all.map { photos ->
            val main = photos.mainPhotos()[owner.id]
            val pictures = photos.pictures()
            photos.filter { it.itemId == owner.id }.map { (photo, _, sourceId) ->
                DishPhoto(photo.id, files.pathOf(photo.id), isMain = photo.id == main?.id, isPicture = photo.id == pictures[sourceId]?.id, crop = PhotoCropJson.decode(photo.cropJson))
            }
        }.distinctUntilChanged()
    }

    override fun observeGallery(source: PhotoSource): Flow<List<GalleryPhoto>> {
        val all = when (source) {
            is PhotoSource.Plan -> dao.observeOfBakes()
            is PhotoSource.Recipe -> dao.observeOfPlannedRecipes()
        }
        return all.map { photos ->
            val picture = photos.pictures()[source.id]
            photos.galleryOf(source.id).map {
                val dish = if (it.isOfSource) null else PhotoDish(it.itemId, Instant.fromEpochMilliseconds(it.cookedAtEpochMillis), it.rating)
                GalleryPhoto(it.photo.id, files.pathOf(it.photo.id), isPicture = it.photo.id == picture?.id, dish, PhotoCropJson.decode(it.photo.cropJson))
            }
        }.distinctUntilChanged()
    }

    override fun observeBakePictures(): Flow<DishPictures> = dao.observeOfBakes().map { it.toPictures() }.distinctUntilChanged()

    override fun observeRecipePictures(): Flow<DishPictures> = dao.observeOfPlannedRecipes().map { it.toPictures() }.distinctUntilChanged()

    private fun List<PhotoOfDish>.toPictures() = DishPictures(
        ofItems = filterNot { it.isOfSource }.mainPhotos().mapValues { (_, photo) -> photo.cropped() },
        ofSources = pictures().mapValues { (_, photo) -> photo.cropped() },
    )

    private fun PhotoEntity.cropped() = CroppedPhoto(files.pathOf(id), PhotoCropJson.decode(cropJson))

    override suspend fun add(owner: PhotoOwner, photos: List<PhotoCopy>) {
        if (photos.isEmpty()) return
        val copies = files.savedAt()?.keys
        val existing = photos.filter { copies == null || it.id in copies }
        when (owner) {
            is PhotoOwner.Bake -> dao.addToBake(owner.id, existing.map { it.id })
            is PhotoOwner.PlannedRecipe -> dao.addToPlannedRecipe(owner.id, existing.map { it.id })
            is PhotoOwner.Plan -> dao.addToPlan(owner.id, existing.map { it.id })
            is PhotoOwner.Recipe -> dao.addToRecipe(owner.id, existing.map { it.id })
        }
        for (photo in existing) dao.setCrop(photo.id, PhotoCropJson.encode(photo.crop))
    }

    override suspend fun replace(owner: PhotoOwner, photos: List<PhotoCopy>) {
        for (photoId in dao.idsOf(owner.id) - photos.map { it.id }.toSet()) delete(photoId)
        add(owner, photos)
    }

    override suspend fun change(change: PhotoChange) = when (change) {
        is PhotoChange.MakeMain -> dao.setMain(change.photoId)
        is PhotoChange.MakePicture -> dao.setPicture(change.photoId)
        is PhotoChange.Crop -> dao.setCrop(change.photoId, PhotoCropJson.encode(change.crop))
        is PhotoChange.Delete -> delete(change.photoId)
    }

    private suspend fun delete(photoId: String) = trash.move(SyncKind.PHOTO, photoId)

    override suspend fun cleanUp() {
        // The rows first: a photo added in between then has a file, but no row here, and is too new to be deleted.
        val added = dao.ids().toSet()
        val inTrash = trashDao.photoIds().toSet()
        val savedAt = files.savedAt() ?: return
        for (photoId in added - savedAt.keys) dao.deleteIfNotSynced(photoId)
        val oldest = clock.now() - 1.days
        files.delete(savedAt.filter { (photoId, at) -> photoId !in added && photoId !in inTrash && at < oldest }.keys)
    }
}
