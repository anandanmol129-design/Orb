package de.mm20.launcher2.ui.launcher.orb

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import de.mm20.launcher2.orb.pie.PieItem
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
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

/** A single slot on the pie ring around the orb when a folder fans out CW and ACW. */
internal data class OrbFolderRingSlot(
    val startAngleRad: Double,
    val deltaAngleRad: Double,
    val targetAngleRad: Double,
    val targetCenter: Offset,
    val diameterPx: Float,
)

/**
 * Computes evenly spaced slots around [center] at [ringRadiusPx] fanning outward symmetrically in
 * both clockwise (+angle) and anti-clockwise (-angle) directions from [folderAngleRad].
 */
internal fun orbFolderRingSlots(
    count: Int,
    folderAngleRad: Double,
    center: Offset,
    ringRadiusPx: Float,
    baseDiameterPx: Float,
    minDiameterPx: Float,
): List<OrbFolderRingSlot> {
    if (count <= 0 || ringRadiusPx <= 0f) return emptyList()

    val maxNonOverlap = if (count <= 1) {
        baseDiameterPx
    } else {
        ((2.0 * PI * ringRadiusPx) / count * 0.86).toFloat()
    }
    val diameterPx = minOf(baseDiameterPx, maxNonOverlap).coerceAtLeast(minDiameterPx)
    val step = 2.0 * PI / count

    return List(count) { k ->
        val delta = if (count == 1) {
            0.0
        } else {
            val pair = k / 2
            val sign = if (k % 2 == 0) 1.0 else -1.0
            sign * (pair + 0.5) * step
        }
        val targetAngle = folderAngleRad + delta
        val targetCenter = Offset(
            center.x + ringRadiusPx * cos(targetAngle).toFloat(),
            center.y + ringRadiusPx * sin(targetAngle).toFloat(),
        )
        OrbFolderRingSlot(
            startAngleRad = folderAngleRad,
            deltaAngleRad = delta,
            targetAngleRad = targetAngle,
            targetCenter = targetCenter,
            diameterPx = diameterPx,
        )
    }
}

/**
 * Returns the index of the folder ring slot closest in angle to [pointer], or -1 when inside the
 * orb dead zone (cancels back to idle) or when [slots] is empty.
 */
internal fun orbFolderRingHitTest(
    pointer: Offset,
    center: Offset,
    deadZonePx: Float,
    slots: List<OrbFolderRingSlot>,
): Int {
    if (slots.isEmpty()) return -1
    val dx = pointer.x - center.x
    val dy = pointer.y - center.y
    if (dx * dx + dy * dy < deadZonePx * deadZonePx) return -1

    val pointerAngle = atan2(dy.toDouble(), dx.toDouble())
    var bestIdx = 0
    var bestDiff = abs(normalizeAngleRad(pointerAngle - slots[0].targetAngleRad))
    for (i in 1 until slots.size) {
        val diff = abs(normalizeAngleRad(pointerAngle - slots[i].targetAngleRad))
        if (diff < bestDiff) {
            bestDiff = diff
            bestIdx = i
        }
    }
    return bestIdx
}

private fun normalizeAngleRad(angle: Double): Double {
    var a = angle
    while (a > PI) a -= 2.0 * PI
    while (a < -PI) a += 2.0 * PI
    return a
}

/**
 * Displays a folder's entries fanned around the orb on the pie ring, flying out simultaneously
 * clockwise and anti-clockwise from the folder slice's angle and replacing the regular pie icons.
 */
@Composable
internal fun OrbFolderRing(
    folder: PieItem.Folder,
    folderAngleRad: Double,
    center: Offset,
    ringRadiusPx: Float,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val baseDiameterPx = with(density) { 62.dp.toPx() }
    val minDiameterPx = with(density) { 44.dp.toPx() }
    val slots = remember(folder.children.size, folderAngleRad, center, ringRadiusPx, baseDiameterPx, minDiameterPx) {
        orbFolderRingSlots(
            count = folder.children.size,
            folderAngleRad = folderAngleRad,
            center = center,
            ringRadiusPx = ringRadiusPx,
            baseDiameterPx = baseDiameterPx,
            minDiameterPx = minDiameterPx,
        )
    }

    val flyProgress = remember(folder.id) { Animatable(0f) }
    LaunchedEffect(folder.id) {
        flyProgress.snapTo(0f)
        flyProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        )
    }

    Box(modifier = modifier) {
        folder.children.forEachIndexed { index, item ->
            val slot = slots.getOrNull(index) ?: return@forEachIndexed
            val pair = index / 2
            val stagger = (pair * 0.045f).coerceAtMost(0.22f)
            val rawT = (flyProgress.value - stagger) / (1f - stagger)
            val angleT = rawT.coerceAtLeast(0f)
            val alphaT = rawT.coerceIn(0f, 1f)

            val currentAngle = slot.startAngleRad + slot.deltaAngleRad * angleT
            val x = center.x + ringRadiusPx * cos(currentAngle).toFloat()
            val y = center.y + ringRadiusPx * sin(currentAngle).toFloat()

            val isSelected = index == selectedIndex
            val hoverRatio by animateFloatAsState(
                targetValue = if (isSelected) (78f / 62f) else 1f,
                animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
                label = "orbFolderRingHover",
            )
            val sizePx = slot.diameterPx * hoverRatio
            val sizeDp = with(density) { sizePx.toDp() }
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
                            (x - sizePx / 2f).roundToInt(),
                            (y - sizePx / 2f).roundToInt(),
                        )
                    }
                    .size(sizeDp)
                    .graphicsLayer {
                        val popScale = 0.45f + 0.55f * alphaT
                        scaleX = popScale
                        scaleY = popScale
                        alpha = (0.15f + 0.85f * alphaT).coerceIn(0f, 1f)
                    }
                    .clip(CircleShape)
                    .background(container)
                    .then(
                        if (isSelected) {
                            Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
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
