package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pdf.CoverPagePdfExporter
import com.example.ui.CoverPageUiEvent
import com.example.ui.CoverPageViewModel
import com.example.ui.components.CoverPageScreen
import com.example.ui.theme.CoverPageTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: CoverPageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CoverPageTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                val logoBitmap by viewModel.logoBitmap.collectAsStateWithLifecycle()
                val isBusyExport by viewModel.isBusyExport.collectAsStateWithLifecycle()

                val snackbarHostState = remember { SnackbarHostState() }
                val coroutineScope = rememberCoroutineScope()

                LaunchedEffect(viewModel) {
                    viewModel.events.collect { event ->
                        when (event) {
                            is CoverPageUiEvent.ShowMessage -> {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(event.message)
                            }
                        }
                    }
                }

                val pickLogoLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickVisualMedia()
                ) { uri ->
                    if (uri != null) {
                        viewModel.onCustomLogoPicked(uri)
                    }
                }

                val savePdfLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("application/pdf")
                ) { uri ->
                    if (uri != null) {
                        coroutineScope.launch {
                            viewModel.setBusyExport(true)
                            try {
                                val ok = CoverPagePdfExporter.writePdfToUri(
                                    context = this@MainActivity,
                                    state = state,
                                    logoBitmap = logoBitmap,
                                    destinationUri = uri
                                )
                                viewModel.notifyMessage(
                                    if (ok) "Saved ${state.pdfBaseName()}.pdf"
                                    else "Failed to save PDF file"
                                )
                            } finally {
                                viewModel.setBusyExport(false)
                            }
                        }
                    }
                }

                CoverPageScreen(
                    state = state,
                    logoBitmap = logoBitmap,
                    isBusyExport = isBusyExport,
                    snackbarHostState = snackbarHostState,
                    onSelectLayout = viewModel::setLayoutTemplate,
                    onSelectAccent = viewModel::setAccentTheme,
                    onToggleLayer = viewModel::toggleLayer,
                    onEnableAllLayers = viewModel::enableAllLayers,
                    onResetDefaultLayers = viewModel::resetDefaultLayers,
                    onDocModeChange = viewModel::setDocMode,
                    onDocTypeHeadingChange = viewModel::updateDocTypeHeading,
                    onTitleChange = viewModel::updateTitle,
                    onBatchChange = viewModel::updateBatch,
                    onSemesterChange = viewModel::updateSemester,
                    onSubmissionDateChange = viewModel::updateSubmissionDate,
                    onSetTodayDate = viewModel::setDateToToday,
                    onCourseCodeChange = viewModel::updateCourseCode,
                    onCourseTitleChange = viewModel::updateCourseTitle,
                    onTeacherNameChange = viewModel::updateTeacherName,
                    onTeacherDesigChange = viewModel::updateTeacherDesignation,
                    onTeacherDeptChange = viewModel::updateTeacherDepartment,
                    onSelectStudentSlot = viewModel::selectStudentSlot,
                    onStudentNameChange = viewModel::updateStudentName,
                    onStudentIdChange = viewModel::updateStudentId,
                    onStudentDeptChange = viewModel::updateStudentDept,
                    onSaveCurrentSlot = viewModel::saveCurrentStudentSlot,
                    onUniversityNameChange = viewModel::updateUniversityName,
                    onHeaderDeptChange = viewModel::updateHeaderDepartment,
                    onPickCustomLogo = {
                        pickLogoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRestoreDefaultLogo = viewModel::resetLogo,
                    onSharePdf = {
                        coroutineScope.launch {
                            viewModel.setBusyExport(true)
                            try {
                                val pdfUri = CoverPagePdfExporter.generateShareablePdf(
                                    context = this@MainActivity,
                                    state = state,
                                    logoBitmap = logoBitmap
                                )
                                val shareIntent = CoverPagePdfExporter.buildShareIntent(
                                    context = this@MainActivity,
                                    pdfUri = pdfUri,
                                    state = state
                                )
                                startActivity(shareIntent)
                            } catch (t: Throwable) {
                                viewModel.notifyMessage(
                                    t.message ?: "Could not generate PDF for sharing"
                                )
                            } finally {
                                viewModel.setBusyExport(false)
                            }
                        }
                    },
                    onSavePdf = {
                        savePdfLauncher.launch("${state.pdfBaseName()}.pdf")
                    },
                    onPrintPdf = {
                        CoverPagePdfExporter.printCoverPage(
                            context = this@MainActivity,
                            state = state,
                            logoBitmap = logoBitmap,
                            onError = viewModel::notifyMessage
                        )
                    },
                    onConfirmResetAll = viewModel::resetAllFields
                )
            }
        }
    }
}
