package de.mm20.launcher2.ui.launcher.orb

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import de.mm20.launcher2.orb.OrbFill
import de.mm20.launcher2.orb.OrbShape
import de.mm20.launcher2.orb.pie.PieItem
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The window that opens when a pie folder is chosen: its entries as a simple grid. The "+" at
 * the top right adds anything the pie can hold (through the same picker), and the "−" shows a
 * removal badge on every entry - tapping an entry then removes it. Tapping outside the window
 * dismisses it.
 */
@Composable
fun OrbFolderView(
    folder: PieItem.Folder,
    onOpen: (PieItem) -> Unit,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    // Per folder, so opening another folder starts without badges.
    var removing by remember(folder.id) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.3f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                // ~2 cm from the bottom edge, low enough to reach every entry with a thumb.
                .padding(start = 32.dp, end = 32.dp, bottom = 126.dp)
                .widthIn(max = 336.dp)
                // The window body swallows taps, so only the scrim dismisses.
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = folder.label,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    FolderButton(glyph = "+", active = false, onClick = onAdd)
                    Spacer(Modifier.width(8.dp))
                    FolderButton(glyph = "−", active = removing, onClick = { removing = !removing })
                }
                Spacer(Modifier.size(8.dp))
                if (folder.children.isEmpty()) {
                    Text(
                        text = "Empty. Add items with +.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.heightIn(max = 320.dp),
                    ) {
                        itemsIndexed(folder.children) { index, item ->
                            FolderEntry(
                                item = item,
                                removing = removing,
                                onClick = {
                                    if (removing) onRemove(index) else onOpen(item)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** One of the round "+" / "−" buttons at the top right of a folder window. */
@Composable
private fun FolderButton(
    glyph: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(
                if (active) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.primaryContainer
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = glyph,
            style = MaterialTheme.typography.titleLarge,
            color = if (active) MaterialTheme.colorScheme.onErrorContainer
            else MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

/** One entry of a folder window: its icon in a round chip with the label underneath. */
@Composable
private fun FolderEntry(
    item: PieItem,
    removing: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                PieItemIcon(item = item, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            }
            if (removing) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "−",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onError,
                    )
                }
            }
        }
        Spacer(Modifier.size(4.dp))
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(64.dp),
            )
    }
}

/** A single packed icon slot inside the orb when a folder flies out to fill it. */
internal data class OrbFolderSlot(
    val center: Offset,
    val diameterPx: Float,
)

/**
 * Computes symmetric packed icon slots inside a circle of [orbRadius] around [center].
 */
internal fun orbFolderSlots(
    count: Int,
    center: Offset,
    orbRadius: Float,
    minIconPx: Float,
    maxIconPx: Float,
): List<OrbFolderSlot> {
    if (count <= 0 || orbRadius <= 0f) return emptyList()

    fun ring(n: Int, radius: Float, startAngle: Double): List<Offset> = List(n) { i ->
        val angle = startAngle + i * (2.0 * PI / n)
        Offset(
            center.x + radius * cos(angle).toFloat(),
            center.y + radius * sin(angle).toFloat(),
        )
    }

    val centers: List<Offset> = when (count) {
        1 -> listOf(center)
        2 -> listOf(
            center + Offset(-0.38f * orbRadius, 0f),
            center + Offset(0.38f * orbRadius, 0f),
        )
        3 -> ring(3, 0.42f * orbRadius, -PI / 2.0)
        4 -> ring(4, 0.45f * orbRadius, -3.0 * PI / 4.0)
        5 -> ring(5, 0.50f * orbRadius, -PI / 2.0)
        6 -> ring(6, 0.54f * orbRadius, -PI / 2.0)
        7 -> listOf(center) + ring(6, 0.56f * orbRadius, -PI / 2.0)
        8, 9 -> listOf(center) + ring(count - 1, 0.58f * orbRadius, -PI / 2.0)
        in 10..12 -> {
            val outerCount = count - 3
            ring(3, 0.30f * orbRadius, -PI / 2.0) +
                ring(outerCount, 0.66f * orbRadius, -PI / 2.0 + PI / outerCount)
        }
        else -> {
            val outerCount = count - 7
            listOf(center) +
                ring(6, 0.38f * orbRadius, -PI / 2.0) +
                ring(outerCount, 0.72f * orbRadius, -PI / 2.0 + PI / outerCount)
        }
    }

    val diameterPx = if (count == 1) {
        (orbRadius * 0.72f).coerceIn(minIconPx, maxIconPx)
    } else {
        var minPairDist = Float.MAX_VALUE
        for (i in centers.indices) {
            for (j in i + 1 until centers.size) {
                val d = (centers[i] - centers[j]).getDistance()
                if (d < minPairDist) minPairDist = d
            }
        }
        val maxRadialDist = centers.maxOf { (it - center).getDistance() }
        val maxByNeighbors = minPairDist * 0.84f
        val maxByBoundary = ((orbRadius * 0.90f - maxRadialDist) * 2f).coerceAtLeast(minIconPx)
        minOf(maxByNeighbors, maxByBoundary).coerceIn(minIconPx, maxIconPx)
    }

    return centers.map { OrbFolderSlot(it, diameterPx) }
}

/**
 * Returns the index of the folder icon slot hit by [pointer], or -1 if outside the orb or too far
 * from every icon.
 */
internal fun orbFolderHitTest(
    pointer: Offset,
    center: Offset,
    orbRadius: Float,
    slots: List<OrbFolderSlot>,
    minHitRadiusPx: Float,
): Int {
    if (slots.isEmpty() || (pointer - center).getDistance() > orbRadius * 1.15f) return -1
    var bestIdx = 0
    var bestDist = (pointer - slots[0].center).getDistance()
    for (i in 1 until slots.size) {
        val d = (pointer - slots[i].center).getDistance()
        if (d < bestDist) {
            bestDist = d
            bestIdx = i
        }
    }
    val hitThreshold = maxOf(slots[bestIdx].diameterPx * 0.85f, minHitRadiusPx)
    return if (bestDist <= hitThreshold) bestIdx else -1
}

/**
 * Displays a folder's entries after they fly out from the pie slice position and fill the orb.
 */
@Composable
internal fun OrbFolderInOrb(
    folder: PieItem.Folder,
    sourceCenter: Offset,
    orbCenter: Offset,
    orbRadius: Float,
    orbShape: OrbShape,
    orbFill: OrbFill,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val minIconPx = with(density) { 28.dp.toPx() }
    val maxIconPx = with(density) { 56.dp.toPx() }
    val slots = remember(folder.children.size, orbCenter, orbRadius, minIconPx, maxIconPx) {
        orbFolderSlots(
            count = folder.children.size,
            center = orbCenter,
            orbRadius = orbRadius,
            minIconPx = minIconPx,
            maxIconPx = maxIconPx,
        )
    }

    val flyProgress = remember(folder.id) { Animatable(0f) }
    LaunchedEffect(folder.id) {
        flyProgress.snapTo(0f)
        flyProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        )
    }

    Box(modifier = modifier) {
        if (orbFill == OrbFill.Outline) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = orbBodyPath(orbShape, orbCenter, orbRadius)
                drawPath(
                    path = path,
                    color = Color.Black.copy(alpha = 0.45f * flyProgress.value.coerceIn(0f, 1f)),
                )
            }
        }

        folder.children.forEachIndexed { index, item ->
            val slot = slots.getOrNull(index) ?: return@forEachIndexed
            val stagger = (index * 0.03f).coerceAtMost(0.24f)
            val rawT = (flyProgress.value - stagger) / (1f - stagger)
            val posT = rawT.coerceAtLeast(0f)
            val alphaT = rawT.coerceIn(0f, 1f)

            val x = sourceCenter.x + (slot.center.x - sourceCenter.x) * posT
            val y = sourceCenter.y + (slot.center.y - sourceCenter.y) * posT

            val isSelected = index == selectedIndex
            val hoverScale by animateFloatAsState(
                targetValue = if (isSelected) 1.24f else 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                label = "orbFolderHover",
            )
            val combinedScale = (0.35f + 0.65f * alphaT) * hoverScale
            val sizeDp = with(density) { slot.diameterPx.toDp() }
            val container = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)
            }
            val content = if (isSelected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurface
            }

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (x - slot.diameterPx / 2f).roundToInt(),
                            (y - slot.diameterPx / 2f).roundToInt(),
                        )
                    }
                    .size(sizeDp)
                    .graphicsLayer {
                        scaleX = combinedScale
                        scaleY = combinedScale
                        alpha = (0.15f + 0.85f * alphaT).coerceIn(0f, 1f)
                    }
                    .clip(CircleShape)
                    .background(container)
                    .then(
                        if (isSelected) {
                            Modifier.border(2.dp, MaterialTheme.colorScheme.onPrimary, CircleShape)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                PieItemIcon(item = item, tint = content)
            }
        }
    }
}
