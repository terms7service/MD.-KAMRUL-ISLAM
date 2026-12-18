package com.example.pdf

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.CoverLayer
import com.example.data.CoverPageState
import kotlin.math.max
import kotlin.math.min

internal object CoverPagePdfLayouts {

    const val PAGE_WIDTH_PT = 595f
    const val PAGE_HEIGHT_PT = 842f

    private const val COLOR_INK = 0xFF111827.toInt()
    private const val COLOR_SUB_INK = 0xFF1F2937.toInt()
    private const val COLOR_META_LABEL = 0xFF374151.toInt()
    private const val COLOR_GRAY_LABEL = 0xFF6B7280.toInt()
    private const val COLOR_BORDER_GRAY = 0xFF9CA3AF.toInt()
    private const val COLOR_RULE_GRAY = 0xFFD1D5DB.toInt()
    private const val COLOR_SUB_RULE = 0xFFE5E7EB.toInt()
    private const val COLOR_PAPER_TINT = 0xFFF9FAFB.toInt()

    data class PdfFonts(
        val serifRegular: Typeface,
        val serifBold: Typeface,
        val sansBold: Typeface
    )

    private fun withAlpha(color: Int, alphaFraction: Float): Int {
        val alpha = (alphaFraction.coerceIn(0f, 1f) * 255f).toInt()
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    fun drawWatermark(
        canvas: Canvas,
        state: CoverPageState,
        logoBitmap: Bitmap?,
        accentColor: Int,
        fonts: PdfFonts
    ) {
        if (!state.hasLayer(CoverLayer.WATERMARK)) return
        val cx = PAGE_WIDTH_PT / 2f
        val cy = PAGE_HEIGHT_PT / 2f
        if (logoBitmap != null) {
            val size = 240f
            val rect = fitBitmapRect(logoBitmap.width, logoBitmap.height, cx, cy - size / 2f, size)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = 16
            }
            canvas.drawBitmap(logoBitmap, null, rect, paint)
        } else {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(accentColor, 0.06f)
                typeface = fonts.serifBold
                textSize = 36f
                letterSpacing = 0.1f
                textAlign = Paint.Align.CENTER
            }
            canvas.save()
            canvas.rotate(-32f, cx, cy)
            canvas.drawText(state.universityName.ifBlank { "UNIVERSITY" }, cx, cy, paint)
            canvas.restore()
        }
    }

    fun drawClassicFrame(
        canvas: Canvas,
        state: CoverPageState,
        logoBitmap: Bitmap?,
        accentColor: Int,
        fonts: PdfFonts
    ) {
        canvas.drawColor(Color.WHITE)
        drawWatermark(canvas, state, logoBitmap, accentColor, fonts)

        val pageMargin = 34f
        val outerLeft = pageMargin
        val outerTop = pageMargin
        val outerRight = PAGE_WIDTH_PT - pageMargin
        val outerBottom = PAGE_HEIGHT_PT - pageMargin

        if (state.hasLayer(CoverLayer.OUTER_BORDER)) {
            canvas.drawRect(outerLeft, outerTop, outerRight, outerBottom, strokePaint(accentColor, 2f))
            val cornerLen = 13f
            val cOff = 1.5f
            val cornerPaint = strokePaint(accentColor, 2.4f).apply { strokeCap = Paint.Cap.SQUARE }
            canvas.drawLine(outerLeft - cOff, outerTop - cOff, outerLeft - cOff + cornerLen, outerTop - cOff, cornerPaint)
            canvas.drawLine(outerLeft - cOff, outerTop - cOff, outerLeft - cOff, outerTop - cOff + cornerLen, cornerPaint)
            canvas.drawLine(outerRight + cOff, outerTop - cOff, outerRight + cOff - cornerLen, outerTop - cOff, cornerPaint)
            canvas.drawLine(outerRight + cOff, outerTop - cOff, outerRight + cOff, outerTop - cOff + cornerLen, cornerPaint)
            canvas.drawLine(outerLeft - cOff, outerBottom + cOff, outerLeft - cOff + cornerLen, outerBottom + cOff, cornerPaint)
            canvas.drawLine(outerLeft - cOff, outerBottom + cOff, outerLeft - cOff, outerBottom + cOff - cornerLen, cornerPaint)
            canvas.drawLine(outerRight + cOff, outerBottom + cOff, outerRight + cOff - cornerLen, outerBottom + cOff, cornerPaint)
            canvas.drawLine(outerRight + cOff, outerBottom + cOff, outerRight + cOff, outerBottom + cOff - cornerLen, cornerPaint)

            val gap = 3.5f
            canvas.drawRect(outerLeft + gap, outerTop + gap, outerRight - gap, outerBottom - gap, strokePaint(COLOR_BORDER_GRAY, 0.85f))
        }

        val contentLeft = outerLeft + 24.5f
        val contentRight = outerRight - 24.5f
        val contentWidth = contentRight - contentLeft
        val contentTop = outerTop + 21.5f
        val contentBottom = outerBottom - 21.5f
        val centerX = (contentLeft + contentRight) / 2f

        val uniPaint = textPaint(accentColor, fonts.serifBold, 24f, true, 0.04f)
        val deptPaint = textPaint(COLOR_SUB_INK, fonts.serifBold, 10.5f, true, 0.03f)
        val badgePaint = textPaint(Color.WHITE, fonts.sansBold, 11f, true, 0.05f)
        val titlePaint = textPaint(COLOR_INK, fonts.serifBold, 16f, true)
        val labelPaint = textPaint(COLOR_GRAY_LABEL, fonts.sansBold, 8.2f, true, 0.06f)
        val coursePaint = textPaint(COLOR_INK, fonts.serifBold, 13f, true)
        val metaValPaint = textPaint(COLOR_INK, fonts.serifBold, 11.5f, true)

        val showLogo = state.hasLayer(CoverLayer.LOGO) && logoBitmap != null
        val logoSize = if (showLogo) 80f else 0f
        val logoGap = if (showLogo) 8f else 0f
        val uniLayout = buildLayout(state.universityName.ifBlank { " " }, uniPaint, contentWidth.toInt(), Layout.Alignment.ALIGN_CENTER, 1.15f)
        val deptLayout = buildLayout(state.headerDepartment.ifBlank { " " }, deptPaint, (contentWidth - 24f).toInt(), Layout.Alignment.ALIGN_CENTER, 1.2f)
        val block1H = logoSize + logoGap + uniLayout.height + 4f + deptLayout.height + 8f

        val showBadge = state.hasLayer(CoverLayer.BADGE)
        val badgeText = state.docTypeHeading.ifBlank { "COVER PAGE" }
        val badgeLayout = buildLayout(badgeText, badgePaint, max(40, (contentWidth - 32f).toInt()), Layout.Alignment.ALIGN_CENTER, 1.15f)
        val badgeW = if (badgeLayout.lineCount == 1) min(contentWidth, badgePaint.measureText(badgeText) + 32f) else contentWidth
        val badgeH = if (showBadge) badgeLayout.height + 10f else 0f
        val titleLayout = buildLayout(state.title.ifBlank { " " }, titlePaint, (contentWidth - 24f).toInt(), Layout.Alignment.ALIGN_CENTER, 1.32f)
        val titleBoxH = titleLayout.height + 18f
        val block2H = (if (showBadge) badgeH + 12f else 0f) + titleBoxH

        val courseValLayout = buildLayout(state.combinedCourseLine().ifBlank { " " }, coursePaint, contentWidth.toInt(), Layout.Alignment.ALIGN_CENTER, 1.25f)
        val showBatch = state.hasLayer(CoverLayer.BATCH_SEMESTER)
        val batchBoxW = min(contentWidth, 332f)
        val halfBatchW = ((batchBoxW - 1f) / 2f - 16f).toInt().coerceAtLeast(60)
        val batchLayout = buildLayout(state.batch.ifBlank { " " }, metaValPaint, halfBatchW, Layout.Alignment.ALIGN_CENTER, 1.2f)
        val semLayout = buildLayout(state.semester.ifBlank { " " }, metaValPaint, halfBatchW, Layout.Alignment.ALIGN_CENTER, 1.2f)
        val batchBoxH = if (showBatch) 22f + max(batchLayout.height, semLayout.height) + 8f else 0f
        val block3H = 15f + courseValLayout.height + (if (showBatch) 12f + batchBoxH else 0f)

        val showSub = state.hasLayer(CoverLayer.SUBMISSION_TABLE)
        val block4H = if (showSub) measureSubmissionBox(state, contentWidth, fonts) else 0f

        val showDate = state.hasLayer(CoverLayer.DATE)
        val dateLayout = buildLayout(state.submissionDate.ifBlank { " " }, metaValPaint, contentWidth.toInt(), Layout.Alignment.ALIGN_CENTER, 1.2f)
        val block5H = if (showDate) 15f + dateLayout.height else 0f

        val activeBlocks = 3 + (if (showSub) 1 else 0) + (if (showDate) 1 else 0)
        val totalH = block1H + block2H + block3H + block4H + block5H
        val space = (((contentBottom - contentTop) - totalH) / (activeBlocks - 1).coerceAtLeast(1)).coerceAtLeast(8f)

        var y = contentTop
        if (showLogo && logoBitmap != null) {
            val rect = fitBitmapRect(logoBitmap.width, logoBitmap.height, centerX, y, logoSize)
            canvas.drawBitmap(logoBitmap, null, rect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            y += logoSize + logoGap
        }
        drawLayout(canvas, uniLayout, contentLeft, y)
        y += uniLayout.height + 4f
        drawLayout(canvas, deptLayout, centerX - deptLayout.width / 2f, y)
        y += deptLayout.height + 7f
        val maxDeptW = (0 until deptLayout.lineCount).maxOfOrNull { deptLayout.getLineWidth(it) } ?: 120f
        val ruleHalf = min(contentWidth / 2f, maxDeptW / 2f + 12f)
        canvas.drawLine(centerX - ruleHalf, y, centerX + ruleHalf, y, strokePaint(accentColor, 1.2f))
        y += 1f + space

        if (showBadge) {
            val rect = RectF(centerX - badgeW / 2f, y, centerX + badgeW / 2f, y + badgeH)
            canvas.drawRoundRect(rect, 2.5f, 2.5f, fillPaint(accentColor))
            drawLayout(canvas, badgeLayout, centerX - badgeLayout.width / 2f, y + 5f)
            y += badgeH + 12f
        }
        if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) {
            canvas.drawRect(contentLeft, y, contentRight, y + titleBoxH, fillPaint(COLOR_PAPER_TINT))
            val rule = strokePaint(COLOR_RULE_GRAY, 0.85f)
            canvas.drawLine(contentLeft, y, contentRight, y, rule)
            canvas.drawLine(contentLeft, y + titleBoxH, contentRight, y + titleBoxH, rule)
        }
        drawLayout(canvas, titleLayout, centerX - titleLayout.width / 2f, y + 9f)
        y += titleBoxH + space

        drawCenteredText(canvas, "COURSE CODE & TITLE", centerX, y + 9f, labelPaint)
        y += 15f
        drawLayout(canvas, courseValLayout, contentLeft, y)
        y += courseValLayout.height
        if (showBatch) {
            y += 12f
            val bsLeft = centerX - batchBoxW / 2f
            val bsRight = centerX + batchBoxW / 2f
            val bsRect = RectF(bsLeft, y, bsRight, y + batchBoxH)
            canvas.drawRoundRect(bsRect, 3f, 3f, fillPaint(Color.WHITE))
            canvas.drawRoundRect(bsRect, 3f, 3f, strokePaint(COLOR_RULE_GRAY, 0.85f))
            canvas.drawLine(centerX, y, centerX, y + batchBoxH, strokePaint(COLOR_RULE_GRAY, 0.85f))
            drawCenteredText(canvas, "BATCH", (bsLeft + centerX) / 2f, y + 17f, labelPaint)
            drawCenteredText(canvas, "ACADEMIC SEMESTER", (centerX + bsRight) / 2f, y + 17f, labelPaint)
            drawLayout(canvas, batchLayout, (bsLeft + centerX) / 2f - batchLayout.width / 2f, y + 22f)
            drawLayout(canvas, semLayout, (centerX + bsRight) / 2f - semLayout.width / 2f, y + 22f)
            y += batchBoxH
        }
        y += space

        if (showSub) {
            drawSubmissionBox(canvas, state, contentLeft, y, contentWidth, block4H, accentColor, fonts, 3f, true, COLOR_BORDER_GRAY, Color.WHITE)
            y += block4H + space
        }

        if (showDate) {
            drawCenteredText(canvas, "DATE OF SUBMISSION", centerX, y + 9f, labelPaint)
            drawLayout(canvas, dateLayout, contentLeft, y + 15f)
        }
    }

    fun drawModernSidebar(
        canvas: Canvas,
        state: CoverPageState,
        logoBitmap: Bitmap?,
        accentColor: Int,
        accentTint: Int,
        fonts: PdfFonts
    ) {
        canvas.drawColor(Color.WHITE)
        drawWatermark(canvas, state, logoBitmap, accentColor, fonts)

        val sidebarW = if (state.hasLayer(CoverLayer.OUTER_BORDER)) 46f else 0f
        if (sidebarW > 0f) {
            canvas.drawRect(0f, 0f, sidebarW, PAGE_HEIGHT_PT, fillPaint(accentColor))
            canvas.drawRect(sidebarW / 2f - 1f, PAGE_HEIGHT_PT - 140f, sidebarW / 2f + 1f, PAGE_HEIGHT_PT - 28f, fillPaint(withAlpha(Color.WHITE, 0.45f)))
        }

        val left = sidebarW + 34f
        val right = PAGE_WIDTH_PT - 34f
        val width = right - left
        var y = 46f

        val showLogo = state.hasLayer(CoverLayer.LOGO) && logoBitmap != null
        val logoSize = if (showLogo) 72f else 0f
        val headerTextW = (width - (if (showLogo) logoSize + 14f else 0f)).toInt()
        val uniLayout = buildLayout(state.universityName.ifBlank { " " }, textPaint(accentColor, fonts.serifBold, 21f, true, 0.03f), headerTextW, Layout.Alignment.ALIGN_NORMAL, 1.18f)
        val deptLayout = buildLayout(state.headerDepartment.ifBlank { " " }, textPaint(COLOR_SUB_INK, fonts.sansBold, 8.8f, true, 0.04f), headerTextW, Layout.Alignment.ALIGN_NORMAL, 1.25f)

        drawLayout(canvas, uniLayout, left, y)
        drawLayout(canvas, deptLayout, left, y + uniLayout.height + 5f)
        if (showLogo && logoBitmap != null) {
            val rect = fitBitmapRect(logoBitmap.width, logoBitmap.height, right - logoSize / 2f, y, logoSize)
            canvas.drawBitmap(logoBitmap, null, rect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        }

        y = 240f
        if (state.hasLayer(CoverLayer.BADGE)) {
            val badgeText = state.docTypeHeading.ifBlank { "COVER PAGE" }
            val bPaint = textPaint(Color.WHITE, fonts.sansBold, 10.2f, true, 0.05f)
            val bLayout = buildLayout(badgeText, bPaint, (width - 24f).toInt(), Layout.Alignment.ALIGN_NORMAL, 1.15f)
            val bW = if (bLayout.lineCount == 1) min(width, bPaint.measureText(badgeText) + 24f) else width
            val bH = bLayout.height + 10f
            canvas.drawRoundRect(RectF(left, y, left + bW, y + bH), 3f, 3f, fillPaint(accentColor))
            drawLayout(canvas, bLayout, left + 12f, y + 5f)
            y += bH + 14f
        }

        val titlePadL = if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) 18f else 0f
        val titleLayout = buildLayout(state.title.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 16.5f, true), (width - titlePadL - 10f).toInt(), Layout.Alignment.ALIGN_NORMAL, 1.35f)
        val titleBoxH = titleLayout.height + 20f
        if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) {
            canvas.drawRect(left, y, right, y + titleBoxH, fillPaint(withAlpha(accentTint, 0.35f)))
            canvas.drawRect(left, y, left + 4.5f, y + titleBoxH, fillPaint(accentColor))
        }
        drawLayout(canvas, titleLayout, left + titlePadL, y + 10f)
        y += titleBoxH + 20f

        canvas.drawText("COURSE CODE & TITLE", left, y + 9f, textPaint(COLOR_GRAY_LABEL, fonts.sansBold, 8f, true, 0.06f))
        val courseLayout = buildLayout(state.combinedCourseLine().ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 12.5f, true), width.toInt(), Layout.Alignment.ALIGN_NORMAL, 1.3f)
        drawLayout(canvas, courseLayout, left, y + 14f)

        val dateBlockH = if (state.hasLayer(CoverLayer.DATE)) 34f else 0f
        val subH = if (state.hasLayer(CoverLayer.SUBMISSION_TABLE)) measureSubmissionBox(state, width, fonts) else 0f
        var bottomY = PAGE_HEIGHT_PT - 42f - dateBlockH

        if (state.hasLayer(CoverLayer.DATE)) {
            canvas.drawLine(left, bottomY, right, bottomY, strokePaint(withAlpha(accentColor, 0.35f), 1f))
            canvas.drawText("DATE OF SUBMISSION", left, bottomY + 21f, textPaint(accentColor, fonts.sansBold, 8.2f, true, 0.06f))
            val dPaint = textPaint(COLOR_INK, fonts.serifBold, 11.5f, true)
            val dW = dPaint.measureText(state.submissionDate)
            canvas.drawText(state.submissionDate, right - dW, bottomY + 22f, dPaint)
            bottomY -= 20f
        }
        if (state.hasLayer(CoverLayer.SUBMISSION_TABLE)) {
            bottomY -= subH
            drawSubmissionBox(canvas, state, left, bottomY, width, subH, accentColor, fonts, 6f, true, COLOR_RULE_GRAY, Color.WHITE)
            bottomY -= 16f
        }
        if (state.hasLayer(CoverLayer.BATCH_SEMESTER)) {
            val cardW = (width - 12f) / 2f
            val cardH = 44f
            bottomY -= cardH
            drawMiniMetaCard(canvas, left, bottomY, cardW, cardH, "BATCH", state.batch, accentColor, fonts)
            drawMiniMetaCard(canvas, left + cardW + 12f, bottomY, cardW, cardH, "ACADEMIC SEMESTER", state.semester, accentColor, fonts)
        }
    }

    fun drawMinimalAcademic(
        canvas: Canvas,
        state: CoverPageState,
        logoBitmap: Bitmap?,
        accentColor: Int,
        fonts: PdfFonts
    ) {
        canvas.drawColor(Color.WHITE)
        drawWatermark(canvas, state, logoBitmap, accentColor, fonts)

        val left = 52f
        val right = PAGE_WIDTH_PT - 52f
        val width = right - left
        val centerX = PAGE_WIDTH_PT / 2f

        if (state.hasLayer(CoverLayer.OUTER_BORDER)) {
            canvas.drawLine(left, 44f, right, 44f, strokePaint(accentColor, 3f))
            canvas.drawLine(left, PAGE_HEIGHT_PT - 44f, right, PAGE_HEIGHT_PT - 44f, strokePaint(accentColor, 3f))
        }

        var y = 84f
        if (state.hasLayer(CoverLayer.LOGO) && logoBitmap != null) {
            val rect = fitBitmapRect(logoBitmap.width, logoBitmap.height, centerX, y, 72f)
            canvas.drawBitmap(logoBitmap, null, rect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            y += 84f
        }

        val uniLayout = buildLayout(state.universityName.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 22f, true, 0.08f), width.toInt(), Layout.Alignment.ALIGN_CENTER, 1.18f)
        drawLayout(canvas, uniLayout, left, y)
        y += uniLayout.height + 6f
        val deptLayout = buildLayout(state.headerDepartment.ifBlank { " " }, textPaint(accentColor, fonts.sansBold, 8.8f, false, 0.05f), width.toInt(), Layout.Alignment.ALIGN_CENTER, 1.3f)
        drawLayout(canvas, deptLayout, left, y)
        y += deptLayout.height + 64f

        if (state.hasLayer(CoverLayer.BADGE)) {
            val badgeText = state.docTypeHeading.ifBlank { "COVER PAGE" }
            val bPaint = textPaint(accentColor, fonts.sansBold, 9.8f, true, 0.06f)
            val bLayout = buildLayout(badgeText, bPaint, (width - 36f).toInt(), Layout.Alignment.ALIGN_CENTER, 1.15f)
            val bW = if (bLayout.lineCount == 1) min(width, bPaint.measureText(badgeText) + 36f) else width
            val bH = bLayout.height + 10f
            val r = RectF(centerX - bW / 2f, y, centerX + bW / 2f, y + bH)
            canvas.drawRoundRect(r, bH / 2f, bH / 2f, strokePaint(accentColor, 1.1f))
            drawLayout(canvas, bLayout, centerX - bLayout.width / 2f, y + 5f)
            y += bH + 20f
        }

        val titleLayout = buildLayout(state.title.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 17f, true), (width - 28f).toInt(), Layout.Alignment.ALIGN_CENTER, 1.35f)
        val titleH = titleLayout.height + 24f
        if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) {
            canvas.drawRoundRect(RectF(left, y, right, y + titleH), 4f, 4f, strokePaint(COLOR_RULE_GRAY, 0.85f))
        }
        drawLayout(canvas, titleLayout, centerX - titleLayout.width / 2f, y + 12f)
        y += titleH + 18f

        canvas.drawLine(centerX - 32f, y, centerX + 32f, y, strokePaint(accentColor, 1.5f))
        y += 16f
        drawCenteredText(canvas, "COURSE CODE & TITLE", centerX, y + 8f, textPaint(COLOR_GRAY_LABEL, fonts.sansBold, 7.8f, true, 0.07f))
        val cLayout = buildLayout(state.combinedCourseLine().ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 12.2f, true), width.toInt(), Layout.Alignment.ALIGN_CENTER, 1.3f)
        drawLayout(canvas, cLayout, left, y + 14f)
        y += 14f + cLayout.height + 34f

        if (state.hasLayer(CoverLayer.BATCH_SEMESTER)) {
            val lCenter = centerX - width * 0.22f
            val rCenter = centerX + width * 0.22f
            val lblP = textPaint(COLOR_GRAY_LABEL, fonts.sansBold, 7.6f, true, 0.07f)
            val valP = textPaint(COLOR_INK, fonts.serifBold, 11.5f, true)
            drawCenteredText(canvas, "BATCH", lCenter, y, lblP)
            drawCenteredText(canvas, "ACADEMIC SEMESTER", rCenter, y, lblP)
            drawCenteredText(canvas, state.batch, lCenter, y + 16f, valP)
            drawCenteredText(canvas, state.semester, rCenter, y + 16f, valP)
        }

        if (state.hasLayer(CoverLayer.SUBMISSION_TABLE)) {
            val subH = measureSubmissionBox(state, width, fonts)
            val subTop = PAGE_HEIGHT_PT - 115f - subH
            drawSubmissionBox(canvas, state, left, subTop, width, subH, accentColor, fonts, 0f, false, COLOR_RULE_GRAY, Color.TRANSPARENT)
        }

        if (state.hasLayer(CoverLayer.DATE)) {
            drawCenteredText(canvas, "DATE OF SUBMISSION", centerX, PAGE_HEIGHT_PT - 80f, textPaint(COLOR_GRAY_LABEL, fonts.sansBold, 7.8f, true, 0.07f))
            drawCenteredText(canvas, state.submissionDate, centerX, PAGE_HEIGHT_PT - 63f, textPaint(COLOR_INK, fonts.serifBold, 11.2f, true))
        }
    }

    fun drawRoyalBanner(
        canvas: Canvas,
        state: CoverPageState,
        logoBitmap: Bitmap?,
        accentColor: Int,
        accentTint: Int,
        fonts: PdfFonts
    ) {
        canvas.drawColor(Color.WHITE)
        drawWatermark(canvas, state, logoBitmap, accentColor, fonts)

        val bannerH = 196f
        val hasBanner = state.hasLayer(CoverLayer.OUTER_BORDER)
        if (hasBanner) {
            canvas.drawRect(0f, 0f, PAGE_WIDTH_PT, bannerH, fillPaint(accentColor))
        }

        val headerInk = if (hasBanner) Color.WHITE else accentColor
        val deptInk = if (hasBanner) withAlpha(Color.WHITE, 0.88f) else COLOR_SUB_INK
        val centerX = PAGE_WIDTH_PT / 2f
        val uniLayout = buildLayout(state.universityName.ifBlank { " " }, textPaint(headerInk, fonts.serifBold, 23f, true, 0.04f), 520, Layout.Alignment.ALIGN_CENTER, 1.15f)
        drawLayout(canvas, uniLayout, centerX - uniLayout.width / 2f, 44f)
        val deptLayout = buildLayout(state.headerDepartment.ifBlank { " " }, textPaint(deptInk, fonts.sansBold, 9.2f, true, 0.04f), 500, Layout.Alignment.ALIGN_CENTER, 1.3f)
        drawLayout(canvas, deptLayout, centerX - deptLayout.width / 2f, 44f + uniLayout.height + 6f)

        if (state.hasLayer(CoverLayer.LOGO) && logoBitmap != null) {
            val circleR = 44f
            val cy = bannerH
            canvas.drawCircle(centerX, cy, circleR, fillPaint(Color.WHITE))
            canvas.drawCircle(centerX, cy, circleR, strokePaint(accentColor, 2.2f))
            val rect = fitBitmapRect(logoBitmap.width, logoBitmap.height, centerX, cy - 33f, 66f)
            canvas.drawBitmap(logoBitmap, null, rect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        }

        val left = 40f
        val right = PAGE_WIDTH_PT - 40f
        val width = right - left
        var y = 266f

        if (state.hasLayer(CoverLayer.BADGE)) {
            val badgeText = state.docTypeHeading.ifBlank { "COVER PAGE" }
            val bPaint = textPaint(Color.WHITE, fonts.sansBold, 10.5f, true, 0.05f)
            val bLayout = buildLayout(badgeText, bPaint, (width - 36f).toInt(), Layout.Alignment.ALIGN_CENTER, 1.15f)
            val bW = if (bLayout.lineCount == 1) min(width, bPaint.measureText(badgeText) + 36f) else width
            val bH = bLayout.height + 12f
            canvas.drawRoundRect(RectF(centerX - bW / 2f, y, centerX + bW / 2f, y + bH), 4f, 4f, fillPaint(accentColor))
            drawLayout(canvas, bLayout, centerX - bLayout.width / 2f, y + 6f)
            y += bH + 18f
        }

        val titleLayout = buildLayout(state.title.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 15.8f, true), (width - 32f).toInt(), Layout.Alignment.ALIGN_CENTER, 1.35f)
        val tH = titleLayout.height + 28f
        if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) {
            val r = RectF(left, y, right, y + tH)
            canvas.drawRoundRect(r, 8f, 8f, fillPaint(withAlpha(accentTint, 0.42f)))
            canvas.drawRoundRect(r, 8f, 8f, strokePaint(withAlpha(accentColor, 0.35f), 1f))
        }
        drawLayout(canvas, titleLayout, centerX - titleLayout.width / 2f, y + 14f)
        y += tH + 22f

        drawCenteredText(canvas, "COURSE CODE & TITLE", centerX, y + 8f, textPaint(COLOR_GRAY_LABEL, fonts.sansBold, 8f, true, 0.06f))
        val cLayout = buildLayout(state.combinedCourseLine().ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 12.8f, true), width.toInt(), Layout.Alignment.ALIGN_CENTER, 1.28f)
        drawLayout(canvas, cLayout, left, y + 14f)
        y += 14f + cLayout.height + 20f

        if (state.hasLayer(CoverLayer.BATCH_SEMESTER)) {
            val bw = width * 0.86f
            val bx = centerX - bw / 2f
            val cardW = (bw - 12f) / 2f
            drawMiniMetaCard(canvas, bx, y, cardW, 44f, "BATCH", state.batch, accentColor, fonts)
            drawMiniMetaCard(canvas, bx + cardW + 12f, y, cardW, 44f, "ACADEMIC SEMESTER", state.semester, accentColor, fonts)
            y += 64f
        }

        if (state.hasLayer(CoverLayer.SUBMISSION_TABLE)) {
            val cardW = (width - 12f) / 2f
            val subH = measureSubmissionBox(state, width, fonts) + 8f
            drawPersonCard(canvas, left, y, cardW, subH, "SUBMITTED BY:", state.studentName, "ID: ${state.studentId}", "Dept: ${state.studentDept}", accentColor, fonts)
            drawPersonCard(canvas, left + cardW + 12f, y, cardW, subH, "SUBMITTED TO:", state.teacherName, state.teacherDesignation, state.teacherDepartment, accentColor, fonts)
        }

        if (state.hasLayer(CoverLayer.DATE)) {
            val footerH = 62f
            val fy = PAGE_HEIGHT_PT - footerH
            canvas.drawRect(0f, fy, PAGE_WIDTH_PT, PAGE_HEIGHT_PT, fillPaint(withAlpha(accentTint, 0.5f)))
            drawCenteredText(canvas, "DATE OF SUBMISSION", centerX, fy + 24f, textPaint(accentColor, fonts.sansBold, 8f, true, 0.07f))
            drawCenteredText(canvas, state.submissionDate, centerX, fy + 42f, textPaint(COLOR_INK, fonts.serifBold, 12f, true))
        }
    }

    fun drawGeometricCard(
        canvas: Canvas,
        state: CoverPageState,
        logoBitmap: Bitmap?,
        accentColor: Int,
        accentTint: Int,
        fonts: PdfFonts
    ) {
        canvas.drawColor(Color.WHITE)

        if (state.hasLayer(CoverLayer.OUTER_BORDER)) {
            canvas.drawPath(Path().apply { moveTo(0f, 0f); lineTo(PAGE_WIDTH_PT * 0.28f, 0f); lineTo(0f, PAGE_HEIGHT_PT * 0.14f); close() }, fillPaint(accentColor))
            canvas.drawPath(Path().apply { moveTo(0f, 0f); lineTo(PAGE_WIDTH_PT * 0.34f, 0f); lineTo(0f, PAGE_HEIGHT_PT * 0.17f); close() }, fillPaint(withAlpha(accentColor, 0.16f)))
            canvas.drawPath(Path().apply { moveTo(PAGE_WIDTH_PT, PAGE_HEIGHT_PT); lineTo(PAGE_WIDTH_PT * 0.72f, PAGE_HEIGHT_PT); lineTo(PAGE_WIDTH_PT, PAGE_HEIGHT_PT * 0.86f); close() }, fillPaint(accentColor))
            canvas.drawPath(Path().apply { moveTo(PAGE_WIDTH_PT, PAGE_HEIGHT_PT); lineTo(PAGE_WIDTH_PT * 0.66f, PAGE_HEIGHT_PT); lineTo(PAGE_WIDTH_PT, PAGE_HEIGHT_PT * 0.83f); close() }, fillPaint(withAlpha(accentColor, 0.16f)))
        }

        drawWatermark(canvas, state, logoBitmap, accentColor, fonts)

        val frameRect = RectF(32f, 32f, PAGE_WIDTH_PT - 32f, PAGE_HEIGHT_PT - 32f)
        if (state.hasLayer(CoverLayer.OUTER_BORDER)) {
            canvas.drawRoundRect(frameRect, 10f, 10f, strokePaint(withAlpha(accentColor, 0.55f), 1.3f))
        }

        val left = 56f
        val right = PAGE_WIDTH_PT - 56f
        val width = right - left
        val centerX = PAGE_WIDTH_PT / 2f
        var y = 60f

        if (state.hasLayer(CoverLayer.LOGO) && logoBitmap != null) {
            val rect = fitBitmapRect(logoBitmap.width, logoBitmap.height, centerX, y, 78f)
            canvas.drawBitmap(logoBitmap, null, rect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            y += 86f
        }
        val uniLayout = buildLayout(state.universityName.ifBlank { " " }, textPaint(accentColor, fonts.serifBold, 23f, true, 0.04f), width.toInt(), Layout.Alignment.ALIGN_CENTER, 1.15f)
        drawLayout(canvas, uniLayout, left, y)
        y += uniLayout.height + 5f
        val deptLayout = buildLayout(state.headerDepartment.ifBlank { " " }, textPaint(COLOR_SUB_INK, fonts.sansBold, 9.2f, true, 0.03f), width.toInt(), Layout.Alignment.ALIGN_CENTER, 1.25f)
        drawLayout(canvas, deptLayout, left, y)
        y += deptLayout.height + 42f

        if (state.hasLayer(CoverLayer.BADGE)) {
            val badgeText = state.docTypeHeading.ifBlank { "COVER PAGE" }
            val bPaint = textPaint(Color.WHITE, fonts.sansBold, 10.2f, true, 0.05f)
            val bLayout = buildLayout(badgeText, bPaint, (width - 40f).toInt(), Layout.Alignment.ALIGN_CENTER, 1.15f)
            val bW = if (bLayout.lineCount == 1) min(width, bPaint.measureText(badgeText) + 40f) else width
            val bH = bLayout.height + 12f
            canvas.drawRoundRect(RectF(centerX - bW / 2f, y, centerX + bW / 2f, y + bH), bH / 2f, bH / 2f, fillPaint(accentColor))
            drawLayout(canvas, bLayout, centerX - bLayout.width / 2f, y + 6f)
            y += bH + 16f
        }

        val titleLayout = buildLayout(state.title.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 16f, true), (width - 32f).toInt(), Layout.Alignment.ALIGN_CENTER, 1.35f)
        val tH = titleLayout.height + 28f
        if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) {
            val tr = RectF(left, y, right, y + tH)
            canvas.drawRoundRect(tr, 10f, 10f, fillPaint(withAlpha(accentTint, 0.35f)))
            canvas.drawRoundRect(tr, 10f, 10f, strokePaint(withAlpha(accentColor, 0.25f), 1f))
        }
        drawLayout(canvas, titleLayout, centerX - titleLayout.width / 2f, y + 14f)
        y += tH + 26f

        val cLayout = buildLayout(state.combinedCourseLine().ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 12.8f, true), width.toInt(), Layout.Alignment.ALIGN_CENTER, 1.3f)
        drawLayout(canvas, cLayout, left, y)
        y += cLayout.height + 16f

        if (state.hasLayer(CoverLayer.BATCH_SEMESTER)) {
            val pillPaint = textPaint(COLOR_INK, fonts.sansBold, 9.5f, true)
            val batchTxt = "Batch: ${state.batch}"
            val semTxt = state.semester
            val bw = pillPaint.measureText(batchTxt) + 28f
            val sw = pillPaint.measureText(semTxt) + 28f
            val totalPillsW = bw + 10f + sw
            val px = centerX - totalPillsW / 2f
            canvas.drawRoundRect(RectF(px, y, px + bw, y + 24f), 12f, 12f, strokePaint(withAlpha(accentColor, 0.45f), 1f))
            drawCenteredText(canvas, batchTxt, px + bw / 2f, y + 15.5f, pillPaint)
            canvas.drawRoundRect(RectF(px + bw + 10f, y, px + bw + 10f + sw, y + 24f), 12f, 12f, strokePaint(withAlpha(accentColor, 0.45f), 1f))
            drawCenteredText(canvas, semTxt, px + bw + 10f + sw / 2f, y + 15.5f, pillPaint)
        }

        if (state.hasLayer(CoverLayer.SUBMISSION_TABLE)) {
            val subH = measureSubmissionBox(state, width, fonts)
            val subTop = PAGE_HEIGHT_PT - 118f - subH
            drawSubmissionBox(canvas, state, left, subTop, width, subH, accentColor, fonts, 10f, true, COLOR_RULE_GRAY, COLOR_PAPER_TINT)
        }

        if (state.hasLayer(CoverLayer.DATE)) {
            drawCenteredText(canvas, "DATE OF SUBMISSION", centerX, PAGE_HEIGHT_PT - 80f, textPaint(accentColor, fonts.sansBold, 7.8f, true, 0.06f))
            drawCenteredText(canvas, state.submissionDate, centerX, PAGE_HEIGHT_PT - 63f, textPaint(COLOR_INK, fonts.serifBold, 11.5f, true))
        }
    }

    private fun drawMiniMetaCard(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, label: String, value: String, accentColor: Int, fonts: PdfFonts) {
        val rect = RectF(x, y, x + w, y + h)
        canvas.drawRoundRect(rect, 5f, 5f, fillPaint(Color.WHITE))
        canvas.drawRoundRect(rect, 5f, 5f, strokePaint(COLOR_RULE_GRAY, 0.9f))
        drawCenteredText(canvas, label, x + w / 2f, y + 16f, textPaint(accentColor, fonts.sansBold, 7.4f, true, 0.06f))
        drawCenteredText(canvas, value, x + w / 2f, y + 32f, textPaint(COLOR_INK, fonts.serifBold, 11f, true))
    }

    private fun drawPersonCard(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, heading: String, name: String, line1: String, line2: String, accentColor: Int, fonts: PdfFonts) {
        val rect = RectF(x, y, x + w, y + h)
        canvas.drawRoundRect(rect, 6f, 6f, fillPaint(Color.WHITE))
        canvas.drawRoundRect(rect, 6f, 6f, strokePaint(COLOR_RULE_GRAY, 1f))
        val ix = x + 11f
        val iw = (w - 22f).toInt().coerceAtLeast(60)
        var cy = y + 10f
        canvas.drawText(heading, ix, cy + 9f, textPaint(accentColor, fonts.sansBold, 8.2f, true, 0.05f))
        cy += 14f
        canvas.drawLine(ix, cy, x + w - 11f, cy, strokePaint(withAlpha(accentColor, 0.25f), 0.8f))
        cy += 6f
        val nL = buildLayout(name.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 11.4f, true), iw, Layout.Alignment.ALIGN_NORMAL, 1.2f)
        drawLayout(canvas, nL, ix, cy); cy += nL.height + 4f
        val l1 = buildLayout(line1.ifBlank { " " }, textPaint(COLOR_SUB_INK, fonts.serifRegular, 9.2f), iw, Layout.Alignment.ALIGN_NORMAL, 1.3f)
        drawLayout(canvas, l1, ix, cy); cy += l1.height + 2f
        val l2 = buildLayout(line2.ifBlank { " " }, textPaint(COLOR_SUB_INK, fonts.serifRegular, 9.2f), iw, Layout.Alignment.ALIGN_NORMAL, 1.3f)
        drawLayout(canvas, l2, ix, cy)
    }

    private fun measureSubmissionBox(state: CoverPageState, boxWidth: Float, fonts: PdfFonts): Float {
        val innerW = ((boxWidth - 1f) / 2f - 24f).toInt().coerceAtLeast(70)
        val metaW = (innerW - 34f).toInt().coerceAtLeast(40)
        val sN = buildLayout(state.studentName.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 12f, true), innerW, Layout.Alignment.ALIGN_NORMAL, 1.2f)
        val sI = buildLayout(state.studentId.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifRegular, 9.8f), metaW, Layout.Alignment.ALIGN_NORMAL, 1.25f)
        val sD = buildLayout(state.studentDept.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifRegular, 9.8f), metaW, Layout.Alignment.ALIGN_NORMAL, 1.25f)
        val tN = buildLayout(state.teacherName.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 12f, true), innerW, Layout.Alignment.ALIGN_NORMAL, 1.2f)
        val tDe = buildLayout(state.teacherDesignation.ifBlank { " " }, textPaint(COLOR_SUB_INK, fonts.serifRegular, 9.8f), innerW, Layout.Alignment.ALIGN_NORMAL, 1.3f)
        val tDp = buildLayout(state.teacherDepartment.ifBlank { " " }, textPaint(COLOR_SUB_INK, fonts.serifRegular, 9.8f), innerW, Layout.Alignment.ALIGN_NORMAL, 1.3f)
        val leftH = 44f + sN.height + 5f + sI.height + 3f + sD.height
        val rightH = 44f + tN.height + 4f + tDe.height + 2f + tDp.height
        return max(leftH, rightH)
    }

    private fun drawSubmissionBox(
        canvas: Canvas,
        state: CoverPageState,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        accentColor: Int,
        fonts: PdfFonts,
        radius: Float,
        showOuterBorder: Boolean,
        borderColor: Int,
        bgColor: Int
    ) {
        val rect = RectF(x, y, x + w, y + h)
        if (bgColor != Color.TRANSPARENT) {
            canvas.drawRoundRect(rect, radius, radius, fillPaint(bgColor))
        }
        if (showOuterBorder) {
            canvas.drawRoundRect(rect, radius, radius, strokePaint(borderColor, 1.1f))
        }
        val midX = x + w / 2f
        canvas.drawLine(midX, y, midX, y + h, strokePaint(borderColor, 0.85f))

        val subHeadP = textPaint(accentColor, fonts.sansBold, 8.6f, true, 0.05f)
        val innerW = ((w - 1f) / 2f - 24f).toInt().coerceAtLeast(70)
        val lblW = 33f
        val metaW = (innerW - lblW).toInt().coerceAtLeast(40)
        val subRule = strokePaint(COLOR_SUB_RULE, 0.8f)

        val lx = x + 12f
        var ly = y + 11f
        canvas.drawText("SUBMITTED BY:", lx, ly + 9f, subHeadP); ly += 15f
        canvas.drawLine(lx, ly, midX - 12f, ly, subRule); ly += 6f
        val sN = buildLayout(state.studentName.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 12f, true), innerW, Layout.Alignment.ALIGN_NORMAL, 1.2f)
        drawLayout(canvas, sN, lx, ly); ly += sN.height + 5f
        val sLbl = textPaint(COLOR_META_LABEL, fonts.serifBold, 9.8f, true)
        val sVal = textPaint(COLOR_INK, fonts.serifRegular, 9.8f)
        canvas.drawText("ID:", lx, ly + 9f, sLbl)
        val sI = buildLayout(state.studentId.ifBlank { " " }, sVal, metaW, Layout.Alignment.ALIGN_NORMAL, 1.25f)
        drawLayout(canvas, sI, lx + lblW, ly); ly += sI.height + 3f
        canvas.drawText("Dept:", lx, ly + 9f, sLbl)
        val sD = buildLayout(state.studentDept.ifBlank { " " }, sVal, metaW, Layout.Alignment.ALIGN_NORMAL, 1.25f)
        drawLayout(canvas, sD, lx + lblW, ly)

        val rx = midX + 12f
        var ry = y + 11f
        canvas.drawText("SUBMITTED TO:", rx, ry + 9f, subHeadP); ry += 15f
        canvas.drawLine(rx, ry, x + w - 12f, ry, subRule); ry += 6f
        val tN = buildLayout(state.teacherName.ifBlank { " " }, textPaint(COLOR_INK, fonts.serifBold, 12f, true), innerW, Layout.Alignment.ALIGN_NORMAL, 1.2f)
        drawLayout(canvas, tN, rx, ry); ry += tN.height + 4f
        val tP = textPaint(COLOR_SUB_INK, fonts.serifRegular, 9.8f)
        val tDe = buildLayout(state.teacherDesignation.ifBlank { " " }, tP, innerW, Layout.Alignment.ALIGN_NORMAL, 1.3f)
        drawLayout(canvas, tDe, rx, ry); ry += tDe.height + 2f
        val tDp = buildLayout(state.teacherDepartment.ifBlank { " " }, tP, innerW, Layout.Alignment.ALIGN_NORMAL, 1.3f)
        drawLayout(canvas, tDp, rx, ry)
    }

    private fun textPaint(color: Int, tf: Typeface, size: Float, bold: Boolean = false, spacing: Float = 0f) =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.typeface = tf
            this.textSize = size
            this.isFakeBoldText = bold
            this.letterSpacing = spacing
        }

    private fun strokePaint(color: Int, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        this.style = Paint.Style.STROKE
        this.strokeWidth = width
    }

    private fun fillPaint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        this.style = Paint.Style.FILL
    }

    private fun buildLayout(text: String, paint: TextPaint, width: Int, align: Layout.Alignment, mult: Float): StaticLayout =
        StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(1))
            .setAlignment(align)
            .setLineSpacing(0f, mult)
            .setIncludePad(false)
            .build()

    private fun drawLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawCenteredText(canvas: Canvas, text: String, centerX: Float, baselineY: Float, paint: Paint) {
        canvas.drawText(text, centerX - paint.measureText(text) / 2f, baselineY, paint)
    }

    private fun fitBitmapRect(srcW: Int, srcH: Int, centerX: Float, top: Float, boxSize: Float): RectF {
        if (srcW <= 0 || srcH <= 0) return RectF(centerX - boxSize / 2f, top, centerX + boxSize / 2f, top + boxSize)
        val ratio = min(boxSize / srcW.toFloat(), boxSize / srcH.toFloat())
        val dw = srcW * ratio
        val dh = srcH * ratio
        return RectF(centerX - dw / 2f, top + (boxSize - dh) / 2f, centerX + dw / 2f, top + (boxSize + dh) / 2f)
    }
}
