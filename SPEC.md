# Project Specification: KitchenLab (KMP Culinary & Fermentation Planner)

## 1. Purpose & Architectural Vision

**Name:** the app is called **KitchenLab**, and DoughLab is only its dough section. The application ID is `io.buszi.kitchenlab`. Only the alias of the signing key keeps the old name, `doughlab`.

Build a local-first, modular culinary planning mobile application starting with **Pizza Planning** (Napoletana and Teglia alla Romana calculators + ingredient/topping planner).

Although the initial target is **Android only (`minSdk = 37`, Android 17)**, the project MUST be structured as a **Kotlin Multiplatform (KMP) + Compose Multiplatform (CMP)** application:

* 100% of business logic, domain math, persistence schemas, ViewModels, localization resources, and Compose UI MUST live in `commonMain`.
* Android-specific code (`androidMain` / `:androidApp`) is strictly limited to: Application entry point, Activity host, `actual` Room `DatabaseBuilderFactory` (using OS SQLite), copies of photos (`AndroidPhotoFiles`), Live Updates for timers, ringing cooking timers, in-app updates, and Android AI integrations (`AppFunctions` / Gemini).
* Future expansion targets (iOS, Desktop JVM, MCP server) MUST be addable by declaring new KMP targets and thin platform adapters without rewriting domain or UI code.

---

## 2. Tech Stack & Constraints

| Layer | Technology | Rules / Constraints |
| --- | --- | --- |
| Android SDK | `minSdk = 37`, `compileSdk = 37`, `targetSdk = 37` (Android 17) | Personal-first modern target. No legacy API `< 37` fallbacks or `@RequiresApi` guards needed. |
| Language | Kotlin (KMP) | No `java.*` or `android.*` imports in `commonMain`. Use `kotlinx.datetime`, `kotlinx.serialization`, `kotlinx.coroutines`. |
| UI | Compose Multiplatform (CMP) + Material 3 | 100% shared UI in `commonMain`. Adaptive layouts ready for phones, App Bubbles, and wider screens. |
| Navigation | Navigation 3 (Multiplatform) | Back stack owned by the app, so list-detail and other multi-pane layouts can be added through `sceneStrategies` (`adaptive-navigation3`) without changing features. Type-safe `@Serializable` route contracts with state restoration for multitasking / Handoff readiness. |
| DI | Koin + Koin Annotations (KMP + CMP) | Use `koin-annotations` + `koin-ksp-compiler` (`@Module`, `@ComponentScan`, `@Single`, `@Factory`, `@KoinViewModel`). Each Gradle module exposes an annotated `@Module` class; plugin descriptors auto-bind via `@Single(binds = [PlannerDescriptor::class])` and are collected via `List<PlannerDescriptor>`. |
| Persistence | AndroidX Room 3 KMP (`androidx.room3`) + OS SQLite (`expect/actual`) | Define `@Database`, `@Entity`, `@Dao`, and `AppDatabaseConstructor` in `commonMain`. Provide `DatabaseBuilderFactory` via `expect/actual`: `androidMain` uses `androidx.sqlite:sqlite-framework` (`AndroidSQLiteDriver`) to leverage OS built-in SQLite without bundling native `.so` binaries. (Future targets: `NativeSQLiteDriver` on iOS, `BundledSQLiteDriver` on JVM only.) |
| Server | Ktor + JetBrains Exposed + SQLite, in Docker | The user's own backup and sync server (section 5.10, Phase 22). |
| Localization | Compose Multiplatform Resources (`compose.components.resources`) | Default: English (`values/strings.xml`). Secondary: Polish (`values-pl/strings.xml`). Zero hardcoded UI strings. |
| Live Timers | Android Live Updates (`Notification.BigTextStyle`, and the standard style for cooking timers) | Surface active fermentation/bake stages on status bar, lock screen, and Always-On Display. |
| AI (OS-level) | Jetpack AppFunctions (`androidx.appfunctions`) | Expose local app capabilities as on-device tools for Gemini on Android 17. |
| AI (In-app) | Abstracted `CulinaryAssistant` interface | `commonMain` contract, implemented on the phone with Gemini Nano (ML Kit GenAI Agent API) and the AppFunctions as its tools. |
| Build & Codegen | Gradle Kotlin DSL + Version Catalog (`libs.versions.toml`) + KSP | KSP configured for Koin Annotations (`koin-ksp-compiler` in `kspAndroid`, which also processes `commonMain`; adding `kspCommonMainMetadata` would generate definitions twice), Room 3 KMP (`kspAndroid`), and AppFunctions (`androidx.appfunctions:appfunctions-compiler`). |

---

## 3. Multi-Module Architecture

The app uses a **plugin-style modular architecture**. Adding a future culinary category (e.g., `:feature:sourdough`) MUST NOT modify existing feature modules, database core logic, search logic, or AppFunctions routing.

```text
:androidApp                  // Android Application, MainActivity, Manifest, AppFunctions Service, Live Updates controller
:composeApp                  // KMP umbrella module: App() root composable, Navigation host, Koin @Module aggregator

:core:model                  // Pure Kotlin domain models, PlannerDescriptor plugin contract, Search models
:core:math                   // Pure math any dough can use: pan area, baker's %, biga, yeast estimate, prep timeline, DoughConfig (YeastDoughConfig for doughs that rise) & DoughPlanner contracts
:core:pizza                  // Pizza-only models & math: Napoletana & Teglia inputs, toppings
:core:focaccia               // Focaccia-only models & math
:core:pasta                  // Pasta-only models & math: dry equivalent, eggs and yolks, timeline
:core:bread                  // Bread-only models & math: flours, seeds, timeline with folds
:core:recipe                 // Written recipes: amounts, units, scaling. Independent of the dough planners
:core:database               // Room KMP database, entities, DAOs, expect/actual DatabaseBuilderFactory, repositories
:core:ui                     // Shared CMP theme, Material 3 components (IngredientList, StepTimeline, SearchBar)
:core:ai                     // Shared AI tool facades/use-cases invoked by Android AppFunctions & future Ktor MCP
:core:planner                // Shared dough planner UI: calculator frame & inputs, saved plan, assistant chat, dough texts

:feature:home                // What is being made and planned in the whole app
:feature:dough               // Global searchable planner catalog + active saved plans list
:feature:pizza               // MVP plugin: Napoletana & Teglia alla Romana calculators + topping/ingredient planner
:feature:focaccia            // Focaccia calculator
:feature:pasta               // Pasta calculator
:feature:bread               // Bread calculator
:feature:recipes             // Written recipes: list, editor and recipe screen
:core:syncmodel              // Models of the sync API, shared by the app and the server
:server                      // Ktor server for backup and sync, a JVM application
:core:sync                   // The phone's side of syncing
:core:watch                  // What the phone tells the watch: the contract between the two apps
:wearApp                     // The watch app, an Android application of its own
// Planned in Phase 22:
:feature:settings            // Settings and the sync screen
// Future drop-in plugins:
// :feature:sourdough
```

### Strict Dependency Rules

1. `:feature:*` modules MAY depend ONLY on `:core:*` modules. **Feature-to-feature dependencies are FORBIDDEN.**
2. `:core:model`, `:core:math`, `:core:pizza`, `:core:focaccia`, `:core:pasta`, `:core:bread` and `:core:recipe` MUST have zero UI and zero database dependencies (pure Kotlin + `kotlinx.*` + `StringResource` refs where needed in model/UI metadata).
3. Models and math specific to one culinary category live in their own `:core:<category>` module (e.g. `:core:pizza`), used only by the matching `:feature:<category>` and `:core:ai`. Shared code goes to `:core:math` only once a second category needs it, and shared dough screens to `:core:planner`.
   `:core:recipe` depends on no other module, and only `:feature:recipes`, `:core:database` and `:core:ai` may use it.
4. `:composeApp` is the only module that aggregates all `:feature:*` Koin `@Module` classes and navigation graphs.
5. `:androidApp` depends on `:composeApp` and `:core:ai` and hosts Android-only platform integrations (`AppFunctionService`, Live Updates notification controller).
6. `:core:syncmodel` depends on no other module, and only `:core:sync` and `:server` may use it. `:server` depends on nothing else of the project.
7. `:core:watch` depends on no other module, and only `:composeApp`, `:androidApp` and `:wearApp` may use it. `:wearApp` depends on nothing else of the project, so nothing that changes in the phone app can need a new watch app.

---

## 4. Core Extensibility Contract (`:core:model`)

Every culinary planner registers itself via a shared interface so DoughLab's catalog, Global Search, Ingredient Aggregator, Room storage, and AI tools work generically across all modules.

