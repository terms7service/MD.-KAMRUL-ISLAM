package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CoverAccentTheme
import com.example.data.CoverLayer
import com.example.data.CoverLayoutTemplate
import com.example.data.CoverPageState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LibreBaskervilleFamily
import com.example.ui.theme.PaperBorderGray
import com.example.ui.theme.PaperCanvasBackdrop
import com.example.ui.theme.PaperInk
import com.example.ui.theme.PaperLabelGray
import com.example.ui.theme.PaperRuleGray
import com.example.ui.theme.PaperSubInk
import com.example.ui.theme.PaperTint
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SlateHeader
import kotlin.math.roundToInt

@Composable
fun ZoomableA4PreviewPane(
    state: CoverPageState,
    logoBitmap: Bitmap?,
    onSelectTemplate: (CoverLayoutTemplate) -> Unit = {},
    onSelectAccent: (CoverAccentTheme) -> Unit = {},
    onToggleLayer: (CoverLayer) -> Unit = {},
    onEnableAllLayers: () -> Unit = {},
    onResetDefaultLayers: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var targetScale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var showQuickPanel by remember { mutableStateOf(false) }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(stiffness = 500f),
        label = "preview_zoom"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PaperCanvasBackdrop)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val next = (targetScale * zoom).coerceIn(0.8f, 2.6f)
                            targetScale = next
                            if (next <= 1.01f) {
                                offsetX = 0f
                                offsetY = 0f
                            } else {
                                val maxOffsetX = size.width * (next - 1f) * 0.55f
                                val maxOffsetY = size.height * (next - 1f) * 0.55f
                                offsetX = (offsetX + pan.x).coerceIn(-maxOffsetX, maxOffsetX)
                                offsetY = (offsetY + pan.y).coerceIn(-maxOffsetY, maxOffsetY)
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (targetScale > 1.15f) {
                                    targetScale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    targetScale = 1.75f
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                val horizontalPad = 24.dp
                val verticalPad = 68.dp
                val availW = (maxWidth - horizontalPad).coerceAtLeast(180.dp)
                val availH = (maxHeight - verticalPad).coerceAtLeast(240.dp)
                val a4Ratio = 210f / 297f
                val sheetWidth = if (availW / availH > a4Ratio) {
                    availH * a4Ratio
                } else {
                    availW
                }

                Box(
                    modifier = Modifier
                        .padding(top = 46.dp, bottom = 10.dp)
                        .width(sheetWidth)
                        .aspectRatio(a4Ratio)
                        .graphicsLayer {
                            scaleX = animatedScale
                            scaleY = animatedScale
                            translationX = offsetX
                            translationY = offsetY
                        }
                        .shadow(14.dp, RoundedCornerShape(2.dp))
                        .background(PaperWhite)
                ) {
                    CoverPageSheet(
                        state = state,
                        logoBitmap = logoBitmap,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Floating Preview Toolbar
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp),
                shape = CircleShape,
                color = SlateHeader.copy(alpha = 0.94f),
                contentColor = Color.White,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { showQuickPanel = !showQuickPanel },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .testTag("toggle_quick_layers_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = stringResource(R.string.cd_toggle_quick_panel),
                            tint = if (showQuickPanel) Color(state.accentTheme.tintArgb) else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = state.layoutTemplate.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.95f),
                        modifier = Modifier.padding(end = 6.dp)
                    )

                    IconButton(
                        onClick = {
                            targetScale = (targetScale - 0.25f).coerceIn(0.8f, 2.6f)
                            if (targetScale <= 1.01f) {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .testTag("zoom_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = stringResource(R.string.cd_zoom_out),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = "${(animatedScale * 100f).roundToInt()}%",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )

                    IconButton(
                        onClick = {
                            targetScale = (targetScale + 0.25f).coerceIn(0.8f, 2.6f)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .testTag("zoom_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_zoom_in),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            targetScale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .testTag("zoom_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitScreen,
                            contentDescription = stringResource(R.string.cd_zoom_reset),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }

        // Expandable Live Layout, Accent & Multi-Select Layer Panel
        AnimatedVisibility(
            visible = showQuickPanel,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LayoutTemplateStrip(
                        selectedTemplate = state.layoutTemplate,
                        accentColor = Color(state.accentTheme.primaryArgb),
                        onSelectTemplate = onSelectTemplate
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.label_toggle_layers),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row {
                            TextButton(
                                onClick = onResetDefaultLayers,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(stringResource(R.string.btn_layers_default), style = MaterialTheme.typography.labelMedium)
                            }
                            TextButton(
                                onClick = onEnableAllLayers,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(stringResource(R.string.btn_layers_all), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    LayerMultiSelectorChips(
                        enabledLayers = state.enabledLayers,
                        accentColor = Color(state.accentTheme.primaryArgb),
                        onToggleLayer = onToggleLayer
                    )

                    AccentColorRow(
                        selectedAccent = state.accentTheme,
                        onSelectAccent = onSelectAccent
                    )
                }
            }
        }
    }
}

@Composable
fun CoverPageSheet(
    state: CoverPageState,
    logoBitmap: Bitmap?,
    modifier: Modifier = Modifier
) {
    val logoImageBitmap = remember(logoBitmap, state.logoRevision) {
        logoBitmap?.asImageBitmap()
    }
    val accentColor = Color(state.accentTheme.primaryArgb)
    val accentTint = Color(state.accentTheme.tintArgb)

    BoxWithConstraints(
        modifier = modifier
            .background(PaperWhite)
            .testTag("a4_cover_sheet")
    ) {
        val scale = (maxWidth.value / 595f).coerceAtLeast(0.25f)
        val density = LocalDensity.current

        @Composable
        fun pt(points: Float): TextUnit = with(density) { (points * scale).dp.toSp() }

        when (state.layoutTemplate) {
            CoverLayoutTemplate.CLASSIC_FRAME -> ClassicFrameSheet(
                state = state,
                logoImageBitmap = logoImageBitmap,
                accentColor = accentColor,
                scale = scale,
                pt = { pt(it) }
            )

            CoverLayoutTemplate.MODERN_SIDEBAR -> ModernSidebarSheet(
                state = state,
                logoImageBitmap = logoImageBitmap,
                accentColor = accentColor,
                accentTint = accentTint,
                scale = scale,
                pt = { pt(it) }
            )

            CoverLayoutTemplate.MINIMAL_ACADEMIC -> MinimalAcademicSheet(
                state = state,
                logoImageBitmap = logoImageBitmap,
                accentColor = accentColor,
                scale = scale,
                pt = { pt(it) }
            )

            CoverLayoutTemplate.ROYAL_BANNER -> RoyalBannerSheet(
                state = state,
                logoImageBitmap = logoImageBitmap,
                accentColor = accentColor,
                accentTint = accentTint,
                scale = scale,
                pt = { pt(it) }
            )

            CoverLayoutTemplate.GEOMETRIC_CARD -> GeometricCardSheet(
                state = state,
                logoImageBitmap = logoImageBitmap,
                accentColor = accentColor,
                accentTint = accentTint,
                scale = scale,
                pt = { pt(it) }
            )
        }
    }
}

@Composable
private fun ClassicFrameSheet(
    state: CoverPageState,
    logoImageBitmap: ImageBitmap?,
    accentColor: Color,
    scale: Float,
    pt: @Composable (Float) -> TextUnit
) {
    val density = LocalDensity.current
    val pagePadding = (34f * scale).dp
    val frameGap = (3.5f * scale).dp
    val cornerLenPx = with(density) { (13f * scale).dp.toPx() }
    val cornerStrokePx = with(density) { (2.4f * scale).dp.toPx() }
    val showBorder = state.hasLayer(CoverLayer.OUTER_BORDER)

    Box(modifier = Modifier.fillMaxSize()) {
        CoverWatermarkLayer(state, logoImageBitmap, accentColor, scale, pt)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(pagePadding)
                .then(
                    if (showBorder) {
                        Modifier
                            .border((2f * scale).dp, accentColor)
                            .drawBehind {
                                val cOff = cornerStrokePx * 0.5f
                                val w = size.width
                                val h = size.height
                                drawLine(accentColor, Offset(-cOff, -cOff), Offset(cornerLenPx, -cOff), cornerStrokePx, StrokeCap.Square)
                                drawLine(accentColor, Offset(-cOff, -cOff), Offset(-cOff, cornerLenPx), cornerStrokePx, StrokeCap.Square)
                                drawLine(accentColor, Offset(w + cOff, -cOff), Offset(w - cornerLenPx, -cOff), cornerStrokePx, StrokeCap.Square)
                                drawLine(accentColor, Offset(w + cOff, -cOff), Offset(w + cOff, cornerLenPx), cornerStrokePx, StrokeCap.Square)
                                drawLine(accentColor, Offset(-cOff, h + cOff), Offset(cornerLenPx, h + cOff), cornerStrokePx, StrokeCap.Square)
                                drawLine(accentColor, Offset(-cOff, h + cOff), Offset(-cOff, h - cornerLenPx), cornerStrokePx, StrokeCap.Square)
                                drawLine(accentColor, Offset(w + cOff, h + cOff), Offset(w - cornerLenPx, h + cOff), cornerStrokePx, StrokeCap.Square)
                                drawLine(accentColor, Offset(w + cOff, h + cOff), Offset(w + cOff, h - cornerLenPx), cornerStrokePx, StrokeCap.Square)
                            }
                            .padding(frameGap)
                            .border((0.85f * scale).dp, PaperBorderGray)
                    } else Modifier
                )
                .padding(horizontal = (21f * scale).dp, vertical = (18f * scale).dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. University Branding & Header
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.hasLayer(CoverLayer.LOGO) && logoImageBitmap != null) {
                        Image(
                            bitmap = logoImageBitmap,
                            contentDescription = stringResource(R.string.cd_university_logo),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size((80f * scale).dp)
                                .padding(bottom = (6f * scale).dp)
                        )
                    }
                    Text(
                        text = state.universityName,
                        fontFamily = LibreBaskervilleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(23.5f),
                        lineHeight = pt(27f),
                        letterSpacing = pt(1.1f),
                        color = accentColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height((4f * scale).dp))
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(IntrinsicSize.Max)
                    ) {
                        Text(
                            text = state.headerDepartment,
                            fontFamily = LibreBaskervilleFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(10.5f),
                            lineHeight = pt(13.5f),
                            letterSpacing = pt(0.55f),
                            color = PaperSubInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(
                                horizontal = (12f * scale).dp,
                                vertical = (2f * scale).dp
                            )
                        )
                        Spacer(modifier = Modifier.height((5f * scale).dp))
                        HorizontalDivider(thickness = (1.25f * scale).dp, color = accentColor)
                    }
                }

                // 2. Document Type Badge & Title
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.hasLayer(CoverLayer.BADGE)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape((2.5f * scale).dp))
                                .background(accentColor)
                                .padding(
                                    horizontal = (15f * scale).dp,
                                    vertical = (5f * scale).dp
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.docTypeHeading.ifBlank { "COVER PAGE" },
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = pt(11f),
                                lineHeight = pt(14f),
                                letterSpacing = pt(0.9f),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height((11f * scale).dp))
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) {
                            HorizontalDivider(thickness = (0.85f * scale).dp, color = PaperRuleGray)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) PaperTint else Color.Transparent)
                                .padding(
                                    horizontal = (12f * scale).dp,
                                    vertical = (9f * scale).dp
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.title,
                                fontFamily = LibreBaskervilleFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = pt(15.5f),
                                lineHeight = pt(21f),
                                color = PaperInk,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) {
                            HorizontalDivider(thickness = (0.85f * scale).dp, color = PaperRuleGray)
                        }
                    }
                }

                // 3. Course & Batch / Semester
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.cover_course_label),
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(8.2f),
                        letterSpacing = pt(1f),
                        color = PaperLabelGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height((3f * scale).dp))
                    Text(
                        text = state.combinedCourseLine(),
                        fontFamily = LibreBaskervilleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(13f),
                        lineHeight = pt(17f),
                        color = PaperInk,
                        textAlign = TextAlign.Center
                    )

                    if (state.hasLayer(CoverLayer.BATCH_SEMESTER)) {
                        Spacer(modifier = Modifier.height((11f * scale).dp))
                        Surface(
                            modifier = Modifier.width((332f * scale).dp),
                            shape = RoundedCornerShape((3f * scale).dp),
                            color = PaperWhite,
                            border = BorderStroke((0.85f * scale).dp, PaperRuleGray)
                        ) {
                            Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = (9f * scale).dp, vertical = (7f * scale).dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = stringResource(R.string.label_batch),
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = pt(8f),
                                        letterSpacing = pt(0.9f),
                                        color = PaperLabelGray
                                    )
                                    Spacer(modifier = Modifier.height((2f * scale).dp))
                                    Text(
                                        text = state.batch,
                                        fontFamily = LibreBaskervilleFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = pt(11.5f),
                                        lineHeight = pt(14.5f),
                                        color = PaperInk,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                VerticalDivider(
                                    thickness = (0.85f * scale).dp,
                                    color = PaperRuleGray
                                )

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = (9f * scale).dp, vertical = (7f * scale).dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = stringResource(R.string.label_semester),
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = pt(8f),
                                        letterSpacing = pt(0.9f),
                                        color = PaperLabelGray,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height((2f * scale).dp))
                                    Text(
                                        text = state.semester,
                                        fontFamily = LibreBaskervilleFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = pt(11.5f),
                                        lineHeight = pt(14.5f),
                                        color = PaperInk,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Submitted By & Submitted To Table
                if (state.hasLayer(CoverLayer.SUBMISSION_TABLE)) {
                    SubmissionBox(
                        state = state,
                        accentColor = accentColor,
                        scale = scale,
                        pt = pt
                    )
                }

                // 5. Date of Submission
                if (state.hasLayer(CoverLayer.DATE)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = (4f * scale).dp)
                    ) {
                        Text(
                            text = stringResource(R.string.label_date),
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(8.2f),
                            letterSpacing = pt(1f),
                            color = PaperLabelGray
                        )
                        Spacer(modifier = Modifier.height((3f * scale).dp))
                        Text(
                            text = state.submissionDate,
                            fontFamily = LibreBaskervilleFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(11.5f),
                            lineHeight = pt(15f),
                            color = PaperInk
                        )
                    }
                }
            }
        }
    }
}
