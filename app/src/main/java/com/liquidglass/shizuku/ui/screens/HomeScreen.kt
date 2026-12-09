package com.liquidglass.shizuku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.liquidglass.shizuku.shizuku.ShizukuUiState
import com.liquidglass.shizuku.ui.theme.LiquidGlassCard

@Composable
fun HomeScreen(
    state: ShizukuUiState,
    onRefresh: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenShizuku: () -> Unit,
    onOpenDevSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "مركز تحكم Shizuku",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Primary Shizuku Status Card
        val statusColor = when {
            state.isBinderAlive && state.isPermissionGranted -> Color(0xFF34D399)
            state.isBinderAlive -> Color(0xFFFBBF24)
            else -> Color(0xFFF87171)
        }
        val statusTitle = when {
            state.isBinderAlive && state.isPermissionGranted -> "خدمة Shizuku نشطة ومصرّح لها"
            state.isBinderAlive -> "الخدمة تعمل — بانتظار منح الصلاحية"
            state.isShizukuAppInstalled -> "تطبيق Shizuku مثبّت لكنه متوقف"
            else -> "تطبيق Shizuku غير مثبّت"
        }

        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            tintColor = statusColor.copy(alpha = 0.14f)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (state.isBinderAlive) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(32.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = statusTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (state.isBinderAlive) {
                                "إصدار Shizuku API: ${state.shizukuVersion ?: "غير معروف"}"
                            } else {
                                "شغّل Shizuku عبر التصحيح اللاسلكي أو Root للاتصال بالـ Binder"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.isBinderAlive && !state.isPermissionGranted) {
                        Button(
                            onClick = onRequestPermission,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("طلب الصلاحية")
                        }
                    } else if (state.isShizukuAppInstalled) {
                        Button(
                            onClick = onOpenShizuku,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("فتح Shizuku")
                        }
                    }

                    OutlinedButton(
                        onClick = onRefresh,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تحديث الحالة")
                    }
                }
            }
        }

        // Granted Binder Details
        if (state.isBinderAlive && state.isPermissionGranted) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "بيانات جلسة Shizuku الفعلية",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    InfoRow(
                        icon = Icons.Rounded.Security,
                        label = "معرّف العملية (UID)",
                        value = when (state.shizukuUid) {
                            0 -> "0 (Root)"
                            2000 -> "2000 (ADB Shell)"
                            null -> "غير متاح"
                            else -> state.shizukuUid.toString()
                        }
                    )
                    InfoRow(
                        icon = Icons.Rounded.VerifiedUser,
                        label = "سياق SELinux",
                        value = state.seLinuxContext ?: "غير متاح"
                    )
                }
            }
        }

        // Device & Graphics Capabilities
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "قدرات الجهاز والرسوميات",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                InfoRow(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "محرك Liquid Glass (AGSL)",
                    value = if (state.isAgslSupported) {
                        "مدعوم بالكامل (API 33+)"
                    } else {
                        "وضع التوافق (ضبابية بدون RuntimeShader)"
                    }
                )
                InfoRow(
                    icon = Icons.Rounded.DeveloperMode,
                    label = "إصدار النظام",
                    value = state.androidVersionLabel
                )
                InfoRow(
                    icon = Icons.Rounded.Security,
                    label = "صلاحية Root (su)",
                    value = if (state.isRootAvailable) "متوفرة في PATH" else "غير متوفرة (يُستخدم ADB)"
                )

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onOpenDevSettings,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.DeveloperMode, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("فتح خيارات المطور / التصحيح اللاسلكي")
                }
            }
        }

        if (!state.lastError.isNullOrBlank()) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                tintColor = Color(0x28F87171)
            ) {
                Text(
                    text = "تنبيه: ${state.lastError}",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFCA5A5)
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
