package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.FpsBenchmarkResult
import com.example.model.HardwareTelemetry
import com.example.model.TouchBenchmarkResult
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassSurfaceBottom
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VioletPulse
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun InteractiveFpsBenchmarkCard(
    lastResult: FpsBenchmarkResult?,
    onBenchmarkComplete: (FpsBenchmarkResult) -> Unit,
    modifier: Modifier = Modifier
) {
    var running by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var liveFps by remember { mutableIntStateOf(0) }
    var phaseAngle by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        val durationNs = 6_000_000_000L // 6-second real Choreographer stress benchmark
        val frameDurationsMs = mutableListOf<Float>()
        var startNs = 0L
        var prevNs = 0L
        var secStartNs = 0L
        var secFrames = 0

        while (running) {
            withFrameNanos { frameTime ->
                if (startNs == 0L) {
                    startNs = frameTime
                    prevNs = frameTime
                    secStartNs = frameTime
                } else {
                    val deltaMs = (frameTime - prevNs) / 1_000_000f
                    if (deltaMs in 1f..250f) {
                        frameDurationsMs.add(deltaMs)
                    }
                    prevNs = frameTime
                    secFrames++
                    phaseAngle = (phaseAngle + 3.2f) % 360f
                    val secElapsed = frameTime - secStartNs
                    if (secElapsed >= 500_000_000L) {
                        liveFps = ((secFrames * 1_000_000_000.0) / secElapsed).roundToInt()
                        secFrames = 0
                        secStartNs = frameTime
                    }
                }
                val totalElapsed = frameTime - startNs
                progress = (totalElapsed.toFloat() / durationNs.toFloat()).coerceIn(0f, 1f)
                if (totalElapsed >= durationNs) {
                    running = false
                }
            }
        }

        if (frameDurationsMs.isNotEmpty()) {
            val avgFrameMs = frameDurationsMs.average().toFloat()
            val avgFps = (1000f / avgFrameMs).roundToInt().coerceAtLeast(1)
            val sortedWorst = frameDurationsMs.sortedDescending()
            val onePercentCount = (sortedWorst.size * 0.05f).roundToInt().coerceAtLeast(1)
            val worstAvgMs = sortedWorst.take(onePercentCount).average().toFloat()
            val onePercentLowFps = (1000f / worstAvgMs).roundToInt().coerceAtLeast(1)
            val jank = frameDurationsMs.count { it > (avgFrameMs * 1.65f) }

            onBenchmarkComplete(
                FpsBenchmarkResult(
                    avgFps = avgFps,
                    onePercentLowFps = onePercentLowFps,
                    minFrameMs = frameDurationsMs.min(),
                    maxFrameMs = frameDurationsMs.max(),
                    totalFrames = frameDurationsMs.size,
                    jankFrames = jank,
                    durationSec = 6
                )
            )
        }
    }

    TacticalCard(glowAccent = ElectricBlue, modifier = modifier) {
        SectionHeader(
            title = "FPS Frame-Pacing Benchmark",
            subtitle = "6s real Canvas + Choreographer stress probe",
            icon = Icons.Rounded.Speed,
            accentColor = CobaltBright
        )
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .clip(MaterialTheme.shapes.small)
                .background(GlassSurfaceBottom.copy(alpha = 0.08f))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val count = if (running) 36 else 12
                for (i in 0 until count) {
                    val a = (phaseAngle + i * (360f / count)) * (Math.PI / 180.0)
                    val rx = (size.width * 0.38f) * cos(a).toFloat()
                    val ry = (size.height * 0.34f) * sin(a * 1.5).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) ElectricBlue.copy(alpha = 0.72f) else VioletPulse.copy(alpha = 0.72f),
                        radius = if (running) 4.5.dp.toPx() else 3.dp.toPx(),
                        center = Offset(cx + rx, cy + ry)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = if (running) "Running: $liveFps FPS" else "Ready for frame test",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (running) CyberCyan else MaterialTheme.colorScheme.onSurfaceVariant
                )
                lastResult?.let {
                    Text(
                        text = "Avg ${it.avgFps} • 1% Low ${it.onePercentLowFps}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldOptimal
                    )
                }
            }
        }

        if (running) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = CyberCyan,
                trackColor = GlassSurfaceBottom.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
            )
        }

        lastResult?.let { res ->
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassBadge(text = "Avg ${res.avgFps} FPS", accentColor = CobaltBright)
                GlassBadge(text = "1% Low ${res.onePercentLowFps}", accentColor = VioletPulse)
                GlassBadge(text = "Jank ${res.jankFrames}/${res.totalFrames}", accentColor = if (res.jankFrames > 6) AmberWarm else EmeraldOptimal)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { running = !running },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ElectricBlue,
                contentColor = ObsidianBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("run_fps_benchmark_button")
        ) {
            Text(if (running) "Stop Benchmark" else "Start 6s FPS Benchmark")
        }
    }
}

