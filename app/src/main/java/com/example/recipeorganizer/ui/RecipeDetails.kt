package com.example.recipeorganizer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.recipeorganizer.model.Recipe

//a function to display all the recipe information. Put in a central location because it is used more than once.
@Composable
fun RecipeDetails(recipe: Recipe, onEditRecipe: (Recipe) -> Unit, onDeleteRecipe: (Recipe) -> Unit) {
    val showDeleteDialog = remember{ mutableStateOf(false) }
    Text(recipe.description)

    Text(buildAnnotatedString { withStyle(SpanStyle(fontWeight = FontWeight.Bold)){append("Servings: ")}
        append(recipe.servings.toString())
    })
    Text(buildAnnotatedString {withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Total Time: ") }
        append(recipe.convertTotalTime())
    })
    Text("Ingredients", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
    recipe.ingredients.forEach { ingredient ->
        Text("${formatQuantity(ingredient.quantity)} ${if (ingredient.unit == "None" || ingredient.unit == null){""} else (ingredient.unit + " ")}${ingredient.name}")
    }
    Text("Instructions", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
    recipe.instructions.forEachIndexed { index, instruction ->
        Text("${index + 1}. ${instruction.step}")
    }
    Text("Tags", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp, bottom = 8.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 16.dp)
    )
    {
    recipe.tags.forEach { tag ->
        Text(
            tag.name,
           modifier = Modifier
               .background(MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.medium)
               .padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer)


    }}
    Row(modifier = Modifier.fillMaxWidth(), Arrangement.spacedBy(0.dp, Alignment.End)) {
        IconButton(
            onClick = {

               showDeleteDialog.value = true

            }, modifier = Modifier.size(48.dp)
        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = Icons.Filled.Close,
                tint = MaterialTheme.colorScheme.error,
                contentDescription = "Delete Recipe"
            )
        }

        IconButton(
            onClick = { onEditRecipe(recipe) },
            modifier = Modifier.size(48.dp),

        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = Icons.Filled.Edit,
                contentDescription = "Edit Recipe"
            )
        }
    }

    if (showDeleteDialog.value) {
        AlertDialog(onDismissRequest =
            { showDeleteDialog.value = false },
            text = { Text("Delete ${recipe.title}? This cannot be undone!") },
            confirmButton =
                { TextButton(onClick = {showDeleteDialog.value = false
            onDeleteRecipe(recipe)}, content = {Text("Delete")}) },
            dismissButton =
                {TextButton(onClick = {showDeleteDialog.value = false}, content = {Text("Cancel")}) })
    }

}