```kotlin
enum class PlannerCategory {
    PIZZA, BREAD, FOCACCIA, PASTA, OTHER;
    val isCooked: Boolean // Cooked rather than baked, which changes the words
}

enum class IngredientRole {
    FLOUR, WATER, YEAST, SALT, FAT, PREFERMENT, SAUCE, CHEESE, TOPPING, OTHER, EGG
}

@Serializable
data class IngredientItem(
    val id: String,
    val nameKey: String,          // Localization key or custom user name
    val customLabel: String? = null,
    val amountGrams: Double,
    val bakersPercentage: Double? = null,
    val role: IngredientRole,
    val isChecked: Boolean = false
)

@Serializable
data class PrepStep(
    val order: Int,
    val titleKey: String,
    val offsetMinutesFromStart: Int,
    val durationMinutes: Int? = null,
    val temperatureCelsius: Double? = null
)

interface PlannerDescriptor {
    val id: String                          // Stable slug, e.g., "pizza_napoletana", "pizza_teglia"
    val category: PlannerCategory
    val titleRes: StringResource
    val subtitleRes: StringResource
    val iconRes: DrawableResource
    val searchTagsRes: List<StringResource> // Localized keywords for EN/PL search
    val route: NavKey                       // Type-safe Navigation 3 route
    fun planRoute(planId: String, showTimeline: Boolean = false): NavKey // Route to one of its saved plans
    fun stepIcon(titleKey: String): DrawableResource?       // Null for a common icon
    fun ingredientIcon(nameKey: String): DrawableResource?  // Null for a common icon
    suspend fun stepTitle(titleKey: String): String      // e.g., "In the fridge"
    suspend fun ingredientName(nameKey: String): String  // e.g., "Fior di latte"
    suspend fun describePlan(configJson: String): String? // e.g., "4 balls · 65%"
}
```

### Plugin Registration Pattern (Koin Annotations)

* Each feature module defines an annotated Koin module with `@ComponentScan` scoped to its own package:

  ```kotlin
  @Module(includes = [ModelKoinModule::class])
  @ComponentScan("io.buszi.kitchenlab.feature.pizza")
  class PizzaKoinModule
  ```
* Each planner descriptor inside the feature module auto-registers via `@Single`:

  ```kotlin
  @Single(binds = [PlannerDescriptor::class])
  class NapoletanaPlannerDescriptor : PlannerDescriptor { ... }
  ```
* ViewModels are annotated with `@KoinViewModel` so no manual factory boilerplate is needed.
* `:core:model` provides `@Single class PlannerRegistry(@Provided planners: List<PlannerDescriptor>)` (resolved via Koin multibinding / `getAll<PlannerDescriptor>()`, sorted by category and id), which powers:
  * DoughLab's catalog & category filters.
  * Global search across titles, subtitles, categories, and localized tags (EN & PL).
  * AI tool discovery (`listAvailablePlanners`).
* `:composeApp` aggregates all modules in one root `@Module(includes = [ModelKoinModule::class, DatabaseKoinModule::class, AiKoinModule::class, PlannerKoinModule::class, HomeKoinModule::class, DoughKoinModule::class, PizzaKoinModule::class, FocacciaKoinModule::class, PastaKoinModule::class, BreadKoinModule::class, RecipesKoinModule::class])`. Adding another feature only requires adding its Koin module to `includes` and registering its routes and entries in `AppNavigation.kt`.
* Enable Koin compile-time safety (`arg("KOIN_CONFIG_CHECK", "true")` in KSP) to catch missing bindings at build time. The check runs per Gradle module, so a feature's `@Module` must list in `includes` the Koin modules of the `:core:*` modules it injects from.

---

## 5. MVP Feature Specification

### 5.1 DoughLab & Global Search (`:feature:dough`)

* **Search Bar:** Live filtering across all registered `PlannerDescriptor` items (matching localized title, subtitle, category, and tags) AND saved user plans in Room.
* **Category Chips:** Dynamic filter chips derived from registered `PlannerCategory` values. Tapping the chosen one again shows everything.
* **Tabs:** Plans being baked, saved plans and planners each have a tab. Search and chips filter all of them. The chosen tab survives process death.
* **Plans Tab:** Lists saved plans (e.g., *"Friday Napoletana – 4 balls"*) with quick access to the prep/shopping checklist and fermentation timeline.
* **In progress Tab:** Lists plans being baked or cooked separately, with their bake time (see 5.4).
* **Archive:** A button next to the search opens the finished bakes of all categories, with a search of its own by title and note (see 5.4).

### 5.2 Pizza Module (`:feature:pizza`)

Registers two planners sharing `:core:pizza`:

#### A. Napoletana Calculator (`pizza_napoletana`)

* **Inputs:**
  * Ball count (`Int`, default `4`, range `1..20`)
  * Ball weight (`Int` grams, default `260`, range `180..350`)
  * Hydration (`Double` %, default `65.0`, range `55.0..75.0`)
  * Salt (`Double` %, default `2.8`, range `1.5..3.5`)
  * Yeast: fresh only in the MVP. Dry yeast, sourdough starter and poolish are out of scope until needed.
  * Preferment mode: `DIRECT`, `BIGA` (with configurable biga flour % `20..100%`, default `100`; the rest is fresh flour added to the final dough). Biga follows Giorilli: 44% water and 1% fresh yeast, both relative to the biga flour, ripened 16 h at 18°C before the fermentation profile starts
  * Fermentation profile: total time from kneading to baking (default `24 h`), of which a first rise (incl. kneading, `2 h`) and a final rise (incl. dividing, `4 h`) at room temperature; the fridge gets the remainder. Plus room (default `24°C`) and fridge (`4°C`) temperature. Auto-estimates yeast % of a direct dough with the empirical Italian formula (see `YeastEstimator`), with manual override option
* **Outputs:**
  * Exact gram breakdown (flour(s), water, salt, fresh yeast; split into Biga + Final Dough if Biga is enabled).
  * Prep timeline. It gets dates when the user starts baking the saved plan, back-calculated from the bake time (e.g., *"Eat at Saturday 19:00"*).

#### B. Teglia alla Romana Calculator (`pizza_teglia`)

* **Inputs:**
  * Pans: a list of `1..10` pans that can differ in size and shape, each `RECTANGULAR` (`lengthCm × widthCm`, default `40 × 30`) or `ROUND` (`diameterCm`). Typical use is two different pans
  * Surface dough factor (`Double` g/cm², default `0.60`, range `0.45..0.75` for thin/crisp vs. airy/thick) -> auto-computes `totalDoughWeight = sum(areaCm2) * factor`
  * Hydration (`Double` %, default `80.0`, range `70.0..90.0`)
  * Olive oil (`Double` %, default `2.5`, range `0.0..5.0`)
  * Salt (`Double` %, default `2.5`)
  * Fermentation profile as in Napoletana (default 24 h in total). The yeast estimate is doubled, as the formula's author does for pan pizza
* **Outputs:**
  * Exact gram breakdown for one dough + dough weight for each pan + timeline. The dough rises in one piece, is divided into the pans and proofs there before baking.

#### C. Toppings and the Shopping List (shared by all doughs, in `:core:planner`)

* Every ball or pan of a plan has its own `ToppingSet`, such as a Margherita. New plans start with the first classic set of the category on all of them.
* Classics come from `:core:<category>`. The user can change them, restore them, and add sets of their own, for use in any plan of the category. Plans keep copies, so changing a set only affects the plan it was opened from.
* Pizza classics, with grams for one ball: Margherita (75 g San Marzano tomatoes, 80 g Fior di Latte), Marinara, Diavola, Capricciosa and Quattro formaggi. Sources are in `PizzaToppings`. A pan needs as much as one ball for every 600 cm².
* **Shopping list:** the toppings of all balls or pans added up, plus items added by hand. The dough's ingredients and toppings marked as always at home (`isStaple`, such as oil or oregano) aren't on it. Only a bake's list can be ticked, by the user or the assistant. When toppings change, a tick stays unless more is needed than before.
* **Always at home (`PantryRepository`):** the user can take an ingredient off the shopping lists of all plans and bakes for good, such as spelt flour, and put it back when it runs out. The list is only filtered when it is shown, so no plan changes, and the same goes for the progress on cards, Home's shopping list, what is shared and what the assistant sees. An ingredient is the same if it has the same key or name (`PantryItem.isSameAs`, ignoring case and spaces). An item added by hand is always listed, because the user wants to buy it this time, and the archive shows everything.
* **Sharing the list:** a button next to it opens Android's share menu with plain text for notes apps such as Google Keep: one item per line (`Fior di latte – 320 g`), the plan's title as the subject, and no list marks. Keep has no import format, but its *Show checkboxes* turns every line into an item. What is ticked is left out.

