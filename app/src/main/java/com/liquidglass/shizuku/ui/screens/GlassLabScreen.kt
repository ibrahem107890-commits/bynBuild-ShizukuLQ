package com.liquidglass.shizuku.ui.screens

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.liquidglass.shizuku.ui.theme.LiquidGlassCard
import com.liquidglass.shizuku.ui.theme.createLiquidGlassLensEffect
import kotlin.math.roundToInt

@Composable
fun GlassLabScreen(
    modifier: Modifier = Modifier
) {
    var canvasSize by remember { mutableStateOf(IntSize(800, 500)) }
    var lensCenter by remember { mutableStateOf(Offset(400f, 250f)) }

    var refraction by remember { mutableFloatStateOf(0.55f) }
    var aberration by remember { mutableFloatStateOf(0.50f) }
    var blurRadius by remember { mutableFloatStateOf(2.0f) }
    var rimIntensity by remember { mutableFloatStateOf(0.85f) }

    val isAgslSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "مختبر الزجاج السائل التفاعلي",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = if (isAgslSupported) {
                "اسحب العدسة بإصبعك لتجربة الانكسار البصري والزيغ اللوني الفعلي عبر AGSL"
            } else {
                "جهازك يعمل بإصدار أقدم من Android 13؛ يعمل التأثير بوضع التوافق اللوني"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Interactive AGSL Lens Surface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(24.dp))
                .onSizeChanged { size ->
                    if (size.width > 0 && size.height > 0) {
                        val firstInit = canvasSize.width == 800 && size.width != 800
                        canvasSize = size
                        if (firstInit) {
                            lensCenter = Offset(size.width / 2f, size.height / 2f)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { pos -> lensCenter = pos }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        lensCenter = Offset(
                            x = (lensCenter.x + dragAmount.x).coerceIn(40f, canvasSize.width.toFloat() - 40f),
                            y = (lensCenter.y + dragAmount.y).coerceIn(40f, canvasSize.height.toFloat() - 40f)
                        )
                    }
                }
        ) {
            val lensRadius = (minOf(canvasSize.width, canvasSize.height) * 0.34f).coerceAtLeast(90f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (isAgslSupported) {
                            renderEffect = createLiquidGlassLensEffect(
                                width = canvasSize.width.toFloat(),
                                height = canvasSize.height.toFloat(),
                                lensCenter = lensCenter,
                                lensRadius = lensRadius,
                                refraction = refraction,
                                aberration = aberration,
                                blurRadius = blurRadius,
                                rimIntensity = rimIntensity
                            )
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0F172A),
                                Color(0xFF1E1B4B),
                                Color(0xFF0C4A6E)
                            )
                        )
                    )
                    // High-contrast geometric elements to make refraction clearly visible
                    val cols = 8
                    val rows = 5
                    val cellW = size.width / cols
                    val cellH = size.height / rows
                    for (r in 0..rows) {
                        drawLine(
                            color = Color(0x4438BDF8),
                            start = Offset(0f, r * cellH),
                            end = Offset(size.width, r * cellH),
                            strokeWidth = 3f
                        )
                    }
                    for (c in 0..cols) {
                        drawLine(
                            color = Color(0x44A78BFA),
                            start = Offset(c * cellW, 0f),
                            end = Offset(c * cellW, size.height),
                            strokeWidth = 3f
                        )
                    }
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFF38BDF8), Color.Transparent)),
                        radius = size.minDimension * 0.45f,
                        center = Offset(size.width * 0.25f, size.height * 0.35f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFFF472B6), Color.Transparent)),
                        radius = size.minDimension * 0.40f,
                        center = Offset(size.width * 0.75f, size.height * 0.65f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFF34D399), Color.Transparent)),
                        radius = size.minDimension * 0.30f,
                        center = Offset(size.width * 0.55f, size.height * 0.25f)
                    )
                }
            }

            Text(
                text = "AGSL Liquid Lens",
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xCCFFFFFF)
            )
        }

        // Shader Controls
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SliderControl(
                    title = "معامل الانكسار (Refraction)",
                    value = refraction,
                    valueLabel = "${(refraction * 100).roundToInt()}%",
                    range = 0f..1f,
                    onValueChange = { refraction = it }
                )
                SliderControl(
                    title = "الزيغ اللوني (Chromatic Aberration)",
                    value = aberration,
                    valueLabel = "${(aberration * 100).roundToInt()}%",
                    range = 0f..1f,
                    onValueChange = { aberration = it }
                )
                SliderControl(
                    title = "ضبابية الخلفية (Blur)",
                    value = blurRadius,
                    valueLabel = "${blurRadius.roundToInt()} px",
                    range = 0f..18f,
                    onValueChange = { blurRadius = it }
                )
                SliderControl(
                    title = "لمعان الحافة (Specular Rim)",
                    value = rimIntensity,
                    valueLabel = "${(rimIntensity * 100).roundToInt()}%",
                    range = 0f..1f,
                    onValueChange = { rimIntensity = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun SliderControl(
    title: String,
    value: Float,
    valueLabel: String,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}
