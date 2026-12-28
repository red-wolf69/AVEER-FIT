package com.aveerfit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.compose.*
import kotlin.math.roundToInt

private val Bg = Color(0xFF101311)
private val Panel = Color(0xFF1B211D)
private val Lime = Color(0xFFB9F34A)
private val Muted = Color(0xFF9AA59C)
private val White = Color(0xFFF4F7F2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AveerFitApp() }
    }
}

@Composable
fun AveerFitApp() {
    val nav = rememberNavController()
    val items = listOf("Home", "Diet", "Workout", "Progress", "Profile")
    val icons = listOf(Icons.Default.Home, Icons.Default.Restaurant, Icons.Default.FitnessCenter, Icons.Default.Insights, Icons.Default.Person)
    MaterialTheme(colorScheme = darkColorScheme(primary = Lime, background = Bg, surface = Panel)) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    items.forEachIndexed { i, label ->
                        val route = label.lowercase()
                        NavigationBarItem(
                            selected = nav.currentBackStackEntryAsState().value?.destination?.route == route,
                            onClick = { nav.navigate(route) { launchSingleTop = true; popUpTo("home") } },
                            icon = { Icon(icons[i], null) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Lime, selectedTextColor = Lime, indicatorColor = Color(0xFF303B28), unselectedIconColor = Muted, unselectedTextColor = Muted)
                        )
                    }
                }
            }
        ) { pad ->
            NavHost(navController = nav, startDestination = "home", modifier = Modifier.padding(pad)) {
                composable("home") { HomeScreen() }
                composable("diet") { DietScreen() }
                composable("workout") { WorkoutScreen() }
                composable("progress") { ProgressScreen() }
                composable("profile") { ProfileScreen() }
            }
        }
    }
}

@Composable
fun Page(title: String, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(Bg).padding(horizontal = 18.dp), contentPadding = PaddingValues(top = 22.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("AVEER FIT", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text(title, color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                if (subtitle != null) Text(subtitle, color = Muted, fontSize = 13.sp)
            }
        }
        item { Column(content = content) }
    }
}

@Composable
fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
}

