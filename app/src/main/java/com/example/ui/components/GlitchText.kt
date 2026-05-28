package com.example.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun GlitchText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    style: TextStyle = TextStyle.Default,
    glitchIntensity: Float = 0.15f
) {
    var displayedText by remember(text) { mutableStateOf(text) }

    LaunchedEffect(text) {
        while (true) {
            delay(Random.nextLong(1500, 4000)) // Time between glitch bursts
            
            // Perform 2-3 fast glitched frames
            for (i in 0..Random.nextInt(2, 4)) {
                displayedText = text.map { char ->
                    if (char == ' ' || Random.nextFloat() > glitchIntensity) {
                        char
                    } else {
                        // Replace with glitch character
                        listOf('Ø', 'ß', '∆', '‡', '1', '0', '▰', '▱', '[', ']', '!', 'v', 'e', 'i', 'l').random()
                    }
                }.joinToString("")
                delay(80)
            }
            // Return to normal
            displayedText = text
        }
    }

    Text(
        text = displayedText,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        style = style.copy(fontFamily = FontFamily.Monospace)
    )
}
