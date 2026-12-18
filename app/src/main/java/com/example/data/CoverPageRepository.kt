package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private val Context.coverPageDataStore by preferencesDataStore(name = "cover_page_prefs")

class CoverPageRepository(private val context: Context) {

    private val keySlots = stringPreferencesKey("student_slots_json")
    private val keyActiveSlot = intPreferencesKey("active_slot_index")
    private val keyDraftJson = stringPreferencesKey("draft_fields_json")

    private val customLogoFile: File
        get() = File(context.filesDir, "custom_university_logo.png")

    suspend fun loadInitialState(): CoverPageState = withContext(Dispatchers.IO) {
        val prefs = context.coverPageDataStore.data.first()
        val slots = parseSlots(prefs[keySlots])
        val activeIdx = (prefs[keyActiveSlot] ?: 0).coerceIn(0, slots.lastIndex)
        val draftJson = prefs[keyDraftJson]?.let { runCatching { JSONObject(it) }.getOrNull() }
        val activeSlot = slots[activeIdx]

        val mode = when (draftJson?.optString("docMode")) {
            DocumentMode.ASSIGNMENT.name -> DocumentMode.ASSIGNMENT
            else -> DocumentMode.LAB_REPORT
        }

        val layoutTemplate = draftJson?.optString("layoutTemplate")
            ?.let { raw -> CoverLayoutTemplate.entries.firstOrNull { it.name == raw } }
            ?: CoverLayoutTemplate.CLASSIC_FRAME

        val accentTheme = draftJson?.optString("accentTheme")
            ?.let { raw -> CoverAccentTheme.entries.firstOrNull { it.name == raw } }
            ?: CoverAccentTheme.CRIMSON

        val enabledLayers = parseEnabledLayers(draftJson?.optJSONArray("enabledLayers"))

        val lastLab = draftJson?.optString("lastLabHeading")
            ?.takeIf { it.isNotEmpty() } ?: CoverPageState.DEFAULT_LAB_HEADING
        val lastAssign = draftJson?.optString("lastAssignHeading")
            ?.takeIf { it.isNotEmpty() } ?: CoverPageState.DEFAULT_ASSIGN_HEADING
        val docHeading = draftJson?.optString("docTypeHeading")
            ?.takeIf { it.isNotEmpty() }
            ?: if (mode == DocumentMode.ASSIGNMENT) lastAssign else lastLab

        CoverPageState(
            docMode = mode,
            layoutTemplate = layoutTemplate,
            accentTheme = accentTheme,
            enabledLayers = enabledLayers,
            docTypeHeading = docHeading,
            lastLabHeading = lastLab,
            lastAssignHeading = lastAssign,
            title = draftJson?.optString("title", CoverPageState.DEFAULT_TITLE)
                ?: CoverPageState.DEFAULT_TITLE,
            batch = draftJson?.optString("batch", CoverPageState.DEFAULT_BATCH)
                ?: CoverPageState.DEFAULT_BATCH,
            semester = draftJson?.optString("semester", CoverPageState.DEFAULT_SEMESTER)
                ?: CoverPageState.DEFAULT_SEMESTER,
            submissionDate = draftJson?.optString("submissionDate", CoverPageState.DEFAULT_DATE)
                ?: CoverPageState.DEFAULT_DATE,
            courseCode = draftJson?.optString("courseCode", CoverPageState.DEFAULT_COURSE_CODE)
                ?: CoverPageState.DEFAULT_COURSE_CODE,
            courseTitle = draftJson?.optString("courseTitle", CoverPageState.DEFAULT_COURSE_TITLE)
                ?: CoverPageState.DEFAULT_COURSE_TITLE,
            teacherName = draftJson?.optString("teacherName", CoverPageState.DEFAULT_TEACHER_NAME)
                ?: CoverPageState.DEFAULT_TEACHER_NAME,
            teacherDesignation = draftJson?.optString("teacherDesignation", CoverPageState.DEFAULT_TEACHER_DESIG)
                ?: CoverPageState.DEFAULT_TEACHER_DESIG,
            teacherDepartment = draftJson?.optString("teacherDepartment", CoverPageState.DEFAULT_TEACHER_DEPT)
                ?: CoverPageState.DEFAULT_TEACHER_DEPT,
            studentName = activeSlot.name,
            studentId = activeSlot.id,
            studentDept = activeSlot.dept,
            universityName = draftJson?.optString("universityName", CoverPageState.DEFAULT_UNI_NAME)
                ?: CoverPageState.DEFAULT_UNI_NAME,
            headerDepartment = draftJson?.optString("headerDepartment", CoverPageState.DEFAULT_HEADER_DEPT)
                ?: CoverPageState.DEFAULT_HEADER_DEPT,
            studentSlots = slots,
            activeSlotIndex = activeIdx,
            hasCustomLogo = customLogoFile.exists(),
            logoRevision = if (customLogoFile.exists()) customLogoFile.lastModified() else 0L
        )
    }

