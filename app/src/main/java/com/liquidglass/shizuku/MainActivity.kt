package com.liquidglass.shizuku

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.liquidglass.shizuku.shizuku.ShizukuStateManager
import com.liquidglass.shizuku.ui.screens.ComparisonScreen
import com.liquidglass.shizuku.ui.screens.GlassLabScreen
import com.liquidglass.shizuku.ui.screens.HomeScreen
import com.liquidglass.shizuku.ui.theme.LiquidGlassCard
import com.liquidglass.shizuku.ui.theme.ShizukuLiquidGlassTheme

class MainActivity : ComponentActivity() {

    private lateinit var shizukuManager: ShizukuStateManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        shizukuManager = ShizukuStateManager(this)
        shizukuManager.register()

        setContent {
            ShizukuLiquidGlassTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val state by shizukuManager.state.collectAsState()
                    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedLiquidBackdrop()

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            when (selectedTab) {
                                0 -> HomeScreen(
                                    state = state,
                                    onRefresh = { shizukuManager.refresh() },
                                    onRequestPermission = { shizukuManager.requestShizukuPermission() },
                                    onOpenShizuku = {
                                        if (!shizukuManager.openShizukuApp()) {
                                            Toast.makeText(this@MainActivity, "تطبيق Shizuku غير مثبّت", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onOpenDevSettings = { shizukuManager.openDeveloperSettings() }
                                )
                                1 -> GlassLabScreen()
                                2 -> ComparisonScreen()
                            }

                            LiquidGlassNavBar(
                                selectedTab = selectedTab,
                                onSelectTab = { selectedTab = it },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::shizukuManager.isInitialized) {
            shizukuManager.refresh()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::shizukuManager.isInitialized) {
            shizukuManager.unregister()
        }
    }
}

@Composable
private fun AnimatedLiquidBackdrop() {
    val transition = rememberInfiniteTransition(label = "aurora")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(color = Color(0xFF060B16))
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x660284C7), Color.Transparent)),
            radius = size.maxDimension * 0.55f,
            center = Offset(size.width * (0.2f + 0.25f * drift), size.height * 0.2f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x557C3AED), Color.Transparent)),
            radius = size.maxDimension * 0.50f,
            center = Offset(size.width * (0.85f - 0.2f * drift), size.height * 0.65f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x4410B981), Color.Transparent)),
            radius = size.maxDimension * 0.42f,
            center = Offset(size.width * 0.35f, size.height * (0.88f - 0.15f * drift))
        )
    }
}

private data class NavItem(
    val index: Int,
    val label: String,
    val icon: ImageVector
)

@Composable
private fun LiquidGlassNavBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavItem(0, "Shizuku", Icons.Rounded.Shield),
        NavItem(1, "الزجاج", Icons.Rounded.AutoAwesome),
        NavItem(2, "المقارنة", Icons.Rounded.CompareArrows)
    )

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 28.dp,
        tintColor = Color(0x380F172A)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = selectedTab == item.index
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (selected) Color(0x337DD3FC) else Color.Transparent)
                        .clickable { onSelectTab(item.index) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