@Composable
fun RowScope.Metric(label: String, value: String, note: String) {
    Column(Modifier.weight(1f).background(Panel, RoundedCornerShape(16.dp)).padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = Muted, fontSize = 11.sp)
        Text(value, color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(note, color = Lime, fontSize = 10.sp)
    }
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("aveer_fit_local", android.content.Context.MODE_PRIVATE) }
    var water by remember { mutableIntStateOf(prefs.getInt("water_glasses", 0)) }
    var done by remember { mutableStateOf(prefs.getBoolean("workout_done_today", false)) }
    Page("Good to see you.", "Your muscle-gain journey starts with consistency.") {
        PanelCard {
            Text("TODAY'S FOCUS", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Build strength. Fuel recovery.", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Train with good form, eat enough and recover well.", color = Muted, fontSize = 13.sp)
            Button(onClick = { done = !done; prefs.edit().putBoolean("workout_done_today", done).apply() }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Bg), modifier = Modifier.fillMaxWidth()) {
                Text(if (done) "Workout marked complete ✓" else "Mark workout complete")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Metric("PROTEIN GOAL", "75–100 g", "Initial estimate")
            Metric("CREATINE", "3 g", "Daily routine")
        }
        PanelCard {
            Text("HYDRATION", color = White, fontWeight = FontWeight.Bold)
            Text("$water glasses logged", color = Lime, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { (water / 8f).coerceIn(0f,1f) }, color = Lime, trackColor = Color(0xFF394139), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { if (water > 0) { water--; prefs.edit().putInt("water_glasses", water).apply() } }) { Text("−") }
                Button(onClick = { water++; prefs.edit().putInt("water_glasses", water).apply() }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Bg)) { Text("Add water +") }
            }
        }
        var proteinLogged by remember { mutableStateOf(prefs.getBoolean("protein_logged", false)) }
        var creatineLogged by remember { mutableStateOf(prefs.getBoolean("creatine_logged", false)) }
        var vitaminsLogged by remember { mutableStateOf(prefs.getBoolean("vitamins_logged", false)) }
        PanelCard {
            Text("SUPPLEMENT & HABIT CHECKLIST", color = White, fontWeight = FontWeight.Bold)
            Text("Tick only what you actually took today.", color = Muted, fontSize = 11.sp)
            listOf(
                Triple("Protein supplement", proteinLogged, "protein"),
                Triple("Creatine", creatineLogged, "creatine"),
                Triple("Other supplement", vitaminsLogged, "vitamins")
            ).forEach { (label, checked, key) ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { value ->
                            when (key) {
                                "protein" -> { proteinLogged = value; prefs.edit().putBoolean("protein_logged", value).apply() }
                                "creatine" -> { creatineLogged = value; prefs.edit().putBoolean("creatine_logged", value).apply() }
                                else -> { vitaminsLogged = value; prefs.edit().putBoolean("vitamins_logged", value).apply() }
                            }
                        },
                        colors = CheckboxDefaults.colors(checkedColor = Lime, checkmarkColor = Bg)
                    )
                    Text(label, color = White, fontSize = 13.sp)
                }
            }
            TextButton(onClick = {
                proteinLogged = false; creatineLogged = false; vitaminsLogged = false
                prefs.edit().putBoolean("protein_logged", false).putBoolean("creatine_logged", false).putBoolean("vitamins_logged", false).apply()
            }) { Text("Reset checklist", color = Lime) }
        }
        PanelCard {
            Text("QUICK START", color = White, fontWeight = FontWeight.Bold)
            Text("• Eat protein with each main meal\n• Follow your planned workout\n• Take creatine consistently if suitable for you\n• Aim for 7–9 hours of sleep", color = Muted, lineHeight = 22.sp)
        }
        Text("Targets shown are starter guidance. Set your exact height, weight and health details in Profile before relying on calorie targets.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun DietScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("aveer_fit_local", android.content.Context.MODE_PRIVATE) }
    var food by remember { mutableStateOf("") }
    var kcal by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var entries by remember {
        mutableStateOf<List<List<String>>>(prefs.getString("food_entries", "")!!.split("|").filter { it.isNotBlank() }.mapNotNull { row ->
            val p = row.split("~", limit = 5)
            if (p.size == 5) p else null
        })
    }
    val totalKcal = entries.sumOf { it[1].toIntOrNull() ?: 0 }
    val totalProtein = entries.sumOf { it[2].toIntOrNull() ?: 0 }
    val totalCarbs = entries.sumOf { it[3].toIntOrNull() ?: 0 }
    val totalFat = entries.sumOf { it[4].toIntOrNull() ?: 0 }
    fun saveEntries() {
        prefs.edit().putString("food_entries", entries.joinToString("|") { it.joinToString("~") }).apply()
    }
    Page("Nutrition planner", "Log meals and track your daily macros. Data stays on this phone.") {
        PanelCard {
            Text("TODAY'S INTAKE", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("$totalKcal kcal", color = White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Protein $totalProtein g   •   Carbs $totalCarbs g   •   Fat $totalFat g", color = Muted, fontSize = 12.sp)
            LinearProgressIndicator(progress = { (totalProtein / 100f).coerceIn(0f, 1f) }, color = Lime, trackColor = Color(0xFF394139), modifier = Modifier.fillMaxWidth())
            Text("Protein progress against a 100 g reference (not a medical target).", color = Muted, fontSize = 10.sp)
        }
        PanelCard {
            Text("ADD FOOD", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            OutlinedTextField(food, { food = it }, label = { Text("Food / meal name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(kcal, { kcal = it }, label = { Text("kcal") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(protein, { protein = it }, label = { Text("Protein g") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(carbs, { carbs = it }, label = { Text("Carbs g") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(fat, { fat = it }, label = { Text("Fat g") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Button(onClick = {
                if (food.isNotBlank() && listOf(kcal, protein, carbs, fat).all { (it.toIntOrNull() ?: -1) >= 0 }) {
                    entries = entries + listOf(listOf(food.trim(), kcal, protein, carbs, fat))
                    saveEntries()
                    food = ""; kcal = ""; protein = ""; carbs = ""; fat = ""
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Bg), modifier = Modifier.fillMaxWidth()) { Text("Save food entry") }
        }
        PanelCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("FOOD DIARY", color = White, fontWeight = FontWeight.Bold)
                TextButton(onClick = { entries = emptyList(); saveEntries() }) { Text("Clear day", color = Lime) }
            }
            if (entries.isEmpty()) Text("No meals logged yet.", color = Muted, fontSize = 12.sp)
            entries.forEachIndexed { index, item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item[0], color = White, fontWeight = FontWeight.SemiBold)
                        Text("${item[1]} kcal • P ${item[2]} g • C ${item[3]} g • F ${item[4]} g", color = Muted, fontSize = 11.sp)
                    }
                    IconButton(onClick = { entries = entries.filterIndexed { i, _ -> i != index }; saveEntries() }) { Icon(Icons.Default.Delete, "Delete", tint = Muted) }
                }
            }
        }
        PanelCard {
            Text("INDIAN MEAL IDEAS", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("Breakfast: oats + milk + banana + peanut butter; eggs or paneer\nLunch: rice/chapati + dal + curd + vegetables + paneer/chicken\nSnack: banana + yogurt or milk\nDinner: chapati/rice + paneer/chicken/soy + vegetables", color = White, lineHeight = 22.sp, fontSize = 13.sp)
        }
        Text("Nutrition values vary by portion and preparation. Enter values from your food label or a reliable nutrition source. Calorie needs are individual; this diary does not prescribe a target.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun WorkoutScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("aveer_fit_local", android.content.Context.MODE_PRIVATE) }
    var expanded by remember { mutableStateOf("Monday") }
    var exercise by remember { mutableStateOf("") }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("10") }
    var load by remember { mutableStateOf("") }
    var history by remember {
        mutableStateOf(prefs.getString("workout_history", "")!!.split("|").filter { it.isNotBlank() }.mapNotNull { row ->
            val p = row.split("~", limit = 4); if (p.size == 4) p else null
        })
    }
    val plan = listOf(
        "Monday" to listOf("Chest press — 3 × 8–12", "Incline dumbbell press — 3 × 8–12", "Triceps pushdown — 3 × 10–15"),
        "Tuesday" to listOf("Lat pulldown — 3 × 8–12", "Seated row — 3 × 8–12", "Biceps curl — 3 × 10–15"),
        "Wednesday" to listOf("Squat or leg press — 3 × 8–12", "Leg curl — 3 × 10–15", "Calf raise — 3 × 12–15"),
        "Thursday" to listOf("Rest / light walking / mobility"),
        "Friday" to listOf("Overhead press — 3 × 8–12", "Lateral raise — 3 × 12–15", "Arms — 2–3 sets each"),
        "Saturday" to listOf("Romanian deadlift — 3 × 8–10", "Split squat — 3 × 8 each leg", "Core — 3 sets"),
        "Sunday" to listOf("Rest and recovery")
    )
    Page("Workout plan", "Starter split plus a local training log.") {
        PanelCard {
            Text("LOG A WORKOUT", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            OutlinedTextField(exercise, { exercise = it }, label = { Text("Exercise name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(sets, { sets = it }, label = { Text("Sets") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(reps, { reps = it }, label = { Text("Reps per set") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            OutlinedTextField(load, { load = it }, label = { Text("Weight used (kg; optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Button(onClick = {
                if (exercise.isNotBlank() && (sets.toIntOrNull() ?: 0) > 0 && (reps.toIntOrNull() ?: 0) > 0 && (load.isBlank() || (load.toFloatOrNull() ?: -1f) >= 0f)) {
                    val entry = listOf(exercise.trim(), sets, reps, load.ifBlank { "—" })
                    history = history + listOf(entry)
                    prefs.edit().putString("workout_history", history.joinToString("|") { it.joinToString("~") }).apply()
                    exercise = ""; sets = "3"; reps = "10"; load = ""
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Bg), modifier = Modifier.fillMaxWidth()) { Text("Save workout entry") }
        }
        plan.forEach { (day, exercises) ->
            PanelCard {
                Row(Modifier.fillMaxWidth().clickable { expanded = if (expanded == day) "" else day }, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(day, color = White, fontWeight = FontWeight.Bold)
                    Icon(if (expanded == day) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = Lime)
                }
                if (expanded == day) exercises.forEach { Text("• $it", color = Muted, fontSize = 13.sp) }
            }
        }
        PanelCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("TRAINING HISTORY", color = White, fontWeight = FontWeight.Bold)
                TextButton(onClick = { history = emptyList(); prefs.edit().remove("workout_history").apply() }) { Text("Clear", color = Lime) }
            }
            if (history.isEmpty()) Text("Your saved sets will appear here.", color = Muted, fontSize = 12.sp)
            history.reversed().forEach { item ->
                Text(item[0], color = White, fontWeight = FontWeight.SemiBold)
                Text("${item[1]} sets × ${item[2]} reps • Load: ${item[3]} kg", color = Muted, fontSize = 11.sp)
            }
        }
        Text("Warm up first. Use controlled technique and stop if you feel sharp pain. This log stores exercise details locally; it does not verify form.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun ProgressScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("aveer_fit_local", android.content.Context.MODE_PRIVATE) }
    var weight by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf(prefs.getString("measure_chest", "") ?: "") }
    var waist by remember { mutableStateOf(prefs.getString("measure_waist", "") ?: "") }
    var arm by remember { mutableStateOf(prefs.getString("measure_arm", "") ?: "") }
    var entries by remember {
        mutableStateOf(prefs.getString("weight_entries", "")!!.split("|").filter { it.isNotBlank() }.mapNotNull { row ->
            val p = row.split("~", limit = 2); if (p.isNotEmpty() && p[0].toFloatOrNull() != null) p[0] to (p.getOrNull(1) ?: "") else null
        })
    }
    Page("Your progress", "Track body weight and measurements over time.") {
        PanelCard {
            Text("WEIGHT CHECK-IN", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight in kg") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                if ((weight.toFloatOrNull() ?: 0f) > 0f) {
                    entries = entries + (weight to notes)
                    prefs.edit().putString("weight_entries", entries.joinToString("|") { it.first + "~" + it.second }).apply()
                    weight = ""; notes = ""
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Bg)) { Text("Save check-in") }
        }
        PanelCard {
            Text("WEIGHT TREND", color = White, fontWeight = FontWeight.Bold)
            if (entries.size < 2) {
                Text("Add at least two weight check-ins to see your trend chart.", color = Muted, fontSize = 12.sp)
            } else {
                val values = entries.takeLast(12).mapNotNull { it.first.toFloatOrNull() }
                val low = (values.minOrNull() ?: 0f) - 0.5f
                val high = (values.maxOrNull() ?: 1f) + 0.5f
                androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                    val left = 18f; val right = size.width - 18f; val top = 12f; val bottom = size.height - 18f
                    drawLine(Color(0xFF465044), androidx.compose.ui.geometry.Offset(left, bottom), androidx.compose.ui.geometry.Offset(right, bottom), strokeWidth = 2f)
                    val points = values.mapIndexed { index, v ->
                        val x = if (values.size == 1) left else left + (right - left) * index / (values.size - 1)
                        val y = bottom - ((v - low) / (high - low).coerceAtLeast(0.1f)) * (bottom - top)
                        androidx.compose.ui.geometry.Offset(x, y)
                    }
                    points.zipWithNext().forEach { (a, b) -> drawLine(Lime, a, b, strokeWidth = 4f) }
                    points.forEach { drawCircle(Lime, radius = 5f, center = it) }
                }
                Text("Latest: ${values.last()} kg • First: ${values.first()} kg", color = Muted, fontSize = 11.sp)
            }
        }
        PanelCard {
            Text("BODY MEASUREMENTS (CM)", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            OutlinedTextField(chest, { chest = it; prefs.edit().putString("measure_chest", it).apply() }, label = { Text("Chest") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(waist, { waist = it; prefs.edit().putString("measure_waist", it).apply() }, label = { Text("Waist") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(arm, { arm = it; prefs.edit().putString("measure_arm", it).apply() }, label = { Text("Arm") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Text("Measurements are saved locally as you type.", color = Muted, fontSize = 10.sp)
        }
        PanelCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("RECENT CHECK-INS", color = White, fontWeight = FontWeight.Bold)
                TextButton(onClick = { entries = emptyList(); prefs.edit().remove("weight_entries").apply() }) { Text("Clear", color = Lime) }
            }
            if (entries.isEmpty()) Text("No entries yet. Weigh under similar conditions each time.", color = Muted, fontSize = 12.sp)
            entries.reversed().forEach { (w,n) -> Text("$w kg  ${if (n.isNotBlank()) "• $n" else ""}", color = White) }
        }
        Text("Check-ins are stored on this device. The chart connects entries in the order you add them; it is not a medical assessment.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("aveer_fit_local", android.content.Context.MODE_PRIVATE) }
    var age by remember { mutableStateOf(prefs.getString("profile_age", "20") ?: "20") }
    var height by remember { mutableStateOf(prefs.getString("profile_height", "") ?: "") }
    var weight by remember { mutableStateOf(prefs.getString("profile_weight", "") ?: "") }
    var diet by remember { mutableStateOf(prefs.getString("profile_diet", "Both") ?: "Both") }
    var goal by remember { mutableStateOf(prefs.getString("profile_goal", "Muscle gain") ?: "Muscle gain") }
    Page("Your profile", "Complete these details to personalize targets.") {
        PanelCard {
            Text("BODY DETAILS", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            OutlinedTextField(age, { age = it; prefs.edit().putString("profile_age", it).apply() }, label = { Text("Age") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(height, { height = it; prefs.edit().putString("profile_height", it).apply() }, label = { Text("Height (cm)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(weight, { weight = it; prefs.edit().putString("profile_weight", it).apply() }, label = { Text("Current weight (kg)") }, modifier = Modifier.fillMaxWidth())
        }
        PanelCard {
            Text("GOAL", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            listOf("Muscle gain", "Strength and fitness", "General fitness").forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = goal == item, onClick = { goal = item; prefs.edit().putString("profile_goal", item).apply() }, colors = RadioButtonDefaults.colors(selectedColor = Lime))
                    Text(item, color = White)
                }
            }
        }
        PanelCard {
            Text("DIET PREFERENCE", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            listOf("Vegetarian", "Non-vegetarian", "Both").forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = diet == item, onClick = { diet = item; prefs.edit().putString("profile_diet", item).apply() }, colors = RadioButtonDefaults.colors(selectedColor = Lime))
                    Text(item, color = White)
                }
            }
        }
        Text("Profile details are saved locally on this device. AVEER FIT works offline and does not upload your fitness data. Medical conditions, medications and allergies require additional safety review before personalized nutrition or supplement recommendations.", color = Muted, fontSize = 11.sp)
    }
}
