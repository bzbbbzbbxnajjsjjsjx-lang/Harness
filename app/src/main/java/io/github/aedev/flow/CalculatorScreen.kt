package io.github.aedev.flow

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var operand1 by remember { mutableStateOf<Double?>(null) }
    var pendingOperator by remember { mutableStateOf<String?>(null) }
    var shouldResetDisplay by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }

    val isDark = MaterialTheme.colorScheme.isDark

    // Clear error state when user starts typing
    val clearError = { hasError = false }

    fun onDigitClick(digit: String) {
        clearError()
        if (shouldResetDisplay || display == "0") {
            display = digit
            shouldResetDisplay = false
        } else {
            display += digit
        }
    }

    fun onOperatorClick(operator: String) {
        clearError()
        val currentValue = display.toDoubleOrNull() ?: return

        if (pendingOperator != null && operand1 != null && !shouldResetDisplay) {
            // Calculate pending operation
            val result = calculate(operand1!!, currentValue, pendingOperator!!)
            if (result.isNaN() || result.isInfinite()) {
                display = "Error"
                hasError = true
                operand1 = null
                pendingOperator = null
                shouldResetDisplay = true
                return
            }
            display = formatResult(result)
            operand1 = result
        } else {
            operand1 = currentValue
        }

        pendingOperator = operator
        shouldResetDisplay = true
    }

    fun onEqualsClick() {
        clearError()
        val currentValue = display.toDoubleOrNull() ?: return
        if (pendingOperator != null && operand1 != null) {
            val result = calculate(operand1!!, currentValue, pendingOperator!!)
            if (result.isNaN() || result.isInfinite()) {
                display = "Error"
                hasError = true
            } else {
                display = formatResult(result)
            }
            operand1 = null
            pendingOperator = null
            shouldResetDisplay = true
        }
    }

    fun onClearClick() {
        display = "0"
        operand1 = null
        pendingOperator = null
        shouldResetDisplay = false
        hasError = false
    }

    fun onClearEntryClick() {
        display = "0"
        shouldResetDisplay = false
        hasError = false
    }

    fun onSignToggleClick() {
        clearError()
        val currentValue = display.toDoubleOrNull() ?: return
        display = formatResult(-currentValue)
    }

    fun onPercentClick() {
        clearError()
        val currentValue = display.toDoubleOrNull() ?: return
        display = formatResult(currentValue / 100)
    }

    fun onDecimalClick() {
        clearError()
        if (shouldResetDisplay) {
            display = "0."
            shouldResetDisplay = false
        } else if (!display.contains(".")) {
            display += "."
        }
    }

    fun onBackspaceClick() {
        clearError()
        if (display.length > 1 && display != "Error") {
            display = display.substring(0, display.length - 1)
        } else if (display != "Error") {
            display = "0"
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Display Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                shape = MaterialTheme.shapes.extraLarge,
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Text(
                        text = display,
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Normal,
                        color = if (hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                    )
                }
            }

            // Keypad
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Row 1: MC, M+, M-, MR, C, CE, Backspace, %
                KeyRow(
                    keys = listOf(
                        Key("MC", KeyType.Memory, onClick = { /* Memory clear */ }),
                        Key("M+", KeyType.Memory, onClick = { /* Memory add */ }),
                        Key("M-", KeyType.Memory, onClick = { /* Memory subtract */ }),
                        Key("MR", KeyType.Memory, onClick = { /* Memory recall */ }),
                        Key("C", KeyType.Function, onClick = onClearClick),
                        Key("CE", KeyType.Function, onClick = onClearEntryClick),
                        Key("⌫", KeyType.Function, onClick = onBackspaceClick),
                        Key("%", KeyType.Operator, onClick = onPercentClick),
                    )
                )

                // Row 2: 1/x, x², √x, ÷
                KeyRow(
                    keys = listOf(
                        Key("1/x", KeyType.Scientific, onClick = {
                            clearError()
                            val v = display.toDoubleOrNull() ?: return@Key
                            if (v != 0.0) display = formatResult(1.0 / v) else { display = "Error"; hasError = true }
                        }),
                        Key("x²", KeyType.Scientific, onClick = {
                            clearError()
                            val v = display.toDoubleOrNull() ?: return@Key
                            display = formatResult(v * v)
                        }),
                        Key("√x", KeyType.Scientific, onClick = {
                            clearError()
                            val v = display.toDoubleOrNull() ?: return@Key
                            if (v >= 0) display = formatResult(Math.sqrt(v)) else { display = "Error"; hasError = true }
                        }),
                        Key("÷", KeyType.Operator, onClick = { onOperatorClick("/") }),
                    )
                )

                // Row 3: 7, 8, 9, ×
                KeyRow(
                    keys = listOf(
                        Key("7", KeyType.Digit, onClick = { onDigitClick("7") }),
                        Key("8", KeyType.Digit, onClick = { onDigitClick("8") }),
                        Key("9", KeyType.Digit, onClick = { onDigitClick("9") }),
                        Key("×", KeyType.Operator, onClick = { onOperatorClick("*") }),
                    )
                )

                // Row 4: 4, 5, 6, -
                KeyRow(
                    keys = listOf(
                        Key("4", KeyType.Digit, onClick = { onDigitClick("4") }),
                        Key("5", KeyType.Digit, onClick = { onDigitClick("5") }),
                        Key("6", KeyType.Digit, onClick = { onDigitClick("6") }),
                        Key("−", KeyType.Operator, onClick = { onOperatorClick("-") }),
                    )
                )

                // Row 5: 1, 2, 3, +
                KeyRow(
                    keys = listOf(
                        Key("1", KeyType.Digit, onClick = { onDigitClick("1") }),
                        Key("2", KeyType.Digit, onClick = { onDigitClick("2") }),
                        Key("3", KeyType.Digit, onClick = { onDigitClick("3") }),
                        Key("+", KeyType.Operator, onClick = { onOperatorClick("+") }),
                    )
                )

                // Row 6: ±, 0, ., =
                KeyRow(
                    keys = listOf(
                        Key("±", KeyType.Function, onClick = onSignToggleClick),
                        Key("0", KeyType.Digit, onClick = { onDigitClick("0") }),
                        Key(".", KeyType.Digit, onClick = onDecimalClick),
                        Key("=", KeyType.Equals, onClick = onEqualsClick),
                    )
                )
            }
        }
    }
}

