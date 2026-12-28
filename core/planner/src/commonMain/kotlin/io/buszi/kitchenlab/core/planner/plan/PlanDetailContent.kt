package io.buszi.kitchenlab.core.planner.plan

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.planner.plan.component.AddItemDialog
import io.buszi.kitchenlab.core.planner.plan.component.ChangeTimesSheet
import io.buszi.kitchenlab.core.planner.plan.component.DeletePlanDialog
import io.buszi.kitchenlab.core.planner.plan.component.DoughTab
import io.buszi.kitchenlab.core.planner.plan.component.PlanHeader
import io.buszi.kitchenlab.core.planner.plan.component.PlanPages
import io.buszi.kitchenlab.core.planner.plan.component.StartBakingSheet
import io.buszi.kitchenlab.core.planner.plan.component.TimelineTab
import io.buszi.kitchenlab.core.planner.plan.component.ToppingsSheet
import io.buszi.kitchenlab.core.planner.plan.component.ToppingsTab
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.model.PlanLook
import io.buszi.kitchenlab.core.planner.plan.model.PlanTab
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.preview.PreviewEggDoughConfig
import io.buszi.kitchenlab.core.planner.preview.PreviewUnleavenedDoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.ask_assistant
import io.buszi.kitchenlab.core.planner.resources.bake_finish_message
import io.buszi.kitchenlab.core.planner.resources.delete_plan
import io.buszi.kitchenlab.core.planner.resources.edit_plan
import io.buszi.kitchenlab.core.planner.resources.navigate_back
import io.buszi.kitchenlab.core.planner.resources.photo_add_to_plan
import io.buszi.kitchenlab.core.planner.resources.photo_of_plan
import io.buszi.kitchenlab.core.planner.resources.plan_not_found
import io.buszi.kitchenlab.core.planner.text.bakeTexts
import io.buszi.kitchenlab.core.ui.archive.ArchivePhotos
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi
import io.buszi.kitchenlab.core.ui.component.EditResultSheet
import io.buszi.kitchenlab.core.ui.component.EmptyState
import io.buszi.kitchenlab.core.ui.component.FinishSheet
import io.buszi.kitchenlab.core.ui.component.LastResultCard
import io.buszi.kitchenlab.core.ui.component.ResultCard
import io.buszi.kitchenlab.core.ui.photo.AddPhotosSheet
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_add_photo
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.resources.ic_search
import io.buszi.kitchenlab.core.ui.resources.ic_sparkle
import io.buszi.kitchenlab.core.ui.resources.photo_add
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * @param onAskAssistant null hides the assistant.
 * @param onEdit opens the calculator of a saved plan.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlanDetailContent(
    uiState: PlanDetailUiState,
    onEvent: (PlanDetailEvent) -> Unit,
    onStartTimer: () -> Unit,
    onAskAssistant: (() -> Unit)?,
    onOpenPlan: (planId: String) -> Unit,
    onBack: () -> Unit,
    onEdit: () -> Unit = {},
    initialTab: PlanTab = PlanTab.TOPPINGS,
    areNotificationsOff: Boolean = false,
) {
    // Starts again with the timeline when the plan turns into a bake.
    var tab by rememberSaveable(initialTab) { mutableStateOf(initialTab) }
    var isAddingItem by rememberSaveable { mutableStateOf(false) }
    var isAddingPhotos by rememberSaveable { mutableStateOf(false) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    var openPortion by rememberSaveable { mutableStateOf<Int?>(null) }
    var isFinishing by rememberSaveable { mutableStateOf(false) }
    var isEditingResult by rememberSaveable { mutableStateOf(false) }
    val plan = uiState as? PlanDetailUiState.Ready
    val onAddPhoto = { isAddingPhotos = true }.takeIf { plan?.isSavedPlan == true }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { PlanTopBar(plan, scrollBehavior, onBack, onAddPhoto, onEdit, onDelete = { isDeleting = true }) },
        floatingActionButton = {
            if (plan != null && plan.archived == null && onAskAssistant != null) {
                ExtendedFloatingActionButton(
                    text = { Text(stringResource(Res.string.ask_assistant)) },
                    icon = { Icon(painterResource(CoreRes.drawable.ic_sparkle), contentDescription = null) },
                    onClick = onAskAssistant,
                    modifier = Modifier.testTag("fab_ask_assistant"),
                    shape = CircleShape,
                )
            }
        },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets.withoutBottom()), contentAlignment = Alignment.TopCenter) {
            when (uiState) {
                PlanDetailUiState.Loading, PlanDetailUiState.Closed -> Unit
                PlanDetailUiState.NotFound -> EmptyState(
                    icon = painterResource(CoreRes.drawable.ic_search),
                    title = stringResource(Res.string.plan_not_found),
                    modifier = Modifier.testTag("plan_not_found"),
                )
                is PlanDetailUiState.Ready -> PlanPages(
                    tab = tab,
                    hasToppings = uiState.hasToppings,
                    onTabSelect = { tab = it },
                    bottomPadding = insets.calculateBottomPadding(),
                    header = {
                        uiState.archived?.let { archived ->
                            ArchivePhotos(archived.photos, stringResource(Res.string.photo_of_plan), onChange = { onEvent(PlanDetailEvent.ChangePhoto(it)) })
                        }
                        PlanHeader(
                            plan = uiState,
                            areNotificationsOff = areNotificationsOff,
                            onScheduleBake = { onEvent(PlanDetailEvent.ScheduleBake) },
                            onFinishBake = { isFinishing = true },
                            onStartTimer = onStartTimer,
                            onStopTimer = { onEvent(PlanDetailEvent.StopTimer) },
                            onChangePhoto = { onEvent(PlanDetailEvent.ChangePhoto(it)) },
                            onAddPhoto = onAddPhoto,
                            onOpenBake = onOpenPlan,
                        )
                        uiState.lastResult?.let { LastResultCard(it, onClick = { onOpenPlan(it.id) }) }
                        uiState.archived?.let { ResultCard(it.result, onEdit = { isEditingResult = true }) }
                    },
                    page = { page, pageModifier ->
                        when (page) {
                            PlanTab.TOPPINGS -> ToppingsTab(
                                plan = uiState,
                                onOpenPortion = { openPortion = it },
                                onCheckedChange = { id, checked -> onEvent(PlanDetailEvent.CheckIngredient(id, checked)) },
                                onAddItem = { isAddingItem = true },
                                onAtHomeChange = { nameKey, isAtHome -> onEvent(PlanDetailEvent.SetAtHome(nameKey, isAtHome)) },
                                onRemoveItem = { id -> onEvent(PlanDetailEvent.RemoveItem(id)) },
                                modifier = pageModifier,
                            )
                            PlanTab.DOUGH -> DoughTab(uiState, pageModifier)
                            PlanTab.TIMELINE -> TimelineTab(
                                steps = uiState.steps,
                                names = uiState.names,
                                look = uiState.look,
                                onChangeTimes = { onEvent(PlanDetailEvent.ChangeTimes) }.takeIf { uiState.canChangeTimes },
                                modifier = pageModifier,
                            )
                        }
                    },
                )
            }
        }
    }

    if (isAddingItem) {
        AddItemDialog(
            onAdd = { name, grams ->
                isAddingItem = false
                onEvent(PlanDetailEvent.AddItem(name, grams))
            },
            onDismiss = { isAddingItem = false },
        )
    }
    if (plan != null) ToppingsSheet(plan, openPortion, onEvent, onClose = { openPortion = null })
    StartBakingSheet(
        schedule = plan?.newBake,
        texts = (plan?.look ?: PlanLook()).category.bakeTexts,
        isAgain = plan?.archived != null,
        onOpenPlan = plan?.changedPlanId?.let { planId ->
            {
                onEvent(PlanDetailEvent.DismissSchedule)
                onOpenPlan(planId)
            }
        },
        onEvent = onEvent,
    )
    ChangeTimesSheet(plan?.timesChange, nameOf = { plan?.nameOf(it) ?: it }, onEvent)
    FinishSheet(
        isOpen = isFinishing,
        title = stringResource((plan?.look ?: PlanLook()).category.bakeTexts.finishTitle),
        message = stringResource(Res.string.bake_finish_message),
        onFinish = { result, photos ->
            isFinishing = false
            onEvent(PlanDetailEvent.FinishBake(result, photos))
        },
        onDismiss = { isFinishing = false },
    )
    plan?.archived?.let { archived ->
        EditResultSheet(
            isOpen = isEditingResult,
            archived = archived,
            onSave = { result, photos ->
                isEditingResult = false
                onEvent(PlanDetailEvent.SaveResult(result, photos))
            },
            onDismiss = { isEditingResult = false },
        )
    }
    AddPhotosSheet(
        isOpen = isAddingPhotos,
        message = stringResource(Res.string.photo_add_to_plan),
        onAdd = {
            isAddingPhotos = false
            onEvent(PlanDetailEvent.AddPhotos(it))
        },
        onDismiss = { isAddingPhotos = false },
    )
    if (isDeleting && plan != null) {
        DeletePlanDialog(
            plan = plan,
            onDelete = {
                isDeleting = false
                onEvent(PlanDetailEvent.DeletePlan)
            },
            onDismiss = { isDeleting = false },
        )
    }
}

