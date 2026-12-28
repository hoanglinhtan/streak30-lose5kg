package com.streak30.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.streak30.app.domain.ActivityLevel
import com.streak30.app.domain.Gender
import com.streak30.app.ui.MainUiState
import com.streak30.app.ui.theme.AmberPartial
import java.util.Locale

private val REMINDER_PRESETS = listOf(
    19 to 0,
    20 to 0,
    20 to 30,
    21 to 0,
    21 to 30
)

@Composable
fun SettingsScreen(
    state: MainUiState,
    onUpdateProfile: (Double, Double, Int, Int, Gender, ActivityLevel) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onSendTestReminder: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onResetChallenge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile
    val calories = state.calories

    var startWeightText by remember { mutableStateOf(String.format(Locale.US, "%.1f", profile.startWeightKg)) }
    var targetLossText by remember { mutableStateOf(String.format(Locale.US, "%.1f", profile.targetLossKg)) }
    var heightText by remember { mutableStateOf(profile.heightCm.toString()) }
    var ageText by remember { mutableStateOf(profile.age.toString()) }
    var gender by remember { mutableStateOf(profile.gender) }
    var activityLevel by remember { mutableStateOf(profile.activityLevel) }
    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        startWeightText = String.format(Locale.US, "%.1f", profile.startWeightKg)
        targetLossText = String.format(Locale.US, "%.1f", profile.targetLossKg)
        heightText = profile.heightCm.toString()
        ageText = profile.age.toString()
        gender = profile.gender
        activityLevel = profile.activityLevel
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Bắt đầu lại thử thách 30 ngày?") },
            text = {
                Text("Toàn bộ lịch sử check-in và cân nặng đã ghi sẽ được xóa để bắt đầu chu kỳ 30 ngày mới từ hôm nay.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetChallenge()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Đặt lại")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // BMR / TDEE Summary Result Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Lượng calo đề xuất (Mifflin-St Jeor)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CalorieStat("BMR", "${calories.bmr} kcal")
                    CalorieStat("TDEE", "${calories.tdee} kcal")
                    CalorieStat("Mục tiêu/ngày", "${calories.recommendedIntakeKcal} kcal")
                }

                if (calories.isFloorApplied) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = AmberPartial.copy(alpha = 0.16f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Lưu ý an toàn: Giảm ${String.format(Locale.US, "%.1f", profile.targetLossKg)} kg trong 30 ngày cần thâm hụt ~${calories.theoreticalDailyDeficit} kcal/ngày. " +
                                "App giữ mức ăn tối thiểu an toàn ${calories.safeFloorKcal} kcal/ngày; bạn có thể tăng vận động thêm ~${calories.extraActivityBurnNeededKcal} kcal/ngày hoặc kéo dài lộ trình để bền vững hơn.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Body Metrics & Activity Form
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Chỉ số cơ thể & Mục tiêu",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = startWeightText,
                        onValueChange = { startWeightText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                        label = { Text("Cân đầu (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetLossText,
                        onValueChange = { targetLossText = it.filter { c -> c.isDigit() || c == '.' }.take(4) },
                        label = { Text("Giảm (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Chiều cao (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Tuổi") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "Giới tính",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Gender.entries.forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            label = { Text(g.label) }
                        )
                    }
                }

                Text(
                    text = "Mức độ vận động",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActivityLevel.entries.forEach { level ->
                        FilterChip(
                            selected = activityLevel == level,
                            onClick = { activityLevel = level },
                            label = { Text(level.label) }
                        )
                    }
                }
                Text(
                    text = activityLevel.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        val sw = startWeightText.toDoubleOrNull() ?: profile.startWeightKg
                        val tl = targetLossText.toDoubleOrNull() ?: profile.targetLossKg
                        val h = heightText.toIntOrNull() ?: profile.heightCm
                        val a = ageText.toIntOrNull() ?: profile.age
                        onUpdateProfile(sw, tl, h, a, gender, activityLevel)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Lưu chỉ số & Tính lại Calo")
                }
            }
        }

        // Daily Reminder Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Nhắc nhở check-in mỗi ngày",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "Giờ nhắc hiện tại: %02d:%02d",
                                profile.reminderHour,
                                profile.reminderMinute
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.reminderEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateReminder(enabled, profile.reminderHour, profile.reminderMinute)
                        }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    REMINDER_PRESETS.forEach { (h, m) ->
                        val selected = profile.reminderHour == h && profile.reminderMinute == m
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateReminder(true, h, m) },
                            label = { Text(String.format(Locale.US, "%02d:%02d", h, m)) }
                        )
                    }
                }

                if (!state.hasNotificationPermission) {
                    OutlinedButton(
                        onClick = onRequestNotificationPermission,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cấp quyền Thông báo")
                    }
                } else {
                    OutlinedButton(
                        onClick = onSendTestReminder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Gửi thông báo thử")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                OutlinedButton(
                    onClick = { showResetDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Bắt đầu lại chu kỳ 30 ngày mới")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun CalorieStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
