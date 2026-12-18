package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CoverAccentTheme
import com.example.data.CoverLayer
import com.example.data.CoverLayoutTemplate
import com.example.ui.theme.PaperBorderGray
import com.example.ui.theme.PaperRuleGray
import com.example.ui.theme.PaperWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LayoutSelectorCard(
    selectedTemplate: CoverLayoutTemplate,
    selectedAccent: CoverAccentTheme,
    enabledLayers: Set<CoverLayer>,
    onSelectTemplate: (CoverLayoutTemplate) -> Unit,
    onSelectAccent: (CoverAccentTheme) -> Unit,
    onToggleLayer: (CoverLayer) -> Unit,
    onEnableAllLayers: () -> Unit,
    onResetDefaultLayers: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.section_layout_layers),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "${enabledLayers.size}/${CoverLayer.entries.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.label_choose_layout),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            LayoutTemplateStrip(
                selectedTemplate = selectedTemplate,
                accentColor = Color(selectedAccent.primaryArgb),
                onSelectTemplate = onSelectTemplate
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.label_accent_color),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            AccentColorRow(
                selectedAccent = selectedAccent,
                onSelectAccent = onSelectAccent
            )

            Spacer(modifier = Modifier.height(12.dp))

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

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    TextButton(
                        onClick = onResetDefaultLayers,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("layers_default_button")
                    ) {
                        Text(
                            text = stringResource(R.string.btn_layers_default),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    TextButton(
                        onClick = onEnableAllLayers,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("layers_all_button")
                    ) {
                        Text(
                            text = stringResource(R.string.btn_layers_all),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            LayerMultiSelectorChips(
                enabledLayers = enabledLayers,
                accentColor = Color(selectedAccent.primaryArgb),
                onToggleLayer = onToggleLayer
            )
        }
    }
}

@Composable
fun LayoutTemplateStrip(
    selectedTemplate: CoverLayoutTemplate,
    accentColor: Color,
    onSelectTemplate: (CoverLayoutTemplate) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(CoverLayoutTemplate.entries, key = { it.name }) { template ->
            val isSelected = template == selectedTemplate
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant,
                animationSpec = spring(stiffness = 450f),
                label = "layout_card_border"
            )
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) accentColor.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.surfaceVariant,
                animationSpec = spring(stiffness = 450f),
                label = "layout_card_bg"
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = bgColor,
                border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                modifier = Modifier
                    .width(92.dp)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectTemplate(template) }
                    .testTag("layout_template_${template.name.lowercase()}")
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(210f / 297f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(PaperWhite)
                            .border(0.75.dp, PaperRuleGray, RoundedCornerShape(4.dp))
                    ) {
                        LayoutMiniThumbnail(
                            template = template,
                            accentColor = accentColor,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(accentColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = template.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun AccentColorRow(
    selectedAccent: CoverAccentTheme,
    onSelectAccent: (CoverAccentTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val baseDesc = stringResource(R.string.cd_accent_color)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoverAccentTheme.entries.forEach { theme ->
            val selected = theme == selectedAccent
            val primaryColor = Color(theme.primaryArgb)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onSelectAccent(theme) }
                    .semantics { contentDescription = "$baseDesc: ${theme.displayName}" }
                    .testTag("accent_theme_${theme.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (selected) 34.dp else 28.dp)
                        .clip(CircleShape)
                        .background(primaryColor)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else PaperBorderGray,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LayerMultiSelectorChips(
    enabledLayers: Set<CoverLayer>,
    accentColor: Color,
    onToggleLayer: (CoverLayer) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        CoverLayer.entries.forEach { layer ->
            val active = layer in enabledLayers
            FilterChip(
                selected = active,
                onClick = { onToggleLayer(layer) },
                label = {
                    Text(
                        text = layer.displayName,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1
                    )
                },
                leadingIcon = if (active) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accentColor.copy(alpha = 0.14f),
                    selectedLabelColor = accentColor,
                    selectedLeadingIconColor = accentColor
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = active,
                    selectedBorderColor = accentColor,
                    selectedBorderWidth = 1.2.dp
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("layer_chip_${layer.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun LayoutMiniThumbnail(
    template: CoverLayoutTemplate,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val muted = Color(0xFF9CA3AF)
        val tint = Color(0xFFE5E7EB)

        when (template) {
            CoverLayoutTemplate.CLASSIC_FRAME -> {
                drawRect(
                    color = accentColor,
                    topLeft = Offset(w * 0.08f, h * 0.06f),
                    size = Size(w * 0.84f, h * 0.88f),
                    style = Stroke(width = 2.2f)
                )
                drawRect(
                    color = muted,
                    topLeft = Offset(w * 0.12f, h * 0.09f),
                    size = Size(w * 0.76f, h * 0.82f),
                    style = Stroke(width = 1f)
                )
                drawCircle(accentColor.copy(alpha = 0.35f), w * 0.09f, Offset(w * 0.5f, h * 0.21f))
                drawRect(accentColor, Offset(w * 0.24f, h * 0.35f), Size(w * 0.52f, h * 0.06f))
                drawRect(tint, Offset(w * 0.17f, h * 0.44f), Size(w * 0.66f, h * 0.1f))
                drawRect(muted, Offset(w * 0.22f, h * 0.6f), Size(w * 0.56f, h * 0.08f), style = Stroke(1f))
                drawRect(muted, Offset(w * 0.17f, h * 0.73f), Size(w * 0.66f, h * 0.12f), style = Stroke(1f))
            }

            CoverLayoutTemplate.MODERN_SIDEBAR -> {
                drawRect(accentColor, Offset.Zero, Size(w * 0.15f, h))
                drawCircle(accentColor.copy(alpha = 0.35f), w * 0.08f, Offset(w * 0.8f, h * 0.16f))
                drawRect(accentColor, Offset(w * 0.23f, h * 0.12f), Size(w * 0.42f, h * 0.05f))
                drawRect(muted, Offset(w * 0.23f, h * 0.2f), Size(w * 0.36f, h * 0.03f))
                drawRect(accentColor, Offset(w * 0.23f, h * 0.34f), Size(w * 0.38f, h * 0.05f))
                drawRect(accentColor, Offset(w * 0.23f, h * 0.43f), Size(w * 0.04f, h * 0.12f))
                drawRect(tint, Offset(w * 0.27f, h * 0.43f), Size(w * 0.61f, h * 0.12f))
                drawRoundRect(muted, Offset(w * 0.23f, h * 0.62f), Size(w * 0.65f, h * 0.08f), CornerRadius(3f), style = Stroke(1f))
                drawRoundRect(muted, Offset(w * 0.23f, h * 0.74f), Size(w * 0.65f, h * 0.13f), CornerRadius(3f), style = Stroke(1f))
            }

            CoverLayoutTemplate.MINIMAL_ACADEMIC -> {
                drawLine(accentColor, Offset(w * 0.14f, h * 0.08f), Offset(w * 0.86f, h * 0.08f), 2.5f)
                drawCircle(accentColor.copy(alpha = 0.35f), w * 0.08f, Offset(w * 0.5f, h * 0.19f))
                drawRect(accentColor, Offset(w * 0.28f, h * 0.3f), Size(w * 0.44f, h * 0.035f))
                drawRoundRect(accentColor, Offset(w * 0.26f, h * 0.39f), Size(w * 0.48f, h * 0.055f), CornerRadius(10f), style = Stroke(1.3f))
                drawRect(muted.copy(alpha = 0.45f), Offset(w * 0.18f, h * 0.49f), Size(w * 0.64f, h * 0.04f))
                drawLine(accentColor, Offset(w * 0.38f, h * 0.58f), Offset(w * 0.62f, h * 0.58f), 1.5f)
                drawLine(muted, Offset(w * 0.5f, h * 0.69f), Offset(w * 0.5f, h * 0.84f), 1f)
                drawLine(accentColor, Offset(w * 0.14f, h * 0.92f), Offset(w * 0.86f, h * 0.92f), 2.5f)
            }

            CoverLayoutTemplate.ROYAL_BANNER -> {
                drawRect(accentColor, Offset.Zero, Size(w, h * 0.28f))
                drawCircle(PaperWhite, w * 0.1f, Offset(w * 0.5f, h * 0.28f))
                drawCircle(accentColor.copy(alpha = 0.4f), w * 0.075f, Offset(w * 0.5f, h * 0.28f))
                drawRect(accentColor, Offset(w * 0.22f, h * 0.4f), Size(w * 0.56f, h * 0.05f))
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.48f), Size(w * 0.72f, h * 0.11f), CornerRadius(4f))
                drawRoundRect(accentColor.copy(alpha = 0.5f), Offset(w * 0.18f, h * 0.62f), Size(w * 0.64f, h * 0.07f), CornerRadius(3f), style = Stroke(1f))
                drawRoundRect(muted, Offset(w * 0.12f, h * 0.73f), Size(w * 0.36f, h * 0.13f), CornerRadius(3f), style = Stroke(1f))
                drawRoundRect(muted, Offset(w * 0.52f, h * 0.73f), Size(w * 0.36f, h * 0.13f), CornerRadius(3f), style = Stroke(1f))
                drawRect(accentColor.copy(alpha = 0.15f), Offset(0f, h * 0.9f), Size(w, h * 0.1f))
            }

            CoverLayoutTemplate.GEOMETRIC_CARD -> {
                val tl = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.32f, 0f)
                    lineTo(0f, h * 0.16f)
                    close()
                }
                drawPath(tl, accentColor)
                val br = Path().apply {
                    moveTo(w, h)
                    lineTo(w * 0.68f, h)
                    lineTo(w, h * 0.84f)
                    close()
                }
                drawPath(br, accentColor)
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.08f, h * 0.06f),
                    size = Size(w * 0.84f, h * 0.88f),
                    cornerRadius = CornerRadius(6f),
                    style = Stroke(1.3f)
                )
                drawCircle(accentColor.copy(alpha = 0.35f), w * 0.085f, Offset(w * 0.5f, h * 0.2f))
                drawRoundRect(accentColor, Offset(w * 0.24f, h * 0.33f), Size(w * 0.52f, h * 0.05f), CornerRadius(8f))
                drawRoundRect(tint, Offset(w * 0.15f, h * 0.42f), Size(w * 0.7f, h * 0.12f), CornerRadius(5f))
                drawRoundRect(muted, Offset(w * 0.18f, h * 0.58f), Size(w * 0.3f, h * 0.07f), CornerRadius(8f), style = Stroke(1f))
                drawRoundRect(muted, Offset(w * 0.52f, h * 0.58f), Size(w * 0.3f, h * 0.07f), CornerRadius(8f), style = Stroke(1f))
                drawRoundRect(tint, Offset(w * 0.15f, h * 0.7f), Size(w * 0.7f, h * 0.14f), CornerRadius(5f))
            }
        }
    }
}
