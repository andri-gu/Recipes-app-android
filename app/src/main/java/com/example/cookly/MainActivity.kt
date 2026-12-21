package com.example.cookly

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val Cream = Color(0xFFF8F5EF)
private val CardColor = Color(0xFFFFFEFC)
private val Brown = Color(0xFF795C46)
private val DarkBrown = Color(0xFF34291F)
private val Muted = Color(0xFF9A8B7D)
private val LightBrown = Color(0xFFECE2D6)
private val HeartRed = Color(0xFFD96D70)
private val HeadingFont = FontFamily.Serif
private val BodyFont = FontFamily.SansSerif

data class Recipe(
    val id: Int,
    val name: String,
    val category: String,
    val time: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val isMine: Boolean = false
)

private val sampleRecipes = listOf(
    Recipe(
        1, "Паста з томатами", "Обід", "25 хв",
        listOf("Паста — 200 г", "Помідори — 2 шт.", "Часник — 2 зубчики", "Оливкова олія", "Сир"),
        listOf("Відвари пасту до готовності.", "Обсмаж часник і помідори.", "Додай пасту та перемішай.")
    ),
    Recipe(
        2, "Панкейки", "Сніданок", "20 хв",
        listOf("Борошно — 200 г", "Молоко — 300 мл", "Яйце — 1 шт.", "Цукор — 2 ст. л.", "Розпушувач"),
        listOf("Змішай сухі інгредієнти.", "Додай молоко та яйце.", "Обсмаж панкейки з обох боків.")
    ),
    Recipe(
        3, "Шоколадний десерт", "Десерт", "35 хв",
        listOf("Шоколад — 100 г", "Яйця — 2 шт.", "Борошно — 80 г", "Цукор — 50 г"),
        listOf("Розтопи шоколад.", "Додай яйця, борошно та цукор.", "Випікай до готовності.")
    ),
    Recipe(
        4, "Свіжий салат", "Салати", "10 хв",
        listOf("Огірок — 1 шт.", "Помідори — 2 шт.", "Листя салату", "Оливкова олія"),
        listOf("Наріж овочі.", "Додай листя салату.", "Заправ олією та перемішай.")
    ),
    Recipe(
        5, "Тост з авокадо", "Перекус", "10 хв",
        listOf("Хліб — 2 шматочки", "Авокадо — 1 шт.", "Лимонний сік", "Сіль"),
        listOf("Підсуши хліб.", "Розімни авокадо з лимонним соком.", "Виклади суміш на тости.")
    )
)

