package com.example.recipeorganizer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import com.example.recipeorganizer.data.RecipeLibrary
import com.example.recipeorganizer.data.RecipeRepository
import com.example.recipeorganizer.model.Recipe

//manages the Recipe List screen.  Displays all recipes in alphabetical order.  User can click individual recipe cards to open and close.
@Composable
fun RecipeListScreen(onNavigate: (String) -> Unit, recLib: RecipeLibrary, recRepo: RecipeRepository, onEditRecipe: (Recipe) -> Unit, savedRecipeId: String? = null) {

    val recipeList = recLib.returnAllRecipes().sortedBy{recipe-> recipe.title.lowercase()}
    val groupedRecipes = recipeList.groupBy { it.title.first().uppercaseChar()  }
    val selectedRecipe: MutableState<Recipe?> = remember(savedRecipeId) { mutableStateOf(savedRecipeId?.let{recLib.findRecipeById(it)}) }
    val listState = rememberLazyListState()
    val savedRecipeIndex= recipeList.indexOfFirst{it.id ==savedRecipeId}

    //scrolls to selected recipe, accounts for alphabetical grouping headings
    LaunchedEffect(savedRecipeId) {
        if (savedRecipeIndex != -1) {
            val savedRecipeLetter = recipeList[savedRecipeIndex].title.first().uppercaseChar()
            val headingCount = groupedRecipes.keys.count {it <= savedRecipeLetter}
            listState.animateScrollToItem(savedRecipeIndex + 1 + headingCount)
        }}
    Column {
        Button(onClick = { onNavigate("home") },
            Modifier.align(Alignment.Start).padding(16.dp)) {
            Icon(
                imageVector = Icons.Filled.Home,
                contentDescription = "Return Home"
            )}
        LazyColumn(
            modifier = Modifier.padding(16.dp).fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            state = listState
//        horizontalAlignment = Alignment.CenterHorizontally
        ) {


            item { Text("All Recipes", Modifier.fillMaxWidth(),style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center ) }

            groupedRecipes.forEach { (letter, recipes) ->
                item {
                    Text(letter.toString(), style =MaterialTheme.typography.headlineSmall,fontWeight =FontWeight.Bold,
                        modifier =Modifier.padding(16.dp, 8.dp), color = MaterialTheme.colorScheme.primary)
                }

                items(recipes) { recipe ->
                    val currentRecipe = selectedRecipe.value
                    Card(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth()
                            .clickable {
                                if (currentRecipe != null && currentRecipe.id == recipe.id) {
                                    selectedRecipe.value = null
                                } else {
                                    selectedRecipe.value = recipe
                                }
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if(currentRecipe != null && currentRecipe.id == recipe.id){
                                MaterialTheme.colorScheme.primary
                            } else MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = if(currentRecipe != null && currentRecipe.id == recipe.id){
                                MaterialTheme.colorScheme.onPrimary
                            } else MaterialTheme.colorScheme.onSurface
                        )) {

                        Text(
                            recipe.title,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )

                    }
                    val recipeValue = selectedRecipe.value
                    if (recipeValue != null && recipe.id == recipeValue.id) {
                        Card(modifier = Modifier.fillMaxWidth().padding(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.25f)
                            )) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                RecipeDetails(
                                    recipeValue, onEditRecipe, onDeleteRecipe =
                                        {
                                            recLib.removeRecipe(it.id)
                                            recRepo.saveLibrary()
                                            selectedRecipe.value = null
                                        })

                            }
                        }
                    }
                }
            }
            item {


            }
        }
    }}
