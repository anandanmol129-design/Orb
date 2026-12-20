package de.mm20.launcher2.ui.component

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import de.mm20.launcher2.preferences.SearchBarStyle
import de.mm20.launcher2.ui.R
import de.mm20.launcher2.ui.launcher.orb.BrushStrokeBuffers
import de.mm20.launcher2.ui.launcher.orb.SearchBarBrushWidth
import de.mm20.launcher2.ui.launcher.orb.SearchBarCornerRadius
import de.mm20.launcher2.ui.launcher.orb.drawThemedRoundRectOutline
import de.mm20.launcher2.ui.launcher.orb.drawThemedSurfaceOverlay
import de.mm20.launcher2.ui.layout.BottomReversed
import de.mm20.launcher2.ui.theme.LocalOrbTheme
import de.mm20.launcher2.ui.theme.OrbOutlineStyle
import de.mm20.launcher2.ui.theme.transparency.transparency

@Composable
fun SearchBar(
    modifier: Modifier = Modifier,
    style: SearchBarStyle,
    level: SearchBarLevel,
    value: String,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester = remember { FocusRequester() },
    onFocus: () -> Unit = {},
    onUnfocus: () -> Unit = {},
    reverse: Boolean = false,
    darkColors: Boolean = false,
    readOnly: Boolean = false,
    menu: @Composable RowScope.() -> Unit = {},
    actions: @Composable ColumnScope.() -> Unit = {},
    onKeyboardActionGo: (KeyboardActionScope.() -> Unit)? = null,
    orbBrushOutlineColor: Color? = null,
    hideContainer: Boolean = false,
    contentAlpha: Float = 1f,
    onBoundsChanged: ((Rect) -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
) {

    val transition = updateTransition(level, label = "Searchbar")
    val context = LocalContext.current

    val elevation by transition.animateDp(
        label = "elevation",
        transitionSpec = {
            when {
                initialState == SearchBarLevel.Resting -> tween(
                    durationMillis = 200,
                    delayMillis = 200
                )

                targetState == SearchBarLevel.Resting -> tween(durationMillis = 200)
                else -> tween(durationMillis = 500)
            }
        }
    ) {
        when {
            it == SearchBarLevel.Resting && style != SearchBarStyle.Solid -> 0.dp
            it == SearchBarLevel.Raised -> 8.dp
            else -> 0.dp
        }
    }

    val backgroundOpacity by transition.animateFloat(label = "backgroundOpacity",
        transitionSpec = {
            when {
                initialState == SearchBarLevel.Resting -> tween(durationMillis = 200)
                targetState == SearchBarLevel.Resting -> tween(
                    durationMillis = 200,
                    delayMillis = 200
                )

                else -> tween(durationMillis = 200)
            }
        }) {
        when {
            it == SearchBarLevel.Active -> MaterialTheme.transparency.surface
            style != SearchBarStyle.Transparent -> 1f
            it == SearchBarLevel.Resting -> 0f
            else -> 1f
        }
    }

    val contentColor by transition.animateColor(label = "textColor",
        transitionSpec = {
            when {
                initialState == SearchBarLevel.Resting -> tween(durationMillis = 200)
                targetState == SearchBarLevel.Resting -> tween(
                    durationMillis = 200,
                    delayMillis = 200
                )

                else -> tween(durationMillis = 500)
            }
        }) {
        when {
            style != SearchBarStyle.Transparent -> MaterialTheme.colorScheme.onSurface
            it == SearchBarLevel.Resting -> if (darkColors) Color(0, 0, 0, 180) else Color.White
            else -> MaterialTheme.colorScheme.onSurface
        }
    }

    val opacity by transition.animateFloat(label = "opacity") {
        if (style == SearchBarStyle.Hidden && it == SearchBarLevel.Resting) 0f
        else 1f
    }

    val orbTheme = LocalOrbTheme.current
    val brushBuffers = remember { BrushStrokeBuffers() }
    val surfaceClipPath = remember { Path() }
    val cornerRadiusDp = if (orbTheme.syncEnabled && orbTheme.cardCornerRadiusDp != null) {
        orbTheme.cardCornerRadiusDp.dp
    } else {
        SearchBarCornerRadius
    }
    val cardShape = if (orbBrushOutlineColor != null) {
        RoundedCornerShape(cornerRadiusDp)
    } else {
        MaterialTheme.shapes.medium
    }
    val effectiveOpacity = if (hideContainer) 1f else opacity
    val cardModifier = modifier
        .let { base ->
            if (onBoundsChanged != null) {
                base.onGloballyPositioned { coords ->
                    onBoundsChanged(coords.boundsInRoot())
                }
            } else {
                base
            }
        }
        .alpha(effectiveOpacity)
        .let { base ->
            if (orbBrushOutlineColor != null && !hideContainer) {
                base.drawWithContent {
                    val cornerPx = minOf(size.height * 0.5f, cornerRadiusDp.toPx())
                    val rect = Rect(0f, 0f, size.width, size.height)
                    if (orbTheme.syncEnabled && orbTheme.outlineStyle == OrbOutlineStyle.Brutalist) {
                        val off = 3.dp.toPx()
                        drawRoundRect(
                            color = orbTheme.outlineShadowColor,
                            topLeft = androidx.compose.ui.geometry.Offset(off, off),
                            size = size,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerPx, cornerPx),
                        )
                    }
                    drawContent()
                    val strokeWidthPx = if (orbTheme.syncEnabled) {
                        orbTheme.searchBarStrokeWidthDp.dp.toPx()
                    } else {
                        SearchBarBrushWidth.toPx()
                    }
                    drawThemedRoundRectOutline(
                        rect = rect,
                        cornerRadius = cornerPx,
                        style = orbTheme.outlineStyle,
                        color = orbBrushOutlineColor,
                        baseWidth = strokeWidthPx,
                        buffers = brushBuffers,
                        shadowColor = orbTheme.outlineShadowColor,
                    )
                }
            } else {
                base
            }
        }

    LauncherCard(
        modifier = cardModifier,
        shape = cardShape,
        backgroundOpacity = if (hideContainer) 0f else backgroundOpacity,
        elevation = if (hideContainer) 0.dp else elevation,
        drawThemeOutline = orbBrushOutlineColor == null,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides contentColor
        ) {
            Column(
                modifier = Modifier
                    .let { base ->
                        if (orbBrushOutlineColor != null && !hideContainer && orbTheme.syncEnabled) {
                            base.drawBehind {
                                val cornerPx = minOf(size.height * 0.5f, cornerRadiusDp.toPx())
                                drawThemedSurfaceOverlay(
                                    rect = Rect(0f, 0f, size.width, size.height),
                                    cornerRadius = cornerPx,
                                    surfaceStyle = orbTheme.surfaceStyle,
                                    outlineColor = orbBrushOutlineColor,
                                    accentColor = orbTheme.accentColor,
                                    clipPathBuffer = surfaceClipPath,
                                )
                            }
                        } else {
                            base
                        }
                    }
                    .let { base -> if (contentAlpha < 0.999f) base.alpha(contentAlpha) else base },
                verticalArrangement = if (reverse) Arrangement.BottomReversed else Arrangement.Top
            ) {
                Row(
                    modifier = Modifier.height(48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leadingIcon != null) {
                        Box(
                            modifier = Modifier.padding(12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            leadingIcon()
                        }
                    } else {
                        Icon(
                            modifier = Modifier.padding(12.dp),
                            painter = painterResource(R.drawable.search_24px),
                            contentDescription = null,
                            tint = contentColor
                        )
                    }
                    Box(
                        modifier = Modifier.weight(1f)
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_bar_placeholder),
                                style = MaterialTheme.typography.titleMedium,
                                color = contentColor
                            )
                        }
                        BasicTextField(
                            modifier = Modifier
                                .onFocusChanged {
                                    if (it.hasFocus) onFocus()
                                }
                                .focusRequester(focusRequester)
                                .fillMaxWidth()
                                .semantics {
                                    contentDescription = context.getString(R.string.search_bar_placeholder)
                                },
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                color = contentColor
                            ),
                            singleLine = true,
                            value = value,
                            onValueChange = onValueChange,
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Go,
                                autoCorrectEnabled = false,
                                capitalization = KeyboardCapitalization.None,
                            ),
                            keyboardActions = KeyboardActions(
                                onGo = onKeyboardActionGo,
                            ),
                            readOnly = readOnly,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        menu()
                    }
                }
                this.actions()
            }
        }
    }
}

enum class SearchBarLevel: Comparable<SearchBarLevel> {
    /**
     * The default, "hidden" state, when the launcher is in its initial state (scroll position is 0
     * and search is closed)
     */
    Resting,

    /**
     * When the search is open but there is no content behind the search bar (scroll position is 0)
     */
    Active,

    /**
     * When there is content below the search bar which requires the search bar to be raised above
     * this content (scroll position is not 0)
     */
    Raised
}