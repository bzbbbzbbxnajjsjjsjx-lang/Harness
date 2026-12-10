package io.github.aedev.flow

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var operand1 by remember { mutableStateOf<Double?>(null) }
    var pendingOperator by remember { mutableStateOf<String?>(null) }
    var shouldResetDisplay by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }
    var memoryValue by remember { mutableStateOf(0.0) }
    var showMemoryIndicator by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val view = LocalView.current
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator }
    val scope = rememberCoroutineScope()

    // Display animation
    val displayAlpha = animateFloatAsState(
        targetValue = if (hasError) 0.5f else 1f,
        animationSpec = tween(150)
    )

    // Memory indicator animation
    val memoryIndicatorAlpha = animateFloatAsState(
        targetValue = if (showMemoryIndicator && memoryValue != 0.0) 1f else 0f,
        animationSpec = tween(200)
    )

    // Error shake animation
    val shakeOffset = animateFloatAsState(
        targetValue = if (hasError) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f)
    )

    // Derived state for dynamic button sizing
    val keyHeight by remember {
        derivedStateOf { calculateKeyHeight(view) }
    }

    fun hapticFeedback(style: Int = android.view.HapticFeedbackConstants.VIRTUAL_KEY) {
        scope.launch {
            view.performHapticFeedback(style)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        } else {
            vibrator.vibrate(10)
        }
    }

    fun onDigitClick(digit: String) {
        hapticFeedback()
        if (shouldResetDisplay || display == "0") {
            display = digit
            shouldResetDisplay = false
        } else if (display.length < 15) {
            display += digit
        }
    }

    fun onOperatorClick(operator: String) {
        hapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
        val currentValue = display.toDoubleOrNull() ?: return

        if (pendingOperator != null && operand1 != null && !shouldResetDisplay) {
            val result = calculate(operand1!!, currentValue, pendingOperator!!)
            if (result.isNaN() || result.isInfinite()) {
                showError()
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
        hapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
        val currentValue = display.toDoubleOrNull() ?: return
        if (pendingOperator != null && operand1 != null) {
            val result = calculate(operand1!!, currentValue, pendingOperator!!)
            if (result.isNaN() || result.isInfinite()) {
                showError()
            } else {
                display = formatResult(result)
            }
            operand1 = null
            pendingOperator = null
            shouldResetDisplay = true
        }
    }

    fun showError() {
        display = "Error"
        hasError = true
        scope.launch {
            try {
                kotlinx.coroutines.delay(800)
            } catch (e: InterruptedException) {
                return@launch
            }
            hasError = false
        }
    }

    fun onClearClick() {
        hapticFeedback()
        display = "0"
        operand1 = null
        pendingOperator = null
        shouldResetDisplay = false
        hasError = false
    }

    fun onClearEntryClick() {
        hapticFeedback()
        display = "0"
        shouldResetDisplay = false
        hasError = false
    }

    fun onSignToggleClick() {
        hapticFeedback()
        val currentValue = display.toDoubleOrNull() ?: return
        display = formatResult(-currentValue)
    }

    fun onPercentClick() {
        hapticFeedback()
        val currentValue = display.toDoubleOrNull() ?: return
        display = formatResult(currentValue / 100)
    }

    fun onDecimalClick() {
        hapticFeedback()
        if (shouldResetDisplay) {
            display = "0."
            shouldResetDisplay = false
        } else if (!display.contains(".") && display.length < 15) {
            display += "."
        }
    }

    fun onBackspaceClick() {
        hapticFeedback()
        if (display.length > 1 && display != "Error") {
            display = display.substring(0, display.length - 1)
        } else if (display != "Error") {
            display = "0"
        }
    }

    // Memory operations
    fun onMemoryClear() {
        hapticFeedback()
        memoryValue = 0.0
        showMemoryIndicator = true
        scope.launch {
            try { kotlinx.coroutines.delay(1000) } catch (_: InterruptedException) {}
            showMemoryIndicator = false
        }
    }

    fun onMemoryAdd() {
        hapticFeedback()
        val currentValue = display.toDoubleOrNull() ?: return
        memoryValue += currentValue
        showMemoryIndicator = true
        scope.launch {
            try { kotlinx.coroutines.delay(1000) } catch (_: InterruptedException) {}
            showMemoryIndicator = false
        }
    }

    fun onMemorySubtract() {
        hapticFeedback()
        val currentValue = display.toDoubleOrNull() ?: return
        memoryValue -= currentValue
        showMemoryIndicator = true
        scope.launch {
            try { kotlinx.coroutines.delay(1000) } catch (_: InterruptedException) {}
            showMemoryIndicator = false
        }
    }

    fun onMemoryRecall() {
        hapticFeedback()
        display = formatResult(memoryValue)
        shouldResetDisplay = true
        showMemoryIndicator = true
        scope.launch {
            try { kotlinx.coroutines.delay(1000) } catch (_: InterruptedException) {}
            showMemoryIndicator = false
        }
    }

    // Scientific operations
    fun onReciprocal() {
        hapticFeedback()
        val v = display.toDoubleOrNull() ?: return
        if (v != 0.0) display = formatResult(1.0 / v) else showError()
    }

    fun onSquare() {
        hapticFeedback()
        val v = display.toDoubleOrNull() ?: return
        display = formatResult(v * v)
    }

    fun onSqrt() {
        hapticFeedback()
        val v = display.toDoubleOrNull() ?: return
        if (v >= 0) display = formatResult(Math.sqrt(v)) else showError()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        BoxWithConstraints { constraints ->
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Memory indicator
                AnimatedVisibility(
                    visible = showMemoryIndicator && memoryValue != 0.0,
                    enter = fadeIn(animationSpec = tween(200)) + slideInVertically(initialOffsetY = { -40 }, animationSpec = tween(200)),
                    exit = fadeOut(animationSpec = tween(200)) + slideOutVertically(targetOffsetY = { -40 }, animationSpec = tween(200))
                ) {
                    Text(
                        text = "M",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // Display Card with expressive elevation
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .graphicsLayer {
                            translationX = if (hasError) (shakeOffset.value * 8f) else 0f
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = MaterialTheme.shapes.extraLarge,
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 12.dp,
                        focusedElevation = 12.dp
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .minHeight(120.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Text(
                            text = display,
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Normal,
                            color = if (hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                            modifier = Modifier
                                .alpha(displayAlpha.value)
                                .animateContentSize()
                        )
                    }
                }

                // Pending operation indicator
                if (pendingOperator != null && operand1 != null) {
                    Text(
                        text = "${formatResult(operand1!!)} ${operatorSymbol(pendingOperator!!)}",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                // Keypad
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Row 1: Memory functions
                    KeyRow(
                        keys = listOf(
                            Key("MC", KeyType.Memory, onClick = onMemoryClear),
                            Key("M+", KeyType.Memory, onClick = onMemoryAdd),
                            Key("M-", KeyType.Memory, onClick = onMemorySubtract),
                            Key("MR", KeyType.Memory, onClick = onMemoryRecall),
                            Key("C", KeyType.Function, onClick = onClearClick),
                            Key("CE", KeyType.Function, onClick = onClearEntryClick),
                            Key("⌫", KeyType.Function, onClick = onBackspaceClick),
                            Key("%", KeyType.Function, onClick = onPercentClick),
                        ),
                        keyHeight = keyHeight
                    )

                    // Row 2: Scientific functions
                    KeyRow(
                        keys = listOf(
                            Key("1/x", KeyType.Scientific, onClick = onReciprocal),
                            Key("x²", KeyType.Scientific, onClick = onSquare),
                            Key("√x", KeyType.Scientific, onClick = onSqrt),
                            Key("÷", KeyType.Operator, onClick = { onOperatorClick("/") }),
                        ),
                        keyHeight = keyHeight
                    )

                    // Row 3: 7, 8, 9, ×
                    KeyRow(
                        keys = listOf(
                            Key("7", KeyType.Digit, onClick = { onDigitClick("7") }),
                            Key("8", KeyType.Digit, onClick = { onDigitClick("8") }),
                            Key("9", KeyType.Digit, onClick = { onDigitClick("9") }),
                            Key("×", KeyType.Operator, onClick = { onOperatorClick("*") }),
                        ),
                        keyHeight = keyHeight
                    )

                    // Row 4: 4, 5, 6, -
                    KeyRow(
                        keys = listOf(
                            Key("4", KeyType.Digit, onClick = { onDigitClick("4") }),
                            Key("5", KeyType.Digit, onClick = { onDigitClick("5") }),
                            Key("6", KeyType.Digit, onClick = { onDigitClick("6") }),
                            Key("−", KeyType.Operator, onClick = { onOperatorClick("-") }),
                        ),
                        keyHeight = keyHeight
                    )

                    // Row 5: 1, 2, 3, +
                    KeyRow(
                        keys = listOf(
                            Key("1", KeyType.Digit, onClick = { onDigitClick("1") }),
                            Key("2", KeyType.Digit, onClick = { onDigitClick("2") }),
                            Key("3", KeyType.Digit, onClick = { onDigitClick("3") }),
                            Key("+", KeyType.Operator, onClick = { onOperatorClick("+") }),
                        ),
                        keyHeight = keyHeight
                    )

                    // Row 6: ±, 0, ., =
                    KeyRow(
                        keys = listOf(
                            Key("±", KeyType.Function, onClick = onSignToggleClick),
                            Key("0", KeyType.Digit, onClick = { onDigitClick("0") }),
                            Key(".", KeyType.Digit, onClick = onDecimalClick),
                            Key("=", KeyType.Equals, onClick = onEqualsClick),
                        ),
                        keyHeight = keyHeight
                    )
                }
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
fun KeyRow(
    keys: List<Key>,
    keyHeight: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        keys.forEach { key ->
            CalculatorKey(key = key, keyHeight = keyHeight, modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CalculatorKey(
    key: Key,
    keyHeight: Float,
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

    var pressed by remember { mutableStateOf(false) }
    val animatedElevation = animateDpAsState(
        targetValue = if (pressed) 8.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 400f)
    )

    Button(
        onClick = {
            pressed = true
            key.onClick()
            pressed = false
        },
        modifier = modifier
            .fillMaxWidth()
            .height(keyHeight.dp)
            .padding(horizontal = 2.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.38f),
            disabledContentColor = contentColor.copy(alpha = 0.38f)
        ),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = ButtonDefaults.elevatedButtonElevation(
            defaultElevation = animatedElevation.value,
            pressedElevation = 8.dp,
            focusedElevation = 6.dp,
            hoveredElevation = 4.dp,
            disabledElevation = 0.dp
        ),
        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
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

private fun calculateKeyHeight(view: View): Float {
    val screenHeight = view.height.toFloat()
    val availableHeight = screenHeight * 0.65f // 65% of screen for keypad
    val rowCount = 6
    val spacing = 10f * (rowCount - 1) + 12f // row spacing + margins
    return ((availableHeight - spacing) / rowCount).coerceIn(56f, 80f)
}

private fun operatorSymbol(op: String): String {
    return when (op) {
        "+" -> "+"
        "-" -> "−"
        "*" -> "×"
        "/" -> "÷"
        else -> op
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
    return if (value == value.toLong()) value.toLong().toString() else value.toString()
}