private val translations = mapOf(
    "uk" to mapOf(
        "recipes" to "Рецепти", "favorites" to "Обране", "mine" to "Мої", "settings" to "Налаштування",
        "homeTitle" to "Знайди свій смак", "homeSubtitle" to "Ідеї для чогось смачненького",
        "search" to "Пошук рецептів...", "categories" to "Категорії", "all" to "Усі",
        "breakfast" to "Сніданок", "lunch" to "Обід", "snack" to "Перекус", "dinner" to "Вечеря",
        "dessert" to "Десерт", "salads" to "Салати", "drinks" to "Напої", "forYou" to "Рецепти для тебе",
        "notFound" to "Рецептів не знайдено", "view" to "Переглянути", "saved" to "Збережені рецепти",
        "myRecipes" to "Мої рецепти", "collection" to "Твоя особиста колекція", "add" to "+ Додати рецепт",
        "emptyMine" to "Тут будуть твої рецепти", "edit" to "Редагувати", "back" to "← Назад",
        "ingredients" to "Інгредієнти", "preparation" to "Приготування", "delete" to "Видалити рецепт",
        "newRecipe" to "Новий рецепт", "editRecipe" to "Редагувати рецепт", "name" to "Назва рецепта",
        "category" to "Категорія", "time" to "Час приготування", "save" to "Зберегти рецепт",
        "appearance" to "Зовнішній вигляд", "dark" to "Темна тема", "appSettings" to "Налаштування застосунку",
        "language" to "Мова", "notifications" to "Сповіщення", "version" to "Cookly • Версія 2.0",
        "ukrainian" to "Українська", "russian" to "Російська", "english" to "Англійська",
        "fillFields" to "Заповни назву, інгредієнти та приготування", "addIngredient" to "Додати інгредієнт",
        "addStep" to "Додати крок", "ingredientHint" to "Наприклад: 200 г борошна", "stepHint" to "Опиши цей крок",
        "overHour" to "Понад годину", "fontSize" to "Розмір тексту", "small" to "Малий",
        "medium" to "Середній", "large" to "Великий", "prepared" to "Позначай продукти, які вже підготував"
    ),
    "ru" to mapOf(
        "recipes" to "Рецепты", "favorites" to "Избранное", "mine" to "Мои", "settings" to "Настройки",
        "homeTitle" to "Найди свой вкус", "homeSubtitle" to "Идеи для чего-нибудь вкусного",
        "search" to "Поиск рецептов...", "categories" to "Категории", "all" to "Все",
        "breakfast" to "Завтрак", "lunch" to "Обед", "snack" to "Перекус", "dinner" to "Ужин",
        "dessert" to "Десерт", "salads" to "Салаты", "drinks" to "Напитки", "forYou" to "Рецепты для тебя",
        "notFound" to "Рецепты не найдены", "view" to "Посмотреть", "saved" to "Сохранённые рецепты",
        "myRecipes" to "Мои рецепты", "collection" to "Твоя личная коллекция", "add" to "+ Добавить рецепт",
        "emptyMine" to "Здесь будут твои рецепты", "edit" to "Редактировать", "back" to "← Назад",
        "ingredients" to "Ингредиенты", "preparation" to "Приготовление", "delete" to "Удалить рецепт",
        "newRecipe" to "Новый рецепт", "editRecipe" to "Редактировать рецепт", "name" to "Название рецепта",
        "category" to "Категория", "time" to "Время приготовления", "save" to "Сохранить рецепт",
        "appearance" to "Внешний вид", "dark" to "Тёмная тема", "appSettings" to "Настройки приложения",
        "language" to "Язык", "notifications" to "Уведомления", "version" to "Cookly • Версия 2.0",
        "ukrainian" to "Украинский", "russian" to "Русский", "english" to "Английский",
        "fillFields" to "Заполни название, ингредиенты и приготовление", "addIngredient" to "Добавить ингредиент",
        "addStep" to "Добавить шаг", "ingredientHint" to "Например: 200 г муки", "stepHint" to "Опиши этот шаг",
        "overHour" to "Больше часа", "fontSize" to "Размер текста", "small" to "Маленький",
        "medium" to "Средний", "large" to "Большой", "prepared" to "Отмечай продукты, которые уже подготовил"
    ),
    "en" to mapOf(
        "recipes" to "Recipes", "favorites" to "Favorites", "mine" to "My", "settings" to "Settings",
        "homeTitle" to "Find your taste", "homeSubtitle" to "Ideas for something delicious",
        "search" to "Search recipes...", "categories" to "Categories", "all" to "All",
        "breakfast" to "Breakfast", "lunch" to "Lunch", "snack" to "Snack", "dinner" to "Dinner",
        "dessert" to "Desserts", "salads" to "Salads", "drinks" to "Drinks", "forYou" to "Recipes for you",
        "notFound" to "No recipes found", "view" to "View recipe", "saved" to "Saved recipes",
        "myRecipes" to "My recipes", "collection" to "Your personal collection", "add" to "+ Add recipe",
        "emptyMine" to "Your recipes will appear here", "edit" to "Edit", "back" to "← Back",
        "ingredients" to "Ingredients", "preparation" to "Preparation", "delete" to "Delete recipe",
        "newRecipe" to "New recipe", "editRecipe" to "Edit recipe", "name" to "Recipe name",
        "category" to "Category", "time" to "Preparation time", "save" to "Save recipe",
        "appearance" to "Appearance", "dark" to "Dark theme", "appSettings" to "App settings",
        "language" to "Language", "notifications" to "Notifications", "version" to "Cookly • Version 2.0",
        "ukrainian" to "Ukrainian", "russian" to "Russian", "english" to "English",
        "fillFields" to "Enter a name, ingredients and instructions", "addIngredient" to "Add ingredient",
        "addStep" to "Add step", "ingredientHint" to "For example: 200 g flour", "stepHint" to "Describe this step",
        "overHour" to "Over an hour", "fontSize" to "Text size", "small" to "Small",
        "medium" to "Medium", "large" to "Large", "prepared" to "Mark ingredients you have prepared"
    )
)

private fun tr(language: String, key: String): String =
    translations[language]?.get(key) ?: translations["uk"]?.get(key) ?: key

private fun categoryKey(category: String): String = when (category) {
    "Сніданок" -> "breakfast"
    "Обід" -> "lunch"
    "Перекус" -> "snack"
    "Вечеря" -> "dinner"
    "Десерт" -> "dessert"
    "Салати" -> "salads"
    "Напої" -> "drinks"
    else -> "all"
}

private fun categoryName(category: String, language: String): String =
    tr(language, categoryKey(category))

