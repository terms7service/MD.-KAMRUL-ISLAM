package com.example.data

enum class DocumentMode {
    LAB_REPORT,
    ASSIGNMENT
}

enum class CoverLayoutTemplate(
    val displayName: String,
    val subtitle: String
) {
    CLASSIC_FRAME("Classic", "Double border & corners"),
    MODERN_SIDEBAR("Sidebar", "Accent bar & left align"),
    MINIMAL_ACADEMIC("Minimal", "Clean lines & whitespace"),
    ROYAL_BANNER("Banner", "Full-width header block"),
    GEOMETRIC_CARD("Geometric", "Modern corners & cards")
}

enum class CoverLayer(
    val displayName: String
) {
    OUTER_BORDER("Frame"),
    LOGO("Logo"),
    BADGE("Type Badge"),
    TITLE_HIGHLIGHT("Title Box"),
    BATCH_SEMESTER("Batch & Sem"),
    SUBMISSION_TABLE("By / To Box"),
    DATE("Date"),
    WATERMARK("Watermark");

    companion object {
        val DEFAULT_ENABLED: Set<CoverLayer> = setOf(
            OUTER_BORDER,
            LOGO,
            BADGE,
            TITLE_HIGHLIGHT,
            BATCH_SEMESTER,
            SUBMISSION_TABLE,
            DATE
        )
    }
}

enum class CoverAccentTheme(
    val displayName: String,
    val primaryArgb: Long,
    val tintArgb: Long
) {
    CRIMSON("Crimson", 0xFF7F1D1DL, 0xFFFEE2E2L),
    NAVY("Navy", 0xFF1E3A8AL, 0xFFDBEAFEL),
    EMERALD("Emerald", 0xFF065F46L, 0xFFD1FAE5L),
    PLUM("Plum", 0xFF581C87L, 0xFFF3E8FFL),
    SLATE("Slate", 0xFF1E293BL, 0xFFE2E8F0L)
}

data class StudentSlot(
    val name: String,
    val id: String,
    val dept: String
)

data class CoverPageState(
    val docMode: DocumentMode = DocumentMode.LAB_REPORT,
    val layoutTemplate: CoverLayoutTemplate = CoverLayoutTemplate.CLASSIC_FRAME,
    val accentTheme: CoverAccentTheme = CoverAccentTheme.CRIMSON,
    val enabledLayers: Set<CoverLayer> = CoverLayer.DEFAULT_ENABLED,
    val docTypeHeading: String = DEFAULT_LAB_HEADING,
    val lastLabHeading: String = DEFAULT_LAB_HEADING,
    val lastAssignHeading: String = DEFAULT_ASSIGN_HEADING,
    val title: String = DEFAULT_TITLE,
    val batch: String = DEFAULT_BATCH,
    val semester: String = DEFAULT_SEMESTER,
    val submissionDate: String = DEFAULT_DATE,
    val courseCode: String = DEFAULT_COURSE_CODE,
    val courseTitle: String = DEFAULT_COURSE_TITLE,
    val teacherName: String = DEFAULT_TEACHER_NAME,
    val teacherDesignation: String = DEFAULT_TEACHER_DESIG,
    val teacherDepartment: String = DEFAULT_TEACHER_DEPT,
    val studentName: String = DEFAULT_SLOTS[0].name,
    val studentId: String = DEFAULT_SLOTS[0].id,
    val studentDept: String = DEFAULT_SLOTS[0].dept,
    val universityName: String = DEFAULT_UNI_NAME,
    val headerDepartment: String = DEFAULT_HEADER_DEPT,
    val studentSlots: List<StudentSlot> = DEFAULT_SLOTS,
    val activeSlotIndex: Int = 0,
    val hasCustomLogo: Boolean = false,
    val logoRevision: Long = 0L
) {
    fun hasLayer(layer: CoverLayer): Boolean = layer in enabledLayers

    fun pdfBaseName(): String {
        val cleanName = studentName.trim().ifEmpty { "Student" }.replace(Regex("\\s+"), "_")
        return "${cleanName}_Cover_Page"
    }

    fun combinedCourseLine(): String = buildString {
        append(courseCode.trim())
        if (courseCode.isNotBlank() && courseTitle.isNotBlank()) append(" : ")
        append(courseTitle.trim())
    }

    companion object {
        const val DEFAULT_LAB_HEADING = "LAB REPORT 03 AND 04 ALTOGETHER"
        const val DEFAULT_ASSIGN_HEADING = "ASSIGNMENT 01"
        const val DEFAULT_TITLE = "Observation of various arithmetic instruction of 8086"
        const val DEFAULT_BATCH = "34th"
        const val DEFAULT_SEMESTER = "Fall 2026"
        const val DEFAULT_DATE = "20-11-2026"
        const val DEFAULT_COURSE_CODE = "EEE 3216"
        const val DEFAULT_COURSE_TITLE = "Microprocessor and Interfacing Laboratory"
        const val DEFAULT_TEACHER_NAME = "Fariha Nusaibah"
        const val DEFAULT_TEACHER_DESIG = "Lecturer & Lab Coordinator"
        const val DEFAULT_TEACHER_DEPT = "Department of Electrical & Electronic Engineering"
        const val DEFAULT_UNI_NAME = "CITY UNIVERSITY"
        const val DEFAULT_HEADER_DEPT = "DEPARTMENT OF ELECTRICAL & ELECTRONIC ENGINEERING"

        val DEFAULT_SLOTS = listOf(
            StudentSlot("Kamrul Islam", "0272410005131008", "Electrical & Electronic Engineering"),
            StudentSlot("Azizul Khan", "0272410005131014", "Electrical & Electronic Engineering"),
            StudentSlot("Mofazzel Hossain", "0272410005131020", "Electrical & Electronic Engineering"),
            StudentSlot("Bivash Adhikary", "0272410005131027", "Electrical & Electronic Engineering"),
            StudentSlot("Mahmudul Hasan Rony", "0272410005131035", "Electrical & Electronic Engineering"),
            StudentSlot("Mehedi Hasan", "0272410005131074", "Electrical & Electronic Engineering")
        )
    }
}
