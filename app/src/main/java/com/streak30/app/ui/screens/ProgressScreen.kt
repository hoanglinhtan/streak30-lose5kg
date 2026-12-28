package com.streak30.app.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.streak30.app.ui.MainUiState
import com.streak30.app.ui.components.WeightProgressChartCard
import com.streak30.app.ui.theme.SuccessGreen
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProgressScreen(
    state: MainUiState,
    modifier: Modifier = Modifier
) {
    val summary = state.summary
    val profile = state.profile
    val loggedDays = summary.challengeDays.filter { it.log.weightKg != null }.asReversed()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Weight KPI cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricTile(
                label = "Ban đầu",
                value = "${String.format(Locale.US, "%.1f", profile.startWeightKg)} kg",
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = "Hiện tại",
                value = "${String.format(Locale.US, "%.1f", summary.latestWeightKg)} kg",
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = "Mục tiêu",
                value = "${String.format(Locale.US, "%.1f", profile.goalWeightKg)} kg",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val lostText = if (summary.weightLostKg >= 0) {
                "-${String.format(Locale.US, "%.1f", summary.weightLostKg)} kg"
            } else {
                "+${String.format(Locale.US, "%.1f", -summary.weightLostKg)} kg"
            }
            MetricTile(
                label = "Đã giảm",
                value = lostText,
                highlight = summary.weightLostKg > 0,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = "Còn lại",
                value = "${String.format(Locale.US, "%.1f", summary.remainingLossKg)} kg",
                modifier = Modifier.weight(1f)
            )
        }

        // Line chart vs target trajectory
        WeightProgressChartCard(
            profile = profile,
            challengeDays = summary.challengeDays
        )

        // Weight history log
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
                    text = "Lịch sử cân nặng đã ghi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (loggedDays.isEmpty()) {
                    Text(
                        text = "Bạn chưa ghi nhận cân nặng nào. Hãy nhập cân nặng ở tab Hôm nay.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    loggedDays.forEachIndexed { idx, day ->
                        val weight = day.log.weightKg ?: return@forEachIndexed
                        val diffFromStart = weight - profile.startWeightKg
                        val diffLabel = if (diffFromStart <= 0) {
                            String.format(Locale.US, "%.1f kg", diffFromStart)
                        } else {
                            String.format(Locale.US, "+%.1f kg", diffFromStart)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Ngày ${day.dayNumber} · ${day.date.format(formatter)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Mục tiêu ngày này: ${String.format(Locale.US, "%.1f", day.expectedWeightKg)} kg",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", weight)} kg",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = diffLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (diffFromStart <= 0) SuccessGreen else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        if (idx < loggedDays.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (highlight) SuccessGreen else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