private fun recipeImage(id: Int): String = when (id) {
    1 -> "https://images.unsplash.com/photo-1551183053-bf91a1d81141?w=1000"
    2 -> "https://images.unsplash.com/photo-1528207776546-365bb710ee93?w=1000"
    3 -> "https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=1000"
    4 -> "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=1000"
    5 -> "https://images.unsplash.com/photo-1525351484163-7529414344d8?w=1000"
    else -> "https://images.unsplash.com/photo-1547592180-85f173990554?w=1000"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CooklyApp() }
    }
}

@Composable
fun CooklyApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("cookly_settings", Context.MODE_PRIVATE) }

    var language by remember { mutableStateOf(prefs.getString("language", "uk") ?: "uk") }
    var darkMode by remember { mutableStateOf(prefs.getBoolean("darkMode", false)) }
    var notifications by remember { mutableStateOf(prefs.getBoolean("notifications", true)) }
    var fontScale by remember { mutableStateOf(prefs.getFloat("fontScale", 1f)) }

    val recipes = remember { mutableStateListOf<Recipe>().apply { addAll(sampleRecipes) } }
    var favorites by remember { mutableStateOf(setOf<Int>()) }
    val checkedIngredients = remember { mutableStateMapOf<Int, Set<Int>>() }

    var page by remember { mutableStateOf("recipes") }
    var pageBeforeDetail by remember { mutableStateOf("recipes") }
    var selectedRecipeId by remember { mutableStateOf<Int?>(null) }
    var editingRecipeId by remember { mutableStateOf<Int?>(null) }

    val background = if (darkMode) Color(0xFF211D19) else Cream
    val surface = if (darkMode) Color(0xFF302923) else CardColor
    val textColor = if (darkMode) Color(0xFFF5EEE5) else DarkBrown

    MaterialTheme(
        colorScheme = if (darkMode) darkColorScheme(
            primary = Color(0xFFC6A88D), background = background, surface = surface, onSurface = textColor
        ) else lightColorScheme(
            primary = Brown, background = background, surface = surface, onSurface = textColor
        )
    ) {
        Scaffold(
            containerColor = background,
            bottomBar = {
                if (page != "detail" && page != "form") {
                    NavigationBar(containerColor = surface, tonalElevation = 0.dp) {
                        val tabs = listOf(
                            Triple("recipes", "⌂", tr(language, "recipes")),
                            Triple("favorites", "♡", tr(language, "favorites")),
                            Triple("mine", "+", tr(language, "mine")),
                            Triple("settings", "⚙", tr(language, "settings"))
                        )
                        tabs.forEach { (id, symbol, label) ->
                            NavigationBarItem(
                                selected = page == id,
                                onClick = { page = id },
                                icon = { Text(symbol, fontSize = 22.sp, color = if (page == id) Brown else Muted) },
                                label = { Text(label, fontSize = 10.sp) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (page) {
                    "recipes" -> RecipeListScreen(
                        recipes = recipes.filter { !it.isMine }, favorites = favorites,
                        background = background, textColor = textColor, darkMode = darkMode,
                        language = language, fontScale = fontScale,
                        onFavorite = { id -> favorites = if (id in favorites) favorites - id else favorites + id },
                        onOpen = { recipe -> selectedRecipeId = recipe.id; pageBeforeDetail = page; page = "detail" }
                    )
                    "favorites" -> RecipeListScreen(
                        recipes = recipes.filter { it.id in favorites }, favorites = favorites,
                        background = background, textColor = textColor, darkMode = darkMode,
                        language = language, fontScale = fontScale, title = tr(language, "saved"),
                        onFavorite = { id -> favorites = favorites - id },
                        onOpen = { recipe -> selectedRecipeId = recipe.id; pageBeforeDetail = page; page = "detail" }
                    )
                    "mine" -> MyRecipesScreen(
                        recipes = recipes, favorites = favorites, background = background,
                        textColor = textColor, darkMode = darkMode, language = language, fontScale = fontScale,
                        onFavorite = { id -> favorites = if (id in favorites) favorites - id else favorites + id },
                        onAdd = { editingRecipeId = null; page = "form" },
                        onOpen = { recipe -> selectedRecipeId = recipe.id; pageBeforeDetail = page; page = "detail" },
                        onEdit = { recipe -> editingRecipeId = recipe.id; page = "form" }
                    )
                    "settings" -> SettingsScreen(
                        darkMode = darkMode, language = language, notifications = notifications,
                        fontScale = fontScale, textColor = textColor,
                        onDarkMode = { darkMode = it; prefs.edit().putBoolean("darkMode", it).apply() },
                        onLanguage = { language = it; prefs.edit().putString("language", it).apply() },
                        onNotifications = { notifications = it; prefs.edit().putBoolean("notifications", it).apply() },
                        onFontScale = { fontScale = it; prefs.edit().putFloat("fontScale", it).apply() }
                    )
                    "detail" -> {
                        val recipe = recipes.firstOrNull { it.id == selectedRecipeId }
                        if (recipe != null) {
                            RecipeDetailScreen(
                                recipe = recipe, textColor = textColor, darkMode = darkMode,
                                language = language, fontScale = fontScale, isFavorite = recipe.id in favorites,
                                checked = checkedIngredients[recipe.id] ?: emptySet(),
                                onToggleIngredient = { index ->
                                    val old = checkedIngredients[recipe.id] ?: emptySet()
                                    checkedIngredients[recipe.id] = if (index in old) old - index else old + index
                                },
                                onFavorite = { favorites = if (recipe.id in favorites) favorites - recipe.id else favorites + recipe.id },
                                onBack = { page = pageBeforeDetail },
                                onEdit = { editingRecipeId = recipe.id; page = "form" },
                                onDelete = {
                                    recipes.removeAll { it.id == recipe.id }
                                    favorites = favorites - recipe.id
                                    checkedIngredients.remove(recipe.id)
                                    selectedRecipeId = null
                                    page = "mine"
                                }
                            )
                        }
                    }
                    "form" -> {
                        val editingRecipe = recipes.firstOrNull { it.id == editingRecipeId }
                        RecipeFormScreen(
                            recipe = editingRecipe, textColor = textColor, darkMode = darkMode,
                            language = language,
                            onBack = { page = "mine" },
                            onSave = { name, category, time, ingredients, steps ->
                                if (editingRecipe == null) {
                                    val newId = (recipes.maxOfOrNull { it.id } ?: 0) + 1
                                    recipes.add(Recipe(newId, name, category, time, ingredients, steps, true))
                                } else {
                                    val index = recipes.indexOfFirst { it.id == editingRecipe.id }
                                    if (index >= 0) recipes[index] = editingRecipe.copy(
                                        name = name, category = category, time = time,
                                        ingredients = ingredients, steps = steps
                                    )
                                }
                                page = "mine"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeartButton(selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.17f else 1f,
        animationSpec = spring(),
        label = "heartScale"
    )
    Surface(
        modifier = Modifier.size(45.dp).clickable { onClick() },
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.96f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(24.dp).scale(scale)) {
                val w = size.width
                val h = size.height
                val heart = Path().apply {
                    moveTo(w * 0.5f, h * 0.9f)
                    cubicTo(w * 0.42f, h * 0.82f, w * 0.06f, h * 0.57f, w * 0.06f, h * 0.3f)
                    cubicTo(w * 0.06f, h * 0.04f, w * 0.4f, h * 0.0f, w * 0.5f, h * 0.22f)
                    cubicTo(w * 0.6f, h * 0.0f, w * 0.94f, h * 0.04f, w * 0.94f, h * 0.3f)
                    cubicTo(w * 0.94f, h * 0.57f, w * 0.58f, h * 0.82f, w * 0.5f, h * 0.9f)
                    close()
                }
                if (selected) drawPath(heart, HeartRed)
                else drawPath(heart, Brown, style = Stroke(width = 2.4.dp.toPx()))
            }
        }
    }
}

@Composable
fun CategoryChip(text: String, selected: Boolean, darkMode: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(50),
        color = if (selected) Brown else if (darkMode) Color(0xFF40372F) else LightBrown.copy(alpha = 0.65f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
            color = if (selected || darkMode) Color.White else DarkBrown,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = BodyFont
        )
    }
}

@Composable
fun RecipeListScreen(
    recipes: List<Recipe>, favorites: Set<Int>, background: Color, textColor: Color,
    darkMode: Boolean, language: String, fontScale: Float, title: String? = null,
    onFavorite: (Int) -> Unit, onOpen: (Recipe) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("all") }
    val categories = listOf("all", "breakfast", "lunch", "snack", "dinner", "dessert", "salads", "drinks")
    val filtered = recipes.filter {
        it.name.contains(search, ignoreCase = true) && (category == "all" || categoryKey(it.category) == category)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 25.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("COOKLY", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Brown, letterSpacing = 4.sp)
                Text(title ?: tr(language, "homeTitle"), fontSize = 29.sp * fontScale, fontWeight = FontWeight.Bold, fontFamily = HeadingFont, color = textColor)
                Text(tr(language, "homeSubtitle"), fontSize = 14.sp * fontScale, color = Muted)
            }
        }
        item {
            OutlinedTextField(
                value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(tr(language, "search")) }, singleLine = true,
                shape = RoundedCornerShape(17.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Brown, unfocusedBorderColor = LightBrown,
                    focusedContainerColor = if (darkMode) Color(0xFF302923) else CardColor,
                    unfocusedContainerColor = if (darkMode) Color(0xFF302923) else CardColor,
                    focusedTextColor = textColor, unfocusedTextColor = textColor
                )
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text(tr(language, "categories"), fontSize = 19.sp * fontScale, fontWeight = FontWeight.Bold, color = textColor)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { key ->
                        CategoryChip(tr(language, key), category == key, darkMode) { category = key }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(tr(language, "forYou"), fontSize = 20.sp * fontScale, fontWeight = FontWeight.Bold, color = textColor)
                Text("${filtered.size}", color = Muted, fontSize = 13.sp)
            }
        }
        if (filtered.isEmpty()) {
            item { Box(Modifier.fillMaxWidth().padding(vertical = 35.dp), contentAlignment = Alignment.Center) { Text(tr(language, "notFound"), color = Muted) } }
        }
        items(filtered, key = { it.id }) { recipe ->
            RecipeCard(
                recipe = recipe, isFavorite = recipe.id in favorites, darkMode = darkMode,
                language = language, fontScale = fontScale,
                onFavorite = { onFavorite(recipe.id) }, onClick = { onOpen(recipe) }
            )
        }
    }
}

@Composable
fun RecipeCard(
    recipe: Recipe, isFavorite: Boolean, darkMode: Boolean, language: String,
    fontScale: Float, onFavorite: () -> Unit, onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(containerColor = if (darkMode) Color(0xFF302923) else CardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(215.dp)) {
                AsyncImage(
                    model = recipeImage(recipe.id), contentDescription = recipe.name,
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                )
                Box(Modifier.align(Alignment.TopEnd).padding(12.dp)) {
                    HeartButton(selected = isFavorite, onClick = onFavorite)
                }
                Surface(
                    modifier = Modifier.align(Alignment.BottomStart).padding(13.dp),
                    shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.94f)
                ) {
                    Text(categoryName(recipe.category, language), Modifier.padding(horizontal = 13.dp, vertical = 7.dp), fontSize = 11.sp, color = Brown, fontWeight = FontWeight.SemiBold)
                }
            }
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(
                    recipe.name, fontSize = 21.sp * fontScale, fontWeight = FontWeight.Bold,
                    fontFamily = HeadingFont, color = if (darkMode) Color.White else DarkBrown,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("◷", color = Brown, fontSize = 18.sp)
                    Spacer(Modifier.width(7.dp))
                    Text(recipe.time, color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.weight(1f))
                    Text(tr(language, "view") + "  →", color = Brown, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun MyRecipesScreen(
    recipes: List<Recipe>, favorites: Set<Int>, background: Color, textColor: Color,
    darkMode: Boolean, language: String, fontScale: Float,
    onFavorite: (Int) -> Unit, onAdd: () -> Unit, onOpen: (Recipe) -> Unit, onEdit: (Recipe) -> Unit
) {
    val mine = recipes.filter { it.isMine }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(background),
        contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(tr(language, "myRecipes"), fontSize = 29.sp * fontScale, fontWeight = FontWeight.Bold, fontFamily = HeadingFont, color = textColor)
                Text(tr(language, "collection"), color = Muted, fontSize = 14.sp)
            }
        }
        item {
            Button(
                onClick = onAdd, modifier = Modifier.fillMaxWidth().height(53.dp),
                shape = RoundedCornerShape(17.dp), colors = ButtonDefaults.buttonColors(containerColor = Brown)
            ) { Text(tr(language, "add"), fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
        }
        if (mine.isEmpty()) {
            item {
                Column(Modifier.fillMaxWidth().padding(vertical = 42.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🍽️", fontSize = 48.sp)
                    Text(tr(language, "emptyMine"), color = Muted)
                }
            }
        }
        items(mine, key = { it.id }) { recipe ->
            Column {
                RecipeCard(recipe, recipe.id in favorites, darkMode, language, fontScale,
                    onFavorite = { onFavorite(recipe.id) }, onClick = { onOpen(recipe) })
                TextButton(onClick = { onEdit(recipe) }, modifier = Modifier.align(Alignment.End)) {
                    Text(tr(language, "edit"), color = Brown)
                }
            }
        }
    }
}

@Composable
fun RecipeDetailScreen(
    recipe: Recipe, textColor: Color, darkMode: Boolean, language: String, fontScale: Float,
    isFavorite: Boolean, checked: Set<Int>, onToggleIngredient: (Int) -> Unit,
    onFavorite: () -> Unit, onBack: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit
) {
    val background = if (darkMode) Color(0xFF211D19) else Cream
    LazyColumn(modifier = Modifier.fillMaxSize().background(background), contentPadding = PaddingValues(bottom = 30.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(280.dp)) {
                AsyncImage(model = recipeImage(recipe.id), contentDescription = recipe.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(14.dp).clickable { onBack() },
                    shape = CircleShape, color = Color.White.copy(alpha = 0.95f)
                ) { Text("‹", Modifier.padding(horizontal = 17.dp, vertical = 4.dp), color = Brown, fontSize = 30.sp) }
                Box(Modifier.align(Alignment.TopEnd).padding(14.dp)) { HeartButton(isFavorite, onFavorite) }
            }
        }
        item {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Text(categoryName(recipe.category, language).uppercase(), color = Brown, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text(recipe.name, fontSize = 29.sp * fontScale, fontWeight = FontWeight.Bold, fontFamily = HeadingFont, color = textColor)
                Text("◷  ${recipe.time}", color = Muted, fontSize = 14.sp)
                Divider(color = LightBrown)
                Text(tr(language, "ingredients"), fontSize = 22.sp * fontScale, fontWeight = FontWeight.Bold, fontFamily = HeadingFont, color = textColor)
                Text(tr(language, "prepared"), fontSize = 12.sp, color = Muted)
            }
        }
        items(recipe.ingredients.size) { index ->
            val ingredient = recipe.ingredients[index]
            val isChecked = index in checked
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (isChecked) { if (darkMode) Color(0xFF3B4938) else Color(0xFFE8EDE2) } else { if (darkMode) Color(0xFF302923) else CardColor })
                    .clickable { onToggleIngredient(index) }
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(23.dp).clip(CircleShape)
                        .background(if (isChecked) Brown else Color.Transparent)
                        .border(1.5.dp, if (isChecked) Brown else Muted, CircleShape),
                    contentAlignment = Alignment.Center
                ) { if (isChecked) Text("✓", color = Color.White, fontSize = 14.sp) }
                Spacer(Modifier.width(12.dp))
                Text(ingredient, modifier = Modifier.weight(1f), color = textColor, fontSize = 15.sp * fontScale,
                    textDecoration = if (isChecked) TextDecoration.LineThrough else null)
            }
        }
        item {
            Column(Modifier.padding(horizontal = 22.dp, vertical = 15.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Divider(color = LightBrown)
                Text(tr(language, "preparation"), fontSize = 22.sp * fontScale, fontWeight = FontWeight.Bold, fontFamily = HeadingFont, color = textColor)
                recipe.steps.forEachIndexed { index, step ->
                    Row(horizontalArrangement = Arrangement.spacedBy(13.dp), verticalAlignment = Alignment.Top) {
                        Surface(Modifier.size(31.dp), shape = CircleShape, color = Brown) {
                            Box(contentAlignment = Alignment.Center) { Text("${index + 1}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        }
                        Text(step, modifier = Modifier.weight(1f).padding(top = 4.dp), color = textColor, fontSize = 15.sp * fontScale, lineHeight = 23.sp)
                    }
                }
                if (recipe.isMine) {
                    Button(onClick = onEdit, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Brown)) { Text(tr(language, "edit")) }
                    OutlinedButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) { Text(tr(language, "delete"), color = HeartRed) }
                }
            }
        }
    }
}

@Composable
fun RecipeFormScreen(
    recipe: Recipe?, textColor: Color, darkMode: Boolean, language: String,
    onBack: () -> Unit, onSave: (String, String, String, List<String>, List<String>) -> Unit
) {
    var name by remember(recipe?.id) { mutableStateOf(recipe?.name ?: "") }
    var category by remember(recipe?.id) { mutableStateOf(recipe?.category ?: "Сніданок") }
    var time by remember(recipe?.id) { mutableStateOf(recipe?.time ?: "15 хв") }
    val ingredients = remember(recipe?.id) { mutableStateListOf<String>().apply { addAll(recipe?.ingredients ?: listOf("")) } }
    val steps = remember(recipe?.id) { mutableStateListOf<String>().apply { addAll(recipe?.steps ?: listOf("")) } }
    var categoryExpanded by remember { mutableStateOf(false) }
    var timeExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val background = if (darkMode) Color(0xFF211D19) else Cream
    val categories = listOf("Сніданок", "Обід", "Перекус", "Вечеря", "Десерт", "Салати", "Напої")
    val times = listOf("5 хв", "10 хв", "15 хв", "20 хв", "25 хв", "30 хв", "40 хв", "45 хв", "60 хв", tr(language, "overHour"))

    Column(Modifier.fillMaxSize().background(background).padding(horizontal = 20.dp, vertical = 10.dp)) {
        TextButton(onClick = onBack) { Text(tr(language, "back"), color = Brown) }
        Text(tr(language, if (recipe == null) "newRecipe" else "editRecipe"), fontSize = 27.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont, color = textColor)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(top = 13.dp, bottom = 12.dp)) {
            item { FormField(tr(language, "name"), name, { name = it }, textColor, darkMode) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tr(language, "category"), color = textColor, fontWeight = FontWeight.SemiBold)
                    Box {
                        OutlinedButton(onClick = { categoryExpanded = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Text(categoryName(category, language), modifier = Modifier.weight(1f), textAlign = TextAlign.Start, color = textColor)
                            Text("⌄", color = Brown)
                        }
                        DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                            categories.forEach { item -> DropdownMenuItem(text = { Text(categoryName(item, language)) }, onClick = { category = item; categoryExpanded = false }) }
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tr(language, "time"), color = textColor, fontWeight = FontWeight.SemiBold)
                    Box {
                        OutlinedButton(onClick = { timeExpanded = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Text(time, modifier = Modifier.weight(1f), textAlign = TextAlign.Start, color = textColor)
                            Text("⌄", color = Brown)
                        }
                        DropdownMenu(expanded = timeExpanded, onDismissRequest = { timeExpanded = false }) {
                            times.forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { time = item; timeExpanded = false }) }
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(tr(language, "ingredients"), fontSize = 21.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont, color = textColor)
                    ingredients.forEachIndexed { index, value ->
                        EditorRow(
                            number = index + 1, value = value, hint = tr(language, "ingredientHint"),
                            darkMode = darkMode, textColor = textColor,
                            canMoveUp = index > 0, canMoveDown = index < ingredients.lastIndex,
                            onValueChange = { ingredients[index] = it },
                            onDelete = { if (ingredients.size > 1) ingredients.removeAt(index) else ingredients[0] = "" },
                            onMoveUp = { if (index > 0) swapItems(ingredients, index, index - 1) },
                            onMoveDown = { if (index < ingredients.lastIndex) swapItems(ingredients, index, index + 1) }
                        )
                    }
                    AddItemButton(tr(language, "addIngredient")) { ingredients.add("") }
                }
            }
            item { Divider(color = LightBrown) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(tr(language, "preparation"), fontSize = 21.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont, color = textColor)
                    steps.forEachIndexed { index, value ->
                        EditorRow(
                            number = index + 1, value = value, hint = tr(language, "stepHint"),
                            darkMode = darkMode, textColor = textColor, multiline = true,
                            canMoveUp = index > 0, canMoveDown = index < steps.lastIndex,
                            onValueChange = { steps[index] = it },
                            onDelete = { if (steps.size > 1) steps.removeAt(index) else steps[0] = "" },
                            onMoveUp = { if (index > 0) swapItems(steps, index, index - 1) },
                            onMoveDown = { if (index < steps.lastIndex) swapItems(steps, index, index + 1) }
                        )
                    }
                    AddItemButton(tr(language, "addStep")) { steps.add("") }
                }
            }
            if (error) item { Text(tr(language, "fillFields"), color = HeartRed, fontSize = 13.sp) }
        }
        Button(
            onClick = {
                val cleanIngredients = ingredients.map { it.trim() }.filter { it.isNotEmpty() }
                val cleanSteps = steps.map { it.trim() }.filter { it.isNotEmpty() }
                if (name.isNotBlank() && cleanIngredients.isNotEmpty() && cleanSteps.isNotEmpty()) {
                    error = false
                    onSave(name.trim(), category, time, cleanIngredients, cleanSteps)
                } else error = true
            },
            modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Brown)
        ) { Text(tr(language, "save"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
    }
}

private fun swapItems(list: SnapshotStateList<String>, from: Int, to: Int) {
    val temp = list[from]
    list[from] = list[to]
    list[to] = temp
}

@Composable
fun EditorRow(
    number: Int, value: String, hint: String, darkMode: Boolean, textColor: Color,
    multiline: Boolean = false, canMoveUp: Boolean, canMoveDown: Boolean,
    onValueChange: (String) -> Unit, onDelete: () -> Unit, onMoveUp: () -> Unit, onMoveDown: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (darkMode) Color(0xFF302923) else CardColor).padding(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(LightBrown), contentAlignment = Alignment.Center) {
            Text("$number", color = Brown, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(Modifier.width(6.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange, modifier = Modifier.weight(1f),
            placeholder = { Text(hint, fontSize = 12.sp) }, singleLine = !multiline,
            minLines = if (multiline) 2 else 1, shape = RoundedCornerShape(11.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Brown, unfocusedBorderColor = Color.Transparent,
                focusedTextColor = textColor, unfocusedTextColor = textColor
            )
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TextButton(onClick = onMoveUp, enabled = canMoveUp, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(25.dp)) { Text("↑", color = Brown) }
            TextButton(onClick = onMoveDown, enabled = canMoveDown, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(25.dp)) { Text("↓", color = Brown) }
        }
        TextButton(onClick = onDelete, contentPadding = PaddingValues(0.dp)) { Text("×", color = HeartRed, fontSize = 21.sp) }
    }
}

@Composable
fun AddItemButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Brown.copy(alpha = 0.45f)), colors = ButtonDefaults.outlinedButtonColors(contentColor = Brown)
    ) { Text("+  $text", fontWeight = FontWeight.SemiBold) }
}

@Composable
fun FormField(label: String, value: String, onValueChange: (String) -> Unit, textColor: Color, darkMode: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = textColor, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(),
            singleLine = true, shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Brown, unfocusedBorderColor = LightBrown,
                focusedTextColor = textColor, unfocusedTextColor = textColor,
                focusedContainerColor = if (darkMode) Color(0xFF302923) else CardColor,
                unfocusedContainerColor = if (darkMode) Color(0xFF302923) else CardColor
            )
        )
    }
}