### 5.3 Focaccia Module (`:feature:focaccia`)

One planner (`focaccia`) for a soft, very wet focaccia, using `:core:focaccia`:

* **Inputs:**
  * Pans as in Teglia
  * Surface dough factor (default `0.80` g/cm², range `0.60..1.30`). Recipes for a 40 × 30 cm pan use about 0.78
  * Hydration (default `80.0` %, range `70.0..100.0`)
  * Olive oil (default `4.0` %, range `0.0..10.0`) and salt (default `2.0` %, range `1.5..3.0`)
  * Fermentation profile with 48 h in total by default, of which `2 h` for the first rise and `5 h` for the final rise in the pan. The yeast estimate is doubled as in Teglia
* **Toppings:** one classic set for a 40 x 30 cm pan: 30 g olive oil, 3 g rosemary, 5 g coarse salt. The last two are estimates, since recipes don't weigh them.

#### Pasta calculations (`:core:pasta`)

`PastaCalculator` turns a `PastaInput` into a `PastaDough`:

* **Size:** servings (default `4`, range `1..12`) and grams of dry pasta for each (default `100` g, range `50..150`). Dry pasta has 12.5% water. Flour and semolina count with 14% water, a whole egg with 76.15% and a yolk with 52.3%, so `dry = (flour × 0.86 + whole egg × 0.2385 + yolk × 0.477) / 0.875`.
* **Lasagna (`PastaMeasure.LASAGNA`):** the size comes from the dishes instead, entered like the pans of a pizza (at first one of 30 × 20 cm), with the number of layers (default `5`, range `1..10`) and the thickness of the sheets (default `1.0` mm, range `0.5..2.0`). `dough = area × layers × thickness × 1.25 g/cm³`, so sheets of 1 mm need 0.125 g/cm². The density is calculated from the ingredients, since no measured one was found. The pasta stands for as much dry pasta as its ingredients make.
* **`WATER`:** semolina with 50% water. 400 g dry is 407 g of semolina and 203 g of water.
* **`EGGS`:** 55 g of whole egg or 65 g of yolk for 100 g of flour, of which `0..100` % is semolina (default `0`). An egg without its shell is 50 g in size M, with an 18 g yolk, and 60 g and 20 g in size L.
* **Whole pieces:** as many whole eggs as fit and up to two yolks, or one more whole egg if that comes closer to the chosen amount. There is always at least one yolk. The flour follows the eggs, so the result can differ from the chosen amount by up to about 20 g of dry pasta: 400 g gives 4 eggs of size M and 364 g of flour, which is 412 g. For lasagna the fresh dough comes as close as it can, within about 35 g, and is divided between the dishes by their area.
* **Timeline (`PastaTimeline`):** knead 15 min, rest 30 min, roll and cut 30 min, then cook. The times are typical ones and don't depend on the amount.
* Compared with recipes: 400 g of semolina with 200 g of water, 50 to 60 g of egg for 100 g of flour, 30 to 40 yolks for a kilogram of flour, and 1.25 to 1.5 times as much fresh pasta as dry (here 1.37 with whole eggs and 1.53 with water).
* Lasagna compared with recipes: 500 g of dough for 5 layers in a dish of 35 × 25 cm, and 485 g for 10 to 12 sheets of 30.5 × 12.7 cm. Both are about 0.114 g/cm², which is a sheet of 0.9 mm. The recipes roll them 0.6 to 1 mm thick.

#### Bread calculations (`:core:bread`)

`BreadCalculator` turns a `BreadInput` into a dough. Everything is relative to the total flour:

* **Size:** the total flour (default `900` g, range `300..3000`) and the number of loaves (default `1`, range `1..4`), which share the dough equally.
* **Flour:** wheat type 750 with a share of whole grain spelt type 1850 (default `22` %, range `0..100`).
* **Water** (default `75` %, range `60..85`), **salt** (default `2` %, range `1.5..3.5`) and **olive oil** (default `3` %, range `0..8`). Bakers recommend 1.8 to 2% of salt.
* **Seeds:** none at first, or roasted sunflower or pumpkin seeds, or half of each (default `11` %, range `5..25`). They come on top of the other percentages and don't change the water or yeast.
* **Yeast:** fresh, from `YeastEstimator` without a factor, as for Napoletana: 3.5 g for 900 g of flour and the usual day. It can be set by hand.
* **Fermentation:** 9.5 h in total by default, of which the first `2.5 h` (at least 2) at room temperature and at least 1 h in the fridge. The shaped loaf is baked straight from the fridge, so `finalRiseHours` is 0. Only bread allows that.
* **Timeline (`BreadTimeline`):** knead 20 min, rest 25 min, three folds 30 min apart, shape 10 min, fridge, and heat the oven with the pot to 240 °C for the last 45 min in the fridge. The first fold adds the oil and seeds, and its key says which of them there are. It suggests baking at 17:30, so the day starts at 8:00.
* **Shopping list:** spelt flour and seeds. There are no toppings.

#### Bread planner (`:feature:bread`)

One planner (`bread`) with the shared yeast calculator:

* **Inputs:** all flour and loaves, the share of spelt, hydration, oil, salt and yeast, and the seeds, whose amount shows only if there are any.
* **Fermentation:** no final rise, and limits from `YeastDoughConfig.minFirstRiseHours` and `minColdHours`, so that the folds and the oven always fit. Total times offered: 6, 9.5, 12 and 24 h.
* **Names:** the common flour is called wheat flour (750) in a saved bread plan, since there are two. A planner's own names win over the common ones.

#### Pasta planner (`:feature:pasta`)

One planner (`pasta`) for both modes, cooked instead of baked:

* **Inputs:** a switch between `Dry pasta` (servings and dry pasta for each) and `Lasagna` (dishes, layers and thickness), each keeping its own numbers. Then a switch between `Eggs` and `Water`, and for eggs their size and the share of semolina.
* **Results:** the total and each ingredient, with eggs and yolks in pieces and their weight below, and the dry pasta that really comes out.
* **Shopping list:** flour, semolina and eggs, one for each yolk too. There are no toppings. Eggs are saved in grams under a key for each size, and `gramsPerPiece` turns them back into pieces wherever they are shown.
* **Words:** `PlannerCategory.isCooked` picks them, such as *"Start cooking"* and *"Time to cook"*. In the code and database it is a bake like any other, so the archive, photos, timer, sync and trash work the same.

### 5.4 Baking and the Active Fermentation Timer (Live Updates)

* A plan is saved without dates, so it can be used again. *"Start baking"* on the saved plan asks when to start or bake; the dough's total time links the two. This makes a separate bake: a copy of the plan with its own dates, checklist and toppings. Changing, finishing or deleting the bake never touches the plan.
* A saved plan can be edited: its calculator opens filled in, and saving replaces the dough and the name (`SavedPlan.withDough`). Toppings stay, new balls or pans get the classic ones, and items added by hand stay on the shopping list. Another planner, such as the other style of pizza, starts with its classic toppings. Bakes made from the plan before don't change. The dough of a bake can't be edited.
* The times of a bake can be changed while it runs. The next step moves by 5 minutes or an hour, or starts now, and the later ones follow. If there is a fridge step after it, that one becomes shorter or longer so that the baking time stays, but keeps at least an hour. The user can also let the baking time move. Only the bake changes (`SavedPlan.stepChanges`): the minutes each step is longer or shorter than its dough says. A bake that is baked again starts without them.
* *"Finish"* archives a bake with a rating from 1 to 5 and a note on how it turned out, both optional, and stops its timer. Deleting is for one started by mistake.
* The archive shows finished bakes, the latest first, dated as in section 6. One opened from there shows its result, toppings, dough and timeline with dates. Only the result can be changed, and the bake can be baked again or deleted. It has no timer, no assistant and nothing to tick. A new category needs no change to the archive, which opens bakes through `PlannerDescriptor.planRoute`.
* A saved plan and an active bake show the date, rating and note of the last finished bake of the same plan that has a result (`PlanRepository.observeLastResultFor`). Tapping it opens that bake in the archive. Bakes started before database version 4 don't know their plan, so they are only in the archive.
* *"Bake again"* on an archived bake starts a new one as it was made then: the same dough, toppings and list, without ticks, result or photos (`PlanRepository.startBake` with the id of the bake). It belongs to the same plan, which may be changed or deleted by now. If the plan was changed, the sheet says so and opens today's version. Toppings changed only in the bake don't count, so the plan must also have been saved after the bake was started.
* Several bakes can be active at once, even of the same plan. Each of them can have an active fermentation session of its own at the same time.
* Each session has its own Live Update and exact alarm, both named after the bake's id, so stopping, finishing or swiping one away leaves the others alone. How many the status bar shows at once is up to Android. Swiping the Live Update away keeps the timer running without it.
* The Live Update is silent. When a step starts, the phone also shows an ordinary notification with a sound and vibration: the step, the bake and what comes next (*"Next: Third fold, 19:30"*). It stays until it is opened, swiped away or replaced by the next step, also if the Live Update was swiped away. The last one is *"Time to bake"* or *"Time to cook"*, which ends the session. They have a channel of their own, *"Next step"*, so the user can change the sound or turn it off in Android's settings.
* Exposed in `commonMain` via a `FermentationSessionTracker` interface so Android renders it as a **Live Update**: the bake's title with a countdown, the full name of the step with its temperature, and what comes next. It uses `BigTextStyle`, whose text wraps. The three big values of Android 17's `MetricStyle` left only about 6 characters for the step.