enum class KeyType {
    Digit,
    Operator,
    Equals,
    Function,
    Memory,
    Scientific
}

data class Key(
    val label: String,
    val type: KeyType,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KeyRow(keys: List<Key>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        keys.forEach { key ->
            CalculatorKey(key = key, modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CalculatorKey(
    key: Key,
    modifier: Modifier = Modifier
) {
    val (containerColor, contentColor) = when (key.type) {
        KeyType.Digit -> {
            val c = MaterialTheme.colorScheme.surfaceContainerHigh
            c to MaterialTheme.colorScheme.onSurface
        }
        KeyType.Operator -> {
            val c = MaterialTheme.colorScheme.primaryContainer
            c to MaterialTheme.colorScheme.onPrimaryContainer
        }
        KeyType.Equals -> {
            val c = MaterialTheme.colorScheme.primary
            c to MaterialTheme.colorScheme.onPrimary
        }
        KeyType.Function -> {
            val c = MaterialTheme.colorScheme.secondaryContainer
            c to MaterialTheme.colorScheme.onSecondaryContainer
        }
        KeyType.Memory -> {
            val c = MaterialTheme.colorScheme.surfaceContainer
            c to MaterialTheme.colorScheme.onSurfaceVariant
        }
        KeyType.Scientific -> {
            val c = MaterialTheme.colorScheme.tertiaryContainer
            c to MaterialTheme.colorScheme.onTertiaryContainer
        }
    }

    val fontWeight = when (key.type) {
        KeyType.Equals -> FontWeight.Bold
        KeyType.Operator -> FontWeight.Medium
        else -> FontWeight.Normal
    }

    val fontSize = when (key.type) {
        KeyType.Digit -> 32.sp
        KeyType.Operator, KeyType.Equals -> 28.sp
        else -> 20.sp
    }

    Button(
        onClick = key.onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.38f),
            disabledContentColor = contentColor.copy(alpha = 0.38f)
        ),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = ButtonDefaults.elevatedButtonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp,
            focusedElevation = 4.dp,
            hoveredElevation = 3.dp,
            disabledElevation = 0.dp
        )
    ) {
        Text(
            text = key.label,
            fontSize = fontSize,
            fontWeight = fontWeight,
            maxLines = 1,
            overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
        )
    }
}

private fun calculate(a: Double, b: Double, operator: String): Double {
    return when (operator) {
        "+" -> a + b
        "-" -> a - b
        "*" -> a * b
        "/" -> if (b != 0.0) a / b else Double.NaN
        else -> Double.NaN
    }
}

private fun formatResult(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "Error"
    // Remove trailing .0 for whole numbers
    return if (value == value.toLong()) value.toLong().toString() else value.toString()
}
