package io.buszi.kitchenlab.core.database

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.sync.SyncStore
import io.buszi.kitchenlab.core.database.sync.SyncedItem
import io.buszi.kitchenlab.core.database.trash.TrashRepository
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.photo.PhotoCopy
import io.buszi.kitchenlab.core.model.photo.PhotoCrop
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.photo.PhotoSource
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test

class PhotoRepositoryTest : DatabaseTest() {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val source = File(context.cacheDir, "source.jpg")
    private val photos get() = app.koin.get<PhotoRepository>()
    private val files get() = app.koin.get<PhotoFiles>()
    private val planned get() = app.koin.get<PlannedRecipeRepository>()
    private val plans get() = app.koin.get<PlanRepository>()

    @Before
    fun preparePhoto() {
        deletePhotos()
        source.outputStream().use { Bitmap.createBitmap(4, 3, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.JPEG, 90, it) }
    }

    @After
    fun deletePhotos() {
        File(context.filesDir, "photos").deleteRecursively()
        source.delete()
    }

    private suspend fun copy(): String = assertNotNull(files.import(Uri.fromFile(source).toString()))
    private fun copies(vararg photoIds: String) = photoIds.map { PhotoCopy(it) }
    private fun shown(photoId: String, crop: PhotoCrop? = null) = CroppedPhoto(files.pathOf(photoId), crop)
    private fun exists(photoId: String) = File(files.pathOf(photoId)).exists()
    private suspend fun of(owner: PhotoOwner): List<DishPhoto> = photos.observePhotos(owner).first()
    private suspend fun main(owner: PhotoOwner) = of(owner).single { it.isMain }.id

    private suspend fun createRecipe() = app.koin.get<RecipeRepository>().createRecipe(SampleRecipe.recipe)

    /** A finished one, cooked on the given day from now. */
    private suspend fun cook(recipeId: String, day: Int): PhotoOwner {
        val id = assertNotNull(planned.planRecipe(recipeId, ChosenSize(), clock.now + day.days))
        val now = clock.now
        clock.now += 30.days
        planned.finish(id)
        clock.now = now
        return PhotoOwner.PlannedRecipe(id)
    }

    @Test
    fun aGalleryHasThePhotosOfEveryTimeTheLatestFirst() = runBlocking {
        val recipe = createRecipe()
        val old = cook(recipe, 1)
        val new = cook(recipe, 3)
        planned.setResult(new.id, CookingResult(rating = 4))
        val other = cook(createRecipe(), 2)
        val unfinished = PhotoOwner.PlannedRecipe(assertNotNull(planned.planRecipe(recipe, ChosenSize(), clock.now + 5.days)))
        val (a, b, c, d) = List(4) { copy() }
        photos.add(old, copies(a))
        photos.add(new, copies(b, c))
        photos.add(other, copies(d))
        photos.add(unfinished, copies(copy()))
        photos.change(PhotoChange.MakeMain(c))
        photos.change(PhotoChange.MakePicture(a))
        suspend fun gallery() = photos.observeGallery(PhotoSource.Recipe(recipe)).first()

        assertEquals(listOf(c, b, a), gallery().map { it.id })
        assertEquals(listOf(new.id, new.id, old.id), gallery().map { it.dish?.id })
        assertEquals(listOf(4, 4, null), gallery().map { it.dish?.rating })
        assertEquals(clock.now + 3.days, gallery().first().dish?.cookedAt)
        assertEquals(a, gallery().single { it.isPicture }.id)

        // What was made from a deleted recipe still belongs together.
        app.koin.get<RecipeRepository>().deleteRecipe(recipe)
        assertEquals(listOf(c, b, a), gallery().map { it.id })
        assertEquals(emptyList(), photos.observeGallery(PhotoSource.Plan(recipe)).first())
    }

    @Test
    fun aPlanHasAGalleryOfItsBakes() = runBlocking {
        val plan = plans.createPlan(PlanDraft("pizza_napoletana", "Friday", "{}", emptyList(), emptyList()))
        val bake = assertNotNull(plans.startBake(plan, clock.now))
        val photo = copy()
        photos.add(PhotoOwner.Bake(bake), copies(photo))
        suspend fun gallery() = photos.observeGallery(PhotoSource.Plan(plan)).first().map { it.id }

        assertEquals(emptyList(), gallery())
        plans.finishBake(bake)
        assertEquals(listOf(photo), gallery())
    }