    suspend fun saveSlots(slots: List<StudentSlot>, activeSlotIndex: Int) {
        val array = JSONArray()
        slots.forEach { slot ->
            array.put(JSONObject().apply {
                put("name", slot.name)
                put("id", slot.id)
                put("dept", slot.dept)
            })
        }
        context.coverPageDataStore.edit { prefs ->
            prefs[keySlots] = array.toString()
            prefs[keyActiveSlot] = activeSlotIndex
        }
    }

    suspend fun saveActiveSlotIndex(activeSlotIndex: Int) {
        context.coverPageDataStore.edit { prefs ->
            prefs[keyActiveSlot] = activeSlotIndex
        }
    }

    suspend fun saveDraftFields(state: CoverPageState) {
        val layersArray = JSONArray()
        state.enabledLayers.forEach { layersArray.put(it.name) }

        val obj = JSONObject().apply {
            put("docMode", state.docMode.name)
            put("layoutTemplate", state.layoutTemplate.name)
            put("accentTheme", state.accentTheme.name)
            put("enabledLayers", layersArray)
            put("docTypeHeading", state.docTypeHeading)
            put("lastLabHeading", state.lastLabHeading)
            put("lastAssignHeading", state.lastAssignHeading)
            put("title", state.title)
            put("batch", state.batch)
            put("semester", state.semester)
            put("submissionDate", state.submissionDate)
            put("courseCode", state.courseCode)
            put("courseTitle", state.courseTitle)
            put("teacherName", state.teacherName)
            put("teacherDesignation", state.teacherDesignation)
            put("teacherDepartment", state.teacherDepartment)
            put("universityName", state.universityName)
            put("headerDepartment", state.headerDepartment)
        }
        context.coverPageDataStore.edit { prefs ->
            prefs[keyDraftJson] = obj.toString()
        }
    }

    suspend fun saveCustomLogo(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return@withContext false

            val scaled = scaleBitmapDown(bitmap, 512)
            FileOutputStream(customLogoFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            if (scaled != bitmap) bitmap.recycle()
            scaled.recycle()
            true
        }.getOrDefault(false)
    }

    suspend fun clearCustomLogo() = withContext(Dispatchers.IO) {
        if (customLogoFile.exists()) {
            customLogoFile.delete()
        }
    }

    suspend fun resetAll() = withContext(Dispatchers.IO) {
        clearCustomLogo()
        context.coverPageDataStore.edit { it.clear() }
    }

    suspend fun loadLogoBitmap(): Bitmap? = withContext(Dispatchers.IO) {
        if (customLogoFile.exists()) {
            BitmapFactory.decodeFile(customLogoFile.absolutePath)?.let { return@withContext it }
        }
        decodeDefaultLogoBitmap()
    }

    private fun decodeDefaultLogoBitmap(): Bitmap? {
        return runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.default_city_logo)
        }.getOrNull()
    }

    private fun scaleBitmapDown(bitmap: Bitmap, maxDim: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDim && height <= maxDim) return bitmap
        val ratio = minOf(maxDim.toFloat() / width, maxDim.toFloat() / height)
        val targetW = (width * ratio).toInt().coerceAtLeast(1)
        val targetH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun parseSlots(raw: String?): List<StudentSlot> {
        if (raw.isNullOrBlank()) return CoverPageState.DEFAULT_SLOTS
        return runCatching {
            val array = JSONArray(raw)
            val result = mutableListOf<StudentSlot>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    StudentSlot(
                        name = obj.optString("name"),
                        id = obj.optString("id"),
                        dept = obj.optString("dept", "Electrical & Electronic Engineering")
                    )
                )
            }
            if (result.size == 6) result else CoverPageState.DEFAULT_SLOTS
        }.getOrDefault(CoverPageState.DEFAULT_SLOTS)
    }

    private fun parseEnabledLayers(array: JSONArray?): Set<CoverLayer> {
        if (array == null) return CoverLayer.DEFAULT_ENABLED
        return runCatching {
            val result = mutableSetOf<CoverLayer>()
            for (i in 0 until array.length()) {
                val raw = array.optString(i)
                CoverLayer.entries.firstOrNull { it.name == raw }?.let { result.add(it) }
            }
            if (result.isEmpty()) CoverLayer.DEFAULT_ENABLED else result
        }.getOrDefault(CoverLayer.DEFAULT_ENABLED)
    }
}
