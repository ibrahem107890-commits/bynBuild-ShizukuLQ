package com.liquidglass.shizuku.ui.theme

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * AGSL shader for interactive Liquid Glass refraction, chromatic aberration, and specular rim.
 * Runs on GPU via RenderEffect on Android 13 (API 33+).
 */
const val LIQUID_GLASS_LENS_AGSL = """
uniform shader composable;
uniform float2 resolution;
uniform float2 lensCenter;
uniform float lensRadius;
uniform float refraction;
uniform float aberration;
uniform float rimIntensity;

half4 main(float2 fragCoord) {
    float2 delta = fragCoord - lensCenter;
    float dist = length(delta);

    if (dist > lensRadius || lensRadius <= 1.0) {
        return composable.eval(fragCoord);
    }

    float normDist = clamp(dist / lensRadius, 0.0, 1.0);
    float2 dir = dist > 0.001 ? delta / dist : float2(0.0, 0.0);

    // Toric / droplet rim curve: gentle core, strong edge refraction
    float rimCurve = pow(normDist, 2.2);
    float disp = rimCurve * refraction * lensRadius * 0.28;

    float2 sampleBase = fragCoord - dir * disp;
    float2 chromaOffset = dir * (aberration * rimCurve * 26.0);

    float2 coordR = clamp(sampleBase + chromaOffset, float2(0.0), resolution - 1.0);
    float2 coordG = clamp(sampleBase, float2(0.0), resolution - 1.0);
    float2 coordB = clamp(sampleBase - chromaOffset, float2(0.0), resolution - 1.0);

    half r = composable.eval(coordR).r;
    half g = composable.eval(coordG).g;
    half b = composable.eval(coordB).b;
    half a = composable.eval(coordG).a;

    // Specular highlight along top-left rim + Fresnel edge sheen
    float fresnel = smoothstep(0.68, 0.99, normDist);
    float lightDot = clamp(dot(dir, normalize(float2(-0.65, -0.75))), 0.0, 1.0);
    float specular = (fresnel * 0.45 + pow(lightDot, 3.0) * fresnel * 0.85) * rimIntensity;

    half3 tinted = mix(half3(r, g, b), half3(0.85, 0.95, 1.0), half(0.08 * rimIntensity));
    half3 finalRgb = clamp(tinted + half3(specular), half3(0.0), half3(1.0));
    return half4(finalRgb, a);
}
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun createLiquidGlassLensEffect(
    width: Float,
    height: Float,
    lensCenter: Offset,
    lensRadius: Float,
    refraction: Float,
    aberration: Float,
    blurRadius: Float,
    rimIntensity: Float
): androidx.compose.ui.graphics.RenderEffect {
    val shader = RuntimeShader(LIQUID_GLASS_LENS_AGSL).apply {
        setFloatUniform("resolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        setFloatUniform("lensCenter", lensCenter.x, lensCenter.y)
        setFloatUniform("lensRadius", lensRadius)
        setFloatUniform("refraction", refraction)
        setFloatUniform("aberration", aberration)
        setFloatUniform("rimIntensity", rimIntensity)
    }
    val shaderEffect = RenderEffect.createRuntimeShaderEffect(shader, "composable")
    val finalEffect = if (blurRadius > 0.5f) {
        val blur = RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP)
        RenderEffect.createChainEffect(shaderEffect, blur)
    } else {
        shaderEffect
    }
    return finalEffect.asComposeRenderEffect()
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    tintColor: Color = Color(0x28FFFFFF),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val borderBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0x99FFFFFF),
                Color(0x337DD3FC),
                Color(0x22FFFFFF),
                Color(0x66A78BFA)
            )
        )
    }
    val glassFill = remember(tintColor) {
        Brush.verticalGradient(
            colors = listOf(
                tintColor.copy(alpha = (tintColor.alpha + 0.08f).coerceAtMost(0.45f)),
                tintColor,
                Color(0x140F172A)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(glassFill)
            .border(BorderStroke(1.1.dp, borderBrush), shape)
    ) {
        // Subtle specular top sheen
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = 0.22f }
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x55FFFFFF), Color.Transparent),
                        center = Offset(120f, 40f),
                        radius = 460f
                    )
                )
        )
        content()
    }
}