    @Test
    fun photosKeepTheirOrderAndTheFirstIsTheMainOne() = runBlocking {
        val owner = cook(createRecipe(), 1)
        val other = cook(createRecipe(), 2)
        val (a, b, c) = List(3) { copy() }
        photos.add(owner, copies(b, a))
        // As after a double tap.
        photos.add(owner, copies(a, c))
        stop()
        start()
        assertEquals(listOf(b, a, c), of(owner).map { it.id })
        assertEquals(DishPhoto(b, files.pathOf(b), isMain = true, isPicture = true), of(owner).first())
        assertEquals(b, main(owner))
        assertEquals(emptyList(), of(other))
    }

    @Test
    fun thePickedMainPhotoStandsForItsItemUntilItIsDeleted() = runBlocking {
        val recipeId = createRecipe()
        val (owner, other) = listOf(cook(recipeId, 1), cook(recipeId, 2))
        val (a, b, c, d) = List(4) { copy() }
        photos.add(owner, copies(a, b, c))
        photos.add(other, copies(d))
        photos.change(PhotoChange.MakeMain(b))
        photos.change(PhotoChange.MakeMain(c))
        assertEquals(c to d, main(owner) to main(other))
        assertEquals(mapOf(owner.id to shown(c), other.id to shown(d)), photos.observeRecipePictures().first().ofItems)
        photos.change(PhotoChange.Delete(c))
        assertEquals(a, main(owner))
        assertEquals(listOf(a, b), of(owner).map { it.id })
    }

    @Test
    fun aRecipeHasTheMainPhotoOfTheLatestTimeUntilOneIsPicked() = runBlocking {
        val recipeId = createRecipe()
        val (first, second, withoutPhoto) = listOf(cook(recipeId, 1), cook(recipeId, 2), cook(recipeId, 3))
        val elsewhere = cook(createRecipe(), 9)
        val (a, b, c, d, e) = List(5) { copy() }
        // The latest time counts, not the photo added last.
        photos.add(second, copies(c, d))
        photos.add(first, copies(a, b))
        photos.add(elsewhere, copies(e))
        suspend fun picture() = photos.observeRecipePictures().first().ofSources[recipeId]

        assertEquals(shown(c), picture())
        photos.change(PhotoChange.MakeMain(d))
        assertEquals(shown(d), picture())
        photos.change(PhotoChange.MakePicture(c))
        photos.change(PhotoChange.MakePicture(b))
        assertEquals(shown(b), picture())
        assertEquals(listOf(false, true), of(first).map { it.isPicture })
        assertEquals(listOf(false, false), of(second).map { it.isPicture })
        // Its own main photo is another one.
        assertEquals(a, main(first))
        assertEquals(e, of(elsewhere).single { it.isPicture }.id)

        photos.change(PhotoChange.Delete(b))
        assertEquals(shown(d), picture())
        planned.delete(second.id)
        assertEquals(shown(a), picture())
        assertEquals(emptyList(), of(withoutPhoto))
    }

    @Test
    fun aPhotoOfSomethingUnfinishedIsNoPictureYet() = runBlocking {
        val recipeId = createRecipe()
        val id = assertNotNull(planned.planRecipe(recipeId, ChosenSize(), clock.now))
        val photo = copy()
        photos.add(PhotoOwner.PlannedRecipe(id), copies(photo))
        assertEquals(emptyMap(), photos.observeRecipePictures().first().ofSources)
        planned.finish(id)
        assertEquals(mapOf(recipeId to shown(photo)), photos.observeRecipePictures().first().ofSources)
    }

    @Test
    fun bakesGiveTheirPlanAPicture() = runBlocking {
        val planId = plans.createPlan(PlanDraft("pizza_napoletana", "Friday", "{}", emptyList(), emptyList()))
        val (first, second) = List(2) { assertNotNull(plans.startBake(planId, clock.now + it.hours)) }
        clock.now += 1.days
        for (id in listOf(first, second)) plans.finishBake(id)
        val (a, b, c) = List(3) { copy() }
        photos.add(PhotoOwner.Bake(first), copies(a))
        photos.add(PhotoOwner.Bake(second), copies(b))
        // Only what was made has photos.
        photos.add(PhotoOwner.Bake(planId), copies(c))
        photos.add(PhotoOwner.Bake("missing"), copies(c))
        val paths = mapOf(first to shown(a), second to shown(b))
        assertEquals(DishPictures(paths, mapOf(planId to shown(b))), photos.observeBakePictures().first())
        photos.change(PhotoChange.MakePicture(a))
        assertEquals(DishPictures(paths, mapOf(planId to shown(a))), photos.observeBakePictures().first())
        assertEquals(DishPictures(), photos.observeRecipePictures().first())
        // The bake outlives its plan, and keeps its photo.
        plans.deletePlan(planId)
        assertEquals(a, main(PhotoOwner.Bake(first)))
    }

