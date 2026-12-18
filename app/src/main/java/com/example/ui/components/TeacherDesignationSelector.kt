package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

val TEACHER_DESIGNATION_OPTIONS = listOf(
    "Lecturer",
    "Senior Lecturer",
    "Lab Coordinator",
    "Assistant Professor",
    "Associate Professor",
    "Professor",
    "Course Teacher",
    "Adjunct Faculty"
)

@Composable
fun TeacherDesignationSelector(
    currentDesignation: String,
    accentColor: Color,
    onDesignationChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedList = remember(currentDesignation) {
        parseSelectedDesignations(currentDesignation)
    }
    val baseDesc = stringResource(R.string.cd_desig_box)

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = 500f),
        label = "desig_chevron"
    )
    val boxBorderColor by animateColorAsState(
        targetValue = if (expanded) accentColor else MaterialTheme.colorScheme.outline,
        animationSpec = spring(stiffness = 450f),
        label = "desig_box_outer_border"
    )

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (expanded) 1.5.dp else 1.dp, boxBorderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Single compact box header — tap to expand options underneath
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("desig_selector_box"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkOutline,
                    contentDescription = null,
                    tint = if (expanded || selectedList.isNotEmpty()) accentColor
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_desig_selector),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (expanded) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = currentDesignation.ifBlank {
                            stringResource(R.string.placeholder_select_desig)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (currentDesignation.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (currentDesignation.isNotBlank()) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (selectedList.isNotEmpty()) accentColor.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${selectedList.size} / ${TEACHER_DESIGNATION_OPTIONS.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedList.isNotEmpty()) accentColor
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .testTag("desig_count_badge")
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronRotation)
                )
            }

            // Collapsible multi-select options grid inside the box
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TEACHER_DESIGNATION_OPTIONS.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { option ->
                                    val orderIndex = selectedList.indexOfFirst {
                                        it.equals(option, ignoreCase = true)
                                    }
                                    val isSelected = orderIndex >= 0
                                    DesignationOptionBox(
                                        label = option,
                                        selected = isSelected,
                                        selectionOrder = if (isSelected) orderIndex + 1 else null,
                                        accentColor = accentColor,
                                        contentDesc = "$baseDesc: $option",
                                        onClick = {
                                            val next = if (isSelected) {
                                                selectedList.filterNot {
                                                    it.equals(option, ignoreCase = true)
                                                }
                                            } else {
                                                selectedList + option
                                            }
                                            onDesignationChange(formatDesignations(next))
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("desig_box_${option.lowercase().replace(" ", "_")}")
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selectedList.isNotEmpty()) {
                                TextButton(
                                    onClick = { onDesignationChange("") },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("desig_clear_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.btn_clear_desig),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            TextButton(
                                onClick = { expanded = false },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("desig_done_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.btn_done),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DesignationOptionBox(
    label: String,
    selected: Boolean,
    selectionOrder: Int?,
    accentColor: Color,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.14f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = spring(stiffness = 450f),
        label = "desig_box_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor
        else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = spring(stiffness = 450f),
        label = "desig_box_border"
    )

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = contentDesc }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) accentColor
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected && selectionOrder != null) {
                    Text(
                        text = selectionOrder.toString(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                } else if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun parseSelectedDesignations(raw: String): List<String> {
    if (raw.isBlank()) return emptyList()
    val tokens = raw.split(Regex("\\s*(?:&|,)\\s*"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
    val matched = mutableListOf<String>()
    tokens.forEach { token ->
        val canonical = TEACHER_DESIGNATION_OPTIONS.firstOrNull {
            it.equals(token, ignoreCase = true)
        }
        if (canonical != null && matched.none { it.equals(canonical, ignoreCase = true) }) {
            matched.add(canonical)
        }
    }
    return matched
}

private fun formatDesignations(items: List<String>): String {
    return when (items.size) {
        0 -> ""
        1 -> items[0]
        2 -> "${items[0]} & ${items[1]}"
        else -> items.dropLast(1).joinToString(", ") + " & " + items.last()
    }
}
