package de.nickrock.offlinearcade

import android.os.Bundle
import android.content.SharedPreferences
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.random.Random

private val Bg = Color(0xFF0B1020)
private val Panel = Color(0xFF151D32)
private val Accent = Color(0xFF9BFF72)
private val Muted = Color(0xFF9AA7C2)
private val White = Color(0xFFF4F7FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("offline_arcade_progress", MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Accent, onPrimary = Color(0xFF101A0A),
                background = Bg, surface = Panel, onSurface = White
            )) { OfflineArcadeApp(prefs) }
        }
    }
}

private enum class GameKind(val title: String, val emoji: String, val category: String, val hint: String) {
    TAP("Tap Rush", "⚡", "Arcade", "Tippe so schnell du kannst."),
    MEMORY("Memory Mix", "🧠", "Puzzle", "Finde alle passenden Paare."),
    COLOR("Color Flash", "🎨", "Kopf", "Reagiere auf die richtige Farbe."),
    NUMBER("Number Hunt", "🔢", "Kopf", "Finde die gesuchte Zahl."),
    MATH("Math Sprint", "➕", "Kopf", "Löse kurze Rechen-Challenges."),
    WORD("Word Shuffle", "🔤", "Kopf", "Entwirre gemischte Wörter."),
    HIGHER("Higher or Lower", "⬆️", "Klassiker", "Wähle die größere Zahl."),
    ODD("Odd One Out", "👀", "Puzzle", "Finde das Symbol, das nicht passt."),
    RPS("Rock Paper Scissors", "✊", "Klassiker", "Schlage den Computer."),
    TTT("Tic Tac Toe", "⭕", "Klassiker", "Gewinne gegen den Computer."),
    SIMON("Simon Pattern", "🌈", "Puzzle", "Merke dir die Reihenfolge."),
    LIGHTS("Lights Out", "💡", "Puzzle", "Schalte alle Lichter aus."),
    SLIDE("Sliding Puzzle", "🧩", "Puzzle", "Ordne die Zahlen richtig."),
    MINES("Safe Tiles", "💣", "Arcade", "Finde sichere Felder."),
    SNAKE("Pocket Snake", "🐍", "Arcade", "Sammle die Snacks."),
    CONNECT("Connect Three", "🔴", "Klassiker", "Verbinde drei Zeichen."),
    MAZE("Mini Maze", "🌀", "Puzzle", "Finde den Weg zum Ziel."),
    SORT("Sort Rush", "📊", "Kopf", "Tippe immer die kleinste Zahl."),
    ESTIMATE("Closest Wins", "🎯", "Kopf", "Wähle den besten Schätzwert."),
    DODGE("Dodge Grid", "🟩", "Arcade", "Finde mehrere sichere Felder.")
}
private data class GameEntry(val id: Int, val kind: GameKind, val level: Int)
private val allGames = GameKind.values().flatMap { kind ->
    (1..50).map { level -> GameEntry(kind.ordinal * 50 + level - 1, kind, level) }
}

