package com.sasha.v57client

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Navy = Color(0xFF111A36)
private val Panel = Color(0xFF202E55)
private val Gold = Color(0xFFFFC83D)
private val Blue = Color(0xFF278BE8)
private val White = Color(0xFFF4F6FF)

private data class CaseType(val title: String, val cost: Int, val emoji: String, val description: String)
private data class Fighter(val name: String, val rarity: String, val emoji: String)

private val cases = listOf(
    CaseType("БРОНЗОВЫЙ КЕЙС", 100, "📦", "Для первого открытия"),
    CaseType("СЕРЕБРЯНЫЙ КЕЙС", 300, "🎁", "Больше шансов на редкость"),
    CaseType("ЗОЛОТОЙ КЕЙС", 700, "💎", "Повышенные шансы на эпик и выше")
)
private val fighters = listOf(
    Fighter("Искра", "Обычный", "⚡"), Fighter("Гром", "Обычный", "🌩️"),
    Fighter("Пиксель", "Обычный", "🟦"), Fighter("Ракета", "Редкий", "🚀"),
    Fighter("Лист", "Редкий", "🍃"), Fighter("Фрост", "Эпический", "❄️"),
    Fighter("Фантом", "Эпический", "👻"), Fighter("Шторм", "Легендарный", "🌪️")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.decorView.systemUiVisibility = 5894 or 1024 or 512
        setContent { CaseSimulatorApp() }
    }
}

@Composable
private fun CaseSimulatorApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("v57_case_sim", 0) }
    var page by rememberSaveable { mutableStateOf("home") }
    var coins by rememberSaveable { mutableIntStateOf(prefs.getInt("coins", 1000)) }
    var selectedCase by rememberSaveable { mutableIntStateOf(0) }
    var lastDrop by remember { mutableStateOf<Fighter?>(null) }
    var message by remember { mutableStateOf("Добро пожаловать в V57 ARENA!") }
    var bonusTaken by rememberSaveable { mutableStateOf(prefs.getBoolean("bonus_taken", false)) }
    val collection = remember { mutableStateMapOf<String, Int>().apply {
        prefs.getString("collection", "").orEmpty().split("|").filter { it.contains(":") }.forEach {
            val p = it.split(":"); if (p.size == 2) this[p[0]] = p[1].toIntOrNull() ?: 0
        }
    } }
    val history = remember { mutableStateListOf<Fighter>().apply {
        prefs.getString("history", "").orEmpty().split("|").filter { it.isNotBlank() }.forEach { encoded ->
            fighters.firstOrNull { it.name == encoded }?.let { add(it) }
        }
    } }

    fun saveState() {
        prefs.edit()
            .putInt("coins", coins)
            .putBoolean("bonus_taken", bonusTaken)
            .putString("collection", collection.entries.joinToString("|") { "${it.key}:${it.value}" })
            .putString("history", history.take(20).joinToString("|") { it.name })
            .apply()
    }
    fun takeBonus() {
        if (!bonusTaken) {
            coins += 250
            bonusTaken = true
            message = "Получено 250 бесплатных монет!"
            saveState()
        } else message = "Бонус уже получен. Он сохранён на устройстве."
    }
    fun openSelectedCase() {
        val box = cases[selectedCase]
        if (coins < box.cost) {
            message = "Не хватает монет. Забери бесплатный бонус!"
            return
        }
        coins -= box.cost
        val drop = rollFighter(selectedCase)
        lastDrop = drop
        collection[drop.name] = (collection[drop.name] ?: 0) + 1
        history.add(0, drop)
        while (history.size > 20) history.removeAt(history.lastIndex)
        message = "Выпал боец: ${drop.name} · ${drop.rarity}"
        saveState()
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Blue, background = Navy)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF29477F), Navy, Color(0xFF0B1024)))).padding(16.dp)) {
            Column(Modifier.fillMaxSize()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("V57 ARENA", color = Gold, fontSize = 30.sp, fontWeight = FontWeight.Black)
                        Text("CASE OPENING SIMULATOR · OFFLINE", color = Color.LightGray, fontSize = 10.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🪙 $coins", color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        NavButton("ГЛАВНАЯ", page == "home") { page = "home" }
                        NavButton("КЕЙСЫ", page == "cases") { page = "cases" }
                        NavButton("КОЛЛЕКЦИЯ", page == "collection") { page = "collection" }
                    }
                }
                Spacer(Modifier.height(12.dp))
                when (page) {
                    "cases" -> CasesPage(coins, selectedCase, { selectedCase = it }, { takeBonus() }, { openSelectedCase() }, lastDrop, message)
                    "collection" -> CollectionPage(collection.toMap(), history.toList())
                    else -> HomePage(coins, collection.size, { page = "cases" }, { page = "collection" }, { takeBonus() }, bonusTaken)
                }
                Spacer(Modifier.weight(1f))
                Text("Открытия бесплатные · прогресс сохраняется на устройстве · версия 0.2 alpha", color = Color(0xFF9EACD0), fontSize = 10.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun NavButton(label: String, active: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = if (active) Gold else Panel), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)) {
        Text(label, color = if (active) Navy else White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HomePage(coins: Int, collected: Int, openCases: () -> Unit, collection: () -> Unit, bonus: () -> Unit, bonusTaken: Boolean) {
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("ТВОЯ КОЛЛЕКЦИЯ НАЧИНАЕТСЯ ЗДЕСЬ", color = White, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text("Открывай кейсы, собирай бойцов и ищи легендарные награды!", color = Color(0xFFD0D9F4), fontSize = 15.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = openCases, colors = ButtonDefaults.buttonColors(containerColor = Gold)) { Text("ОТКРЫТЬ КЕЙСЫ", color = Navy, fontWeight = FontWeight.Black) }
                OutlinedButton(onClick = collection) { Text("МОЯ КОЛЛЕКЦИЯ") }
            }
        }
        Card(Modifier.weight(0.8f).fillMaxHeight(), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("📦", fontSize = 58.sp)
                Text("V57 CASES", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("Монеты: $coins", color = White, fontSize = 16.sp)
                Text("Собрано видов бойцов: $collected", color = Color.LightGray, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = bonus, enabled = !bonusTaken) { Text(if (bonusTaken) "БОНУС ПОЛУЧЕН" else "ЗАБРАТЬ +250 МОНЕТ") }
            }
        }
    }
}

