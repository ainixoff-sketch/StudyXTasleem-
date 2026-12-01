package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SubjectVisualDiagramsDeck(subjectId: String) {
    when (subjectId) {
        "c9_math" -> MathsDiagramsSection()
        "c9_sci" -> ScienceDiagramsSection()
        "c9_sst" -> SstIndiaMapDiagramCard()
        else -> Unit
    }
}

@Composable
fun MathsDiagramsSection() {
    var selectedDiagram by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Circle Theorem", "Cone & Slant Height", "Triangle Congruence")

    TasleemGlassCard(accentColor = ElectricCyan) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Interactive Maths Geometry Diagrams",
                style = MaterialTheme.typography.titleMedium,
                color = ElectricCyan,
                fontWeight = FontWeight.Bold
            )
            StatusPill("CLASS 9 VISUALS", ElectricCyan)
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tabs.indices.toList()) { idx ->
                FilterChip(
                    selected = selectedDiagram == idx,
                    onClick = { selectedDiagram = idx },
                    label = { Text(tabs[idx]) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                        selectedLabelColor = ElectricCyan
                    )
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        val surfaceBg = MaterialTheme.colorScheme.surfaceVariant
        val onBg = MaterialTheme.colorScheme.onSurface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .background(surfaceBg.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                val w = size.width
                val h = size.height
                when (selectedDiagram) {
                    0 -> {
                        // Circle Angle at Centre Theorem: ∠AOB = 2 ∠ACB
                        val cx = w * 0.5f
                        val cy = h * 0.55f
                        val r = minOf(w, h) * 0.42f
                        drawCircle(
                            color = ElectricCyan,
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        val o = Offset(cx, cy)
                        val c = Offset(cx, cy - r)
                        val a = Offset(cx - r * 0.78f, cy + r * 0.62f)
                        val b = Offset(cx + r * 0.78f, cy + r * 0.62f)
                        drawLine(NeonEmerald, c, a, strokeWidth = 2.5.dp.toPx())
                        drawLine(NeonEmerald, c, b, strokeWidth = 2.5.dp.toPx())
                        drawLine(CyberGold, o, a, strokeWidth = 2.5.dp.toPx())
                        drawLine(CyberGold, o, b, strokeWidth = 2.5.dp.toPx())
                        drawLine(onBg.copy(alpha = 0.5f), a, b, strokeWidth = 1.5.dp.toPx())
                        listOf(o, a, b, c).forEach { pt ->
                            drawCircle(ElectricCyan, radius = 4.5.dp.toPx(), center = pt)
                        }
                    }
                    1 -> {
                        // Right Circular Cone with r, h, l
                        val apex = Offset(w * 0.5f, h * 0.10f)
                        val baseCenter = Offset(w * 0.5f, h * 0.80f)
                        val rx = minOf(w, h) * 0.34f
                        val left = Offset(baseCenter.x - rx, baseCenter.y)
                        val right = Offset(baseCenter.x + rx, baseCenter.y)
                        drawOval(
                            color = ElectricCyan,
                            topLeft = Offset(left.x, baseCenter.y - 16.dp.toPx()),
                            size = Size(rx * 2f, 32.dp.toPx()),
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                        drawLine(ElectricCyan, apex, left, strokeWidth = 2.5.dp.toPx())
                        drawLine(CyberGold, apex, right, strokeWidth = 3.dp.toPx())
                        drawLine(
                            NeonEmerald,
                            apex,
                            baseCenter,
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                        )
                        drawLine(NeonViolet, baseCenter, right, strokeWidth = 2.5.dp.toPx())
                    }
                    else -> {
                        // Congruent Triangles ABC ≅ PQR
                        val t1 = Path().apply {
                            moveTo(w * 0.12f, h * 0.82f)
                            lineTo(w * 0.40f, h * 0.82f)
                            lineTo(w * 0.24f, h * 0.18f)
                            close()
                        }
                        val t2 = Path().apply {
                            moveTo(w * 0.58f, h * 0.82f)
                            lineTo(w * 0.86f, h * 0.82f)
                            lineTo(w * 0.70f, h * 0.18f)
                            close()
                        }
                        drawPath(t1, color = ElectricCyan, style = Stroke(width = 3.dp.toPx()))
                        drawPath(t2, color = NeonEmerald, style = Stroke(width = 3.dp.toPx()))
                        drawCircle(CyberGold, 4.dp.toPx(), Offset(w * 0.24f, h * 0.18f))
                        drawCircle(CyberGold, 4.dp.toPx(), Offset(w * 0.70f, h * 0.18f))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = when (selectedDiagram) {
                0 -> "Theorem 9.7: Angle subtended by arc AB at centre O (gold ∠AOB) is double the angle subtended at circle C (green ∠ACB)."
                1 -> "Cone Mensuration: Green dashed = height (h), Violet = radius (r), Gold slant = l = √(r² + h²). CSA = πrl, Vol = ⅓πr²h."
                else -> "Triangle Congruence: ΔABC ≅ ΔPQR under SAS, ASA, AAS, SSS, or RHS gives equal corresponding parts (CPCT)."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ScienceDiagramsSection() {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var atomicNumber by rememberSaveable { mutableIntStateOf(11) } // Sodium default
    val tabs = listOf("Bohr Atom (K-L-M)", "Plant Cell", "Motion v-t Graph", "Sound Wave")

    TasleemGlassCard(accentColor = NeonEmerald) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Science Interactive Diagrams",
                style = MaterialTheme.typography.titleMedium,
                color = NeonEmerald,
                fontWeight = FontWeight.Bold
            )
            StatusPill("BIO • CHEM • PHY", NeonEmerald)
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tabs.indices.toList()) { idx ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    label = { Text(tabs[idx]) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonEmerald.copy(alpha = 0.2f),
                        selectedLabelColor = NeonEmerald
                    )
                )
            }
        }
        if (selectedTab == 0) {
            Spacer(Modifier.height(8.dp))
            val quickElements = listOf(6 to "C (6)", 8 to "O (8)", 11 to "Na (11)", 17 to "Cl (17)", 18 to "Ar (18)")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickElements) { (z, label) ->
                    FilterChip(
                        selected = atomicNumber == z,
                        onClick = { atomicNumber = z },
                        label = { Text(label) }
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        val surfaceBg = MaterialTheme.colorScheme.surfaceVariant
        val onBg = MaterialTheme.colorScheme.onSurface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(195.dp)
                .background(surfaceBg.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(170.dp)) {
                val w = size.width
                val h = size.height
                when (selectedTab) {
                    0 -> {
                        // Bohr Atom Model with K=2, L=8, M=8 electrons
                        val center = Offset(w * 0.5f, h * 0.5f)
                        val maxR = minOf(w, h) * 0.46f
                        val k = minOf(2, atomicNumber)
                        val l = minOf(8, (atomicNumber - 2).coerceAtLeast(0))
                        val m = minOf(8, (atomicNumber - 10).coerceAtLeast(0))
                        drawCircle(CyberGold, radius = 12.dp.toPx(), center = center)
                        val shells = listOf(
                            Triple(maxR * 0.36f, k, ElectricCyan),
                            Triple(maxR * 0.66f, l, NeonEmerald),
                            Triple(maxR * 0.96f, m, NeonViolet)
                        )
                        shells.forEach { (radius, count, color) ->
                            if (count > 0 || radius == maxR * 0.36f) {
                                drawCircle(
                                    color = onBg.copy(alpha = 0.35f),
                                    radius = radius,
                                    center = center,
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                            }
                            for (i in 0 until count) {
                                val angle = (2.0 * PI * i / count.coerceAtLeast(1)) - PI / 2
                                val ex = center.x + (radius * cos(angle)).toFloat()
                                val ey = center.y + (radius * sin(angle)).toFloat()
                                drawCircle(color, radius = 4.dp.toPx(), center = Offset(ex, ey))
                            }
                        }
                    }
                    1 -> {
                        // Plant Cell Schematic: Cell Wall, Membrane, Vacuole, Nucleus, Chloroplast
                        drawRoundRect(
                            color = NeonEmerald,
                            topLeft = Offset(w * 0.14f, h * 0.08f),
                            size = Size(w * 0.72f, h * 0.84f),
                            cornerRadius = CornerRadius(22.dp.toPx()),
                            style = Stroke(width = 4.dp.toPx())
                        )
                        drawRoundRect(
                            color = ElectricCyan.copy(alpha = 0.7f),
                            topLeft = Offset(w * 0.18f, h * 0.13f),
                            size = Size(w * 0.64f, h * 0.74f),
                            cornerRadius = CornerRadius(18.dp.toPx()),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        // Large Central Vacuole
                        drawOval(
                            color = ElectricCyan.copy(alpha = 0.25f),
                            topLeft = Offset(w * 0.32f, h * 0.24f),
                            size = Size(w * 0.42f, h * 0.52f)
                        )
                        // Nucleus pushed to side
                        drawCircle(
                            color = NeonViolet,
                            radius = 16.dp.toPx(),
                            center = Offset(w * 0.26f, h * 0.45f)
                        )
                        // Chloroplasts
                        drawOval(NeonEmerald, topLeft = Offset(w * 0.24f, h * 0.70f), size = Size(22.dp.toPx(), 10.dp.toPx()))
                        drawOval(NeonEmerald, topLeft = Offset(w * 0.66f, h * 0.20f), size = Size(22.dp.toPx(), 10.dp.toPx()))
                        // Mitochondria
                        drawOval(CyberGold, topLeft = Offset(w * 0.65f, h * 0.72f), size = Size(24.dp.toPx(), 11.dp.toPx()))
                    }
                    2 -> {
                        // Velocity-Time Graph for Uniform Acceleration
                        val ox = w * 0.14f
                        val oy = h * 0.84f
                        drawLine(onBg, Offset(ox, h * 0.12f), Offset(ox, oy), strokeWidth = 2.5.dp.toPx())
                        drawLine(onBg, Offset(ox, oy), Offset(w * 0.90f, oy), strokeWidth = 2.5.dp.toPx())
                        val uPt = Offset(ox, h * 0.62f)
                        val vPt = Offset(w * 0.82f, h * 0.20f)
                        val area = Path().apply {
                            moveTo(ox, oy)
                            lineTo(uPt.x, uPt.y)
                            lineTo(vPt.x, vPt.y)
                            lineTo(vPt.x, oy)
                            close()
                        }
                        drawPath(area, color = ElectricCyan.copy(alpha = 0.22f))
                        drawLine(CyberGold, uPt, vPt, strokeWidth = 3.dp.toPx())
                        drawLine(
                            NeonEmerald,
                            uPt,
                            Offset(vPt.x, uPt.y),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                        )
                    }
                    else -> {
                        // Sound Wave: Compressions & Rarefactions + Sine Pressure Wave
                        val midY = h * 0.5f
                        drawLine(onBg.copy(alpha = 0.4f), Offset(w * 0.06f, midY), Offset(w * 0.94f, midY), 1.5.dp.toPx())
                        val wavePath = Path()
                        val steps = 80
                        for (i in 0..steps) {
                            val x = w * 0.06f + (w * 0.88f) * (i / steps.toFloat())
                            val y = midY - (h * 0.34f) * sin(i * 4f * PI / steps).toFloat()
                            if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                        }
                        drawPath(wavePath, color = ElectricCyan, style = Stroke(width = 3.dp.toPx()))
                        drawCircle(CyberGold, 5.dp.toPx(), Offset(w * 0.17f, h * 0.16f))
                        drawCircle(CyberGold, 5.dp.toPx(), Offset(w * 0.61f, h * 0.16f))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = when (selectedTab) {
                0 -> {
                    val k = minOf(2, atomicNumber)
                    val l = minOf(8, (atomicNumber - 2).coerceAtLeast(0))
                    val m = minOf(8, (atomicNumber - 10).coerceAtLeast(0))
                    val valency = when {
                        atomicNumber == 2 || l + m == 8 || atomicNumber == 18 -> 0
                        m > 0 -> if (m <= 4) m else 8 - m
                        l > 0 -> if (l <= 4) l else 8 - l
                        else -> k
                    }
                    "Bohr Shell Config (Z=$atomicNumber): K=$k, L=$l, M=$m | Valency = $valency"
                }
                1 -> "Plant Cell: Outer Green = Cell Wall (cellulose), Cyan = Plasma Membrane & Large Vacuole, Violet = Nucleus, Gold = Mitochondria."
                2 -> "v-t Graph: Gold slope = Acceleration a = (v - u)/t | Shaded Cyan Trapezium Area = Distance s = ut + ½at²."
                else -> "Sound Longitudinal Wave: Gold crests = Compressions (high density), troughs = Rarefactions; distance between 2 crests = Wavelength λ."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SstIndiaMapDiagramCard() {
    TasleemGlassCard(accentColor = CyberGold) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "SST India Map & Meridians Schematic",
                style = MaterialTheme.typography.titleMedium,
                color = CyberGold,
                fontWeight = FontWeight.Bold
            )
            StatusPill("GEOGRAPHY MAP", CyberGold)
        }
        Spacer(Modifier.height(10.dp))
        val surfaceBg = MaterialTheme.colorScheme.surfaceVariant
        val onBg = MaterialTheme.colorScheme.onSurface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(surfaceBg.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(185.dp)) {
                val w = size.width
                val h = size.height
                // Simplified India Geographic Bounding Box & Key Lat/Long Lines
                val indiaOutline = Path().apply {
                    moveTo(w * 0.46f, h * 0.06f) // Ladakh/J&K 37°6'N
                    lineTo(w * 0.56f, h * 0.14f)
                    lineTo(w * 0.62f, h * 0.30f)
                    lineTo(w * 0.85f, h * 0.34f) // Arunachal 97°25'E
                    lineTo(w * 0.78f, h * 0.50f)
                    lineTo(w * 0.64f, h * 0.54f) // West Bengal
                    lineTo(w * 0.48f, h * 0.94f) // Kanyakumari 8°4'N
                    lineTo(w * 0.32f, h * 0.55f)
                    lineTo(w * 0.22f, h * 0.45f) // Gujarat 68°7'E
                    lineTo(w * 0.34f, h * 0.24f)
                    close()
                }
                drawPath(indiaOutline, color = CyberGold.copy(alpha = 0.14f))
                drawPath(indiaOutline, color = CyberGold, style = Stroke(width = 2.5.dp.toPx()))

                // Tropic of Cancer 23°30'N
                drawLine(
                    color = ElectricCyan,
                    start = Offset(w * 0.14f, h * 0.47f),
                    end = Offset(w * 0.88f, h * 0.47f),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                )
                // Standard Meridian 82°30'E (Mirzapur UP)
                drawLine(
                    color = NeonEmerald,
                    start = Offset(w * 0.56f, h * 0.04f),
                    end = Offset(w * 0.56f, h * 0.96f),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                )
                // Mirzapur Intersection Highlight + Ganga & Godavari
                drawCircle(NeonEmerald, radius = 5.dp.toPx(), center = Offset(w * 0.56f, h * 0.38f))
                drawLine(ElectricCyan, Offset(w * 0.42f, h * 0.26f), Offset(w * 0.65f, h * 0.48f), 2.dp.toPx()) // Ganga
                drawLine(NeonViolet, Offset(w * 0.36f, h * 0.64f), Offset(w * 0.57f, h * 0.70f), 2.dp.toPx()) // Godavari
                drawCircle(onBg, radius = 3.5.dp.toPx(), center = Offset(w * 0.48f, h * 0.94f))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Key Map Coordinates: Top = 37°6'N, Bottom (Kanyakumari) = 8°4'N | West (Gujarat) = 68°7'E, East (Arunachal) = 97°25'E | Cyan Dashed = Tropic of Cancer (23°30'N, 8 states) | Green = Standard Meridian 82°30'E (IST = UTC+5:30).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
