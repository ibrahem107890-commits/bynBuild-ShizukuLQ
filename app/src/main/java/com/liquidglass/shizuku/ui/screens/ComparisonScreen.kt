package com.liquidglass.shizuku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.liquidglass.shizuku.ui.theme.LiquidGlassCard

private data class ComparisonPoint(
    val aspect: String,
    val androidDetail: String,
    val appleDetail: String
)

private val comparisonPoints = listOf(
    ComparisonPoint(
        aspect = "محرك التصيير (Rendering)",
        androidDetail = "يعتمد على AGSL (RuntimeShader) و RenderEffect داخل RenderThread في أندرويد 13+.",
        appleDetail = "مدمج في نظام iOS 26 ومبني مباشرة على Apple Metal عبر SwiftUI و UIKit و AppKit."
    ),
    ComparisonPoint(
        aspect = "التفاعل مع الخلفية",
        androidDetail = "يحتاج تمرير محتوى الخلفية يدويًا كـ shader أو graphicsLayer لعكسها وكسرها.",
        appleDetail = "التقاط حي وتلقائي على مستوى النوافذ والأدوات في النظام دون إعداد يدوي من المطور."
    ),
    ComparisonPoint(
        aspect = "الحركة والاستجابة الفيزيائية",
        androidDetail = "تُبرمج الحركات عبر Compose Animation و pointerInput مع إمكانية تخصيص الـ Rim.",
        appleDetail = "استجابة مدمجة لحركة الجهاز والضغط والاهتزازات اللمسية (Haptics) كتجربة سائل موحدة."
    ),
    ComparisonPoint(
        aspect = "التوافق والأداء",
        androidDetail = "يتطلب API 33+ للـ AGSL، مع بديل ضبابية أو شفافية للأجهزة الأقدم؛ يختلف الأداء حسب المعالج الرسومي.",
        appleDetail = "محسّن خصيصًا لشرائح A-Series و M-Series باستهلاك منخفض للطاقة وسلاسة موحدة."
    ),
    ComparisonPoint(
        aspect = "التخصيص والحرية",
        androidDetail = "مرونة كاملة: تعديل معادلات الانكسار، الزيغ اللوني، والـ SDF بحرية تامة.",
        appleDetail = "مادة نظام قياسية تحافظ على تناسق جميع التطبيقات مع تحكم محدود في سلوك الـ Shader الداخلي."
    )
)

@Composable
fun ComparisonScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "مقارنة Liquid Glass: أندرويد مقابل أبل",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        comparisonPoints.forEach { item ->
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.aspect,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "أندرويد (AGSL)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF34D399)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.androidDetail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "أبل (iOS 26)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFA78BFA)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.appleDetail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