/** The lists go on behind the system's bar at the bottom. */
@Composable
private fun PaddingValues.withoutBottom(): PaddingValues {
    val direction = LocalLayoutDirection.current
    return PaddingValues(calculateStartPadding(direction), calculateTopPadding(), calculateEndPadding(direction))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlanTopBar(plan: PlanDetailUiState.Ready?, scrollBehavior: TopAppBarScrollBehavior, onBack: () -> Unit, onAddPhoto: (() -> Unit)?, onEdit: () -> Unit, onDelete: () -> Unit) {
    // The title gets a line of its own until the plan is scrolled.
    MediumFlexibleTopAppBar(
        title = {
            Text(
                text = plan?.title.orEmpty(),
                modifier = Modifier.testTag("plan_title"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack, shapes = IconButtonDefaults.shapes(), modifier = Modifier.testTag("btn_back")) {
                Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.navigate_back))
            }
        },
        actions = {
            if (onAddPhoto != null) {
                IconButton(onClick = onAddPhoto, shapes = IconButtonDefaults.shapes(), modifier = Modifier.testTag("btn_add_photo")) {
                    Icon(painterResource(CoreRes.drawable.ic_add_photo), stringResource(CoreRes.string.photo_add))
                }
            }
            if (plan?.canEdit == true) {
                IconButton(onClick = onEdit, shapes = IconButtonDefaults.shapes(), modifier = Modifier.testTag("btn_edit_plan")) {
                    Icon(painterResource(CoreRes.drawable.ic_edit), stringResource(Res.string.edit_plan))
                }
            }
            if (plan != null) {
                IconButton(onClick = onDelete, shapes = IconButtonDefaults.shapes(), modifier = Modifier.testTag("btn_delete_plan")) {
                    Icon(painterResource(CoreRes.drawable.ic_delete), stringResource(if (plan.isBaking || plan.archived != null) plan.look.category.bakeTexts.delete else Res.string.delete_plan))
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
        ),
        scrollBehavior = scrollBehavior,
    )
}

@PreviewLightDark
@Composable
private fun SavedBigaDoughPreview() {
    val plan = previewPlan(PreviewDoughConfig(usesBiga = true), isBaking = false)
    PreviewSurface { PlanDetailContent(plan, {}, {}, {}, {}, {}, initialTab = PlanTab.DOUGH) }
}

@PreviewLightDark
@Composable
private fun UnleavenedDoughPreview() {
    PreviewSurface { PlanDetailContent(previewPlan(PreviewUnleavenedDoughConfig), {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun EggDoughPreview() {
    PreviewSurface { PlanDetailContent(previewPlan(PreviewEggDoughConfig), {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun LastResultPreview() {
    val last = LastResultUi("1", Instant.parse("2026-12-19T18:00:00Z"), CookingResult(4, "Less yeast next time"))
    PreviewSurface { PlanDetailContent(previewPlan(PreviewDoughConfig()).copy(lastResult = last), {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun ArchivedBakePreview() {
    PreviewSurface { PlanDetailContent(previewArchivedBake, {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun PansTimelinePreview() {
    PreviewSurface { PlanDetailContent(previewPlan(PreviewDoughConfig.twoPans), {}, {}, {}, {}, {}, initialTab = PlanTab.TIMELINE) }
}

@PreviewLightDark
@Composable
private fun NotFoundPreview() {
    PreviewSurface { PlanDetailContent(PlanDetailUiState.NotFound, {}, {}, {}, {}, {}) }
}