### 5.5 Recipes (`:feature:recipes`)

A section of its own for dishes written from start to end, such as an orzotto or a lasagna. A bottom bar in `:composeApp` switches between **Home** (5.7), **DoughLab** (everything above) and **Recipes**, and each keeps its own back stack. Back from the first screen of DoughLab or Recipes leads to Home, and only from there out of the app. The timer's notification opens its plan in DoughLab. Recipes aren't planners: they don't use `PlannerDescriptor`, saved plans or bakes. The model and scaling are in `:core:recipe`.

* **Recipe:** a title, base servings, ingredients, steps and optionally a main ingredient and a description, one sentence that says what the dish is. Ingredients and steps can be grouped under optional section headings, such as *Ragù* and *Béchamel*. No recipes are built in; the user's own texts are in one language and aren't translated.
* **Ingredient:** a name, a quantity and an optional note (*"finely diced"*, *"about 170 g"*). The quantity is one of:
  * **Amount:** a number or a range (`4–5`) with a unit: g, ml, piece, clove, teaspoon, tablespoon or none. Both ends of a range scale. Large amounts are shown in kg or l.
  * **Text only:** words such as *"a few sprigs"*, which never scale. The editor and the recipe say so.
* **Step:** a short title and text.
* **Amounts in texts:** in steps and notes, the editor recognises numbers and ranges followed by a weight or volume unit, spoons included, in English and Polish spelling (`1,3 l`, `~170 g`, `20 dag`, `2 łyżki`). It highlights them, and the user can turn scaling off for each. It is off from the start for the weight of one piece (`2 x 125 g`, `po 125 g`, `125 g each`). Times, temperatures and percentages are never recognised. The text is stored as parts, plain or amount, so that later changes to the recognition don't alter saved recipes.
* **Scaling:** one factor for the whole recipe, set through the main ingredient (500 g → 800 g is × 1.6) or the servings. The main ingredient must have a single number as its amount. Without one, only servings can be changed. The size is chosen while planning, and scaling never changes the saved recipe.
* **Rounding:** only for display of a scaled recipe, never in the calculation. Weights and volumes are rounded to steps that grow with the amount (272 g → 270 g, 2080 ml → 2.1 l) and spoons to halves, or quarters below one. Servings and pieces are rounded to whole numbers from 3 up and to tenths below, and marked as approximate if that changes them (*"about 13"*).
* **Planning:** a recipe is a template without dates or ticks. Planning it for a day and time makes a copy with its own size, checklist and progress, so changing or deleting the recipe doesn't touch what was planned. The same recipe can be planned several times. The size of the copy can still be changed. Nothing happens to it by itself when its time passes. Planned recipes and recipes each have a tab on the section's first screen, and the chosen tab survives process death. Finishing a planned recipe archives it with its size, ticks and dates, and with a rating and a note like a bake (5.4). Deleting is for those planned by mistake.
* **Archive:** a button next to the search opens the finished ones, the latest first, dated as in section 6 and with the size they were made in. They can be searched by title and note. One opened from there shows its result, ingredients in that size and steps, without checkboxes or scaling, also after the recipe was changed or deleted. Only the result can be changed, and it can be cooked again or deleted for good. One that can't be read is still listed, with its result. A recipe and a planned recipe show the last result of the same recipe, like plans and bakes (5.4).
* **Cook again:** an archived recipe can be planned once more as it was made then, starting with the size of that time (`PlannedRecipeRepository.planAgain`). The copy has no ticks, result or photos and belongs to the same recipe, which may be changed or deleted by now. If it was changed, the sheet says so and opens today's version, which can be planned from there.
* **Tags:** any number of the built-in ones (`BuiltInTag`, named in the app's language) and of the user's own. They are chosen in the editor and shown on the recipe screen. The `Recipes` tab can be narrowed to recipes that have all of the chosen tags, and its search also matches tag names and descriptions. Planned recipes have no tags. The chosen ones survive process death. The Tags screen lists all tags with the number of their recipes. There the user adds, renames and deletes their own, and chooses the recipes of any tag, which are saved only when they confirm. The phone's AI helps with it (8.4): it checks the recipes when a tag is added, and later on request, and suggests tags in the editor for a pasted or saved recipe, since not every recipe comes with tags and Gemini doesn't know the user's own. It never assigns or removes a tag by itself.
* **Sharing the ingredients:** as text for notes apps, as with the shopping list in 5.2 C. A planned recipe shares its own size without what is ticked, and a recipe its original size. Notes follow in parentheses, and section headings are left out, since they would become items.

### 5.6 Recipes from Gemini

A skill the user imports into the Gemini app (`gemini/kitchenlab-recipe/SKILL.md`) writes a recipe agreed on in a conversation as text, which KitchenLab reads from the clipboard. The skill and the reader must stay in step: change the format in both.

* **Format:** `# title`, `servings:`, `description:` and `tags:` (recipes without these two are read as well), `## Ingredients` with lines `- name | amount | note | main`, and `## Steps` with lines `1. title | text`. `###` starts a section. The note and `main` are optional.
* **Amounts:** the amount field takes a number or range with one of the units `g`, `kg`, `ml`, `l`, `pcs`, `cloves`, `tsp`, `tbsp` or none, or else words. In notes and steps, only amounts in `{ }` scale, whatever `AmountRecognizer` would decide. They are written as in the conversation (`{2 łyżki}`).
* **Tags:** a list with commas of `BuiltInTag` keys, such as `tags: dinner, slow_cooked`. The skill explains when to use each, and `SkillExamplesTest` compares its list with the app's.
  * Versions up to 2.2.0 read `description:` and `tags:` as unclear steps, so the skill is uploaded only after updating the app.
  * Other tags are compared with the user's own and with the names of built-in ones, ignoring case and diacritics. What is still unknown is offered in the preview as a new tag of the user's own, chosen unless they leave it out, and is added only when the recipe is saved.
* **Language:** the markers, the tag keys and the units in the amount field are never translated. Everything else is in the language of the conversation.
* **Reading:** tolerant of small deviations. List marks, `#` and the code block can be missing. What can't be read is kept as text and pointed out, never dropped, except for the chat before the title or outside the code block, and nothing is saved before the user has seen it in the editor.
* **Problems:** the reader returns all of them at once (`ImportedRecipe.problems`), with line numbers. The app shows them above a preview and copies them as a message in the app's language. The skill corrects them and writes the whole recipe again.
* **Sharing:** KitchenLab is in Android's share menu for plain text, which goes the same way as pasted text. `ShareActivity` passes it to the only `MainActivity`, so the app never runs as a second copy inside another app's task.

* **Changing a saved recipe** (Phase 19): `RecipeChangePrompt` gives the user a prompt to paste in Gemini, with the recipe written by `RecipeTextWriter` in the same format and short rules, so it works without the skill. Gemini talks about the change first and writes the whole recipe when the user says so. The answer comes back the usual way, but the preview shows what changed and saving updates the same recipe. Its copies already planned or archived don't change. The user's own tags aren't in the prompt and stay on the recipe, and so do all tags and the description if the answer leaves them out.
  * **Comparing:** ingredients are matched by name, first within the same section, so a renamed one counts as removed and added. Steps are matched by title, or by having at least half of their words in common. A changed order or section is only mentioned, not marked.
* **Writing:** the reader must give back what the writer wrote. Only line breaks in a text and the characters `|` and `{ }` are replaced, and amounts are rounded as in the editor.

### 5.7 Home (`:feature:home`)

The first tab of the bottom bar, where the app opens. It shows only what is active in both sections, never templates.

* **Contract:** each section implements `HomeItemSource` (`:core:ui`), and Home shows whatever they give it as `HomeItemUi`: a title, a time, optional steps, shopping progress, look and route. Home therefore depends on neither doughs nor recipes, and a new dough category needs no change there. Bakes get their steps from `DoughPlanner.readConfig`, recipes have none.
* **Now:** what has started, by when its next step begins, with the current step and the next one. The bake with the running timer is first and shows the timer.
* **Coming up:** what starts later, grouped by the day it **starts**, since that is when there is something to do: a dough baked on Saturday can start on Friday. A recipe starts at its planned time.
* **How did it turn out?** What should have been ready at least an hour ago but wasn't finished in the app. Until then it stays under *Now*.
* **What can't be read** is listed by its time, without steps, and can't be opened if its planner is no longer in the app.
* **Shopping list:** one for everything that isn't over yet, opened from a card that says how many things are left to buy. It is grouped by bake and recipe, in the planned size, and shows what wasn't ticked when it was opened. Ticking ticks it in the bake or recipe itself. Ticked ones stay on the list until it is closed, so that a mistake can be undone. The same ingredient of two dishes stays two rows, because names are free text and units differ. All that is still to buy can be shared at once, as in 5.2 C. What the user always has at home (5.2 C) is in a folded part below, and can be marked and put back there for bakes and recipes alike. The list stays open to them for that even when nothing is left to buy. A recipe still shows such ingredients, but doesn't count or share them.
* **Opening:** an item opens on top of Home, so back returns there. The same bake or recipe can then be open in its own section too. Each copy has a state of its own, and finishing or deleting it in one place closes it in the other.
* **Updates of the app** are offered here.

### 5.8 Cooking Mode (`:feature:recipes`, Phase 20)

* **Steps:** `Cook` on a planned recipe shows one step per page in large text, in the planned size, and keeps the screen on. The current step is saved with the planned recipe, so `Cook` goes on from it, also after the app was closed. The last step has `Finish` in place of `Next`, which asks for the result like the planned recipe does and then closes both screens. All ingredients are in a sheet, not matched to steps. Neither templates nor archived recipes have it.
* **Times:** `DurationRecognizer` finds them in the steps' texts when they are shown. They are never saved and never scale. It reads English and Polish: numbers with hours, minutes or seconds (`20 min`, `1,5 godziny`, `20-minute`), several units together (`1 h 30 min`, `1h30`), ranges (`20–25 min`, `45 min do 1 godziny`) and common words (`pół godziny`, `an hour and a half`). Numbers written as words, such as `two hours`, days and anything over a week aren't found.
* **Timers:** a time in a step starts a timer named after it, a range with its shorter end. The user can also set a time of their own. Several run at once next to the dough timer (5.4), and cooking mode shows all of them, also those of another recipe. Each rings until it is stopped or gets another minute, also on a locked phone, and survives a restart of the app or phone. One that ended more than an hour before a restart is dropped. Finishing or deleting the planned recipe stops its timers.
* **Ringing:** `KitchenTimers` in `:core:model` is the logic, behind the `KitchenTimerTracker` interface. On Android an exact alarm wakes the app, which starts a foreground service of the type `systemExempted`, open to apps with exact alarms. It plays the user's alarm sound at the alarm volume and vibrates. Each running timer is a Live Update that counts down and says when it ends (*"Until 19:35"*), without `MetricStyle`, whose numbers a watch leaves out. The first timer starts before Android asks about notifications, so it is shown as soon as they are allowed. Each ringing one is a notification with `Stop` and `+1 min`. Tapping either opens cooking mode in the Recipes section, on top of what is open there. Without permission for notifications the timers still ring, but can be stopped only in the app.

### 5.9 Photos (Phase 21)

* **Whose:** a finished bake or planned recipe can have several photos, taken with the phone's camera app or chosen from its gallery. They are added while finishing it, or later from the archive. The app needs no permission for either. A recipe or saved plan can have photos of its own too, also before it was ever made (`PhotoOwner.Recipe`, `PhotoOwner.Plan`). They are added on its screen or from its gallery, and what is copied from it doesn't take them along.
* **Main photo:** the first one of an item, unless the user picks another. The archive shows it.
* **Picture:** a recipe or dough plan shows one photo from the times it was made, and so do the planned recipes and bakes copied from it. It is the one the user picked (`Recipe photo` or `Plan photo` in the archive), or else the main photo of the newest finished item that has any, or else the first one of the recipe or plan itself. A bake that doesn't know its plan can't give it a picture. Deleting a picked photo leaves the choice to the app again. Without photos, the icons stay. It shows on their screens, in the lists of both sections, on Home and on its shopping list. In the archive, an item shows only its own photos.
* **Gallery:** the photo on top of a recipe or plan, and of what was copied from it and isn't finished, opens the photos of every finished time (`PhotoRepository.observeGallery`), the latest first and each time with its main photo first, and then the photos of the recipe or plan itself, which can be deleted there. Another one can become the picture there. It also works after the recipe or plan was deleted, without its own photos, which are in the trash with it. Something in the archive opens only its own photos, which can be deleted there.
* **Crop:** each photo has one crop, a `PhotoCrop` with the edges of a frame as fractions of the photo after it was turned, and the quarter turns. It counts everywhere, and headers and icons fill their place from the middle of it. The file always keeps the whole photo and isn't sent again, so a crop can be changed or undone at any time. It is in `PhotoEntity.cropJson` and in the photo's document, so it comes back from the server and the trash. In a sheet it belongs to the draft and is saved with it.
* **Older apps:** one that doesn't know photos of recipes would read them and then lose them, so only their documents have the format version 2, and it leaves them alone until it is updated. A photo of a plan uses `bakeId`, which older apps already keep, though they don't show it.
* **Adding:** `PhotoInput` in the finish, edit and `Add photo` sheets works on a `PhotoDraft`, the copies with their crops (`PhotoCopy`), which survives the trip to the camera also if Android ends the app meanwhile. The camera writes to a file in the cache through the app's `FileProvider`, and `PhotoFiles` deletes it once it is copied. Removing a photo in the sheet counts only once it is saved.
* **Showing:** Coil loads them from their files in the background, at the size they are shown in (`PhotoImage`). Full screen they are loaded in their own size, to stay sharp when zoomed. `PhotoViewer` shows them so from every place that marks its photos with `Modifier.opensPhoto`.
* **Files:** `PhotoFiles` (`:core:model`, implemented in `:core:database`) keeps a copy as a JPEG, upright, at most 2048 px on its longer side and without the original's metadata, such as the location. The original is never changed. A photo is copied as soon as it is chosen and belongs to the item only once the sheet is confirmed. `PhotoRepository.cleanUp` runs when the app is opened: it deletes files that belong to nothing and are over a day old, and forgets photos whose file is missing, as after restoring a cloud backup.
* **Backup:** the user's own server keeps them (section 5.10).

### 5.10 Backup and Sync (Phase 22)

* **Whose data:** the phone stays the source of truth and works fully offline. Features keep using the same repositories.
* **Server:** Ktor with JetBrains Exposed on one SQLite file, and a photo folder. The queries avoid anything only SQLite has, so that Postgres stays possible.
* **Documents:** each plan, bake, recipe, planned recipe, topping set, own tag, photo and ingredient marked as always at home is a JSON document that the server stores without understanding it, so new app fields need no server update. A plan's document has its shopping list, a planned recipe's its ticks, and a recipe's the ids of its tags, both built-in and own. The built-in tags themselves aren't synced, because every installation adds them with the same ids. Neither are running timers.
* **API:** send changes, get changes since a revision, upload and download a photo, check status, and for the trash list, bring back and delete for good. The status also says when the last daily copy was made. The models are in `:core:syncmodel`. Every call needs a key (`Authorization: Bearer`), except `/health`, and each key has data of its own, so the test app never touches the real app's. A photo has a fixed address and never changes.
* **Revisions:** the server gives every change a revision, and those decide the order, never the clocks of devices. A change says which device made it and which revision it was based on, so the server notices when two devices changed the same item. For now the sender's version wins, and the other stays in the history.
* **Formats:** a document has a format version. An app too old for it leaves it alone and doesn't overwrite it.
* **When it syncs:** `SyncManager` syncs each time the app opens and has WorkManager do it 5 seconds after the last change, or once there is a network, also if the app was closed meanwhile. A daily sync notices a server that stopped working. The address, key and result of the last sync are in the preferences file `sync`.
* **Finding changes:** the phone compares a hash of each item with that of the last sync, so no DAO has to report changes.
* **Restoring:** every sync first downloads what changed on the server, so a new phone gets everything the first time. The app downloads all of it before changing anything and saves it in one transaction, because a recipe may come before its tags, so an interrupted download changes nothing.
* **Changed on both sides:** the phone's version stays and is sent, and the server keeps the other one in its history. The same goes for an item deleted on one side and changed on the other.
* **Newer formats:** a document that this version of the app can't read is left alone, together with what belongs to it. The sync screen counts them, and each sync downloads again from the first of them, so an updated app gets them.
* **Photo files:** each sync ends with them. The app asks the server which files it has, remembers the answer in the table `sync_photo`, and copies what is missing on either side, one at a time, so an interrupted sync goes on from there. A missing file is only ever copied, never taken for a deletion, because which photos there are is decided by their documents. A photo that arrives while its place is on the screen appears there.
* **Wi-Fi:** the files wait for a network without a data limit, so also not on the hotspot of another phone, and WorkManager copies them once there is one. `Send photos now` on the sync screen copies them on any network, and goes on in the background if the app is closed.
* **Deleting:** only an explicit deletion mark deletes anything, never something that is missing. If the server is empty, new or restored from an old copy, the phone sends everything again.
* **History:** the server keeps old versions and deleted items for 90 days, with their photos.
* **Trash on the server:** lists what can still be brought back, with its last content. Photos deleted in the same request as what they belong to are part of it and come back with it. A photo deleted earlier is listed on its own and brings its item back too, because it can't be anywhere without it. Deleting for good forgets the old versions of an item and all its deleted photos, with their files, and leaves only the mark that it was deleted, for other devices. It never touches an item that isn't deleted. The daily copies still hold it until the last of them is replaced.
* **Trash in the app:** whatever the user deletes moves to the table `trash` in the same transaction, with the documents of its photos and their files, so it can come back without a server or a connection. `TrashManager` shows it together with the server's trash. Nothing stays there for more than 90 days.
* **Leaving the phone:** after a sync, a deleted item leaves the phone once the server lists it with the same content and has the files of all its photos. Missing files are sent first, under the same rule for Wi-Fi. An item and the photos deleted before it leave together. What the server never had, or has only in another version, stays on the phone. An older server has no trash, so with it nothing leaves the phone, and the app says to update it.
* **Bringing back:** from the phone if the item is there, otherwise the server makes it current again and a sync gets it. A tag comes back without its recipes, and not while another one has its name. A changed classic topping set comes back next to the one that has its id by then.
* **Deleting for good:** with a server it needs a connection. The app syncs first, because the server deletes only what it knows as deleted, and nothing leaves the phone if that fails.
* **Daily copies:** if `KITCHENLAB_BACKUP_KEY` is set, the server copies its data once a day into a folder of its own, which the user mirrors elsewhere, deletions included. The database is copied while the server runs, then compressed and encrypted, and each photo is encrypted once. A file gets its final name only after it was read back and compared. The last 7 are kept, and nothing old is deleted before a new copy is complete, nor a photo that one of them needs. An empty server makes no copies, so it can't push out good ones. The files are in the `age` format with the key as the passphrase, made with `kage`. `recover` fills an empty server from them.
* **Android's backup:** turned off, for the cloud and for moving to another phone (`data_extraction_rules.xml`). Without a server of their own, the user loses everything with the phone or when uninstalling the app.
* **Security:** the app accepts only HTTPS with a valid, publicly trusted certificate. The address and key are typed into the app and never put in the repository or the image.
* **Releases:** `server.yml` publishes the image, with every release or started by hand, as `ghcr.io/buszi/kitchenlab-server`, tagged with the app's version and `latest`.

---

### 5.11 The Watch App (Phase 26)

A quick look at timers, bakes and planned recipes on a Wear OS watch. Nothing is edited there, and only timers are controlled.

* **The phone decides, the watch draws.** The phone makes one `WatchSummary` (`:core:watch`) with finished texts in the app's language, colours for a black screen, and icons as SVG paths. The watch app knows nothing about doughs, recipes or sections, so it is installed again only when the watch itself learns something new.
* **What it has:** sections (`Timers`, `In progress` and `Planned`) and items with a title, a line below it, more detail, steps with their times, an optional countdown, a link and buttons.
* **Time** is part of the summary, so the watch goes on without the phone. An item lists its `places`: where it is shown from when on. It moves from planned to active with its first step and disappears an hour after it should be done, as on Home. The current step and the countdown are calculated from the times.
* **Timers:** cooking timers first, then bakes with a live timer. Such a bake is in `Timers` until its last step, and then in `In progress`. A cooking timer has `+1 min` and `Stop`, a bake's timer `Stop`.
* **Sending:** `WatchSummarySource` (`:composeApp`) builds the summary from every `HomeItemSource` and both timer trackers. `WatchPublisher` (`:androidApp`) puts it into Google's Data Layer at `/kitchenlab/v1/summary` whenever it changes, and again in another language. At most 30 items are sent, because a message may have 100 KB.
* **Pressing a button** sends only its id as a request to `/kitchenlab/v1/press`. `WatchPressService` answers it, also while the app isn't running, through `WatchPressHandler`. If there is no answer within 10 seconds, the watch says that there is no connection.
* **The widget** (`wear.widget`) shows one item of the same summary: from the first section that has any, the one that ends first (`widgetContentAt`). It needs nothing of its own from the phone. It is made with Glance for Wear OS and Remote Compose, which are alpha versions, so they are kept to that package.
  * The watch counts down by itself (`remoteCountdown`). The widget is drawn again when the phone sends something, and by an alarm (`WidgetUpdates`) when a step changes, a timer ends, the last hour of a countdown begins, and at midnight. Wear OS leaves about 20 seconds between two drawings, so a second change within that time shows late.
  * It has a small and a large size. Watches that show one widget on each screen show the large one as a tile.
* **Links** are `<applicationId>://item/<id>` and `<applicationId>://cooking/<planned recipe>`. Any app can open them, so they only show a screen.
* **Its version** is sent back to the phone as a `WatchAppInfo` at `/kitchenlab/v1/app`, when the app is opened or updated and when a summary arrives. The phone's settings show it (`WatchAppProvider`), and say so if `kitchenlabWatch` was higher when the phone app was built.
* **Building it** is done on the user's computer, not in a workflow. `wearApp/build-release.sh` asks for the keystore and password, compares the key with the one of the released phone app, and signs the APK that Gradle leaves unsigned.
* **Both apps need the same id and signing key.** The released watch app talks only to the released phone app, and the test one only to the test app.
* **The contract** only grows: fields are added with a default, and never renamed, removed or given another meaning. The watch ignores what it doesn't know. `SampleV1` keeps messages of version 1 for good, and tests fail if they can't be read or if something they had is missing. If it ever has to change completely, the phone sends `v1` and `v2` side by side.

---

## 6. Data Layer (`:core:database`)

Use **AndroidX Room 3 KMP** (`androidx.room3`) with platform-native SQLite via `expect/actual`. Do **not** include `BundledSQLiteDriver` on Android.

### Entities

1. `SavedPlanEntity`
   * `id: String` (UUID)
   * `plannerId: String` (e.g., `"pizza_napoletana"`)
   * `title: String`
   * `targetBakeEpochMillis: Long?` (null for a saved plan; set for a bake, which is a copy of one)
   * `configJson: String` (serialized planner-specific input config so any future plugin persists cleanly without schema migrations)
   * `createdAtEpochMillis: Long`
   * `updatedAtEpochMillis: Long`
   * `toppingsJson: String` (one `ToppingSet` for each ball or pan; an empty list means the classic one)
   * `sourcePlanId: String?` (the plan a bake was copied from; no foreign key, because the bake outlives it; null for a saved plan and for bakes started before version 4)
   * `finishedAtEpochMillis: Long?` (null until a bake is finished; after that it is only kept for the archive)
   * `rating: Int?` (1 to 5) and `note: String` (how a bake turned out; empty if there is no note)
   * `stepChangesJson: String` (since version 11; the minutes each step of a bake is longer or shorter, by its key; empty if there are none)
2. `PlanIngredientEntity` (the shopping list)
   * `id: String`
   * `planId: String` (FK -> `SavedPlanEntity.id`, `ON DELETE CASCADE`)
   * `name: String`
   * `customLabel: String?`
   * `amountGrams: Double`
   * `bakersPercentage: Double?`
   * `role: String` (`IngredientRole.name`: `TOPPING` if it follows from the toppings, `OTHER` if added by hand)
   * `isChecked: Boolean`
   * `sortOrder: Int`
3. `ToppingSetEntity` (sets made by the user, and classics they changed under the original id)
   * `id: String`
   * `category: String` (`PlannerCategory.name`)
   * `name: String`
   * `toppingsJson: String`
4. `RecipeEntity` (a recipe written by the user)
   * `id: String` (UUID)
   * `title: String` (the same as in `contentJson`, and still shown if that can't be read)
   * `contentJson: String` (the whole `Recipe` from `:core:recipe`, never scaled)
   * `createdAtEpochMillis: Long`
   * `updatedAtEpochMillis: Long`
5. `PlannedRecipeEntity` (a copy of a recipe planned for a date)
   * `id: String` (UUID)
   * `recipeId: String` (where it was copied from; no foreign key, because the copy outlives it)
   * `title: String`
   * `contentJson: String` (the whole `Recipe`, never scaled)
   * `sizeJson: String` (the `ChosenSize` to scale it to)
   * `plannedForEpochMillis: Long`
   * `createdAtEpochMillis: Long`
   * `finishedAtEpochMillis: Long?` (null while it is planned; after that it is only kept for the archive)
   * `rating: Int?` and `note: String` (as in `SavedPlanEntity`)
   * `cookingStep: Int` (index of the step last shown while cooking, counted through all sections; 0 at first, added in version 5)
6. `PlannedRecipeCheckEntity` (one row for each ingredient ticked off)
   * `plannedRecipeId: String` (FK -> `PlannedRecipeEntity.id`, `ON DELETE CASCADE`)
   * `ingredientId: String`
7. `TagEntity` (a tag that recipes can have)
   * `id: String` (UUID, or the key of a built-in tag)
   * `builtInKey: String?` (`BuiltInTag.key`; null for a tag added by the user)
   * `name: String?` (as typed by the user; null for a built-in tag, whose name is localized)
   * `tagGroup: String?` (`TagGroup.name`; null for a tag added by the user)
   * `createdAtEpochMillis: Long` (0 for a built-in tag)
8. `RecipeTagEntity` (one row for each tag of a recipe)
   * `recipeId: String` (FK -> `RecipeEntity.id`, `ON DELETE CASCADE`)
   * `tagId: String` (FK -> `TagEntity.id`, `ON DELETE CASCADE`)
9. `PhotoEntity` (a photo of a finished bake or recipe, or of a recipe or plan itself, added in version 6)
   * `id: String` (UUID, also the name of its file)
   * `bakeId: String?` (FK -> `SavedPlanEntity.id`, of a bake or a saved plan), `plannedRecipeId: String?` (FK -> `PlannedRecipeEntity.id`) or `recipeId: String?` (FK -> `RecipeEntity.id`, added in version 13), all `ON DELETE CASCADE`, and the other two are null
   * `sortOrder: Int`
   * `cropJson: String?` (a `PhotoCrop`, null to show all of the photo; added in version 12)
   * `isMain: Boolean` (picked as the main photo of its item; at most one of them)
   * `isPicture: Boolean` (picked as the picture of the recipe or plan; at most one of its own photos and those of all times it was made)

10. `SyncStateEntity` (what the server has of one item, added in version 7)
   * `kind: String` (`SyncKind.key`) and `itemId: String`
   * `parentId: String?` (what a photo belongs to)
   * `hash: String` (of the content last synced) and `revision: Long`
11. `SyncServerEntity` (at most one row, the server the above is about, added in version 7)
   * `deviceId: String` (of this phone, made up once)
   * `instanceId: String?` (null before the first sync)
   * `latestRevision: Long` and `pulledRevision: Long` (up to which changes were downloaded)

12. `TrashEntity` (an item the user deleted, added in version 9)
   * `kind: String` (`SyncKind.key`) and `itemId: String`
   * `parentId: String?` (what a photo belongs to)
   * `content: String` (its document, as in section 5.10)
   * `deletedAtEpochMillis: Long`
   * `isWithParent: Boolean` (a photo deleted together with what it belongs to, so not an item of its own)
13. `PantryItemEntity` (an ingredient marked as always at home, added in version 10)
   * `id: String` (UUID)
   * `nameKey: String` (localization key, or the name typed by the user) and `name: String` (as it was shown when it was marked)
   * `isAtHome: Boolean` (false once it is put back. The row stays, so that putting back isn't a deletion, which would need the trash)

Built-in tags that are missing are added whenever the database is opened. Planned recipes have no tags.

The archive is sorted by the planned time, or by the time of finishing if that was earlier, the latest first.

### Room KMP Implementation Rules (`expect/actual` Builder)

* Annotate `AppDatabase` with `@ConstructedBy(AppDatabaseConstructor::class)` in `commonMain`.
* Declare `expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase>` in `commonMain`.
* Define `DatabaseBuilderFactory` via `expect/actual` so each platform supplies its own native SQLite driver:

```kotlin
// :core:database — commonMain
expect class DatabaseBuilderFactory {
    fun create(): RoomDatabase.Builder<AppDatabase>
}

fun buildAppDatabase(factory: DatabaseBuilderFactory): AppDatabase =
    factory.create()
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

// :core:database — androidMain (uses androidx.sqlite:sqlite-framework)
actual class DatabaseBuilderFactory(private val context: Context) {
    actual fun create(): RoomDatabase.Builder<AppDatabase> {
        val appContext = context.applicationContext
        val dbFile = appContext.getDatabasePath("kitchenlab.db")
        return Room.databaseBuilder<AppDatabase>(
            context = appContext,
            name = dbFile.absolutePath,
        ).setDriver(AndroidSQLiteDriver())
    }
}
```

* Future targets plug into the same contract: `iosMain` uses `NativeSQLiteDriver()`, and `jvmMain` (if added) can use `BundledSQLiteDriver()` strictly within `jvmMain`.
* Export Room schemas (`room3 { schemaDirectory("$projectDir/schemas") }`) for verifiable migrations.

---

## 7. Localization (`en` & `pl`) via Compose Multiplatform Resources

* Use `compose.components.resources` (`org.jetbrains.compose.components:components-resources`).
* Enable `publicResClass = true` with distinct `packageOfResClass` per module (e.g., `io.buszi.kitchenlab.core.ui.resources`, `io.buszi.kitchenlab.feature.pizza.resources`) so feature plugins own their own translations and remain self-contained.
* **Required resource directories in every UI/feature module:**
  * `src/commonMain/composeResources/values/strings.xml` (English — default fallback)
  * `src/commonMain/composeResources/values-pl/strings.xml` (Polish — natural culinary Polish terminology, e.g., *hydracja*, *biga*, *drożdże świeże*, *kulki ciasta*, *blacha / teglia*, *fermentacja w chłodzie*)
* Use proper Polish plurals (`values-pl/plurals.xml` supporting `one`, `few`, `many`, `other`) for counts like *"1 kulka / 2 kulki / 5 kulek"*.
* Domain math returns structured keys or `StringResource` references; formatted units (`g`, `kg`, `%`, `°C`, `cm`) are formatted via locale-aware helpers.

---

## 8. AI Integrations & Android 17 Platform Capabilities

### 8.1 Shared AI Facade (`:core:ai`)

Create pure KMP use cases in `:core:ai` (`commonMain`) that accept primitive/serializable parameters and return structured domain DTOs. This exact layer will be invoked by:

1. **Android AppFunctions** now (`:androidApp`).
2. **In-app assistant**, through those AppFunctions.
3. **Ktor MCP Server** in the future.

Invalid input throws `IllegalArgumentException` with a message that says what to fix; a missing plan or ingredient throws `NoSuchElementException`. Plans and ingredients are found by part of their name, ignoring case and Polish diacritics, and a name that fits several different ones is refused.

### 8.2 Android AppFunctions (`:androidApp`, API 37)

The tools of the in-app assistant (8.3), built with `androidx.appfunctions`. They are closed to other apps (`ACCESS_LEVEL_SELF`), because Gemini on Android can use them only from apps in Google's preview program:

* Dependencies: `androidx.appfunctions:appfunctions` (includes the former `appfunctions-service`), `ksp(androidx.appfunctions:appfunctions-compiler)`.
* No `@RequiresApi` guards needed (`minSdk = 37`).
* `BaseKitchenLabAppFunctionService` holds the functions; KSP generates `KitchenLabAppFunctionService` and the metadata XML from it. `res/xml/app_metadata.xml` tells agents how the functions fit together. Leverage Android 17 elicitation and dynamic registration where supported.
* **KDoc is a compiled API contract:** Every exposed function and parameter MUST have clear, unambiguous KDoc describing units (grams, %, cm, hours), valid ranges, and examples so Gemini calls them accurately.
* **Threading & Error Rules:**
  * All AppFunction methods MUST be `suspend` and switch to `Dispatchers.Default` / `Dispatchers.IO` immediately (Binder dispatches on Main).
  * Never leak raw exceptions across Binder; map validation/lookup failures to `AppFunctionInvalidArgumentException` or `AppFunctionElementNotFoundException`.
* **Testing:** `adb` can list the functions, but Android refuses to run them from outside the app. Test them through the use cases in `:core:ai` and the in-app assistant.

#### MVP AppFunctions Surface

1. `listPlanners(query: String?): List<AppFunctionPlannerSummary>`
   * Lists or searches available culinary planners (Napoletana, Teglia, etc.).
2. `calculatePizzaDough(dough: AppFunctionDoughRequest): AppFunctionDoughCalculation`
   * The request holds the style, balls or pans, hydration, preferment mode, biga flour share and fermentation hours. Only the style is required.
   * Runs `:core:pizza` without opening the UI; answers hands-free kitchen queries like *"Calculate 4 Neapolitan balls at 68% hydration"*.
3. `createAndSavePizzaPlan(title: String, dough: AppFunctionDoughRequest): AppFunctionSavedPlan`
   * Calculates dough + default toppings and persists a new `SavedPlanEntity` + `PlanIngredientEntity` list in Room.
4. `getSavedPlanChecklist(planTitleOrId: String): AppFunctionChecklist`
   * Returns the shopping list of a saved plan, with what is already bought or prepared.
5. `updateIngredientChecked(planId: String, ingredientName: String, checked: Boolean): AppFunctionChecklist`
   * Marks an ingredient bought/prepped.
6. `getSavedPlan(planTitleOrId: String): AppFunctionPlan`
   * Returns a saved plan's dough amounts and timeline, with dates while the plan is being baked. A pasta plan also has its semolina and eggs, and no hydration, and a bread plan its spelt flour, seeds and the dough for each loaf.

Bread and pasta plans can be read and ticked, but the functions create only pizza and focaccia plans.

### 8.3 In-App Assistant

* `interface CulinaryAssistant` in `:core:ai` (`commonMain`) answers questions about the open plan. Problems are replies (`AssistantProblem`), never exceptions, and every change goes through a `confirm` callback, which the chat shows as a card.
* `GeminiNanoAssistant` in `:androidApp` implements it on the phone with Gemini Nano 4 and the ML Kit GenAI Agent API (`com.google.mlkit:genai-agent`, an alpha). Every question is sent with the open plan written out by `DescribeSavedPlanUseCase` (amounts, ticks, steps, the result of the last bake and the time now), because the model can't be relied on to look it up. A pasta plan is written out with its eggs in pieces, the dough for each dish of a lasagna and the words for cooking, and without yeast or hydration. A bread plan has both flours and their sum, the seeds and the dough for each loaf. For other amounts of bread or pasta, the assistant sends the user to the calculator. Its tools are three of the app's own AppFunctions: calculating another dough, saving a plan and ticking an ingredient.
* `PlanTool` wraps each function: it fills in the open plan's ID, asks the user before saving a plan or ticking an ingredient, and gives errors back to the model.
* There is one conversation per plan. It is forgotten when the user leaves the plan, and only the latest questions are kept.
* On phones without AICore the assistant button is hidden. Pixel 10 phones need Developer options > AICore Settings > Enable AICore Developer Preview.
* The model works only while the app is open, and Android limits its use per app.

### 8.4 Checking Recipes for Tags

* `interface TagJudge` in `:core:ai` says how likely a tag fits a recipe. `GeminiNanoTagJudge` in `:androidApp` implements it on the phone with ML Kit's Decisions API (`com.google.mlkit:genai-decision`, an alpha). It asks `Does the tag "Zupa" fit this recipe?` with the whole recipe as text. Both were chosen by trying them with real recipes, as were the limits in `TagLikelihood`.
* `CheckRecipesForTagUseCase` checks all recipes for one tag and reports its progress. `SuggestTagsUseCase` checks one recipe for several tags, in the editor after pasting or when a saved recipe is opened. The user's own come first and count from 50%, since nothing is ticked there. Built-in ones count from 80%, because there are many and the AI is often wrong below that. All of them take up to 20 seconds, so it reports each suggestion as soon as it is found.
* From 80% a recipe fits and is ticked, and from 50% it may fit and is only listed first. Recipes that already have the tag stay ticked whatever the AI says.
* **Without AI**, or for a recipe it can't judge, a tag fits if the title or an ingredient contains its name. The screen says so (`TagCheckMethod`).
* The check runs only while the app is open, waits while it is in the background, and stops when the user cancels it or leaves. If Android ended the app in the meantime, it starts again.

### 8.5 Android 17 (API 37) Platform Notes

* **Live Updates:** Implement `AndroidFermentationSessionTracker` in `:androidApp` using Live Updates so active fermentation countdowns stay visible hands-free on the lock screen and AOD.
* **Distribution & In-App Updates:** A manually started GitHub Actions workflow builds a signed APK and publishes it as a GitHub release. `AppUpdater` (`:core:model`) is implemented by `GitHubAppUpdater` in `:androidApp`: it compares the latest release with the installed `versionCode`, downloads the APK with `DownloadManager` and opens it in the system's installer, which asks for the permission, checks the signature and installs it.
* **Multitasking Readiness (App Bubbles & Handoff):** Keep Compose UI responsive to compact/resizable window bounds and preserve active plan state cleanly in Navigation/Room so the app works smoothly in floating App Bubbles and supports future Handoff ("Continue On").
* **Future Ktor Self-Hosted Server Networking (API 37 Requirements):**
  * **Local Network Access:** Connecting to a LAN-hosted Ktor server requires declaring and requesting `ACCESS_LOCAL_NETWORK` (under `NEARBY_DEVICES`) on API 37.
  * **Certificate Transparency:** Enforced by default on API 37. Publicly trusted certs (e.g., Let's Encrypt / Cloudflare behind reverse proxy) work out of the box; if using a private/self-signed CA on LAN, configure an explicit `network_security_config.xml` exception.

---

## 9. Agent Implementation Guidelines & Delivery Phases

### Non-Negotiable Rules for Coding Agents

1. **Verify `commonMain` Purity:** Never import `android.*`, `java.time.*`, or `java.util.UUID` in `commonMain`. Use `kotlin.uuid.Uuid` (or KMP UUID helper) and `kotlinx.datetime`.
2. **Unit Test Math First:** All `:core:math` and `:core:<category>` formulas (baker's %, biga flour-water subtraction, Teglia pan area, yeast estimation) MUST have deterministic unit tests in `commonTest` before wiring UI.
3. **Stateful vs. Stateless Compose:** Separate `*Screen` (injects Koin ViewModel, collects `StateFlow`) from `*Content` (pure stateless composable taking `UiState` + event lambdas) for easy previews and testing.
4. **No Hardcoded Strings:** Every visible label, error, unit suffix, and search tag goes into both `values/strings.xml` (EN) and `values-pl/strings.xml` (PL).
5. **Preserve Plugin Decoupling:** Before adding code to `:feature:dough` or `:core:*`, ask: *"Will this need editing when `:feature:sourdough` is added?"* If yes, abstract it behind `PlannerDescriptor` or `:core:model`.

### Recommended Execution Phases

* **Phase 1 — Project Scaffold & Core Contracts:** Gradle multi-module setup (`minSdk = 37`, `compileSdk = 37`, `targetSdk = 37`), `libs.versions.toml`, KMP/CMP Android target config, KSP + Koin Annotations (`KOIN_CONFIG_CHECK = true`) bootstrap, `:core:model`, `:core:ui` theme.
* **Phase 2 — Pure Math Engine & Tests (`:core:math`, `:core:pizza`):** Napoletana, Teglia alla Romana, biga, yeast estimation, prep timeline generator + full `commonTest` suite.
* **Phase 3 — Persistence (`:core:database`):** Room KMP entities, DAOs, `expect/actual` `DatabaseBuilderFactory` using `AndroidSQLiteDriver` (`androidx.sqlite:sqlite-framework`), repositories + DB tests.
* **Phase 4 — Features & Localization (`:feature:dough`, `:feature:pizza`):** Catalog + global search, Napoletana & Teglia calculators, topping/ingredient checklist, complete EN + PL Compose Resources.
* **Phase 5 — Android 17 Platform & AI Integrations (`:core:ai` + `:androidApp`):** Shared AI use-case facade, Live Updates fermentation timer controller, Jetpack AppFunctions service with KDoc schemas + `adb` verification steps, and optional in-app Gemini assistant hook.