@Composable
private fun OfflineArcadeApp(prefs: SharedPreferences) {
    var completed by remember {
        mutableStateOf(prefs.getStringSet("done", emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet())
    }
    var selected by remember { mutableStateOf<GameEntry?>(null) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Alle") }
    val filtered = remember(query, category) {
        allGames.filter {
            (category == "Alle" || it.kind.category == category) &&
            (query.isBlank() || it.kind.title.contains(query, true) ||
                it.kind.hint.contains(query, true) || ("level " + it.level).contains(query, true))
        }
    }
    Surface(Modifier.fillMaxSize(), color = Bg) {
        val active = selected
        if (active == null) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("OFFLINE ARCADE", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("1000 Spiele.", color = White, fontSize = 29.sp, fontWeight = FontWeight.Black)
                        Text("Kein Internet nötig.", color = Muted, fontSize = 14.sp)
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎮", fontSize = 25.sp)
                            Text("1000", color = Accent, fontWeight = FontWeight.Black, fontSize = 18.sp)
                            Text("LEVEL", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Dein Fortschritt", color = White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(completed.size.toString() + "/1000", color = Accent, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = completed.size / 1000f,
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = Accent, trackColor = Color(0xFF2D3850)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Spiel oder Level suchen") }, shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("Alle", "Arcade", "Puzzle", "Kopf", "Klassiker").forEach {
                        FilterChip(selected = category == it, onClick = { category = it }, label = { Text(it, fontSize = 11.sp) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("SPIELEBIBLIOTHEK", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, modifier = Modifier.weight(1f))
                    Text(filtered.size.toString() + " verfügbar", color = Muted, fontSize = 11.sp)
                }
                Spacer(Modifier.height(6.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2), modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { entry ->
                        Card(
                            onClick = { selected = entry },
                            colors = CardDefaults.cardColors(containerColor = Panel),
                            shape = RoundedCornerShape(17.dp)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(entry.kind.emoji, fontSize = 25.sp)
                                    Spacer(Modifier.weight(1f))
                                    if (entry.id in completed) Text("✓", color = Accent, fontWeight = FontWeight.Black)
                                }
                                Spacer(Modifier.height(7.dp))
                                Text(entry.kind.title, color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Level " + entry.level, color = Accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(entry.kind.hint, color = Muted, fontSize = 11.sp, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        } else {
            GameScreen(active, active.id in completed, onBack = { selected = null }) {
                if (active.id !in completed) {
                    val updated = completed + active.id
                    completed = updated
                    prefs.edit().putStringSet("done", updated.map { it.toString() }.toSet()).apply()
                }
            }
        }
    }
}

@Composable
private fun GameScreen(entry: GameEntry, alreadyDone: Boolean, onBack: () -> Unit, onWin: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack) { Text("← Zurück") }
            Spacer(Modifier.weight(1f))
            Text("OFFLINE", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text(entry.kind.emoji + "  " + entry.kind.title, color = White, fontSize = 27.sp, fontWeight = FontWeight.Black)
        Text("LEVEL " + entry.level + " / 50  ·  " + entry.kind.category.uppercase(), color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(entry.kind.hint, color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp)) { GamePanel(entry, onWin) }
        }
        if (alreadyDone) {
            Spacer(Modifier.height(10.dp))
            Text("✓ Dieses Level wurde bereits geschafft.", color = Accent, fontSize = 13.sp)
        }
    }
}

@Composable
private fun GamePanel(entry: GameEntry, onWin: () -> Unit) {
    var finished by remember(entry.id) { mutableStateOf(false) }
    val finish: () -> Unit = { if (!finished) { finished = true; onWin() } }
    when (entry.kind) {
        GameKind.TAP -> TapRush(entry, finish)
        GameKind.MEMORY -> MemoryGame(entry, finish)
        GameKind.RPS -> RpsGame(entry, finish)
        GameKind.TTT -> TicTacToeGame(entry, finish)
        GameKind.SIMON -> SimonGame(entry, finish)
        GameKind.LIGHTS -> LightsOutGame(entry, finish)
        GameKind.SLIDE -> SlidingGame(entry, finish)
        GameKind.MINES -> MinesGame(entry, finish)
        GameKind.SNAKE -> SnakeGame(entry, finish)
        GameKind.CONNECT -> ConnectThreeGame(entry, finish)
        GameKind.MAZE -> MazeGame(entry, finish)
        GameKind.DODGE -> DodgeGame(entry, finish)
        else -> QuickChoiceGame(entry, finish)
    }
    if (finished) {
        Spacer(Modifier.height(14.dp))
        Text("LEVEL GESCHAFFT! ✨", color = Accent, fontSize = 20.sp, fontWeight = FontWeight.Black)
        Text("Fortschritt wurde auf diesem Gerät gespeichert.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun GameButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick, modifier = modifier, shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF283653), contentColor = White),
        contentPadding = PaddingValues(8.dp)
    ) { Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
}

@Composable
private fun TapRush(entry: GameEntry, onWin: () -> Unit) {
    var count by remember(entry.id) { mutableIntStateOf(0) }
    val goal = 12 + entry.level / 5
    Text("Schaffe " + goal + " Taps. Bereit?", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(12.dp))
    Text(count.toString() + " / " + goal, color = Accent, fontSize = 30.sp, fontWeight = FontWeight.Black)
    Spacer(Modifier.height(10.dp))
    GameButton("TAP!", { count++; if (count >= goal) onWin() }, Modifier.fillMaxWidth().height(66.dp))
}

private data class Question(val prompt: String, val options: List<String>, val correct: Int)

private fun makeQuestion(kind: GameKind, seed: Int, level: Int, round: Int): Question {
    val r = Random(seed * 97 + round * 7919 + 31)
    return when (kind) {
        GameKind.COLOR -> {
            val colors = listOf("ROT", "BLAU", "GRÜN", "GELB")
            val target = colors[r.nextInt(colors.size)]
            val opts = colors.shuffled(r)
            Question("Tippe auf: " + target, opts, opts.indexOf(target))
        }
        GameKind.NUMBER -> {
            val target = r.nextInt(10, 80 + level)
            val nums = (listOf(target) + List(3) { r.nextInt(1, 100 + level) }).distinct().take(4).let { base ->
                (base + List(4 - base.size) { target + it + 2 }).take(4)
            }.shuffled(r)
            val opts = nums.map { it.toString() }
            Question("Finde die Zahl  " + target, opts, opts.indexOf(target.toString()))
        }
        GameKind.MATH -> {
            val a = r.nextInt(2, 15 + level)
            val b = r.nextInt(2, 12 + level / 2)
            val multiply = level > 15 && r.nextBoolean()
            val answer = if (multiply) a * b else a + b
            val nums = (listOf(answer, answer + 2, answer - 1, answer + 5) + List(4) { answer + it + 11 }).distinct().take(4).shuffled(r)
            val opts = nums.map { it.toString() }
            Question(if (multiply) a.toString() + " × " + b + " = ?" else a.toString() + " + " + b + " = ?", opts, opts.indexOf(answer.toString()))
        }
        GameKind.WORD -> {
            val words = listOf("APFEL", "KATZE", "FENSTER", "SONNE", "BANANE", "HUND", "GARTEN", "WOLKE")
            val word = words[r.nextInt(words.size)]
            val opts = (listOf(word) + words.filter { it != word }.shuffled(r).take(3)).shuffled(r)
            val scrambled = word.toList().shuffled(r).joinToString("")
            Question("Entwirre das Wort: " + scrambled, opts, opts.indexOf(word))
        }
        GameKind.HIGHER -> {
            val a = r.nextInt(1, 300 + level * 4)
            var b = r.nextInt(1, 300 + level * 4)
            if (a == b) b++
            val opts = listOf(a.toString(), b.toString()).shuffled(r)
            val correct = if (a > b) a.toString() else b.toString()
            Question("Welche Zahl ist größer?", opts, opts.indexOf(correct))
        }
        GameKind.ODD -> {
            val groups = listOf(
                listOf("🐶", "🐱", "🐼", "🚗"),
                listOf("🍎", "🍐", "🍌", "⚽"),
                listOf("🚲", "🚌", "🚕", "🐸"),
                listOf("⭐", "🌙", "☀️", "🍕")
            )
            val source = groups[r.nextInt(groups.size)]
            val odd = source.last()
            val opts = source.shuffled(r)
            Question("Welches Symbol passt nicht dazu?", opts, opts.indexOf(odd))
        }
        GameKind.SORT -> {
            val nums = List(4) { r.nextInt(1, 1000 + level * 10) }.distinct().let { (it + List(4) { n -> n + 4 }).take(4) }.shuffled(r)
            val opts = nums.map { it.toString() }
            Question("Tippe die kleinste Zahl.", opts, opts.indexOf(nums.minOrNull().toString()))
        }
        GameKind.ESTIMATE -> {
            val target = 100 + level * 7
            val nums = listOf(target - 19, target + 4, target + 28, target - 40).shuffled(r)
            val opts = nums.map { it.toString() }
            Question("Welche Zahl liegt am nächsten bei " + target + "?", opts, opts.indexOf((target + 4).toString()))
        }
        else -> Question("Wähle die richtige Antwort.", listOf("A", "B", "C", "D"), 0)
    }
}

@Composable
private fun QuickChoiceGame(entry: GameEntry, onWin: () -> Unit) {
    var round by remember(entry.id) { mutableIntStateOf(0) }
    var feedback by remember(entry.id) { mutableStateOf("Wähle die richtige Antwort.") }
    val goal = 5 + entry.level / 10
    val question = remember(entry.id, round) { makeQuestion(entry.kind, entry.id, entry.level, round) }
    Text("Runde " + (round + 1) + " von " + goal, color = Accent, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(9.dp))
    Text(question.prompt, color = White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(12.dp))
    question.options.forEachIndexed { index, option ->
        GameButton(option, {
            if (index == question.correct) {
                feedback = "Richtig! Weiter so."
                if (round + 1 >= goal) onWin() else round++
            } else feedback = "Nicht ganz. Versuch es noch einmal!"
        }, Modifier.fillMaxWidth().padding(vertical = 3.dp).height(48.dp))
    }
    Spacer(Modifier.height(8.dp))
    Text(feedback, color = Muted, fontSize = 13.sp)
}

@Composable
private fun MemoryGame(entry: GameEntry, onWin: () -> Unit) {
    val pairs = 3 + entry.level / 25
    val symbols = listOf("🐱", "🍀", "🚀", "🎧", "🌙", "🍓", "⚽", "🐸")
    val cards = remember(entry.id) { (0 until pairs).flatMap { listOf(symbols[it], symbols[it]) }.shuffled(Random(entry.id)) }
    var opened by remember(entry.id) { mutableStateOf(listOf<Int>()) }
    var matched by remember(entry.id) { mutableStateOf(setOf<Int>()) }
    var turns by remember(entry.id) { mutableIntStateOf(0) }
    Text("Finde " + pairs + " Paare. Züge: " + turns, color = Accent, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    repeat((cards.size + 3) / 4) { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(4) { col ->
                val i = row * 4 + col
                if (i < cards.size) {
                    val visible = i in matched || i in opened
                    GameButton(if (visible) cards[i] else "?", {
                        if (i !in matched && i !in opened && opened.size < 2) {
                            val next = opened + i
                            opened = next
                            if (next.size == 2) {
                                turns++
                                if (cards[next[0]] == cards[next[1]]) {
                                    matched = matched + next
                                    opened = emptyList()
                                    if (matched.size == cards.size) onWin()
                                }
                            }
                        }
                    }, Modifier.weight(1f).height(62.dp))
                } else Spacer(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(5.dp))
    }
    if (opened.size == 2) OutlinedButton(onClick = { opened = emptyList() }, modifier = Modifier.fillMaxWidth()) {
        Text("Karten umdrehen")
    }
}

@Composable
private fun RpsGame(entry: GameEntry, onWin: () -> Unit) {
    var wins by remember(entry.id) { mutableIntStateOf(0) }
    var played by remember(entry.id) { mutableIntStateOf(0) }
    var message by remember(entry.id) { mutableStateOf("Schlage den Computer 3-mal.") }
    Text("Siege: " + wins + " / 3", color = Accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    listOf("✊  Stein", "✋  Papier", "✌️  Schere").forEachIndexed { choice, label ->
        GameButton(label, {
            val cpu = Random(entry.id + played * 17 + wins).nextInt(3)
            val result = when {
                choice == cpu -> 0
                (choice == 0 && cpu == 2) || (choice == 1 && cpu == 0) || (choice == 2 && cpu == 1) -> 1
                else -> -1
            }
            played++
            if (result > 0) wins++
            if (result == 1) message = "Punkt für dich!"
            else if (result == 0) message = "Unentschieden."
            else { wins = 0; message = "Der Computer gewinnt. Neuer Versuch!" }
            if (wins >= 3) onWin()
        }, Modifier.fillMaxWidth().padding(vertical = 3.dp).height(48.dp))
    }
    Text(message, color = Muted, fontSize = 13.sp)
}

@Composable
private fun TicTacToeGame(entry: GameEntry, onWin: () -> Unit) {
    var board by remember(entry.id) { mutableStateOf(List(9) { "" }) }
    var message by remember(entry.id) { mutableStateOf("Du bist X. Gewinne eine Reihe!") }
    Text(message, color = Accent, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
    repeat(3) { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(3) { col ->
                val i = row * 3 + col
                GameButton(board[i].ifBlank { " " }, {
                    if (board[i].isBlank()) {
                        val next = board.toMutableList()
                        next[i] = "X"
                        if (hasLine(next, "X")) { board = next; onWin() }
                        else {
                            val free = next.indices.filter { next[it].isBlank() }
                            if (free.isNotEmpty()) next[free.random(Random(entry.id + next.count { it.isNotBlank() }))] = "O"
                            board = next
                            if (hasLine(next, "O") || free.isEmpty()) {
                                message = "Neue Runde! Finde eine Reihe."
                                board = List(9) { "" }
                            }
                        }
                    }
                }, Modifier.weight(1f).height(66.dp))
            }
        }
        Spacer(Modifier.height(5.dp))
    }
}
private fun hasLine(b: List<String>, s: String): Boolean {
    val lines = listOf(listOf(0,1,2),listOf(3,4,5),listOf(6,7,8),listOf(0,3,6),listOf(1,4,7),listOf(2,5,8),listOf(0,4,8),listOf(2,4,6))
    return lines.any { line -> line.all { b[it] == s } }
}

@Composable
private fun SimonGame(entry: GameEntry, onWin: () -> Unit) {
    val colors = listOf("🔴", "🔵", "🟢", "🟡")
    val length = 4 + entry.level / 15
    val sequence = remember(entry.id) { List(length) { Random(entry.id * 31 + it).nextInt(4) } }
    var position by remember(entry.id) { mutableIntStateOf(0) }
    var message by remember(entry.id) { mutableStateOf("Merke dir die Reihenfolge und tippe sie nach.") }
    Text("Merke dir: " + sequence.joinToString("  ") { colors[it] }, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    Text("Schritt " + (position + 1) + " von " + length, color = Accent)
    Spacer(Modifier.height(8.dp))
    colors.forEachIndexed { index, color ->
        GameButton(color, {
            if (sequence[position] == index) {
                position++
                if (position >= length) onWin() else message = "Richtig! Weiter."
            } else { position = 0; message = "Fast! Die Reihenfolge beginnt von vorn." }
        }, Modifier.fillMaxWidth().padding(vertical = 3.dp).height(47.dp))
    }
    Text(message, color = Muted, fontSize = 12.sp)
}

private fun toggleLights(board: List<Boolean>, index: Int): List<Boolean> {
    val next = board.toMutableList()
    val row = index / 3
    val col = index % 3
    for (i in 0..8) {
        val r = i / 3; val c = i % 3
        if ((r == row && c == col) || abs(r - row) + abs(c - col) == 1) next[i] = !next[i]
    }
    return next
}

@Composable
private fun LightsOutGame(entry: GameEntry, onWin: () -> Unit) {
    val start = remember(entry.id) {
        var b = List(9) { false }
        repeat(2 + entry.level / 25) { step -> b = toggleLights(b, Random(entry.id + step * 13).nextInt(9)) }
        if (b.none { it }) b = toggleLights(b, 4)
        b
    }
    var board by remember(entry.id) { mutableStateOf(start) }
    Text("Schalte alle 9 Lichter aus.", color = Accent, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    repeat(3) { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(3) { col ->
                val i = row * 3 + col
                GameButton(if (board[i]) "💡" else "·", {
                    val next = toggleLights(board, i)
                    board = next
                    if (next.none { it }) onWin()
                }, Modifier.weight(1f).height(65.dp))
            }
        }
        Spacer(Modifier.height(5.dp))
    }
}

@Composable
private fun SlidingGame(entry: GameEntry, onWin: () -> Unit) {
    val goal = listOf(1,2,3,4,5,6,7,8,0)
    var board by remember(entry.id) { mutableStateOf(listOf(1,2,3,4,5,6,0,7,8)) }
    Text("Ordne die Zahlen von 1 bis 8. Das leere Feld ist 0.", color = Accent, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    repeat(3) { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(3) { col ->
                val i = row * 3 + col
                val value = board[i]
                GameButton(if (value == 0) " " else value.toString(), {
                    val blank = board.indexOf(0)
                    if (abs(blank / 3 - i / 3) + abs(blank % 3 - i % 3) == 1) {
                        val next = board.toMutableList()
                        next[blank] = next[i]; next[i] = 0
                        board = next
                        if (next == goal) onWin()
                    }
                }, Modifier.weight(1f).height(65.dp))
            }
        }
        Spacer(Modifier.height(5.dp))
    }
}

@Composable
private fun MinesGame(entry: GameEntry, onWin: () -> Unit) {
    val bombs = remember(entry.id) { (0 until 25).shuffled(Random(entry.id + 555)).take(5).toSet() }
    var opened by remember(entry.id) { mutableStateOf(setOf<Int>()) }
    var message by remember(entry.id) { mutableStateOf("Öffne 8 sichere Felder. Fünf Felder sind Fallen.") }
    Text("Sichere Felder: " + opened.size + " / 8", color = Accent, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    repeat(5) { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(5) { col ->
                val i = row * 5 + col
                GameButton(if (i in opened) "✓" else "?", {
                    if (i !in opened) {
                        if (i in bombs) { opened = emptySet(); message = "Falle gefunden! Versuch es noch einmal." }
                        else { opened = opened + i; if (opened.size >= 8) onWin(); message = "Gut gemacht. Weiter!" }
                    }
                }, Modifier.weight(1f).height(52.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
    }
    Text(message, color = Muted, fontSize = 12.sp)
}

@Composable
private fun SnakeGame(entry: GameEntry, onWin: () -> Unit) {
    var head by remember(entry.id) { mutableIntStateOf(12) }
    var food by remember(entry.id) { mutableIntStateOf(18) }
    var eaten by remember(entry.id) { mutableIntStateOf(0) }
    val goal = 3 + entry.level / 20
    Text("Snacks: " + eaten + " / " + goal, color = Accent, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    repeat(5) { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(5) { col ->
                val i = row * 5 + col
                val mark = when (i) { head -> "🟩"; food -> "🍎"; else -> "·" }
                GameButton(mark, {
                    moveSnake(i, food, { head = it }, { food = it }, { eaten = it }, eaten, goal, onWin)
                }, Modifier.weight(1f).height(45.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf("←" to -1, "↑" to -5, "↓" to 5, "→" to 1).forEach { (label, delta) ->
            GameButton(label, {
                val next = head + delta
                val valid = next in 0..24 && !(delta == -1 && head % 5 == 0) &&
                    !(delta == 1 && head % 5 == 4) &&
                    !(delta == -5 && head / 5 == 0) && !(delta == 5 && head / 5 == 4)
                if (valid) moveSnake(next, food, { head = it }, { food = it }, { eaten = it }, eaten, goal, onWin)
            }, Modifier.weight(1f))
        }
    }
}
private fun moveSnake(next: Int, food: Int, setHead: (Int) -> Unit, setFood: (Int) -> Unit, setEaten: (Int) -> Unit, eaten: Int, goal: Int, onWin: () -> Unit) {
    setHead(next)
    if (next == food) {
        val count = eaten + 1
        setEaten(count)
        if (count >= goal) onWin()
        setFood((0..24).filter { it != next }.random(Random(next * 53 + count)))
    }
}

@Composable
private fun ConnectThreeGame(entry: GameEntry, onWin: () -> Unit) {
    var board by remember(entry.id) { mutableStateOf(List(16) { "" }) }
    var message by remember(entry.id) { mutableStateOf("Setze X. Verbinde drei in einer Linie.") }
    Text(message, color = Accent, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    repeat(4) { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(4) { col ->
                val i = row * 4 + col
                GameButton(board[i].ifBlank { "·" }, {
                    if (board[i].isBlank()) {
                        val next = board.toMutableList()
                        next[i] = "X"
                        if (hasConnectThree(next, "X")) { board = next; onWin() }
                        else {
                            val empty = next.indices.filter { next[it].isBlank() }
                            if (empty.isNotEmpty()) next[empty.random(Random(entry.id + next.count { it.isNotBlank() }))] = "O"
                            board = next
                            if (hasConnectThree(next, "O") || empty.isEmpty()) { board = List(16) { "" }; message = "Neue Runde. Du bist X!" }
                        }
                    }
                }, Modifier.weight(1f).height(55.dp))
            }
        }
        Spacer(Modifier.height(5.dp))
    }
}
private fun hasConnectThree(b: List<String>, mark: String): Boolean {
    for (r in 0..3) for (c in 0..3) {
        val i = r * 4 + c
        if (c <= 1 && b[i] == mark && b[i + 1] == mark && b[i + 2] == mark) return true
        if (r <= 1 && b[i] == mark && b[i + 4] == mark && b[i + 8] == mark) return true
        if (r <= 1 && c <= 1 && b[i] == mark && b[i + 5] == mark && b[i + 10] == mark) return true
        if (r <= 1 && c >= 2 && b[i] == mark && b[i + 3] == mark && b[i + 6] == mark) return true
    }
    return false
}

@Composable
private fun MazeGame(entry: GameEntry, onWin: () -> Unit) {
    val walls = setOf(1,2,3,5,6,7,9,10,11)
    var position by remember(entry.id) { mutableIntStateOf(0) }
    Text("Führe den Punkt von START zum ZIEL.", color = Accent, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    repeat(4) { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(4) { col ->
                val i = row * 4 + col
                val mark = when { i == position -> "🟢"; i == 0 -> "S"; i == 15 -> "🏁"; i in walls -> "■"; else -> "·" }
                GameButton(mark, {}, Modifier.weight(1f).height(54.dp))
            }
        }
        Spacer(Modifier.height(5.dp))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf("←" to -1, "↑" to -4, "↓" to 4, "→" to 1).forEach { (label, delta) ->
            GameButton(label, {
                val next = position + delta
                val valid = next in 0..15 && !(delta == -1 && position % 4 == 0) &&
                    !(delta == 1 && position % 4 == 3) && next !in walls
                if (valid) { position = next; if (next == 15) onWin() }
            }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun DodgeGame(entry: GameEntry, onWin: () -> Unit) {
    var round by remember(entry.id) { mutableIntStateOf(0) }
    var danger by remember(entry.id) { mutableIntStateOf(Random(entry.id).nextInt(9)) }
    var message by remember(entry.id) { mutableStateOf("Finde ein sicheres Feld. Das Fallenfeld wechselt.") }
    val goal = 6 + entry.level / 10
    Text("Sichere Treffer: " + round + " / " + goal, color = Accent, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    repeat(3) { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(3) { col ->
                val i = row * 3 + col
                GameButton("?", {
                    if (i == danger) { round = 0; message = "Das war die Falle. Neuer Versuch!" }
                    else {
                        round++
                        message = "Sicher! Weiter."
                        danger = Random(entry.id * 17 + round * 73 + i).nextInt(9)
                        if (round >= goal) onWin()
                    }
                }, Modifier.weight(1f).height(66.dp))
            }
        }
        Spacer(Modifier.height(5.dp))
    }
    Text(message, color = Muted, fontSize = 12.sp)
}
