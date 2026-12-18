package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CoverAccentTheme
import com.example.data.CoverLayer
import com.example.data.CoverLayoutTemplate
import com.example.data.CoverPageState
import com.example.data.DocumentMode
import com.example.data.StudentSlot
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.WhatsAppGreen

@Composable
fun EditorPane(
    state: CoverPageState,
    onSelectLayout: (CoverLayoutTemplate) -> Unit,
    onSelectAccent: (CoverAccentTheme) -> Unit,
    onToggleLayer: (CoverLayer) -> Unit,
    onEnableAllLayers: () -> Unit,
    onResetDefaultLayers: () -> Unit,
    onDocModeChange: (DocumentMode) -> Unit,
    onDocTypeHeadingChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onBatchChange: (String) -> Unit,
    onSemesterChange: (String) -> Unit,
    onSubmissionDateChange: (String) -> Unit,
    onSetTodayDate: () -> Unit,
    onCourseCodeChange: (String) -> Unit,
    onCourseTitleChange: (String) -> Unit,
    onTeacherNameChange: (String) -> Unit,
    onTeacherDesigChange: (String) -> Unit,
    onTeacherDeptChange: (String) -> Unit,
    onSelectStudentSlot: (Int) -> Unit,
    onStudentNameChange: (String) -> Unit,
    onStudentIdChange: (String) -> Unit,
    onStudentDeptChange: (String) -> Unit,
    onSaveCurrentSlot: () -> Unit,
    onUniversityNameChange: (String) -> Unit,
    onHeaderDeptChange: (String) -> Unit,
    onPickCustomLogo: () -> Unit,
    onRestoreDefaultLogo: () -> Unit,
    bottomExtraPadding: PaddingValues = PaddingValues(0.dp),
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = 24.dp + bottomExtraPadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Layout, Accent & Multi-Select Layers
        item(key = "section_layout_layers") {
            LayoutSelectorCard(
                selectedTemplate = state.layoutTemplate,
                selectedAccent = state.accentTheme,
                enabledLayers = state.enabledLayers,
                onSelectTemplate = onSelectLayout,
                onSelectAccent = onSelectAccent,
                onToggleLayer = onToggleLayer,
                onEnableAllLayers = onEnableAllLayers,
                onResetDefaultLayers = onResetDefaultLayers
            )
        }

        // Section 1: Report / Assignment Details
        item(key = "section_report_details") {
            SectionCard(
                title = stringResource(R.string.section_report_details),
                badgeText = stringResource(R.string.badge_switch_type),
                icon = Icons.Rounded.Science
            ) {
                ModeToggleSwitcher(
                    activeMode = state.docMode,
                    onSelectMode = onDocModeChange
                )

                Spacer(modifier = Modifier.height(12.dp))

                CoverField(
                    value = state.docTypeHeading,
                    onValueChange = onDocTypeHeadingChange,
                    label = stringResource(
                        if (state.docMode == DocumentMode.ASSIGNMENT) R.string.label_doc_type_assign
                        else R.string.label_doc_type_lab
                    ),
                    placeholder = stringResource(
                        if (state.docMode == DocumentMode.ASSIGNMENT) R.string.placeholder_doc_type_assign
                        else R.string.placeholder_doc_type_lab
                    ),
                    testTag = "input_doc_type",
                    capitalization = KeyboardCapitalization.Characters
                )

                Spacer(modifier = Modifier.height(10.dp))

                CoverField(
                    value = state.title,
                    onValueChange = onTitleChange,
                    label = stringResource(
                        if (state.docMode == DocumentMode.ASSIGNMENT) R.string.label_title_assign
                        else R.string.label_title_lab
                    ),
                    placeholder = stringResource(R.string.placeholder_title),
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                    testTag = "input_title",
                    imeAction = ImeAction.Default
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CoverField(
                        value = state.batch,
                        onValueChange = onBatchChange,
                        label = stringResource(R.string.label_batch),
                        testTag = "input_batch",
                        modifier = Modifier.weight(1f)
                    )
                    CoverField(
                        value = state.semester,
                        onValueChange = onSemesterChange,
                        label = stringResource(R.string.label_semester),
                        testTag = "input_semester",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                CoverField(
                    value = state.submissionDate,
                    onValueChange = onSubmissionDateChange,
                    label = stringResource(R.string.label_date),
                    testTag = "input_date",
                    trailingIcon = {
                        IconButton(
                            onClick = onSetTodayDate,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("today_date_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Today,
                                contentDescription = stringResource(R.string.cd_today_date),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            }
        }

        // Section 2: Course & Teacher Info
        item(key = "section_course_teacher") {
            SectionCard(
                title = stringResource(R.string.section_course_teacher),
                icon = Icons.Rounded.MenuBook
            ) {
                CoverField(
                    value = state.courseCode,
                    onValueChange = onCourseCodeChange,
                    label = stringResource(R.string.label_course_code),
                    testTag = "input_course_code",
                    capitalization = KeyboardCapitalization.Characters
                )

                Spacer(modifier = Modifier.height(10.dp))

                CoverField(
                    value = state.courseTitle,
                    onValueChange = onCourseTitleChange,
                    label = stringResource(R.string.label_course_title),
                    testTag = "input_course_title",
                    capitalization = KeyboardCapitalization.Words
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                CoverField(
                    value = state.teacherName,
                    onValueChange = onTeacherNameChange,
                    label = stringResource(R.string.label_teacher_name),
                    testTag = "input_teacher_name",
                    capitalization = KeyboardCapitalization.Words
                )

                Spacer(modifier = Modifier.height(10.dp))

                TeacherDesignationSelector(
                    currentDesignation = state.teacherDesignation,
                    accentColor = Color(state.accentTheme.primaryArgb),
                    onDesignationChange = onTeacherDesigChange
                )

                Spacer(modifier = Modifier.height(10.dp))

                CoverField(
                    value = state.teacherDesignation,
                    onValueChange = onTeacherDesigChange,
                    label = stringResource(R.string.label_teacher_desig),
                    testTag = "input_teacher_desig",
                    capitalization = KeyboardCapitalization.Words
                )

                Spacer(modifier = Modifier.height(10.dp))

                CoverField(
                    value = state.teacherDepartment,
                    onValueChange = onTeacherDeptChange,
                    label = stringResource(R.string.label_teacher_dept),
                    testTag = "input_teacher_dept",
                    capitalization = KeyboardCapitalization.Words
                )
            }
        }

        // Section 3: Student Name & ID (6 Saved Profiles)
        item(key = "section_student_profiles") {
            SectionCard(
                title = stringResource(R.string.section_student_slots),
                badgeText = stringResource(R.string.badge_one_click),
                icon = Icons.Rounded.Badge
            ) {
                StudentSlotGrid(
                    slots = state.studentSlots,
                    activeIndex = state.activeSlotIndex,
                    onSelectSlot = onSelectStudentSlot
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CoverField(
                        value = state.studentName,
                        onValueChange = onStudentNameChange,
                        label = stringResource(R.string.label_student_name),
                        testTag = "input_student_name",
                        capitalization = KeyboardCapitalization.Words,
                        modifier = Modifier.weight(1f)
                    )
                    CoverField(
                        value = state.studentId,
                        onValueChange = onStudentIdChange,
                        label = stringResource(R.string.label_student_id),
                        testTag = "input_student_id",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                CoverField(
                    value = state.studentDept,
                    onValueChange = onStudentDeptChange,
                    label = stringResource(R.string.label_student_dept),
                    testTag = "input_student_dept",
                    capitalization = KeyboardCapitalization.Words
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onSaveCurrentSlot,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("save_student_slot_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_save_slot),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.label_uni_header),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                CoverField(
                    value = state.universityName,
                    onValueChange = onUniversityNameChange,
                    label = stringResource(R.string.label_uni_header),
                    testTag = "input_uni_name",
                    capitalization = KeyboardCapitalization.Characters
                )

                Spacer(modifier = Modifier.height(10.dp))

                CoverField(
                    value = state.headerDepartment,
                    onValueChange = onHeaderDeptChange,
                    label = stringResource(R.string.label_student_dept),
                    testTag = "input_header_dept",
                    capitalization = KeyboardCapitalization.Characters
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.label_custom_logo),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPickCustomLogo,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("pick_logo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_pick_logo),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    AnimatedVisibility(visible = state.hasCustomLogo) {
                        OutlinedButton(
                            onClick = onRestoreDefaultLogo,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("restore_logo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = stringResource(R.string.cd_restore_logo),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = stringResource(R.string.btn_restore_logo))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    badgeText: String? = null,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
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
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (badgeText != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}

@Composable
private fun ModeToggleSwitcher(
    activeMode: DocumentMode,
    onSelectMode: (DocumentMode) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModePillButton(
                label = stringResource(R.string.mode_lab_report),
                icon = Icons.Rounded.Science,
                selected = activeMode == DocumentMode.LAB_REPORT,
                onClick = { onSelectMode(DocumentMode.LAB_REPORT) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_lab_report_button")
            )
            ModePillButton(
                label = stringResource(R.string.mode_assignment),
                icon = Icons.Rounded.Assignment,
                selected = activeMode == DocumentMode.ASSIGNMENT,
                onClick = { onSelectMode(DocumentMode.ASSIGNMENT) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_assignment_button")
            )
        }
    }
}

@Composable
private fun ModePillButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = spring(stiffness = 450f),
        label = "mode_pill_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(stiffness = 450f),
        label = "mode_pill_fg"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StudentSlotGrid(
    slots: List<StudentSlot>,
    activeIndex: Int,
    onSelectSlot: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in slots.chunked(2).indices) {
            val pair = slots.chunked(2)[row]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEachIndexed { col, slot ->
                    val slotIdx = row * 2 + col
                    val isSelected = slotIdx == activeIndex
                    StudentSlotChip(
                        index = slotIdx,
                        slot = slot,
                        selected = isSelected,
                        onClick = { onSelectSlot(slotIdx) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("student_slot_${slotIdx + 1}")
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentSlotChip(
    index: Int,
    slot: StudentSlot,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = spring(stiffness = 450f),
        label = "slot_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = spring(stiffness = 450f),
        label = "slot_border"
    )

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = "STUDENT ${index + 1}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = slot.name.ifBlank { "Empty" },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = slot.id,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CoverField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    testTag: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = 1,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    imeAction: ImeAction = ImeAction.Next,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        placeholder = if (placeholder.isNotEmpty()) {
            { Text(text = placeholder, style = MaterialTheme.typography.bodyMedium) }
        } else null,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        trailingIcon = trailingIcon,
        textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = KeyboardOptions(
            capitalization = capitalization,
            imeAction = imeAction
        ),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}
