package de.johnny.calculator67

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

private val Bg = Color(0xFF10131B)
private val Panel = Color(0xFF1B2130)
private val Accent = Color(0xFF8B7CFF)
private val TextMain = Color(0xFFF4F5FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Calculator67App() }
    }
}

@Composable
private fun Calculator67App() {
    var expression by remember { mutableStateOf("") }
    var display by remember { mutableStateOf("0") }
    var secret by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Accent,
        onBackground = TextMain, onSurface = TextMain
    )) {
        if (secret) {
            TicTacToeScreen(onBack = { secret = false })
        } else {
            Column(
                Modifier.fillMaxSize().background(Bg).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("CALCULATOR", color = Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(
                    expression.ifEmpty { " " },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF9BA3B8), fontSize = 24.sp,
                    textAlign = TextAlign.End, maxLines = 2
                )
                Text(
                    display, modifier = Modifier.fillMaxWidth(),
                    color = if (error) Color(0xFFFF7777) else TextMain,
                    fontSize = 48.sp, fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End, maxLines = 1
                )
                val rows = listOf(
                    listOf("AC", "⌫", "(", ")"),
                    listOf("7", "8", "9", "÷"),
                    listOf("4", "5", "6", "×"),
                    listOf("1", "2", "3", "−"),
                    listOf("0", ".", "=", "+")
                )
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { key ->
                            val isAction = key in listOf("AC", "⌫", "=", "÷", "×", "−", "+")
                            Box(
                                Modifier.weight(1f).height(66.dp)
                                    .background(if (isAction) Color(0xFF303750) else Panel, RoundedCornerShape(18.dp))
                                    .clickable {
                                        error = false
                                        when (key) {
                                            "AC" -> { expression = ""; display = "0" }
                                            "⌫" -> { expression = expression.dropLast(1); display = expression.ifEmpty { "0" } }
                                            "=" -> {
                                                try {
                                                    val result = ExpressionParser(expression).parse()
                                                    if (!result.isFinite()) error("Ungültiges Ergebnis")
                                                    display = formatNumber(result)
                                                    expression = display
                                                    if (abs(result - 67.0) < 1e-10) secret = true
                                                } catch (_: Exception) {
                                                    display = "Fehler"; error = true
                                                }
                                            }
                                            else -> {
                                                val symbol = when (key) { "÷" -> "/"; "×" -> "*"; "−" -> "-"; else -> key }
                                                expression += symbol
                                                display = expression
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(key, color = if (isAction) Accent else TextMain, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Text("Tipp: Das Ergebnis 67 öffnet ein geheimes Spiel.", color = Color(0xFF747E96), fontSize = 11.sp)
            }
        }
    }
}

private fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else "%.8f".format(value).trimEnd('0').trimEnd('.')

private class ExpressionParser(private val input: String) {
    private var pos = 0
    fun parse(): Double {
        val value = expression()
        skipSpaces()
        require(pos == input.length) { "Unerwartetes Zeichen" }
        return value
    }
    private fun expression(): Double {
        var value = term()
        while (true) {
            skipSpaces()
            value = when {
                take('+') -> value + term()
                take('-') -> value - term()
                else -> return value
            }
        }
    }
    private fun term(): Double {
        var value = factor()
        while (true) {
            skipSpaces()
            value = when {
                take('*') -> value * factor()
                take('/') -> value / factor()
                else -> return value
            }
        }
    }
    private fun factor(): Double {
        skipSpaces()
        if (take('+')) return factor()
        if (take('-')) return -factor()
        if (take('(')) {
            val value = expression()
            skipSpaces()
            require(take(')')) { "Klammer fehlt" }
            return value
        }
        val start = pos
        var dots = 0
        while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
            if (input[pos] == '.') dots++
            require(dots <= 1) { "Ungültige Zahl" }
            pos++
        }
        require(pos > start) { "Zahl erwartet" }
        return input.substring(start, pos).toDouble()
    }
    private fun take(c: Char): Boolean {
        if (pos < input.length && input[pos] == c) { pos++; return true }
        return false
    }
    private fun skipSpaces() { while (pos < input.length && input[pos].isWhitespace()) pos++ }
}

@Composable
private fun TicTacToeScreen(onBack: () -> Unit) {
    var cells by remember { mutableStateOf(List(9) { "" }) }
    var turn by remember { mutableStateOf("X") }
    var winner by remember { mutableStateOf<String?>(null) }
    val lines = listOf(
        listOf(0,1,2), listOf(3,4,5), listOf(6,7,8),
        listOf(0,3,6), listOf(1,4,7), listOf(2,5,8),
        listOf(0,4,8), listOf(2,4,6)
    )
    fun outcome(board: List<String>): String? {
        lines.firstOrNull { line -> board[line[0]].isNotEmpty() && board[line[0]] == board[line[1]] && board[line[1]] == board[line[2]] }
            ?.let { return board[it[0]] }
        return if (board.all { it.isNotEmpty() }) "Unentschieden" else null
    }
    Column(
        Modifier.fillMaxSize().background(Bg).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("SECRET GAME", color = Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("Tic-Tac-Toe", color = TextMain, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(winner?.let { if (it == "Unentschieden") it else "Spieler $it gewinnt!" } ?: "Spieler $turn ist dran", color = Color(0xFFB7BED0), fontSize = 17.sp)
        Spacer(Modifier.height(22.dp))
        for (r in 0..2) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (c in 0..2) {
                    val i = r * 3 + c
                    Box(
                        Modifier.size(94.dp).background(Panel, RoundedCornerShape(16.dp))
                            .clickable(enabled = cells[i].isEmpty() && winner == null) {
                                val updated = cells.toMutableList()
                                updated[i] = turn
                                cells = updated
                                winner = outcome(updated)
                                turn = if (turn == "X") "O" else "X"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(cells[i], color = if (cells[i] == "X") Accent else Color(0xFF67D8C1), fontSize = 42.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(18.dp))
        Button(onClick = { cells = List(9) { "" }; turn = "X"; winner = null }) { Text("Neues Spiel") }
        TextButton(onClick = onBack) { Text("Zurück zum Rechner", color = Accent) }
    }
}
