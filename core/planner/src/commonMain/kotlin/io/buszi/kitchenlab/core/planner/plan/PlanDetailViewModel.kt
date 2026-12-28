package io.buszi.kitchenlab.core.planner.plan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.ai.assistant.CulinaryAssistant
import io.buszi.kitchenlab.core.database.repository.PantryRepository
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.database.repository.ToppingSetRepository
import io.buszi.kitchenlab.core.database.repository.observeLastResultFor
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.math.dough.DoughPlanner
import io.buszi.kitchenlab.core.math.dough.EggSize
import io.buszi.kitchenlab.core.math.dough.gramsPerPiece
import io.buszi.kitchenlab.core.math.dough.toIngredients
import io.buszi.kitchenlab.core.math.timeline.MovedSteps
import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.math.timeline.hasFridgeFrom
import io.buszi.kitchenlab.core.math.timeline.moveStep
import io.buszi.kitchenlab.core.math.timeline.timeline
import io.buszi.kitchenlab.core.math.topping.countWith
import io.buszi.kitchenlab.core.math.topping.isAddedByHand
import io.buszi.kitchenlab.core.math.topping.isAtHome
import io.buszi.kitchenlab.core.math.topping.withToppings
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole
import io.buszi.kitchenlab.core.model.photo.GalleryPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.photo.PhotoSource
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.FermentationSessionTracker
import io.buszi.kitchenlab.core.model.session.SessionStep
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import io.buszi.kitchenlab.core.planner.plan.model.BakeDraft
import io.buszi.kitchenlab.core.planner.plan.model.BakeScheduleUi
import io.buszi.kitchenlab.core.planner.plan.model.MovedStepDraft
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.model.PlanExtras
import io.buszi.kitchenlab.core.planner.plan.model.PlanLook
import io.buszi.kitchenlab.core.planner.plan.model.PlanTimer
import io.buszi.kitchenlab.core.planner.plan.model.ShoppingItemUi
import io.buszi.kitchenlab.core.planner.plan.model.TimelineStepUi
import io.buszi.kitchenlab.core.planner.plan.model.TimesChangeUi
import io.buszi.kitchenlab.core.planner.plan.model.ToppingSetOrigin
import io.buszi.kitchenlab.core.planner.plan.model.ToppingSetUi
import io.buszi.kitchenlab.core.ui.archive.model.ArchivePhotosUi
import io.buszi.kitchenlab.core.ui.archive.model.ArchivedUi
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi
import io.buszi.kitchenlab.core.ui.component.PrepTimelineStatus
import io.buszi.respawn.respawnMutableStateFlow
import kotlin.math.floor
import kotlin.time.Duration.Companion.minutes
import kotlin.time.DurationUnit
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.Provided

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class PlanDetailViewModel(
    @InjectedParam private val planId: String,
    private val savedStateHandle: SavedStateHandle,
    private val planRepository: PlanRepository,
    private val toppingSetRepository: ToppingSetRepository,
    private val photoRepository: PhotoRepository,
    private val pantryRepository: PantryRepository,
    private val plannerRegistry: PlannerRegistry,
    private val timeCalculator: TimeCalculator,
    @Provided private val sessionTracker: FermentationSessionTracker,
    @Provided assistant: CulinaryAssistant,
) : ViewModel() {

    val canAskAssistant: Boolean = assistant.isSupported

    private val mutableBakeDraft = savedStateHandle.respawnMutableStateFlow(init = { BakeDraft() })

    private val startedBakes = Channel<String>(Channel.BUFFERED)

    /** The id of each bake started here, to open it. */
    val startedBakeIds: Flow<String> = startedBakes.receiveAsFlow()

    /** Events run one after another, because changing toppings rewrites the whole shopping list. */
    private val eventMutex = Mutex()

    /** Whether the plan has been shown here, so it closes once it is deleted, even on another screen. */
    private var wasShown: Boolean
        get() = savedStateHandle["wasShown"] ?: false
        set(value) = savedStateHandle.set("wasShown", value)

    /** The same for a bake that was finished. One finished before it was opened is shown as archived instead. */
    private var wasBaking: Boolean
        get() = savedStateHandle["wasBaking"] ?: false
        set(value) = savedStateHandle.set("wasBaking", value)

    val uiState: StateFlow<PlanDetailUiState> = combine(
        planRepository.observePlan(planId),
        sessionTracker.activeSessions.map { sessions -> sessions.any { it.planId == planId } }.distinctUntilChanged(),
        timeCalculator.everyMinute(),
        observeExtras(),
        ::createState,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlanDetailUiState.Loading)

    fun onEvent(event: PlanDetailEvent) {
        viewModelScope.launch {
            eventMutex.withLock { handle(event) }
        }
    }

    private suspend fun handle(event: PlanDetailEvent) {
        when (event) {
            is PlanDetailEvent.CheckIngredient -> planRepository.setIngredientChecked(event.id, event.checked)
            is PlanDetailEvent.AddItem -> planRepository.addIngredient(planId, item(event))
            is PlanDetailEvent.SetAtHome -> pantryRepository.setAtHome(event.nameKey, nameOf(event.nameKey), event.isAtHome)
            is PlanDetailEvent.RemoveItem -> planRepository.deleteIngredient(event.id)
            is PlanDetailEvent.ChooseToppings -> chooseToppings(event)
            is PlanDetailEvent.SaveToppings -> saveToppings(event)
            is PlanDetailEvent.DeleteToppings -> toppingSetRepository.deleteToppingSet(event.setId)
            PlanDetailEvent.ScheduleBake -> suggestBakeTime()
            is PlanDetailEvent.MoveBakeDay -> moveBake { timeCalculator.plusDays(it, event.days) }
            is PlanDetailEvent.MoveBakeTime -> moveBake { it + event.minutes.minutes }
            PlanDetailEvent.DismissSchedule -> mutableBakeDraft.value = BakeDraft()
            PlanDetailEvent.StartBaking -> startBaking()
            PlanDetailEvent.ChangeTimes -> pickNextStep()
            is PlanDetailEvent.MoveStep -> moveStep { it + event.minutes }
            PlanDetailEvent.MoveStepToNow -> moveStep { Int.MIN_VALUE }
            is PlanDetailEvent.KeepBakeTime -> mutableBakeDraft.update { it.copy(movedStep = it.movedStep?.copy(keepsBakeTime = event.isKept)) }
            PlanDetailEvent.DismissTimes -> mutableBakeDraft.value = BakeDraft()
            PlanDetailEvent.SaveTimes -> saveTimes()
            PlanDetailEvent.StartTimer -> planRepository.observePlan(planId).first()?.let(::startTimer)
            PlanDetailEvent.StopTimer -> sessionTracker.stop(planId)
            is PlanDetailEvent.FinishBake -> {
                sessionTracker.stop(planId)
                // First, because the screen closes once the bake is finished.
                planRepository.setBakeResult(planId, event.result)
                photoRepository.add(PhotoOwner.Bake(planId), event.photos)
                planRepository.finishBake(planId)
            }
            is PlanDetailEvent.SaveResult -> {
                planRepository.setBakeResult(planId, event.result)
                photoRepository.replace(PhotoOwner.Bake(planId), event.photos)
            }
            is PlanDetailEvent.AddPhotos -> photoRepository.add(PhotoOwner.Plan(planId), event.photos)
            is PlanDetailEvent.ChangePhoto -> photoRepository.change(event.change)
            PlanDetailEvent.DeletePlan -> {
                sessionTracker.stop(planId)
                planRepository.deletePlan(planId)
            }
        }
    }

    /** The user's sets come after the classic ones. Those they changed stay in their place. */
    private fun observeToppingSets(): Flow<List<ToppingSetUi>> = planRepository.observePlan(planId)
        .map { plan -> plan?.planner() to plan?.readConfig()?.classicToppings.orEmpty() }
        .distinctUntilChanged()
        .flatMapLatest { (planner, classics) ->
            if (planner == null) return@flatMapLatest flowOf(emptyList())
            toppingSetRepository.observeToppingSets(planner.category).map { saved ->
                val savedById = saved.associateBy { it.id }
                val classicIds = classics.map { it.id }.toSet()
                classics.map { classic ->
                    savedById[classic.id]?.let { ToppingSetUi(it, ToppingSetOrigin.CHANGED_CLASSIC) }
                        ?: ToppingSetUi(classic, ToppingSetOrigin.CLASSIC)
                } + saved.filter { it.id !in classicIds }.map { ToppingSetUi(it, ToppingSetOrigin.OWN) }
            }
        }

    private fun observeLastResult(): Flow<LastResultUi?> = planRepository.observePlan(planId)
        // Ticking an ingredient changes the plan too, but not where its last result comes from.
        .distinctUntilChangedBy { plan -> plan?.run { listOf(targetBakeAt, sourcePlanId, finishedAt) } }
        .flatMapLatest { plan -> plan?.let { planRepository.observeLastResultFor(it) } ?: flowOf(null) }
        .map { last -> last?.bakedAt?.let { LastResultUi(last.id, it, last.result) } }

    /** Emits null for a saved plan. */
    private fun observeSource(): Flow<SavedPlan?> = planRepository.observePlan(planId)
        .map { it?.sourcePlanId }
        .distinctUntilChanged()
        .flatMapLatest { sourceId -> sourceId?.let { planRepository.observePlan(it) } ?: flowOf(null) }

    private fun observeGallery(): Flow<List<GalleryPhoto>> = planRepository.observePlan(planId)
        .map { it?.sourcePlanId ?: planId }
        .distinctUntilChanged()
        .flatMapLatest { photoRepository.observeGallery(PhotoSource.Plan(it)) }

    private fun observeExtras(): Flow<PlanExtras> = combine(
        combine(mutableBakeDraft, observeToppingSets(), observeLastResult(), ::Triple),
        observeSource(),
        photoRepository.observePhotos(PhotoOwner.Bake(planId)),
        observeGallery(),
        pantryRepository.observePantry(),
    ) { (draft, toppingSets, lastResult), source, photos, gallery, pantry -> PlanExtras(draft, toppingSets, lastResult, source, photos, gallery, pantry) }

    private suspend fun nameOf(nameKey: String): String = planRepository.observePlan(planId).first()?.planner()?.ingredientName(nameKey) ?: nameKey

    private suspend fun chooseToppings(event: PlanDetailEvent.ChooseToppings) {
        val chosen = observeToppingSets().first().find { it.set.id == event.setId }?.set ?: return
        changeToppings { index, set -> if (index == event.portion) chosen else set }
    }

    private suspend fun saveToppings(event: PlanDetailEvent.SaveToppings) {
        val category = planRepository.observePlan(planId).first()?.planner()?.category ?: return
        val saved = event.set.copy(id = toppingSetRepository.saveToppingSet(category, event.set))
        changeToppings { index, set -> if (index == event.portion || set.id == saved.id) saved else set }
    }

    private suspend fun changeToppings(change: (index: Int, set: ToppingSet) -> ToppingSet) {
        val plan = planRepository.observePlan(planId).first() ?: return
        val config = plan.readConfig() ?: return
        val toppings = config.toppingsFrom(plan.toppings).mapIndexed(change)
        planRepository.updatePlan(
            plan.copy(toppings = toppings, ingredients = plan.ingredients.withToppings(toppings, config.toppingScales)),
        )
    }

    private suspend fun suggestBakeTime() {
        // A bake can't be baked again until it is finished, even if its button is tapped while it fades away.
        val plan = planRepository.observePlan(planId).first()?.takeIf { it.targetBakeAt == null || it.finishedAt != null } ?: return
        val config = plan.readConfig() ?: return
        mutableBakeDraft.value = BakeDraft(config.suggestedBakeAt(timeCalculator))
    }

    private fun moveBake(change: (Instant) -> Instant) {
        mutableBakeDraft.value = BakeDraft(mutableBakeDraft.value.bakeAt?.let(change))
    }

    private suspend fun startBaking() {
        val bakeAt = mutableBakeDraft.value.bakeAt ?: return
        if (bakeAt <= timeCalculator.now()) return
        // Cleared first, so that a double tap doesn't start two bakes.
        mutableBakeDraft.value = BakeDraft()
        planRepository.startBake(planId, bakeAt)?.let { startedBakes.send(it) }
    }

    /** The repository gives the item its id. */
    private fun item(event: PlanDetailEvent.AddItem) =
        IngredientItem(id = "", nameKey = event.name.trim(), amountGrams = event.grams, role = IngredientRole.OTHER)

    private suspend fun pickNextStep() {
        val timeline = planRepository.observePlan(planId).first()?.bakeTimeline() ?: return
        val next = timeline.steps.find { timeline.startOf(it) > timeCalculator.now() } ?: return
        mutableBakeDraft.value = BakeDraft(movedStep = MovedStepDraft(next.titleKey))
    }

    private suspend fun moveStep(change: (minutes: Int) -> Int) {
        val step = mutableBakeDraft.value.movedStep ?: return
        val timeline = planRepository.observePlan(planId).first()?.bakeTimeline() ?: return
        val minutes = change(step.minutes).coerceAtLeast(timeline.minutesUntilNow(step.titleKey, timeCalculator.now()))
        mutableBakeDraft.value = BakeDraft(movedStep = step.copy(minutes = minutes))
    }

    private suspend fun saveTimes() {
        val step = mutableBakeDraft.value.movedStep ?: return
        mutableBakeDraft.value = BakeDraft()
        val plan = planRepository.observePlan(planId).first() ?: return
        val now = timeCalculator.now()
        val moved = plan.bakeTimeline()?.move(step, now, plan.stepChanges) ?: return
        val changed = plan.copy(targetBakeAt = moved.bakeAt, stepChanges = moved.changes)
        if (changed == plan) return
        planRepository.updatePlan(changed)
        if (sessionTracker.activeSessions.value.none { it.planId == planId }) return
        // Nothing is left to wait for if it is baked right now.
        if (moved.bakeAt > now) startTimer(changed) else sessionTracker.stop(planId)
    }

    /** Null unless this is a bake that isn't finished. */
    private fun SavedPlan.bakeTimeline(): PrepTimeline? =
        targetBakeAt?.takeIf { finishedAt == null }?.let { readConfig()?.timeline(it, stepChanges) }

    /** How far the step has to move to start right now. Rounded down, so that it has already started then. */
    private fun PrepTimeline.minutesUntilNow(titleKey: String, now: Instant): Int =
        floor((now - startOf(steps.first { it.titleKey == titleKey })).toDouble(DurationUnit.MINUTES)).toInt()

    /** Time also passes while the user is choosing, so the step may have to start later than they chose. */
    private fun PrepTimeline.move(step: MovedStepDraft, now: Instant, changes: Map<String, Int>): MovedSteps =
        moveStep(step.titleKey, step.minutes.coerceAtLeast(minutesUntilNow(step.titleKey, now)), step.keepsBakeTime, changes)

    private fun startTimer(plan: SavedPlan) {
        val timeline = plan.bakeTimeline() ?: return
        sessionTracker.start(
            FermentationSession(
                planId = plan.id,
                plannerId = plan.plannerId,
                planTitle = plan.title,
                steps = timeline.steps.map { SessionStep(it.titleKey, timeline.startOf(it), it.temperatureCelsius) },
            ),
        )
    }

    private suspend fun createState(
        plan: SavedPlan?,
        isTimerRunning: Boolean,
        now: Instant,
        extras: PlanExtras,
    ): PlanDetailUiState {
        val (draft, toppingSets, lastResult, source, photos, gallery, pantry) = extras
        if (plan == null) return if (wasShown) PlanDetailUiState.Closed else PlanDetailUiState.NotFound
        val archived = plan.bakedAt?.let { ArchivedUi(it, plan.result, ArchivePhotosUi(photos, hasSource = source != null)) }
        if (archived != null && wasBaking) return PlanDetailUiState.Closed
        wasShown = true
        wasBaking = plan.targetBakeAt != null && archived == null
        val planner = plan.planner()
        val config = plan.readConfig()
        val portions = config?.run { toppingsFrom(plan.toppings).zip(toppingScales) { set, scale -> set.scaled(scale) } }.orEmpty()
        val steps = config?.steps(plan.targetBakeAt, plan.stepChanges, now).orEmpty()
            // Also those planned for later, if it was finished early.
            .map { if (archived != null) it.copy(status = PrepTimelineStatus.COMPLETED, progress = null) else it }
        val names = planner?.names(steps, plan.ingredients, portions + toppingSets.map { it.set }).orEmpty()
        val (atHome, toBuy) = plan.ingredients.partition { archived == null && it.isAtHome(pantry, names[it.nameKey] ?: it.nameKey, config) }
        return PlanDetailUiState.Ready(
            title = plan.title,
            config = config,
            names = names,
            dough = config?.calculate()?.total?.toIngredients().orEmpty(),
            portions = portions,
            toppingSets = toppingSets,
            shoppingList = toBuy.map { it.toShoppingItem(portions, config) },
            atHome = atHome.map { it.toShoppingItem(portions, config) },
            steps = steps,
            timer = when {
                archived != null || steps.isEmpty() || plan.targetBakeAt.let { it == null || it <= now } -> PlanTimer.UNAVAILABLE
                isTimerRunning -> PlanTimer.RUNNING
                else -> PlanTimer.READY
            },
            isBaking = plan.targetBakeAt != null && archived == null,
            newBake = draft.bakeAt?.let { config?.schedule(bakeAt = it, now) },
            archived = archived,
            lastResult = lastResult,
            look = planner?.look(steps, plan.ingredients, toppingSets.map { it.set }) ?: PlanLook(),
            gallery = if (archived == null) gallery else emptyList(),
            canChangeTimes = archived == null && steps.any { step -> step.startAt.let { it != null && it > now } },
            timesChange = draft.movedStep?.let { plan.timesChange(it, now) },
            changedPlanId = source?.id.takeIf { archived != null && source != null && source.hasChangedSince(plan) },
        )
    }

    private fun SavedPlan.timesChange(step: MovedStepDraft, now: Instant): TimesChangeUi? {
        val timeline = bakeTimeline() ?: return null
        val old = timeline.steps.find { it.titleKey == step.titleKey } ?: return null
        val earliest = timeline.minutesUntilNow(step.titleKey, now)
        val minutes = step.minutes.coerceAtLeast(earliest)
        val hasFridge = timeline.hasFridgeFrom(step.titleKey)
        val moved = timeline.move(step, now, stepChanges)
        return TimesChangeUi(
            titleKey = step.titleKey,
            startAt = timeline.startOf(old) + minutes.minutes,
            bakeTitleKey = timeline.steps.last().titleKey,
            bakeAt = moved.bakeAt,
            canStartSooner = minutes > earliest,
            hasFridge = hasFridge,
            keepsBakeTime = step.keepsBakeTime,
            isFridgeTooShort = hasFridge && step.keepsBakeTime && moved.bakeAt != timeline.bakeAt,
        )
    }

    /**
     * Whether this plan would now make something else than [bake] did. The toppings of a bake can be changed too, which
     * changes nothing about its plan, so the plan must also have been saved after the bake was started.
     */
    private fun SavedPlan.hasChangedSince(bake: SavedPlan): Boolean {
        if (updatedAt <= bake.createdAt) return false
        val config = readConfig()
        return title != bake.title || config != bake.readConfig() || config?.toppingsFrom(toppings) != config?.toppingsFrom(bake.toppings)
    }

    private fun SavedPlan.planner() = plannerRegistry.planners.find { it.id == plannerId } as? DoughPlanner

    private fun SavedPlan.readConfig(): DoughConfig? = planner()?.readConfig(configJson)

    private suspend fun DoughPlanner.names(
        steps: List<TimelineStepUi>,
        ingredients: List<IngredientItem>,
        sets: List<ToppingSet>,
    ): Map<String, String> = buildMap {
        for (step in steps) put(step.titleKey, stepTitle(step.titleKey))
        val keys = ingredients.map { it.nameKey } + sets.map { it.nameKey } + sets.flatMap { set -> set.toppings.map { it.nameKey } } + DOUGH_KEYS
        for (key in keys.toSet()) {
            val name = ingredientName(key)
            if (name != key) put(key, name)
        }
    }

    private fun DoughPlanner.look(steps: List<TimelineStepUi>, ingredients: List<IngredientItem>, sets: List<ToppingSet>) = PlanLook(
        category = category,
        icon = iconRes,
        icons = buildMap {
            for (step in steps) stepIcon(step.titleKey)?.let { put(step.titleKey, it) }
            val keys = ingredients.map { it.nameKey } + sets.flatMap { set -> set.toppings.map { it.nameKey } } + DOUGH_KEYS
            for (key in keys.toSet()) ingredientIcon(key)?.let { put(key, it) }
        },
    )

    private fun IngredientItem.toShoppingItem(portions: List<ToppingSet>, config: DoughConfig?): ShoppingItemUi {
        val isAddedByHand = isAddedByHand(config)
        return ShoppingItemUi(
            id = id,
            nameKey = nameKey,
            grams = amountGrams,
            isChecked = isChecked,
            portionCount = if (isAddedByHand) 0 else portions.countWith(nameKey),
            isAddedByHand = isAddedByHand,
            gramsPerPiece = gramsPerPiece(nameKey),
        )
    }

    private fun DoughConfig.schedule(bakeAt: Instant, now: Instant): BakeScheduleUi {
        val startAt = timeline(bakeAt).startAt
        return BakeScheduleUi(startAt, bakeAt, isStartInPast = startAt < now, isBakeInPast = bakeAt <= now)
    }

    /** @param bakeAt null leaves the steps without dates. */
    private fun DoughConfig.steps(bakeAt: Instant?, stepChanges: Map<String, Int>, now: Instant): List<TimelineStepUi> {
        // Without a schedule only the order and lengths matter, and those are the same at any time.
        val timeline = timeline(bakeAt ?: now, stepChanges)
        return timeline.steps.map { step ->
            val startAt = timeline.startOf(step)
            val endAt = startAt + (step.durationMinutes ?: 0).minutes
            val isActive = bakeAt != null && now >= startAt && now < endAt
            TimelineStepUi(
                titleKey = step.titleKey,
                offsetMinutes = step.offsetMinutesFromStart,
                startAt = startAt.takeIf { bakeAt != null },
                durationMinutes = step.durationMinutes,
                temperatureCelsius = step.temperatureCelsius,
                status = when {
                    bakeAt == null || now < startAt -> PrepTimelineStatus.UPCOMING
                    isActive -> PrepTimelineStatus.ACTIVE
                    else -> PrepTimelineStatus.COMPLETED
                },
                progress = if (isActive) ((now - startAt) / (endAt - startAt)).toFloat() else null,
            )
        }
    }

    private companion object {
        val DOUGH_KEYS = listOf(
            DoughIngredientKeys.FLOUR,
            DoughIngredientKeys.SEMOLINA,
            DoughIngredientKeys.SPELT,
            DoughIngredientKeys.WATER,
            DoughIngredientKeys.SALT,
            DoughIngredientKeys.YEAST,
            DoughIngredientKeys.DOUGH_OIL,
            DoughIngredientKeys.SUNFLOWER_SEEDS,
            DoughIngredientKeys.PUMPKIN_SEEDS,
        ) + EggSize.entries.flatMap { listOf(it.wholeKey, it.yolkKey) }
    }
}