    @Test
    fun deletingAnItemMovesOnlyItsPhotosToTheTrash() = runBlocking {
        val recipeId = createRecipe()
        val (deleted, kept) = listOf(cook(recipeId, 1), cook(recipeId, 2))
        val planId = plans.createPlan(PlanDraft("pizza_napoletana", "Friday", "{}", emptyList(), emptyList()))
        val bake = assertNotNull(plans.startBake(planId, clock.now))
        val (a, b, c, d) = List(4) { copy() }
        photos.add(deleted, copies(a, b))
        photos.add(kept, copies(c))
        photos.add(PhotoOwner.Bake(bake), copies(d))
        planned.delete(deleted.id)
        plans.deletePlan(bake)
        assertEquals(listOf(c), of(kept).map { it.id })
        assertEquals(1L, rowCount("photo"))
        assertEquals(setOf(setOf(a, b), setOf(d)), app.koin.get<TrashRepository>().observe().first().map { it.photoIds.toSet() }.toSet())
        assertTrue(listOf(a, b, c, d).all(::exists))
    }

    @Test
    fun cleaningUpDeletesOldLeftoversAndForgetsMissingFiles() = runBlocking {
        val owner = cook(createRecipe(), 1)
        val (added, missing, leftover, recent) = List(4) { copy() }
        photos.add(owner, copies(missing, added))
        photos.change(PhotoChange.MakeMain(missing))
        fun age(photoId: String, at: Instant) = assertTrue(File(files.pathOf(photoId)).setLastModified(at.toEpochMilliseconds()))
        age(added, clock.now - 90.days)
        age(leftover, clock.now - 25.hours)
        age(recent, clock.now - 23.hours)
        File(files.pathOf(missing)).delete()
        photos.cleanUp()
        assertEquals(setOf(added, recent), files.savedAt()?.keys)
        assertEquals(listOf(added), of(owner).map { it.id })
        assertEquals(added, main(owner))
    }

    @Test
    fun cleaningUpWithoutThePhotoFolderForgetsAllPhotos() = runBlocking {
        val owner = cook(createRecipe(), 1)
        photos.add(owner, copies(copy()))
        // As after restoring from the server, before the files are here.
        File(context.filesDir, "photos").deleteRecursively()
        photos.cleanUp()
        assertEquals(emptyList(), of(owner))
    }

    @Test
    fun cleaningUpKeepsAPhotoThatTheServerKnows() = runBlocking {
        val owner = cook(createRecipe(), 1)
        val photo = copy()
        photos.add(owner, copies(photo))
        app.koin.get<SyncStore>().saveSynced(listOf(SyncedItem(SyncKind.PHOTO, photo, owner.id, "hash", 1)), emptyList(), latestRevision = 1)
        File(files.pathOf(photo)).delete()
        photos.cleanUp()
        assertEquals(listOf(photo), of(owner).map { it.id })
    }

    @Test
    fun replacingAddsAndDeletes() = runBlocking {
        val owner = cook(createRecipe(), 1)
        val (a, b, c, missing) = List(4) { copy() }
        photos.add(owner, copies(a, b))
        File(files.pathOf(missing)).delete()
        photos.replace(owner, copies(b, missing, c))
        assertEquals(listOf(b, c), of(owner).map { it.id })
        assertEquals(b, main(owner))
        photos.replace(owner, emptyList())
        assertEquals(emptyList(), of(owner))
        // Each can be brought back on its own.
        assertEquals(setOf(a, b, c), app.koin.get<TrashRepository>().observe().first().map { it.id }.toSet())
    }

