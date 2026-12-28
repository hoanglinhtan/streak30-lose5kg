package com.streak30.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.streak30.app.domain.ChallengeDay
import com.streak30.app.domain.UserProfile
import java.util.Locale

@Composable
fun WeightProgressChartCard(
    profile: UserProfile,
    challengeDays: List<ChallengeDay>,
    modifier: Modifier = Modifier
) {
    val loggedPoints = challengeDays.mapIndexedNotNull { index, day ->
        day.log.weightKg?.let { weight -> index to weight }
    }

    val allWeights = buildList {
        add(profile.startWeightKg)
        add(profile.goalWeightKg)
        loggedPoints.forEach { add(it.second) }
    }
    val minY = (allWeights.minOrNull() ?: profile.goalWeightKg) - 0.8
    val maxY = (allWeights.maxOrNull() ?: profile.startWeightKg) + 0.8
    val spanY = (maxY - minY).coerceAtLeast(1.0)

    val actualLineColor = MaterialTheme.colorScheme.primary
    val targetLineColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Biểu đồ cân nặng 30 ngày",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendItem(color = actualLineColor, label = "Cân nặng thực tế")
                LegendItem(color = targetLineColor, label = "Lộ trình mục tiêu (-${String.format(Locale.US, "%.0f", profile.targetLossKg)} kg)")
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Y-axis labels
                Column(
                    modifier = Modifier
                        .height(180.dp)
                        .width(44.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f", maxY),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f", (maxY + minY) / 2.0),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f", minY),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp)
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                ) {
                    val totalSteps = (UserProfile.CHALLENGE_DAYS - 1).coerceAtLeast(1)
                    fun xForIndex(idx: Int): Float = (idx.toFloat() / totalSteps.toFloat()) * size.width
                    fun yForWeight(w: Double): Float {
                        val norm = ((w - minY) / spanY).toFloat().coerceIn(0f, 1f)
                        return size.height * (1f - norm)
                    }

                    // Horizontal guide lines
                    listOf(0f, 0.5f, 1f).forEach { ratio ->
                        val y = size.height * ratio
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 2f
                        )
                    }

                    // Target linear trajectory (Day 1 -> Day 30)
                    drawLine(
                        color = targetLineColor,
                        start = Offset(xForIndex(0), yForWeight(profile.startWeightKg)),
                        end = Offset(xForIndex(totalSteps), yForWeight(profile.goalWeightKg)),
                        strokeWidth = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )

                    // Actual logged weight line
                    if (loggedPoints.size >= 2) {
                        val path = Path()
                        loggedPoints.forEachIndexed { idx, (dayIdx, weight) ->
                            val pt = Offset(xForIndex(dayIdx), yForWeight(weight))
                            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                        }
                        drawPath(
                            path = path,
                            color = actualLineColor,
                            style = Stroke(
                                width = 6f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Plot actual data points
                    loggedPoints.forEach { (dayIdx, weight) ->
                        val center = Offset(xForIndex(dayIdx), yForWeight(weight))
                        drawCircle(
                            color = actualLineColor,
                            radius = 9f,
                            center = center
                        )
                        drawCircle(
                            color = surfaceColor,
                            radius = 4f,
                            center = center
                        )
                    }
                }
            }

            // X-axis milestone labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 48.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("N1", "N7", "N15", "N22", "N30").forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (loggedPoints.isEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Chưa có dữ liệu cân nặng. Hãy nhập cân nặng hôm nay để bắt đầu vẽ biểu đồ tiến độ.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
