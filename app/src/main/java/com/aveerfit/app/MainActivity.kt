package com.aveerfit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
    var water by remember { mutableIntStateOf(3) }
    var done by remember { mutableStateOf(false) }
    Page("Good to see you.", "Your muscle-gain journey starts with consistency.") {
        PanelCard {
            Text("TODAY'S FOCUS", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Build strength. Fuel recovery.", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Train with good form, eat enough and recover well.", color = Muted, fontSize = 13.sp)
            Button(onClick = { done = !done }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Bg), modifier = Modifier.fillMaxWidth()) {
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
                OutlinedButton(onClick = { if (water > 0) water-- }) { Text("−") }
                Button(onClick = { water++ }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Bg)) { Text("Add water +") }
            }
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
    Page("Nutrition planner", "Simple Indian meals to support gradual weight gain.") {
        PanelCard {
            Text("DAILY STARTER TARGET", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("Protein: 75–100 g", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Calorie needs are individual. Track body weight for 2–3 weeks and adjust intake gradually.", color = Muted, fontSize = 12.sp)
        }
        val meals = listOf(
            Triple("Breakfast", "Oats + milk + banana + peanut butter; eggs or paneer", "Protein + energy"),
            Triple("Lunch", "Rice or chapati + dal + curd + vegetables + paneer/chicken", "Balanced meal"),
            Triple("Pre-workout", "Banana + yogurt or milk; peanuts if tolerated", "Easy fuel"),
            Triple("Dinner", "Chapati or rice + paneer/chicken/soy + vegetables", "Recovery meal"),
            Triple("Before bed", "Milk or curd; fruit or nuts if hungry", "Optional snack")
        )
        meals.forEach { (name, food, note) ->
            PanelCard {
                Text(name.uppercase(), color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(food, color = White, fontWeight = FontWeight.SemiBold)
                Text(note, color = Muted, fontSize = 11.sp)
            }
        }
        Text("Vegetarian swaps: paneer, tofu, soy chunks, dal, beans, milk and curd. Portion sizes should be personalized.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun WorkoutScreen() {
    var expanded by remember { mutableStateOf("Monday") }
    val plan = listOf(
        "Monday" to listOf("Chest press — 3 × 8–12", "Incline dumbbell press — 3 × 8–12", "Triceps pushdown — 3 × 10–15"),
        "Tuesday" to listOf("Lat pulldown — 3 × 8–12", "Seated row — 3 × 8–12", "Biceps curl — 3 × 10–15"),
        "Wednesday" to listOf("Squat or leg press — 3 × 8–12", "Leg curl — 3 × 10–15", "Calf raise — 3 × 12–15"),
        "Thursday" to listOf("Rest / light walking / mobility"),
        "Friday" to listOf("Overhead press — 3 × 8–12", "Lateral raise — 3 × 12–15", "Arms — 2–3 sets each"),
        "Saturday" to listOf("Romanian deadlift — 3 × 8–10", "Split squat — 3 × 8 each leg", "Core — 3 sets"),
        "Sunday" to listOf("Rest and recovery")
    )
    Page("Workout plan", "Starter 5-day split. Adjust to your experience and recovery.") {
        plan.forEach { (day, exercises) ->
            PanelCard {
                Row(Modifier.fillMaxWidth().clickable { expanded = if (expanded == day) "" else day }, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(day, color = White, fontWeight = FontWeight.Bold)
                    Icon(if (expanded == day) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = Lime)
                }
                if (expanded == day) exercises.forEach { Text("• $it", color = Muted, fontSize = 13.sp) }
            }
        }
        Text("Warm up first. Use controlled technique and stop if you feel sharp pain. Ask a qualified trainer to check form on unfamiliar lifts.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun ProgressScreen() {
    var weight by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var entries by remember { mutableStateOf(listOf<Pair<String,String>>()) }
    Page("Your progress", "Log measurements and review trends over time.") {
        PanelCard {
            Text("WEIGHT CHECK-IN", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight in kg") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { if (weight.toFloatOrNull() != null) { entries = entries + (weight to notes); weight = ""; notes = "" } }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Bg)) { Text("Save check-in") }
        }
        PanelCard {
            Text("RECENT CHECK-INS", color = White, fontWeight = FontWeight.Bold)
            if (entries.isEmpty()) Text("No entries yet. Weigh under similar conditions each time, such as in the morning.", color = Muted, fontSize = 12.sp)
            entries.reversed().forEach { (w,n) -> Text("$w kg  ${if (n.isNotBlank()) "• $n" else ""}", color = White) }
        }
        Text("This starter build keeps entries in app memory only; they reset when the app is closed. Persistent storage is a next development step.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun ProfileScreen() {
    var age by remember { mutableStateOf("20") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var diet by remember { mutableStateOf("Both") }
    var goal by remember { mutableStateOf("Muscle gain") }
    Page("Your profile", "Complete these details to personalize targets.") {
        PanelCard {
            Text("BODY DETAILS", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            OutlinedTextField(age, { age = it }, label = { Text("Age") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(height, { height = it }, label = { Text("Height (cm)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(weight, { weight = it }, label = { Text("Current weight (kg)") }, modifier = Modifier.fillMaxWidth())
        }
        PanelCard {
            Text("GOAL", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            listOf("Muscle gain", "Strength and fitness", "General fitness").forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = goal == item, onClick = { goal = item }, colors = RadioButtonDefaults.colors(selectedColor = Lime))
                    Text(item, color = White)
                }
            }
        }
        PanelCard {
            Text("DIET PREFERENCE", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            listOf("Vegetarian", "Non-vegetarian", "Both").forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = diet == item, onClick = { diet = item }, colors = RadioButtonDefaults.colors(selectedColor = Lime))
                    Text(item, color = White)
                }
            }
        }
        Text("Profile values are currently session-only. Medical conditions, medications, allergies and age under 18 require additional safety review before personalized nutrition or supplement recommendations.", color = Muted, fontSize = 11.sp)
    }
}
