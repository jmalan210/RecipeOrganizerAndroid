package com.example.recipeorganizer.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.OutlinedCard
import androidx.compose.ui.input.pointer.pointerInput
import com.example.recipeorganizer.data.RecipeLibrary
import com.example.recipeorganizer.data.RecipeRepository
import com.example.recipeorganizer.model.Ingredient
import com.example.recipeorganizer.model.Instruction
import com.example.recipeorganizer.model.Recipe
import com.example.recipeorganizer.model.Tag
import com.example.recipeorganizer.model.tagList
import kotlin.math.round
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt


//Handles the screen to add and edit a recipe
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AddRecipeScreen(onNavigate: (String ) -> Unit, recLib: RecipeLibrary, recRepo: RecipeRepository, recipe: Recipe? = null, onRecipeSaved: (String) -> Unit) {
    val title = remember(recipe?.id) { mutableStateOf(recipe?.title ?: "") }
    val description = remember(recipe?.id) { mutableStateOf(recipe?.description ?: "") }
    val servings = remember(recipe?.id) { mutableStateOf(recipe?.servings?.toString() ?: "") }
    val hours = remember(recipe?.id) {
        mutableStateOf(recipe?.totalTime?.let { (it / 60).toString() } ?: "")
    }
    val minutes = remember(recipe?.id) {
        mutableStateOf(recipe?.totalTime?.let { (it % 60).toString() } ?: "")
    }
    val ingredientName = remember { mutableStateOf("") }
    val ingredientQuantity = remember { mutableStateOf("") }
    val fractionList = listOf("None", "1/8", "1/4", "1/3", "3/8", "1/2", "5/8", "2/3", "3/4", "7/8")
    val ingredientFraction = remember { mutableStateOf("None") }
    val fractionDropdownExpanded = remember{mutableStateOf(false)}
    val ingredientUnit = remember { mutableStateOf<String?>(null) }
    val unitDropdownExpanded = remember { mutableStateOf(false) }
    val unitSearchText = remember { mutableStateOf("")}
    val unitList: List<String> = listOf(
        "cup",
        "Tbsp",
        "tsp",
        "fl oz",
        "pt",
        "qt",
        "gal",
        "oz",
        "lb",
        "mL",
        "g",
        "Kg",
        "mg",
        "L",
        "pinch",
        "dash",
        "None",
        "clove",
        "can",
        "box",
        "pkg"
    ).sorted()
    val ingredientList = remember(recipe?.id) {
        mutableStateListOf(
            *(recipe?.ingredients?.toTypedArray() ?: emptyArray<Ingredient>())
        )
    } //*spread operator expands array into individual arguments
    val editedIngredient = remember { mutableStateOf<Ingredient?>(null) }
    val instruction = remember { mutableStateOf("") }
    val instructionList = remember(recipe?.id) {
        mutableStateListOf(
            *(recipe?.instructions?.toTypedArray() ?: emptyArray<Instruction>())
        )
    }
    val editedInstruction = remember { mutableStateOf<Instruction?>(null) }
    val selectedTags: SnapshotStateList<Tag> =
        remember(recipe?.id) {
            mutableStateListOf(
                *(recipe?.tags?.toTypedArray() ?: emptyArray<Tag>())
            )
        }
    val errorMessage = remember { mutableStateOf("") }
    val recipeSaved = remember { mutableStateOf(false) }
    val recipeSaveFailed = remember { mutableStateOf(false) }

    //converts between fractional quantities to decimals and returns a summed whole and fractional Double value
    fun convertIngredientQuantity(quantity: String, fraction: String): Double? {
        val convertedQuantity = quantity.ifBlank{"0"}.toIntOrNull()
        val convertedFraction =
            when (fraction) {
                "None" -> 0.0
                "1/8" -> 0.125
                "1/4" -> 0.25
                "1/3" -> 1.0/3.0
                "3/8" -> 0.375
                "1/2" -> 0.5
                "5/8" -> 0.625
                "2/3" -> 2.0/3.0
                "3/4" -> 0.75
                "7/8" -> 0.875
                else -> null
            }
        return if (convertedQuantity != null && convertedQuantity >= 0 && convertedFraction != null) {
            val combinedQuantity = convertedQuantity + convertedFraction
            if (combinedQuantity > 0) {
                 combinedQuantity
            } else  null

        } else null
    }
    //adds an ingredient to ingredientList and resets field values to empty
    fun addIngredient(name: String, quantity: String, unit: String?, fraction: String) {

        val combinedQuantity = convertIngredientQuantity(quantity, fraction )
        val validUnit = unitSearchText.value.isBlank() || unitSearchText.value == unit


        if (combinedQuantity != null && name.isNotBlank() && validUnit) {
                val finalUnit = if(unitSearchText.value.isBlank()){null} else {unit}
                val ingredient = Ingredient(name, combinedQuantity, finalUnit)
                ingredientList.add(ingredient)
                ingredientName.value = ""
                ingredientQuantity.value = ""
                ingredientUnit.value = null
                ingredientFraction.value = "None"
                unitSearchText.value = ""
            }
        }


    //adds an instruction to instructionList and resets field values to empty
    fun addInstruction(step: String) {
        if (step.isNotBlank()) {
            val instructionStep = Instruction(step)
            instructionList.add(instructionStep)
            instruction.value = ""
        }
    }

    //checks various fields for validation before committing to Recipe
    fun fieldValidation(): Boolean {
        val convertedServings = servings.value.toIntOrNull()
        val convertedHours = hours.value.ifBlank { "0" }.toIntOrNull()
        val convertedMinutes = minutes.value.ifBlank { "0" }.toIntOrNull()
        if (title.value.isBlank()) {
            return false
        }
        if (convertedServings == null || convertedServings <= 0) {
            return false
        }

        if (convertedHours == null || convertedHours < 0) {
            return false
        }
        if (convertedMinutes == null || convertedMinutes !in 0..59) {
            return false
        }
        if (convertedHours == 0 && convertedMinutes == 0) {
            return false
        }
        if (ingredientList.isEmpty()) {
            return false
        }
        if (instructionList.isEmpty()) {
            return false
        }
        return true
    }


    Column {
        Button(
            onClick = {
                println("home clicked")
                onNavigate("home")
            },
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.Start)
        ) {
            Icon(imageVector = Icons.Filled.Home, contentDescription = "Back to Main Page")

        }

        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (recipe == null) {
                    "Add a New Recipe"
                } else {
                    "Edit Recipe"
                }, style = MaterialTheme.typography.headlineLarge
            )

            OutlinedTextField(
                title.value,
                onValueChange = { newTitle -> title.value = newTitle },
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                description.value,
                onValueChange = { newDescription -> description.value = newDescription },
                label = { Text("Description") },
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            val convertedServingsInput = servings.value.toIntOrNull()
            OutlinedTextField(
                servings.value,
                onValueChange = { newServings -> servings.value = newServings },
                label = { Text("Servings") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = servings.value.isNotBlank() && servings.value.toIntOrNull() == null,
                supportingText = {if (servings.value.isNotBlank() && (convertedServingsInput == null || convertedServingsInput <= 0))
                Text("Please enter a whole number greater than zero")}
            )

            if (errorMessage.value.isNotBlank()) {
                Text(errorMessage.value)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val convertedHoursInput = hours.value.toIntOrNull()
                OutlinedTextField(
                    hours.value,
                    onValueChange = { newHours -> hours.value = newHours },
                    label = { Text("Hours") },
                    singleLine = true,
                    modifier = Modifier.weight(1F),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = hours.value.isNotBlank() && (convertedHoursInput == null || convertedHoursInput < 0),
                    supportingText = {if (hours.value.isNotBlank() && (convertedHoursInput == null || convertedHoursInput < 0 ))
                        Text("Please enter a whole number of 0 or greater")}
                )



                val convertedMinutesInput = minutes.value.toIntOrNull()
                OutlinedTextField(
                    minutes.value,
                    onValueChange = { newMinutes -> minutes.value = newMinutes },
                    label = { Text("Minutes") },
                    singleLine = true,
                    modifier = Modifier.weight(1F),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = minutes.value.isNotBlank() && (convertedMinutesInput == null || convertedMinutesInput !in 0..59),
                    supportingText = {if (minutes.value.isNotBlank() && (convertedMinutesInput == null || (convertedMinutesInput !in 0..59)))
                        Text("Please Enter a whole number between 0 and 59")}
                )
            }

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    val convertedQuantityInput = ingredientQuantity.value.ifBlank{"0"}.toIntOrNull()
                    val quantityInputError = ingredientQuantity.value.isNotBlank() && (convertedQuantityInput == null || convertedQuantityInput < 0)
                    val unitInputError = unitSearchText.value.isNotBlank() && unitSearchText.value != ingredientUnit.value
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {


                        OutlinedTextField(
                            ingredientQuantity.value,
                            onValueChange = { newIngredientQuantity ->
                                ingredientQuantity.value = newIngredientQuantity
                            },
                            label = { Text("Qty") },
                            singleLine = true,
                            modifier = Modifier.weight(0.9F),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = quantityInputError,


                            )
                        ExposedDropdownMenuBox(
                            expanded = fractionDropdownExpanded.value,
                            onExpandedChange = { newFractionDropdownExpanded ->
                                fractionDropdownExpanded.value = newFractionDropdownExpanded
                            },
                            modifier = Modifier.weight(1.5F)
                        ) {
                            OutlinedTextField(
                                value = ingredientFraction.value,
                                readOnly = true,
                                singleLine = true,
                                onValueChange = {},
                                label = { Text("Fraction") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = fractionDropdownExpanded.value
                                    )
                                },
                                modifier = Modifier.menuAnchor(
                                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                                    enabled = true
                                )

                            )

                            ExposedDropdownMenu(
                                expanded = fractionDropdownExpanded.value,
                                onDismissRequest = { fractionDropdownExpanded.value = false }
                            ) {
                                fractionList.forEach { fraction ->
                                    DropdownMenuItem(
                                        text = { Text(fraction) },
                                        onClick = {
                                            ingredientFraction.value = fraction
                                            fractionDropdownExpanded.value = false
                                        })
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = unitDropdownExpanded.value,
                            onExpandedChange = { newUnitDropdownExpanded ->
                                unitDropdownExpanded.value = newUnitDropdownExpanded
                            },
                            modifier = Modifier.weight(1.8F)
                        ) {
                            OutlinedTextField(
                                value = unitSearchText.value,
                                readOnly = false,
                                singleLine = true,
                                isError = unitInputError,
                                onValueChange = {
                                    unitSearchText.value = it
                                    unitDropdownExpanded.value = true
                                },
                                label = { Text("Unit") },
                                modifier = Modifier.menuAnchor(
                                    ExposedDropdownMenuAnchorType.PrimaryEditable,
                                    enabled = true
                                ),
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        unitDropdownExpanded.value
                                    )
                                })
                            ExposedDropdownMenu(
                                expanded = unitDropdownExpanded.value,
                                onDismissRequest = { unitDropdownExpanded.value = false }) {
                                val filteredUnits =
                                    if (unitSearchText.value == ingredientUnit.value) {
                                        unitList

                                        }

                                        else
                                        unitList.filter {
                                            it.contains(
                                                unitSearchText.value,
                                                ignoreCase = true)

                                    }
                                val displayedUnits = filteredUnits.ifEmpty{unitList}
                                displayedUnits.forEach { unit ->
                                    DropdownMenuItem(text = { Text(unit) }, onClick = {
                                        ingredientUnit.value = unit
                                        unitSearchText.value = unit
                                        unitDropdownExpanded.value = false
                                    })
                                }
                            }
                        }
                    }
                    if (quantityInputError) {
                        Text("Please enter a whole number of 0 or greater", color =MaterialTheme.colorScheme.error)
                    }
                    if (unitInputError) {
                        Text("Please select a unit from the list", color =MaterialTheme.colorScheme.error)
                    }

                        OutlinedTextField(

                            ingredientName.value,
                            onValueChange = { newIngredientName: String ->
                                ingredientName.value = newIngredientName
                            },
                            label = { Text("IngredientName") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()


                            )
                        Button(
                            onClick = {
                                if (editedIngredient.value == null) {
                                    addIngredient(
                                        ingredientName.value,
                                        ingredientQuantity.value,
                                        ingredientUnit.value,
                                        ingredientFraction.value
                                    )
                                } else {
                                    val combinedQuantity = convertIngredientQuantity(
                                        ingredientQuantity.value,
                                        ingredientFraction.value
                                    )
                                    val validUnit = unitSearchText.value.isBlank() || unitSearchText.value == ingredientUnit.value
                                    if (combinedQuantity != null && ingredientName.value.isNotBlank() && validUnit) {
                                        val finalUnit = if(unitSearchText.value.isBlank()){null} else{ingredientUnit.value}
                                        val currentIndex = ingredientList.indexOf(editedIngredient.value)
                                        if (currentIndex != -1){
                                        ingredientList[currentIndex] =
                                            Ingredient(
                                                ingredientName.value,
                                                combinedQuantity,
                                                finalUnit
                                            )
                                        editedIngredient.value = null
                                        ingredientName.value = ""
                                        ingredientQuantity.value = ""
                                        ingredientUnit.value = null
                                        unitSearchText.value = ""
                                        ingredientFraction.value = "None"
                                    }}
                                }
                            },
                            modifier = Modifier.fillMaxWidth())


                             {
                            Text(
                                "Add Ingredient"
                            )

                        }

                }
            }

            val ingredientTextHeights = remember{mutableStateMapOf<Ingredient, Int>()}
            val maxTextHeight = ingredientTextHeights.filterKeys{ingredientList.contains(it)}.values.maxOrNull()?:0
            val density = LocalDensity.current
            val maxTextHeightDp = with(density){maxTextHeight.toDp()}
            val uniformIngredientHeight = maxOf(maxTextHeightDp, 48.dp) + 16.dp
            val rowSpacingPx = with(density){16.dp.roundToPx()}

            ingredientList.forEachIndexed { index, ingredient ->
                val dragOffsetY = remember(ingredient) { mutableFloatStateOf(0f) }
                val rowHeight = remember(ingredient){mutableIntStateOf(0) }
                val isDragging = remember(ingredient){mutableStateOf(false)}
                val animatedScale = animateFloatAsState( if(isDragging.value){1.03f} else(1.0f))
                val animatedElevation = animateDpAsState(if(isDragging.value){2.dp} else(0.dp))
                val animatedZIndex = if(isDragging.value){1f} else {0f}
                val animatedBackground = animateColorAsState(if(isDragging.value){
                    MaterialTheme.colorScheme.primaryContainer} else {MaterialTheme.colorScheme.surface})

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(uniformIngredientHeight)
                        .zIndex(animatedZIndex)
                        .onSizeChanged { size -> rowHeight.intValue = size.height }
                        .offset { IntOffset(0, dragOffsetY.floatValue.roundToInt()) }
                        .scale(animatedScale.value)
                        .shadow(animatedElevation.value, shape = MaterialTheme.shapes.medium)
                        .background(animatedBackground.value, shape = MaterialTheme.shapes.medium)
                        .pointerInput(ingredient) {
                            detectDragGesturesAfterLongPress(
                                onDrag = { _, dragAmount -> dragOffsetY.floatValue += dragAmount.y },
                                onDragStart = { isDragging.value = true },
                                onDragEnd = {
                                    val positionsToMove = if (rowHeight.intValue > 0) {
                                        (dragOffsetY.floatValue / (rowHeight.intValue + rowSpacingPx)).roundToInt()
                                    } else 0
                                    val destinationIndex =
                                        (index + positionsToMove).coerceIn(ingredientList.indices)
                                    if (destinationIndex != index) {
                                        val movedIngredient = ingredientList.removeAt(index)
                                        ingredientList.add(destinationIndex, movedIngredient)
                                    }
                                    dragOffsetY.floatValue = 0f
                                    isDragging.value = false
                                },
                                onDragCancel = {
                                    isDragging.value = false
                                    dragOffsetY.floatValue = 0f
                                }
                            )
                        }
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape = MaterialTheme.shapes.medium)
                        .padding(8.dp),

                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${formatQuantity(ingredient.quantity)} ${
                            if (ingredient.unit == "None" || ingredient.unit == null) {
                                ""
                            } else (ingredient.unit + " ")
                        }${ingredient.name}", modifier = Modifier
                            .weight(1f)
                            .onSizeChanged{size -> ingredientTextHeights[ingredient] = size.height}
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                        IconButton(
                            onClick = { if(ingredient == editedIngredient.value){
                                editedIngredient.value = null
                                ingredientName.value = ""
                                ingredientQuantity.value = ""
                                ingredientUnit.value = null
                                unitSearchText.value = ""
                                ingredientFraction.value = "None"}
                                    ingredientList.remove(ingredient)},

                        ) {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                imageVector = Icons.Filled.Close,
                                tint = MaterialTheme.colorScheme.error,
                                contentDescription = "Delete Ingredient"
                            )
                        }
                        IconButton(
                            onClick = {
                                editedIngredient.value = ingredient
                                ingredientName.value = ingredient.name
                                ingredientUnit.value = ingredient.unit
                                unitSearchText.value = ingredient.unit?: ""
                                val wholeQuantity = ingredient.quantity.toInt()
                                val fractionalQuantity = ingredient.quantity - wholeQuantity
                                val roundedFraction  = round(fractionalQuantity * 1000) / 1000
                                val fractionString =
                                    when (roundedFraction) {
                                        0.0 -> "None"
                                        0.125 -> "1/8"
                                        0.25 -> "1/4"
                                        0.333 -> "1/3"
                                        0.375 -> "3/8"
                                        0.5 -> "1/2"
                                        0.625 -> "5/8"
                                        0.667 -> "2/3"
                                        0.75 -> "3/4"
                                        0.875 -> "7/8"
                                        else -> null
                                    }
                               if (fractionString != null) {
                                   ingredientFraction.value = fractionString
                                   ingredientQuantity.value = wholeQuantity.toString()
                               }
                            }
                        ) {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Ingredient"
                            )
                        }
                    }
                }
            }
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),

            )
            {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        instruction.value,
                        onValueChange = { newInstruction -> instruction.value = newInstruction },
                        label = { Text("Instructions (can add multiple steps)") },
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (editedInstruction.value == null) {
                                addInstruction(instruction.value)
                            } else {
                                val currentIndex = instructionList.indexOf(editedInstruction.value)
                                if (currentIndex != -1) {
                                    instructionList[currentIndex] =
                                        Instruction(instruction.value)
                                    editedInstruction.value = null
                                    instruction.value = ""
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Instruction")
                    }
                }
            }

            val instructionTextHeights = remember{mutableStateMapOf<Instruction, Int>()}
            val maxInstructionTextHeight = instructionTextHeights.filterKeys{instructionList.contains(it)}.values.maxOrNull()?:0
            val maxInstructionHeightDp = with(density){maxInstructionTextHeight.toDp()}
            val uniformInstructionHeight = maxOf(maxInstructionHeightDp, 48.dp) + 16.dp

            instructionList.forEachIndexed { index, instructionStep ->
                val dragOffsetY = remember(instructionStep) { mutableFloatStateOf(0f) }
                val rowHeight = remember(instructionStep){mutableIntStateOf(0) }
                val isDragging = remember(instructionStep){mutableStateOf(false)}
                val animatedScale = animateFloatAsState( if(isDragging.value){1.03f} else(1.0f))
                val animatedElevation = animateDpAsState(if(isDragging.value){2.dp} else(0.dp))
                val animatedZIndex = if(isDragging.value){1f} else {0f}
                val animatedBackground = animateColorAsState(if(isDragging.value){
                    MaterialTheme.colorScheme.primaryContainer} else {MaterialTheme.colorScheme.surface})
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(uniformInstructionHeight)
                        .zIndex(animatedZIndex)
                        .onSizeChanged { size -> rowHeight.intValue = size.height }
                        .offset { IntOffset(0, dragOffsetY.floatValue.roundToInt()) }
                        .scale(animatedScale.value)
                        .shadow(animatedElevation.value, shape= MaterialTheme.shapes.medium)
                        .background(animatedBackground.value, shape= MaterialTheme.shapes.medium)
                        .pointerInput(instructionStep) {
                            detectDragGesturesAfterLongPress(
                                onDrag = { _, dragAmount -> dragOffsetY.floatValue += dragAmount.y },
                                onDragStart = { isDragging.value = true },
                                onDragEnd = {
                                    val positionsToMove = if (rowHeight.intValue > 0) {
                                        (dragOffsetY.floatValue / (rowHeight.intValue + rowSpacingPx)).roundToInt()
                                    } else 0
                                    val destinationIndex =
                                        (index + positionsToMove).coerceIn(instructionList.indices)
                                    if (destinationIndex != index) {
                                        val movedInstruction = instructionList.removeAt(index)
                                        instructionList.add(destinationIndex, movedInstruction)
                                    }
                                    dragOffsetY.floatValue = 0f
                                    isDragging.value = false
                                },
                                onDragCancel = {
                                    isDragging.value = false
                                    dragOffsetY.floatValue = 0f
                                }
                            )
                        }
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape= MaterialTheme.shapes.medium)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${index + 1}. ${instructionStep.step}", modifier = Modifier.weight(1f).onSizeChanged{size -> instructionTextHeights[instructionStep] = size.height})
                    Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                        IconButton(
                            onClick = {
                                if (editedInstruction.value == instructionStep) {
                                    editedInstruction.value = null
                                    instruction.value = ""
                                }
                                instructionList.remove(instructionStep)
                            },
                        )
                        {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                imageVector = Icons.Filled.Close,
                                tint = MaterialTheme.colorScheme.error,
                                contentDescription = "Delete Instruction"
                            )
                        }

                        IconButton(
                            onClick = {
                                editedInstruction.value = instructionStep
                                instruction.value = instructionStep.step
                            }
                        )
                        {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Instruction"
                            )
                        }
                    }
                }
            }
            Text("Categories")
            FlowRow(
                modifier = Modifier
                    .border(1.dp, MaterialTheme.colorScheme.outline)
                    .padding(12.dp)
            ) {
                tagList.forEach { tag ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = selectedTags.contains(tag),
                            onCheckedChange = { isChecked ->
                                if (isChecked) {
                                    selectedTags.add(tag)
                                } else {
                                    selectedTags.remove(tag)
                                }
                            })
                        Text(tag.name)

                    }
                }
            }
            Button(onClick = {
                if (fieldValidation()) {
                    val convertedServings = servings.value.toIntOrNull()
                    val convertedHours = hours.value.ifBlank { "0" }.toIntOrNull()
                    val convertedMinutes = minutes.value.ifBlank { "0" }.toIntOrNull()
                    val convertedTime = (convertedHours!! * 60) + convertedMinutes!!
                    var savedId: String?
                    //logic to add new recipe
                    if (recipe == null) {
                        val recipe = Recipe(
                            title.value,
                            convertedServings!!,
                            description.value,
                            convertedTime,
                            ingredientList.toMutableList(),
                            instructionList.toMutableList(),
                            selectedTags.toMutableList()
                        )
                        recLib.addRecipe(recipe)
                        savedId = recipe.id
                        recipeSaved.value = true
                        recipeSaveFailed.value = false

                    }
                    //logic to edit existing recipe
                    else {
                        recipe.title = title.value
                        recipe.description = description.value
                        recipe.servings = convertedServings!!
                        recipe.totalTime = convertedTime
                        recipe.ingredients = ingredientList.toMutableList()
                        recipe.instructions = instructionList.toMutableList()
                        recipe.tags = selectedTags.toMutableList()
                        savedId = recipe.id
                        recipeSaved.value = true
                        recipeSaveFailed.value = false

                    }
                    recRepo.saveLibrary()
                    onRecipeSaved(savedId)
                } else {
                    println("Validation failed")
                    recipeSaveFailed.value = true
                }
            },
                modifier = Modifier.fillMaxWidth()
            )
            {
                Text(
                    if (recipe == null) {
                        "Add Recipe"
                    } else {
                        "Save Changes"
                    }
                )


            }
            if (recipeSaved.value) {
                Text("Recipe saved!")


            }

            if (recipeSaveFailed.value) {
                Text("Unable to save. Please check that all fields are completed correctly!")
            }


        }

    }
}