@Composable
fun InteractiveTouchBenchmarkCard(
    lastResult: TouchBenchmarkResult?,
    onResultRecorded: (TouchBenchmarkResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val intervalsMs = remember { mutableStateListOf<Float>() }
    var lastEventNs by remember { mutableLongStateOf(0L) }
    var lastTapPoint by remember { mutableStateOf<Offset?>(null) }

    TacticalCard(glowAccent = ElectricPurple, modifier = modifier) {
        SectionHeader(
            title = "Touch Response & Sampling Test",
            subtitle = "Swipe or rapid-tap pad below to measure hardware input rate",
            icon = Icons.Rounded.TouchApp,
            accentColor = VioletPulse,
            trailing = {
                if (intervalsMs.isNotEmpty()) {
                    TextButton(onClick = {
                        intervalsMs.clear()
                        lastEventNs = 0L
                        lastTapPoint = null
                    }) { Text("Reset") }
                }
            }
        )
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(MaterialTheme.shapes.small)
                .background(GlassSurfaceBottom.copy(alpha = 0.08f))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val nowNs = System.nanoTime()
                            val pos = event.changes.firstOrNull()?.position
                            if (pos != null) lastTapPoint = pos
                            if (lastEventNs > 0L) {
                                val deltaMs = (nowNs - lastEventNs) / 1_000_000f
                                if (deltaMs in 1.5f..250f) {
                                    intervalsMs.add(deltaMs)
                                    if (intervalsMs.size > 40) intervalsMs.removeAt(0)
                                    val avg = intervalsMs.average().toFloat()
                                    val best = intervalsMs.min()
                                    val hz = (1000f / best.coerceAtLeast(2f)).roundToInt().coerceIn(30, 1000)
                                    onResultRecorded(
                                        TouchBenchmarkResult(
                                            tapCount = intervalsMs.size,
                                            avgIntervalMs = avg,
                                            bestIntervalMs = best,
                                            estimatedSamplingHz = hz
                                        )
                                    )
                                }
                            }
                            lastEventNs = nowNs
                        }
                    }
                }
                .testTag("touch_benchmark_pad"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                lastTapPoint?.let { pt ->
                    drawCircle(
                        color = VioletPulse.copy(alpha = 0.35f),
                        radius = 24.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = CyberCyan,
                        radius = 6.dp.toPx(),
                        center = pt
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (intervalsMs.isEmpty()) "TAP OR DRAG HERE" else "~${lastResult?.estimatedSamplingHz ?: 60} Hz Touch Sampling",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = if (intervalsMs.isEmpty()) {
                        "Measures real pointer event delta in ms"
                    } else {
                        String.format("Avg %.1f ms • Best %.1f ms (%d samples)", lastResult?.avgIntervalMs ?: 0f, lastResult?.bestIntervalMs ?: 0f, intervalsMs.size)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = CobaltBright
                )
            }
        }
    }
}

@Composable
fun FloatingHudOverlayDialog(
    telemetry: HardwareTelemetry,
    isGamingModeActive: Boolean,
    onBoostNow: () -> Unit,
    onTrimAll: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassSurfaceElevated,
        shape = MaterialTheme.shapes.large,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Game Control HUD", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close HUD")
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        color = GlassSurfaceBottom.copy(alpha = 0.08f),
                        border = BorderStroke(0.8.dp, GlassBorderSoft)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("FPS / Hz", style = MaterialTheme.typography.labelSmall, color = CobaltBright)
                            Text("${telemetry.renderFps} / ${telemetry.currentDisplayHz}Hz", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        color = GlassSurfaceBottom.copy(alpha = 0.08f),
                        border = BorderStroke(0.8.dp, GlassBorderSoft)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Thermal", style = MaterialTheme.typography.labelSmall, color = VioletPulse)
                            Text(String.format("%.1f °C", telemetry.cpuTempC ?: telemetry.batteryTempC), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        color = GlassSurfaceBottom.copy(alpha = 0.08f),
                        border = BorderStroke(0.8.dp, GlassBorderSoft)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Free RAM", style = MaterialTheme.typography.labelSmall, color = EmeraldOptimal)
                            Text("${telemetry.ramAvailMb} MB", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        color = GlassSurfaceBottom.copy(alpha = 0.08f),
                        border = BorderStroke(0.8.dp, GlassBorderSoft)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Ping", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                            Text(telemetry.networkPingMs?.let { "${it} ms" } ?: telemetry.networkTypeLabel, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
                Text(
                    text = "Tip: Enable Auto Game Mode in Settings for persistent Trim RAM & Restore quick actions in your notification bar during any game.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onBoostNow,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = ObsidianBg)
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isGamingModeActive) "Re-Boost" else "Boost Now")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onTrimAll,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.8.dp, CobaltBright.copy(alpha = 0.5f))
            ) {
                Text("Trim RAM", color = CobaltBright)
            }
        }
    )
}