@Composable
fun SettingsScreen(
    darkMode: Boolean, language: String, notifications: Boolean, fontScale: Float, textColor: Color,
    onDarkMode: (Boolean) -> Unit, onLanguage: (String) -> Unit,
    onNotifications: (Boolean) -> Unit, onFontScale: (Float) -> Unit
) {
    var languageExpanded by remember { mutableStateOf(false) }
    val background = if (darkMode) Color(0xFF211D19) else Cream
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(background), contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        item { Text(tr(language, "settings"), fontSize = 29.sp, fontWeight = FontWeight.Bold, fontFamily = HeadingFont, color = textColor) }
        item { Text(tr(language, "appearance"), color = Brown, fontWeight = FontWeight.Bold) }
        item { SettingRow(tr(language, "dark"), darkMode, onDarkMode, textColor) }
        item { Divider(color = LightBrown) }
        item { Text(tr(language, "appSettings"), color = Brown, fontWeight = FontWeight.Bold) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr(language, "language"), color = textColor, fontWeight = FontWeight.Medium)
                Box {
                    OutlinedButton(onClick = { languageExpanded = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        val currentLanguage = when (language) {
                            "ru" -> tr(language, "russian")
                            "en" -> tr(language, "english")
                            else -> tr(language, "ukrainian")
                        }
                        Text(currentLanguage, modifier = Modifier.weight(1f), textAlign = TextAlign.Start, color = textColor)
                        Text("⌄", color = Brown)
                    }
                    DropdownMenu(expanded = languageExpanded, onDismissRequest = { languageExpanded = false }) {
                        listOf("uk" to "Українська", "ru" to "Русский", "en" to "English").forEach { (code, label) ->
                            DropdownMenuItem(text = { Text(label) }, onClick = { onLanguage(code); languageExpanded = false })
                        }
                    }
                }
            }
        }
        item { Divider(color = LightBrown) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr(language, "fontSize"), color = textColor, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.9f to "small", 1f to "medium", 1.12f to "large").forEach { (scale, key) ->
                        val selected = fontScale == scale
                        Surface(
                            modifier = Modifier.weight(1f).clickable { onFontScale(scale) },
                            shape = RoundedCornerShape(12.dp), color = if (selected) Brown else LightBrown.copy(alpha = 0.55f)
                        ) {
                            Text(tr(language, key), modifier = Modifier.padding(vertical = 12.dp),
                                color = if (selected) Color.White else DarkBrown, textAlign = TextAlign.Center,
                                fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        item { Divider(color = LightBrown) }
        item { SettingRow(tr(language, "notifications"), notifications, onNotifications, textColor) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("COOKLY", color = Brown, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                Text(tr(language, "version"), color = Muted, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun SettingRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, textColor: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), fontSize = 16.sp, color = textColor)
        Switch(
            checked = checked, onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Brown)
        )
    }
}
