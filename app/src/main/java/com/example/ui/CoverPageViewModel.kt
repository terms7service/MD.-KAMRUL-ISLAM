package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CoverAccentTheme
import com.example.data.CoverLayer
import com.example.data.CoverLayoutTemplate
import com.example.data.CoverPageRepository
import com.example.data.CoverPageState
import com.example.data.DocumentMode
import com.example.data.StudentSlot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface CoverPageUiEvent {
    data class ShowMessage(val message: String) : CoverPageUiEvent
}

class CoverPageViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CoverPageRepository(application.applicationContext)

    private val _state = MutableStateFlow(CoverPageState())
    val state: StateFlow<CoverPageState> = _state.asStateFlow()

    private val _logoBitmap = MutableStateFlow<Bitmap?>(null)
    val logoBitmap: StateFlow<Bitmap?> = _logoBitmap.asStateFlow()

    private val _isBusyExport = MutableStateFlow(false)
    val isBusyExport: StateFlow<Boolean> = _isBusyExport.asStateFlow()

    private val _events = MutableSharedFlow<CoverPageUiEvent>()
    val events: SharedFlow<CoverPageUiEvent> = _events.asSharedFlow()

    private var saveDraftJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = repository.loadInitialState()
            _state.value = loaded
            _logoBitmap.value = repository.loadLogoBitmap()
        }
    }

    fun setDocMode(mode: DocumentMode) {
        val current = _state.value
        if (current.docMode == mode) return

        val updatedLastLab = if (current.docMode == DocumentMode.LAB_REPORT) {
            current.docTypeHeading
        } else {
            current.lastLabHeading
        }
        val updatedLastAssign = if (current.docMode == DocumentMode.ASSIGNMENT) {
            current.docTypeHeading
        } else {
            current.lastAssignHeading
        }

        val nextHeading = when (mode) {
            DocumentMode.ASSIGNMENT -> {
                if (updatedLastAssign.isBlank() || updatedLastAssign.uppercase(Locale.US).contains("LAB REPORT")) {
                    CoverPageState.DEFAULT_ASSIGN_HEADING
                } else {
                    updatedLastAssign
                }
            }
            DocumentMode.LAB_REPORT -> {
                if (updatedLastLab.isBlank() || updatedLastLab.uppercase(Locale.US).contains("ASSIGNMENT")) {
                    CoverPageState.DEFAULT_LAB_HEADING
                } else {
                    updatedLastLab
                }
            }
        }

        _state.update {
            it.copy(
                docMode = mode,
                lastLabHeading = if (mode == DocumentMode.LAB_REPORT) nextHeading else updatedLastLab,
                lastAssignHeading = if (mode == DocumentMode.ASSIGNMENT) nextHeading else updatedLastAssign,
                docTypeHeading = nextHeading
            )
        }
        scheduleDraftSave()
        emitMessage(
            if (mode == DocumentMode.ASSIGNMENT) "Switched to Assignment mode"
            else "Switched to Lab Report mode"
        )
    }

    fun setLayoutTemplate(template: CoverLayoutTemplate) {
        if (_state.value.layoutTemplate == template) return
        _state.update { it.copy(layoutTemplate = template) }
        scheduleDraftSave()
        emitMessage("Layout: ${template.displayName}")
    }

    fun setAccentTheme(theme: CoverAccentTheme) {
        if (_state.value.accentTheme == theme) return
        _state.update { it.copy(accentTheme = theme) }
        scheduleDraftSave()
        emitMessage("Accent color: ${theme.displayName}")
    }

    fun toggleLayer(layer: CoverLayer) {
        val current = _state.value.enabledLayers
        val updated = if (layer in current) {
            // Keep at least one layer active so the sheet never goes completely blank
            if (current.size <= 1) {
                emitMessage("Keep at least one layer active")
                return
            }
            current - layer
        } else {
            current + layer
        }
        _state.update { it.copy(enabledLayers = updated) }
        scheduleDraftSave()
    }

    fun enableAllLayers() {
        _state.update { it.copy(enabledLayers = CoverLayer.entries.toSet()) }
        scheduleDraftSave()
        emitMessage("All layers enabled")
    }

    fun resetDefaultLayers() {
        _state.update { it.copy(enabledLayers = CoverLayer.DEFAULT_ENABLED) }
        scheduleDraftSave()
        emitMessage("Default layers restored")
    }

    fun updateDocTypeHeading(value: String) = updateDraftField {
        when (docMode) {
            DocumentMode.LAB_REPORT -> copy(docTypeHeading = value, lastLabHeading = value)
            DocumentMode.ASSIGNMENT -> copy(docTypeHeading = value, lastAssignHeading = value)
        }
    }

    fun updateTitle(value: String) = updateDraftField { copy(title = value) }
    fun updateBatch(value: String) = updateDraftField { copy(batch = value) }
    fun updateSemester(value: String) = updateDraftField { copy(semester = value) }
    fun updateSubmissionDate(value: String) = updateDraftField { copy(submissionDate = value) }
    fun updateCourseCode(value: String) = updateDraftField { copy(courseCode = value) }
    fun updateCourseTitle(value: String) = updateDraftField { copy(courseTitle = value) }
    fun updateTeacherName(value: String) = updateDraftField { copy(teacherName = value) }
    fun updateTeacherDesignation(value: String) = updateDraftField { copy(teacherDesignation = value) }
    fun updateTeacherDepartment(value: String) = updateDraftField { copy(teacherDepartment = value) }
    fun updateUniversityName(value: String) = updateDraftField { copy(universityName = value) }
    fun updateHeaderDepartment(value: String) = updateDraftField { copy(headerDepartment = value) }

    fun updateStudentName(value: String) {
        _state.update { it.copy(studentName = value) }
    }

    fun updateStudentId(value: String) {
        _state.update { it.copy(studentId = value) }
    }

    fun updateStudentDept(value: String) {
        _state.update { it.copy(studentDept = value) }
    }

    fun setDateToToday() {
        val today = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        updateSubmissionDate(today)
        emitMessage("Submission date set to $today")
    }

    fun selectStudentSlot(index: Int) {
        val slots = _state.value.studentSlots
        if (index !in slots.indices) return
        val slot = slots[index]
        _state.update {
            it.copy(
                activeSlotIndex = index,
                studentName = slot.name,
                studentId = slot.id,
                studentDept = slot.dept.ifBlank { "Electrical & Electronic Engineering" }
            )
        }
        viewModelScope.launch {
            repository.saveActiveSlotIndex(index)
        }
        emitMessage("Selected: ${slot.name} (${slot.id})")
    }

    fun saveCurrentStudentSlot() {
        val current = _state.value
        val idx = current.activeSlotIndex.coerceIn(0, current.studentSlots.lastIndex)
        val updatedSlot = StudentSlot(
            name = current.studentName.trim(),
            id = current.studentId.trim(),
            dept = current.studentDept.trim().ifEmpty { "Electrical & Electronic Engineering" }
        )
        val updatedSlots = current.studentSlots.toMutableList().apply {
            this[idx] = updatedSlot
        }
        _state.update {
            it.copy(
                studentSlots = updatedSlots,
                studentName = updatedSlot.name,
                studentId = updatedSlot.id,
                studentDept = updatedSlot.dept
            )
        }
        viewModelScope.launch {
            repository.saveSlots(updatedSlots, idx)
        }
        emitMessage("Updated Student ${idx + 1} profile!")
    }

    fun onCustomLogoPicked(uri: Uri) {
        viewModelScope.launch {
            val saved = repository.saveCustomLogo(uri)
            if (saved) {
                _logoBitmap.value = repository.loadLogoBitmap()
                _state.update {
                    it.copy(
                        hasCustomLogo = true,
                        logoRevision = System.currentTimeMillis()
                    )
                }
                emitMessage("Custom logo uploaded!")
            } else {
                emitMessage("Could not load selected image")
            }
        }
    }

    fun resetLogo() {
        viewModelScope.launch {
            repository.clearCustomLogo()
            _logoBitmap.value = repository.loadLogoBitmap()
            _state.update {
                it.copy(
                    hasCustomLogo = false,
                    logoRevision = System.currentTimeMillis()
                )
            }
            emitMessage("Restored default City University logo.")
        }
    }

    fun resetAllFields() {
        saveDraftJob?.cancel()
        viewModelScope.launch {
            repository.resetAll()
            _state.value = CoverPageState(logoRevision = System.currentTimeMillis())
            _logoBitmap.value = repository.loadLogoBitmap()
            emitMessage("All fields and profiles reset to default.")
        }
    }

    fun setBusyExport(busy: Boolean) {
        _isBusyExport.value = busy
    }

    fun notifyMessage(message: String) {
        emitMessage(message)
    }

    private fun updateDraftField(transform: CoverPageState.() -> CoverPageState) {
        _state.update(transform)
        scheduleDraftSave()
    }

    private fun scheduleDraftSave() {
        saveDraftJob?.cancel()
        saveDraftJob = viewModelScope.launch {
            delay(250)
            repository.saveDraftFields(_state.value)
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            _events.emit(CoverPageUiEvent.ShowMessage(message))
        }
    }
}