@Composable
private fun CasesPage(coins: Int, selected: Int, select: (Int) -> Unit, bonus: () -> Unit, open: () -> Unit, drop: Fighter?, message: String) {
    val pop by animateFloatAsState(if (drop == null) 1f else 1.06f, label = "drop-pop")
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("ВЫБЕРИ КЕЙС", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
            cases.forEachIndexed { index, box ->
                Card(Modifier.fillMaxWidth().clickable { select(index) }.border(if (selected == index) 2.dp else 0.dp, if (selected == index) Gold else Color.Transparent, RoundedCornerShape(14.dp)), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(box.emoji, fontSize = 30.sp)
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(box.title, color = White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(box.description, color = Color.LightGray, fontSize = 10.sp)
                        }
                        Text("${box.cost} 🪙", color = Gold, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Button(onClick = open, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold)) { Text("ОТКРЫТЬ ЗА ${cases[selected].cost} МОНЕТ", color = Navy, fontWeight = FontWeight.Black) }
            OutlinedButton(onClick = bonus, enabled = coins < 100 && !false, modifier = Modifier.fillMaxWidth()) { Text("БЕСПЛАТНЫЙ БОНУС +250") }
        }
        Card(Modifier.weight(1f).fillMaxHeight(), colors = CardDefaults.cardColors(containerColor = Color(0xCC172344)), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxSize().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("РЕЗУЛЬТАТ ОТКРЫТИЯ", color = Gold, fontWeight = FontWeight.Black, fontSize = 16.sp)
                Spacer(Modifier.height(6.dp))
                if (drop == null) {
                    Text(cases[selected].emoji, fontSize = 60.sp)
                    Text("Кейс ждёт тебя!", color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                } else {
                    Text(drop.emoji, fontSize = 66.sp, modifier = Modifier.scale(pop))
                    Text(drop.name, color = White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Text(drop.rarity.uppercase(), color = rarityColor(drop.rarity), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(7.dp))
                Text(message, color = Color(0xFFD0D9F4), textAlign = TextAlign.Center, fontSize = 11.sp)
                Text("Обычный 55% · редкий 28% · эпический 12% · легендарный 5%", color = Color.LightGray, fontSize = 9.sp, textAlign = TextAlign.Center)
                Text("Баланс: $coins 🪙", color = Gold, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CollectionPage(collection: Map<String, Int>, history: List<Fighter>) {
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.weight(1f)) {
            Text("МОИ БОЙЦЫ", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(8.dp))
            if (collection.isEmpty()) Text("Пока пусто. Открой первый кейс!", color = White)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(fighters.filter { collection.containsKey(it.name) }) { fighter ->
                    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(fighter.emoji, fontSize = 25.sp)
                        Text("  ${fighter.name} · ${fighter.rarity}", color = White, modifier = Modifier.weight(1f))
                        Text("×${collection[fighter.name]}", color = Gold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Column(Modifier.weight(1f)) {
            Text("ИСТОРИЯ ОТКРЫТИЙ", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(8.dp))
            if (history.isEmpty()) Text("Здесь появятся последние награды.", color = White)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(history.take(12)) { fighter ->
                    Text("${fighter.emoji}  ${fighter.name} — ${fighter.rarity}", color = White, modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).padding(10.dp))
                }
            }
        }
    }
}

private fun rollFighter(caseIndex: Int): Fighter {
    val roll = Random.nextInt(100)
    val rarity = when (caseIndex) {
        0 -> if (roll < 55) "Обычный" else if (roll < 83) "Редкий" else if (roll < 95) "Эпический" else "Легендарный"
        1 -> if (roll < 35) "Обычный" else if (roll < 70) "Редкий" else if (roll < 92) "Эпический" else "Легендарный"
        else -> if (roll < 15) "Обычный" else if (roll < 45) "Редкий" else if (roll < 80) "Эпический" else "Легендарный"
    }
    return fighters.filter { it.rarity == rarity }.random()
}

private fun rarityColor(rarity: String): Color = when (rarity) {
    "Редкий" -> Color(0xFF54C7FF)
    "Эпический" -> Color(0xFFCE8BFF)
    "Легендарный" -> Gold
    else -> Color(0xFFB8C2D9)
}
