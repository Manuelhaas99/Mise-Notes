package com.example.misenotes.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.misenotes.data.local.dao.RecipeDao
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step
import com.example.misenotes.data.local.relation.RecipeSummary
import com.example.misenotes.data.local.relation.RecipeWithVersions
import com.example.misenotes.data.repository.RecipeRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewRecipeViewModelTest {

  private val recipes = mutableListOf<Recipe>()
  private val versions = mutableListOf<RecipeVersion>()
  private val ingredientCalls = mutableListOf<List<Ingredient>>()
  private val stepCalls = mutableListOf<List<Step>>()
  // When set, insertRecipe suspends until it completes, so a save stays in flight.
  private var insertGate: CompletableDeferred<Unit>? = null

  // Inherits the real createRecipeWithOriginal body and records what it inserts.
  private val fakeDao = object : RecipeDao() {
    override suspend fun insertRecipe(recipe: Recipe): Long {
      insertGate?.await()
      recipes += recipe
      return 1
    }
    override suspend fun insertVersion(recipeVersion: RecipeVersion): Long {
      versions += recipeVersion
      return 10
    }
    override suspend fun insertIngredients(ingredients: List<Ingredient>) {
      ingredientCalls += ingredients
    }
    override suspend fun insertSteps(steps: List<Step>) {
      stepCalls += steps
    }
    override suspend fun updateRecipe(recipe: Recipe) = error("not used")
    override suspend fun deleteRecipe(recipe: Recipe) = error("not used")
    override fun observeRecipeSummaries(): Flow<List<RecipeSummary>> = error("not used")
    override fun observeRecipeWithVersions(id: Long): Flow<RecipeWithVersions?> = error("not used")
  }

  @Before
  fun setUp() {
    Dispatchers.setMain(UnconfinedTestDispatcher())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun newViewModel(handle: SavedStateHandle = SavedStateHandle()) =
    NewRecipeViewModel(handle, RecipeRepository(fakeDao))

  // Adds an item as the screen does: one editor at a time, closed with something typed so the item is kept.
  private fun NewRecipeViewModel.newStep(fill: (Long) -> Unit = { onStepTextChange(it, "Step $it") }): Long =
    addStep()!!.also { fill(it); closeEditor() }

  private fun NewRecipeViewModel.newIngredient(fill: (Long) -> Unit = { onIngredientNameChange(it, "Item $it") }): Long =
    addIngredient()!!.also { fill(it); closeEditor() }

  @Test
  fun addWhileAnEditorIsOpen_addsNothing() {
    val vm = newViewModel()
    val first = vm.addIngredient()!!

    assertNull(vm.addIngredient())
    assertNull(vm.addStep())

    assertEquals(listOf(first), vm.form.ingredients.map { it.key })
    assertTrue(vm.form.steps.isEmpty())
    assertEquals(EditTarget(EditTarget.Kind.INGREDIENT, first), vm.form.editing)
    vm.closeEditor()
    assertEquals(0L, vm.addStep())
  }

  @Test
  fun addStep_givesDistinctGrowingKeys_removeStepKeepsOrder() {
    val vm = newViewModel()

    val keys = List(3) { vm.newStep() }
    vm.removeStep(keys[1])

    assertEquals(listOf(0L, 1L, 2L), keys)
    assertEquals(listOf(keys[0], keys[2]), vm.form.steps.map { it.key })
  }

  @Test
  fun moveStep_swapsNeighbours_andDoesNothingAtTheEdges() {
    val vm = newViewModel()
    val (a, b, c) = List(3) { vm.newStep() }

    assertEquals(0, vm.moveStepUp(b))
    assertEquals(listOf(b, a, c), vm.form.steps.map { it.key })

    assertNull(vm.moveStepUp(b))
    assertNull(vm.moveStepDown(c))
    assertNull(vm.moveStepUp(99))
    assertEquals(listOf(b, a, c), vm.form.steps.map { it.key })

    assertEquals(2, vm.moveStepDown(a))
    assertEquals(listOf(b, c, a), vm.form.steps.map { it.key })
  }

  @Test
  fun removeThenRestore_putsTheStepBackInPlaceWithItsKey() {
    val vm = newViewModel()
    val (a, b, c) = List(3) { vm.newStep() }
    vm.onStepTextChange(b, "Stir")

    val removed = vm.removeStep(b)!!
    vm.restoreStep(removed)
    vm.restoreStep(removed)

    assertEquals(RemovedStep(index = 1, field = StepField(key = b, text = "Stir")), removed)
    assertEquals(listOf(a, b, c), vm.form.steps.map { it.key })
    assertEquals("Stir", vm.form.steps[1].text)
    assertNull(vm.removeStep(99))
  }

  @Test
  fun restoreStep_afterTheListShrank_appendsAtTheEnd() {
    val vm = newViewModel()
    val (a, b, c) = List(3) { vm.newStep() }

    val removed = vm.removeStep(c)!!
    vm.removeStep(b)
    vm.restoreStep(removed)

    assertEquals(listOf(a, c), vm.form.steps.map { it.key })
  }

  @Test
  fun save_writesVersionAndNonBlankStepsInFormOrder() = runTest {
    val vm = newViewModel()
    val saved = mutableListOf<Unit>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.saved.collect { saved += it } }
    vm.onTitleChange(" Soup ")
    vm.onPrepTimeChange("10")
    vm.onCookingTimeChange("25")
    vm.newStep { vm.onStepTextChange(it, " Chop ") }
    vm.newStep { vm.onStepDurationChange(it, "3") }
    val b = vm.newStep {
      vm.onStepTextChange(it, "Boil")
      vm.onStepDurationChange(it, "8")
    }
    vm.moveStepUp(b)
    vm.moveStepUp(b)

    vm.save()

    assertEquals(listOf("Soup"), recipes.map { it.title })
    val version = versions.single()
    assertTrue(version.isOriginal)
    assertEquals(1L, version.recipeId)
    assertEquals(10, version.prepTimeMin)
    assertEquals(25, version.cookingTimeMin)
    assertEquals(listOf(emptyList<Ingredient>()), ingredientCalls)
    assertEquals(
      listOf(
        Step(versionId = 10, position = 0, text = "Boil", durationMin = 8),
        Step(versionId = 10, position = 1, text = "Chop"),
      ),
      stepCalls.single(),
    )
    assertEquals(1, saved.size)
  }

  @Test
  fun doubleSave_insertsOnce() = runTest {
    val vm = newViewModel()
    vm.onTitleChange("Soup")
    val gate = CompletableDeferred<Unit>()
    insertGate = gate

    vm.save()
    vm.save()
    gate.complete(Unit)

    assertEquals(1, recipes.size)
    assertEquals(false, vm.isSaving.value)
  }

  @Test
  fun saveAgainAfterSuccess_insertsOnce() {
    val vm = newViewModel()
    vm.onTitleChange("Soup")

    vm.save()
    vm.save()

    assertEquals(1, recipes.size)
    assertEquals(false, vm.isSaving.value)
  }

  @Test
  fun save_withInvalidForm_insertsNothing() {
    val vm = newViewModel()
    vm.onTitleChange("Soup")
    vm.onCookingTimeChange("2000")

    vm.save()

    assertTrue(recipes.isEmpty())
    assertEquals(false, vm.isSaving.value)
  }

  @Test
  fun newViewModel_restoresFormFromSavedState() {
    val handle = SavedStateHandle()
    val vm = newViewModel(handle)
    vm.onTitleChange("Soup")
    vm.onServingsChange("6")
    vm.onPrepTimeChange("5")
    vm.newStep {
      vm.onStepTextChange(it, "Boil")
      vm.onStepDurationChange(it, "12")
    }
    vm.addStep()

    val restored = newViewModel(SavedStateHandle(mapOf("new_recipe_form" to handle.get<String>("new_recipe_form"))))

    assertEquals(vm.form, restored.form)
    assertEquals(2L, restored.form.nextStepKey)
  }

  @Test
  fun corruptSavedState_startsWithEmptyForm() {
    val vm = newViewModel(SavedStateHandle(mapOf("new_recipe_form" to "{not json")))

    assertEquals(NewRecipeForm(), vm.form)
  }

  @Test
  fun restoredStepsWithHighKeys_addStepNeverReusesAKey() {
    val saved = """{"steps":[{"key":7},{"key":3}],"nextStepKey":2}"""
    val vm = newViewModel(SavedStateHandle(mapOf("new_recipe_form" to saved)))

    val key = vm.addStep()

    assertEquals(8L, key)
  }

  @Test
  fun addAndEdit_openTheEditor_unknownKeysAreIgnored() {
    val vm = newViewModel()

    val ingredient = vm.addIngredient()!!
    assertEquals(EditTarget(EditTarget.Kind.INGREDIENT, ingredient), vm.form.editing)
    vm.onIngredientNameChange(ingredient, "Salt")
    vm.closeEditor()
    val step = vm.addStep()!!
    assertEquals(EditTarget(EditTarget.Kind.STEP, step), vm.form.editing)

    vm.editIngredient(ingredient)
    vm.editIngredient(99)
    assertEquals(EditTarget(EditTarget.Kind.INGREDIENT, ingredient), vm.form.editing)
    vm.editStep(step)
    vm.editStep(99)
    assertEquals(EditTarget(EditTarget.Kind.STEP, step), vm.form.editing)
  }

  @Test
  fun closeEditor_dropsOnlyTheEditedItemWhenBlank() {
    val vm = newViewModel()
    val flour = vm.addIngredient()!!
    vm.onIngredientNameChange(flour, "Flour")
    vm.closeEditor()
    assertNull(vm.form.editing)

    vm.addIngredient()
    vm.closeEditor()
    assertEquals(listOf(flour), vm.form.ingredients.map { it.key })

    // Same key as the ingredient: only the step may go.
    val step = vm.addStep()
    assertEquals(flour, step)
    vm.closeEditor()
    assertTrue(vm.form.steps.isEmpty())
    assertEquals(listOf(flour), vm.form.ingredients.map { it.key })

    val titled = vm.addStep()!!
    vm.onStepTitleChange(titled, "Mix")
    vm.closeEditor()
    assertEquals(listOf(StepField(key = titled, title = "Mix")), vm.form.steps)
  }

  @Test
  fun removeThenRestoreIngredient_keepsPlaceAndKey() {
    val vm = newViewModel()
    val (a, b, c) = List(3) { vm.newIngredient() }
    vm.onIngredientNameChange(b, "Milk")
    vm.editIngredient(b)

    val removed = vm.removeIngredient(b)!!

    assertNull(vm.form.editing)
    assertEquals(listOf(a, c), vm.form.ingredients.map { it.key })
    vm.restoreIngredient(removed)
    vm.restoreIngredient(removed)
    assertEquals(listOf(a, b, c), vm.form.ingredients.map { it.key })
    assertEquals("Milk", vm.form.ingredients[1].name)
    assertNull(vm.removeIngredient(99))
  }

  @Test
  fun removeItem_closesOnlyItsOwnEditor() {
    val vm = newViewModel()
    val ingredient = vm.newIngredient()
    val step = vm.addStep()!!

    vm.removeIngredient(ingredient)
    assertEquals(EditTarget(EditTarget.Kind.STEP, step), vm.form.editing)

    vm.removeStep(step)
    assertNull(vm.form.editing)
  }

  @Test
  fun moveIngredient_movesAndReturnsNullAtTheEdges() {
    val vm = newViewModel()
    val (a, b, c) = List(3) { vm.newIngredient() }

    assertEquals(1, vm.moveIngredient(a, 1))
    assertEquals(listOf(b, a, c), vm.form.ingredients.map { it.key })
    assertEquals(1, vm.moveIngredient(c, -1))
    assertEquals(listOf(b, c, a), vm.form.ingredients.map { it.key })

    assertNull(vm.moveIngredient(b, -1))
    assertNull(vm.moveIngredient(a, 1))
    assertNull(vm.moveIngredient(99, 1))
    assertEquals(listOf(b, c, a), vm.form.ingredients.map { it.key })
  }

  @Test
  fun save_writesDescriptionIngredientsAndStepTitles() {
    val vm = newViewModel()
    vm.onTitleChange("Bread")
    vm.onDescriptionChange(" Crusty ")
    vm.newIngredient {
      vm.onIngredientNameChange(it, "Salt")
      vm.onIngredientUnitChange(it, MeasurementUnit.TO_TASTE)
    }
    val flour = vm.newIngredient {
      vm.onIngredientNameChange(it, " Flour ")
      vm.onIngredientQuantityChange(it, "1 1/2")
      vm.onIngredientUnitChange(it, MeasurementUnit.CUP)
      vm.onIngredientPreparationChange(it, " sifted ")
    }
    vm.moveIngredient(flour, -1)
    vm.newStep { vm.onStepTitleChange(it, " Mix ") }

    vm.save()

    assertEquals("Crusty", versions.single().description)
    assertEquals(
      listOf(
        Ingredient(
          versionId = 10, name = "Flour", quantity = 1.5, unit = MeasurementUnit.CUP, preparation = "sifted", position = 0
        ),
        Ingredient(versionId = 10, name = "Salt", quantity = 0.0, unit = MeasurementUnit.TO_TASTE, position = 1),
      ),
      ingredientCalls.single(),
    )
    assertEquals(listOf(Step(versionId = 10, position = 0, title = "Mix", text = "")), stepCalls.single())
  }

  @Test
  fun versionMode_keepsBothTextsApart_andSavesNothing() {
    val vm = newViewModel()
    vm.onTitleChange("Soup")
    vm.onModeChange(FormMode.VERSION)
    vm.onVersionNameChange("Dairy-free")
    vm.onVersionDescriptionChange("Oat drink")

    vm.save()

    assertTrue(recipes.isEmpty())
    assertEquals(false, vm.isSaving.value)
    vm.onModeChange(FormMode.NEW)
    assertEquals("Soup", vm.form.title)
    assertEquals("Dairy-free", vm.form.versionName)
  }

  @Test
  fun newViewModel_restoresModeIngredientsAndOpenEditor() {
    val handle = SavedStateHandle()
    val vm = newViewModel(handle)
    vm.onModeChange(FormMode.VERSION)
    vm.onDescriptionChange("Warm")
    val key = vm.addIngredient()!!
    vm.onIngredientNameChange(key, "Milk")
    vm.onIngredientUnitChange(key, MeasurementUnit.CUP)

    val restored = newViewModel(SavedStateHandle(mapOf("new_recipe_form" to handle.get<String>("new_recipe_form"))))

    assertEquals(vm.form, restored.form)
    assertEquals(FormMode.VERSION, restored.form.mode)
    assertEquals(EditTarget(EditTarget.Kind.INGREDIENT, key), restored.form.editing)
  }

  @Test
  fun restore_fixesIngredientKeysAndDropsAnEditorWithoutItem() {
    val saved = """{"ingredients":[{"key":5}],"nextIngredientKey":1,"editing":{"kind":"STEP","key":5}}"""
    val vm = newViewModel(SavedStateHandle(mapOf("new_recipe_form" to saved)))

    assertNull(vm.form.editing)
    assertEquals(6L, vm.addIngredient())
  }

  @Test
  fun restore_replacesUnknownEnumValuesWithTheDefault() {
    val saved = """{"title":"Soup","mode":"OLD","ingredients":[{"key":0,"name":"Milk","unit":"OLD"}]}"""
    val vm = newViewModel(SavedStateHandle(mapOf("new_recipe_form" to saved)))

    assertEquals("Soup", vm.form.title)
    assertEquals(FormMode.NEW, vm.form.mode)
    assertEquals(IngredientField(key = 0).unit, vm.form.ingredients.single().unit)
  }

  @Test
  fun restore_ignoresFieldsThatNoLongerExist() {
    val saved = """{"title":"Soup","removedField":"x","steps":[{"key":0,"text":"Boil"}],"nextStepKey":1}"""
    val vm = newViewModel(SavedStateHandle(mapOf("new_recipe_form" to saved)))

    assertEquals("Soup", vm.form.title)
    assertEquals("Boil", vm.form.steps.single().text)
  }
}