    @Test
    fun aCropIsShownEverywhereAndCanBeUndone() = runBlocking {
        val recipeId = createRecipe()
        val owner = cook(recipeId, 1)
        val (a, b) = List(2) { copy() }
        val content = File(files.pathOf(a)).readBytes()
        val crop = PhotoCrop(0.1f, 0.25f, 0.9f, 0.75f, quarterTurns = 1)
        photos.add(owner, listOf(PhotoCopy(a, crop), PhotoCopy(b)))
        stop()
        start()
        assertEquals(listOf(crop, null), of(owner).map { it.crop })
        assertEquals(listOf(crop, null), photos.observeGallery(PhotoSource.Recipe(recipeId)).first().sortedBy { it.id != a }.map { it.crop })
        assertEquals(DishPictures(mapOf(owner.id to shown(a, crop)), mapOf(recipeId to shown(a, crop))), photos.observeRecipePictures().first())

        // Saving the sheet crops photos that are there already.
        val square = PhotoCrop(0f, 0f, 0.5f, 0.5f)
        photos.replace(owner, listOf(PhotoCopy(a), PhotoCopy(b, square)))
        assertEquals(listOf(null, square), of(owner).map { it.crop })
        photos.change(PhotoChange.Crop(a, square))
        photos.change(PhotoChange.Crop(b, null))
        assertEquals(listOf(square, null), of(owner).map { it.crop })
        // One that leaves everything is none, and one that leaves nothing isn't saved.
        photos.change(PhotoChange.Crop(a, PhotoCrop()))
        photos.change(PhotoChange.Crop(b, PhotoCrop(0.5f, 0f, 0.5f, 1f)))
        assertEquals(listOf(null, null), of(owner).map { it.crop })
        assertTrue(content.contentEquals(File(files.pathOf(a)).readBytes()))
    }

    @Test
    fun aRecipeNotCookedYetHasPhotosOfItsOwn() = runBlocking {
        val recipe = createRecipe()
        val (a, b, c, d) = List(4) { copy() }
        val own = PhotoOwner.Recipe(recipe)
        photos.add(own, copies(a, b))
        photos.add(PhotoOwner.Recipe("missing"), copies(c))
        suspend fun gallery() = photos.observeGallery(PhotoSource.Recipe(recipe)).first()
        suspend fun picture() = photos.observeRecipePictures().first().ofSources[recipe]
        assertEquals(listOf(a to null, b to null), gallery().map { it.id to it.dish })
        assertEquals(shown(a), picture())

        // Something cooked goes before them, and what was picked before everything.
        val cooked = cook(recipe, 1)
        photos.add(cooked, copies(c, d))
        assertEquals(listOf(c, d, a, b), gallery().map { it.id })
        assertEquals(shown(c), picture())
        photos.change(PhotoChange.MakePicture(b))
        assertEquals(b, gallery().single { it.isPicture }.id)
        assertTrue(of(cooked).none { it.isPicture })
        photos.change(PhotoChange.MakePicture(d))
        assertEquals(d, gallery().single { it.isPicture }.id)
        assertEquals(setOf(cooked.id), photos.observeRecipePictures().first().ofItems.keys)
        assertEquals(DishPictures(), photos.observeBakePictures().first())

        // What was cooked keeps only its own.
        app.koin.get<RecipeRepository>().deleteRecipe(recipe)
        assertEquals(listOf(c, d), gallery().map { it.id })
    }

    @Test
    fun aPlanNotBakedYetHasPhotosOfItsOwn() = runBlocking {
        val plan = plans.createPlan(PlanDraft("pizza_napoletana", "Friday", "{}", emptyList(), emptyList()))
        val other = plans.createPlan(PlanDraft("pizza_napoletana", "Saturday", "{}", emptyList(), emptyList()))
        val bake = assertNotNull(plans.startBake(plan, clock.now))
        val (a, b, c, d) = List(4) { copy() }
        photos.add(PhotoOwner.Plan(plan), copies(a, b))
        photos.add(PhotoOwner.Plan(other), copies(c))
        // Only a plan itself.
        photos.add(PhotoOwner.Plan(bake), copies(d))
        suspend fun pictures() = photos.observeBakePictures().first()
        assertEquals(DishPictures(ofSources = mapOf(plan to shown(a), other to shown(c))), pictures())

        photos.change(PhotoChange.MakePicture(b))
        photos.change(PhotoChange.MakePicture(c))
        assertEquals(mapOf(plan to shown(b), other to shown(c)), pictures().ofSources)
        plans.finishBake(bake)
        photos.add(PhotoOwner.Bake(bake), copies(d))
        assertEquals(shown(b), pictures().ofSources[plan])
        photos.change(PhotoChange.MakePicture(d))
        assertEquals(listOf(d to true, a to false, b to false), photos.observeGallery(PhotoSource.Plan(plan)).first().map { it.id to it.isPicture })
        assertEquals(shown(c), pictures().ofSources[other])
        photos.change(PhotoChange.Delete(d))
        assertEquals(shown(a), pictures().ofSources[plan])
    }
}
