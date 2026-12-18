package com.example.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CoverAccentTheme
import com.example.data.CoverLayer
import com.example.data.CoverLayoutTemplate
import com.example.data.CoverPageState
import com.example.data.DocumentMode
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.SlateHeader
import com.example.ui.theme.SlateSecondary
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoverPageScreen(
    state: CoverPageState,
    logoBitmap: Bitmap?,
    isBusyExport: Boolean,
    snackbarHostState: SnackbarHostState,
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
    onSharePdf: () -> Unit,
    onSavePdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onConfirmResetAll: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CoverPageTopBar(
                    isExpanded = isExpanded,
                    isBusyExport = isBusyExport,
                    onSharePdf = onSharePdf,
                    onSavePdf = onSavePdf,
                    onPrintPdf = onPrintPdf,
                    onRequestReset = { showResetDialog = true }
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    CompactExportBottomBar(
                        isBusyExport = isBusyExport,
                        onSharePdf = onSharePdf,
                        onSavePdf = onSavePdf,
                        onPrintPdf = onPrintPdf
                    )
                }
            }
        ) { innerPadding ->
            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding()
                ) {
                    EditorPane(
                        state = state,
                        onSelectLayout = onSelectLayout,
                        onSelectAccent = onSelectAccent,
                        onToggleLayer = onToggleLayer,
                        onEnableAllLayers = onEnableAllLayers,
                        onResetDefaultLayers = onResetDefaultLayers,
                        onDocModeChange = onDocModeChange,
                        onDocTypeHeadingChange = onDocTypeHeadingChange,
                        onTitleChange = onTitleChange,
                        onBatchChange = onBatchChange,
                        onSemesterChange = onSemesterChange,
                        onSubmissionDateChange = onSubmissionDateChange,
                        onSetTodayDate = onSetTodayDate,
                        onCourseCodeChange = onCourseCodeChange,
                        onCourseTitleChange = onCourseTitleChange,
                        onTeacherNameChange = onTeacherNameChange,
                        onTeacherDesigChange = onTeacherDesigChange,
                        onTeacherDeptChange = onTeacherDeptChange,
                        onSelectStudentSlot = onSelectStudentSlot,
                        onStudentNameChange = onStudentNameChange,
                        onStudentIdChange = onStudentIdChange,
                        onStudentDeptChange = onStudentDeptChange,
                        onSaveCurrentSlot = onSaveCurrentSlot,
                        onUniversityNameChange = onUniversityNameChange,
                        onHeaderDeptChange = onHeaderDeptChange,
                        onPickCustomLogo = onPickCustomLogo,
                        onRestoreDefaultLogo = onRestoreDefaultLogo,
                        modifier = Modifier
                            .width(420.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.background)
                    )
                    VerticalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    ZoomableA4PreviewPane(
                        state = state,
                        logoBitmap = logoBitmap,
                        onSelectTemplate = onSelectLayout,
                        onSelectAccent = onSelectAccent,
                        onToggleLayer = onToggleLayer,
                        onEnableAllLayers = onEnableAllLayers,
                        onResetDefaultLayers = onResetDefaultLayers,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            } else {
                val pagerState = rememberPagerState(initialPage = 0) { 2 }
                val coroutineScope = rememberCoroutineScope()

                BackHandler(enabled = pagerState.currentPage == 1) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(0)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    PrimaryTabRow(
                        selectedTabIndex = pagerState.currentPage,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Tab(
                            selected = pagerState.currentPage == 0,
                            onClick = {
                                coroutineScope.launch { pagerState.animateScrollToPage(0) }
                            },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.tab_editor),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            },
                            modifier = Modifier.testTag("tab_editor")
                        )

                        Tab(
                            selected = pagerState.currentPage == 1,
                            onClick = {
                                coroutineScope.launch { pagerState.animateScrollToPage(1) }
                            },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Preview,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.tab_preview),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            },
                            modifier = Modifier.testTag("tab_preview")
                        )
                    }

                    HorizontalPager(
                        state = pagerState,
                        userScrollEnabled = pagerState.currentPage == 0,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { page ->
                        when (page) {
                            0 -> EditorPane(
                                state = state,
                                onSelectLayout = onSelectLayout,
                                onSelectAccent = onSelectAccent,
                                onToggleLayer = onToggleLayer,
                                onEnableAllLayers = onEnableAllLayers,
                                onResetDefaultLayers = onResetDefaultLayers,
                                onDocModeChange = onDocModeChange,
                                onDocTypeHeadingChange = onDocTypeHeadingChange,
                                onTitleChange = onTitleChange,
                                onBatchChange = onBatchChange,
                                onSemesterChange = onSemesterChange,
                                onSubmissionDateChange = onSubmissionDateChange,
                                onSetTodayDate = onSetTodayDate,
                                onCourseCodeChange = onCourseCodeChange,
                                onCourseTitleChange = onCourseTitleChange,
                                onTeacherNameChange = onTeacherNameChange,
                                onTeacherDesigChange = onTeacherDesigChange,
                                onTeacherDeptChange = onTeacherDeptChange,
                                onSelectStudentSlot = onSelectStudentSlot,
                                onStudentNameChange = onStudentNameChange,
                                onStudentIdChange = onStudentIdChange,
                                onStudentDeptChange = onStudentDeptChange,
                                onSaveCurrentSlot = onSaveCurrentSlot,
                                onUniversityNameChange = onUniversityNameChange,
                                onHeaderDeptChange = onHeaderDeptChange,
                                onPickCustomLogo = onPickCustomLogo,
                                onRestoreDefaultLogo = onRestoreDefaultLogo,
                                bottomExtraPadding = PaddingValues(bottom = 4.dp)
                            )

                            else -> ZoomableA4PreviewPane(
                                state = state,
                                logoBitmap = logoBitmap,
                                onSelectTemplate = onSelectLayout,
                                onSelectAccent = onSelectAccent,
                                onToggleLayer = onToggleLayer,
                                onEnableAllLayers = onEnableAllLayers,
                                onResetDefaultLayers = onResetDefaultLayers
                            )
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(text = stringResource(R.string.reset_dialog_title)) },
            text = { Text(text = stringResource(R.string.reset_dialog_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onConfirmResetAll()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(text = stringResource(R.string.action_confirm_reset))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.testTag("cancel_reset_button")
                ) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun CoverPageTopBar(
    isExpanded: Boolean,
    isBusyExport: Boolean,
    onSharePdf: () -> Unit,
    onSavePdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onRequestReset: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = SlateHeader,
        contentColor = Color.White,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(R.string.header_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    color = CrimsonPrimary,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = stringResource(R.string.badge_a4_ready),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (isExpanded) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onSharePdf,
                        enabled = !isBusyExport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("top_share_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.cd_share_pdf),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBusyExport) stringResource(R.string.action_preparing)
                            else stringResource(R.string.action_share_pdf)
                        )
                    }

                    OutlinedButton(
                        onClick = onSavePdf,
                        enabled = !isBusyExport,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("top_save_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.action_save_pdf))
                    }

                    Button(
                        onClick = onPrintPdf,
                        enabled = !isBusyExport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonAccent,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("top_print_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Print,
                            contentDescription = stringResource(R.string.cd_print_pdf),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.action_print_pdf))
                    }

                    Button(
                        onClick = onRequestReset,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SlateSecondary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("top_reset_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = stringResource(R.string.cd_reset_all),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = stringResource(R.string.action_reset_all))
                    }
                }
            } else {
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("header_more_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = stringResource(R.string.action_reset_all),
                            tint = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_save_pdf)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Download, contentDescription = null)
                            },
                            onClick = {
                                menuExpanded = false
                                onSavePdf()
                            },
                            modifier = Modifier.testTag("menu_save_pdf")
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_reset_all)) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.RestartAlt,
                                    contentDescription = stringResource(R.string.cd_reset_all)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onRequestReset()
                            },
                            modifier = Modifier.testTag("menu_reset_all")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactExportBottomBar(
    isBusyExport: Boolean,
    onSharePdf: () -> Unit,
    onSavePdf: () -> Unit,
    onPrintPdf: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onSharePdf,
                enabled = !isBusyExport,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WhatsAppGreen,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("share_pdf_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.cd_share_pdf),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBusyExport) stringResource(R.string.action_preparing)
                    else stringResource(R.string.action_share_pdf),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onPrintPdf,
                enabled = !isBusyExport,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonAccent,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("print_pdf_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Print,
                    contentDescription = stringResource(R.string.cd_print_pdf),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_print_pdf),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            FilledTonalIconButton(
                onClick = onSavePdf,
                enabled = !isBusyExport,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("save_pdf_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = stringResource(R.string.action_save_pdf)
                )
            }
        }
    }
}
