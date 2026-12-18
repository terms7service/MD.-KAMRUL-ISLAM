package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CoverLayer
import com.example.data.CoverPageState
import com.example.ui.theme.LibreBaskervilleFamily
import com.example.ui.theme.PaperBorderGray
import com.example.ui.theme.PaperInk
import com.example.ui.theme.PaperLabelGray
import com.example.ui.theme.PaperRuleGray
import com.example.ui.theme.PaperSubInk
import com.example.ui.theme.PaperTint
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.PlusJakartaSansFamily

@Composable
internal fun CoverWatermarkLayer(
    state: CoverPageState,
    logoImageBitmap: ImageBitmap?,
    accentColor: Color,
    scale: Float,
    pt: @Composable (Float) -> TextUnit
) {
    if (!state.hasLayer(CoverLayer.WATERMARK)) return
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (logoImageBitmap != null) {
            Image(
                bitmap = logoImageBitmap,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size((240f * scale).dp)
                    .alpha(0.06f)
            )
        } else {
            Text(
                text = state.universityName.ifBlank { "UNIVERSITY" },
                fontFamily = LibreBaskervilleFamily,
                fontWeight = FontWeight.Bold,
                fontSize = pt(34f),
                letterSpacing = pt(4f),
                color = accentColor.copy(alpha = 0.06f),
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { rotationZ = -32f }
            )
        }
    }
}

@Composable
internal fun ModernSidebarSheet(
    state: CoverPageState,
    logoImageBitmap: ImageBitmap?,
    accentColor: Color,
    accentTint: Color,
    scale: Float,
    pt: @Composable (Float) -> TextUnit
) {
    val showBorder = state.hasLayer(CoverLayer.OUTER_BORDER)
    Box(modifier = Modifier.fillMaxSize()) {
        CoverWatermarkLayer(state, logoImageBitmap, accentColor, scale, pt)

        Row(modifier = Modifier.fillMaxSize()) {
            // Left Vertical Accent Bar
            if (showBorder) {
                Column(
                    modifier = Modifier
                        .width((46f * scale).dp)
                        .fillMaxHeight()
                        .background(accentColor),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = (28f * scale).dp)
                            .width((2f * scale).dp)
                            .height((110f * scale).dp)
                            .background(Color.White.copy(alpha = 0.45f))
                    )
                }
            }

            // Main Left-Aligned Editorial Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(
                        horizontal = (34f * scale).dp,
                        vertical = (40f * scale).dp
                    ),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.universityName,
                            fontFamily = LibreBaskervilleFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(21f),
                            lineHeight = pt(25f),
                            letterSpacing = pt(0.8f),
                            color = accentColor
                        )
                        Spacer(modifier = Modifier.height((5f * scale).dp))
                        Text(
                            text = state.headerDepartment,
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = pt(8.8f),
                            lineHeight = pt(12.5f),
                            letterSpacing = pt(0.5f),
                            color = PaperSubInk
                        )
                    }
                    if (state.hasLayer(CoverLayer.LOGO) && logoImageBitmap != null) {
                        Spacer(modifier = Modifier.width((12f * scale).dp))
                        Image(
                            bitmap = logoImageBitmap,
                            contentDescription = stringResource(R.string.cd_university_logo),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size((72f * scale).dp)
                        )
                    }
                }

                // Badge & Title Block
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (state.hasLayer(CoverLayer.BADGE)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape((3f * scale).dp))
                                .background(accentColor)
                                .padding(horizontal = (12f * scale).dp, vertical = (5f * scale).dp)
                        ) {
                            Text(
                                text = state.docTypeHeading.ifBlank { "COVER PAGE" },
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = pt(10.2f),
                                letterSpacing = pt(0.8f),
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height((14f * scale).dp))
                    }

                    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                        if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) {
                            Box(
                                modifier = Modifier
                                    .width((4.5f * scale).dp)
                                    .fillMaxHeight()
                                    .background(accentColor)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) accentTint.copy(alpha = 0.35f)
                                    else Color.Transparent
                                )
                                .padding(
                                    horizontal = if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) (14f * scale).dp else 0.dp,
                                    vertical = (10f * scale).dp
                                )
                        ) {
                            Text(
                                text = state.title,
                                fontFamily = LibreBaskervilleFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = pt(16.5f),
                                lineHeight = pt(23f),
                                color = PaperInk
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height((18f * scale).dp))

                    Text(
                        text = stringResource(R.string.cover_course_label),
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(8f),
                        letterSpacing = pt(0.9f),
                        color = PaperLabelGray
                    )
                    Spacer(modifier = Modifier.height((3f * scale).dp))
                    Text(
                        text = state.combinedCourseLine(),
                        fontFamily = LibreBaskervilleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(12.5f),
                        lineHeight = pt(17f),
                        color = PaperInk
                    )
                }

                // Batch/Semester & Submitted Table
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy((16f * scale).dp)
                ) {
                    if (state.hasLayer(CoverLayer.BATCH_SEMESTER)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy((12f * scale).dp)
                        ) {
                            MetaMiniCard(
                                label = stringResource(R.string.label_batch),
                                value = state.batch,
                                accentColor = accentColor,
                                scale = scale,
                                pt = pt,
                                modifier = Modifier.weight(1f)
                            )
                            MetaMiniCard(
                                label = stringResource(R.string.label_semester),
                                value = state.semester,
                                accentColor = accentColor,
                                scale = scale,
                                pt = pt,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (state.hasLayer(CoverLayer.SUBMISSION_TABLE)) {
                        SubmissionBox(
                            state = state,
                            accentColor = accentColor,
                            scale = scale,
                            pt = pt,
                            roundedDp = 6f,
                            borderColor = PaperRuleGray
                        )
                    }

                    if (state.hasLayer(CoverLayer.DATE)) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(thickness = (1f * scale).dp, color = accentColor.copy(alpha = 0.35f))
                            Spacer(modifier = Modifier.height((10f * scale).dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.label_date),
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = pt(8.2f),
                                    letterSpacing = pt(0.9f),
                                    color = accentColor
                                )
                                Text(
                                    text = state.submissionDate,
                                    fontFamily = LibreBaskervilleFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = pt(11.5f),
                                    color = PaperInk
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
internal fun MinimalAcademicSheet(
    state: CoverPageState,
    logoImageBitmap: ImageBitmap?,
    accentColor: Color,
    scale: Float,
    pt: @Composable (Float) -> TextUnit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        CoverWatermarkLayer(state, logoImageBitmap, accentColor, scale, pt)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = (52f * scale).dp, vertical = (42f * scale).dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.hasLayer(CoverLayer.OUTER_BORDER)) {
                HorizontalDivider(thickness = (3f * scale).dp, color = accentColor)
            } else {
                Spacer(modifier = Modifier.height((3f * scale).dp))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (state.hasLayer(CoverLayer.LOGO) && logoImageBitmap != null) {
                    Image(
                        bitmap = logoImageBitmap,
                        contentDescription = stringResource(R.string.cd_university_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size((72f * scale).dp)
                            .padding(bottom = (10f * scale).dp)
                    )
                }
                Text(
                    text = state.universityName,
                    fontFamily = LibreBaskervilleFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = pt(22f),
                    lineHeight = pt(26f),
                    letterSpacing = pt(2.2f),
                    color = PaperInk,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height((6f * scale).dp))
                Text(
                    text = state.headerDepartment,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = pt(8.8f),
                    lineHeight = pt(12.5f),
                    letterSpacing = pt(0.9f),
                    color = accentColor,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.hasLayer(CoverLayer.BADGE)) {
                    Box(
                        modifier = Modifier
                            .border((1.1f * scale).dp, accentColor, CircleShape)
                            .padding(horizontal = (18f * scale).dp, vertical = (5f * scale).dp)
                    ) {
                        Text(
                            text = state.docTypeHeading.ifBlank { "COVER PAGE" },
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(9.8f),
                            letterSpacing = pt(1.2f),
                            color = accentColor,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height((18f * scale).dp))
                }

                Text(
                    text = state.title,
                    fontFamily = LibreBaskervilleFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = pt(17f),
                    lineHeight = pt(23.5f),
                    color = PaperInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) {
                                Modifier
                                    .border(
                                        width = (0.8f * scale).dp,
                                        color = PaperRuleGray,
                                        shape = RoundedCornerShape((4f * scale).dp)
                                    )
                                    .padding(horizontal = (16f * scale).dp, vertical = (12f * scale).dp)
                            } else Modifier
                        )
                )

                Spacer(modifier = Modifier.height((16f * scale).dp))
                HorizontalDivider(
                    thickness = (1.5f * scale).dp,
                    color = accentColor,
                    modifier = Modifier.width((64f * scale).dp)
                )
                Spacer(modifier = Modifier.height((14f * scale).dp))

                Text(
                    text = stringResource(R.string.cover_course_label),
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = pt(7.8f),
                    letterSpacing = pt(1.1f),
                    color = PaperLabelGray
                )
                Spacer(modifier = Modifier.height((4f * scale).dp))
                Text(
                    text = state.combinedCourseLine(),
                    fontFamily = LibreBaskervilleFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = pt(12.2f),
                    lineHeight = pt(16.5f),
                    color = PaperInk,
                    textAlign = TextAlign.Center
                )
            }

            if (state.hasLayer(CoverLayer.BATCH_SEMESTER)) {
                Row(
                    modifier = Modifier.fillMaxWidth(0.76f),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.label_batch),
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(7.6f),
                            letterSpacing = pt(1f),
                            color = PaperLabelGray
                        )
                        Spacer(modifier = Modifier.height((2f * scale).dp))
                        Text(
                            text = state.batch,
                            fontFamily = LibreBaskervilleFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(11.5f),
                            color = PaperInk
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.label_semester),
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(7.6f),
                            letterSpacing = pt(1f),
                            color = PaperLabelGray
                        )
                        Spacer(modifier = Modifier.height((2f * scale).dp))
                        Text(
                            text = state.semester,
                            fontFamily = LibreBaskervilleFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(11.5f),
                            color = PaperInk
                        )
                    }
                }
            }

            if (state.hasLayer(CoverLayer.SUBMISSION_TABLE)) {
                SubmissionBox(
                    state = state,
                    accentColor = accentColor,
                    scale = scale,
                    pt = pt,
                    showOuterBorder = false,
                    borderColor = PaperRuleGray
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (state.hasLayer(CoverLayer.DATE)) {
                    Text(
                        text = stringResource(R.string.label_date),
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(7.8f),
                        letterSpacing = pt(1.1f),
                        color = PaperLabelGray
                    )
                    Spacer(modifier = Modifier.height((2f * scale).dp))
                    Text(
                        text = state.submissionDate,
                        fontFamily = LibreBaskervilleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(11.2f),
                        color = PaperInk
                    )
                    Spacer(modifier = Modifier.height((12f * scale).dp))
                }
                if (state.hasLayer(CoverLayer.OUTER_BORDER)) {
                    HorizontalDivider(thickness = (3f * scale).dp, color = accentColor)
                }
            }
        }
    }
}

@Composable
internal fun RoyalBannerSheet(
    state: CoverPageState,
    logoImageBitmap: ImageBitmap?,
    accentColor: Color,
    accentTint: Color,
    scale: Float,
    pt: @Composable (Float) -> TextUnit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        CoverWatermarkLayer(state, logoImageBitmap, accentColor, scale, pt)

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Banner + Overlapping Logo
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((196f * scale).dp)
                        .background(if (state.hasLayer(CoverLayer.OUTER_BORDER)) accentColor else PaperWhite)
                        .padding(
                            top = (34f * scale).dp,
                            start = (28f * scale).dp,
                            end = (28f * scale).dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val headerInk = if (state.hasLayer(CoverLayer.OUTER_BORDER)) Color.White else accentColor
                    val deptInk = if (state.hasLayer(CoverLayer.OUTER_BORDER)) Color.White.copy(alpha = 0.88f) else PaperSubInk
                    Text(
                        text = state.universityName,
                        fontFamily = LibreBaskervilleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(23f),
                        lineHeight = pt(27f),
                        letterSpacing = pt(1.3f),
                        color = headerInk,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height((6f * scale).dp))
                    Text(
                        text = state.headerDepartment,
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = pt(9.2f),
                        lineHeight = pt(13f),
                        letterSpacing = pt(0.6f),
                        color = deptInk,
                        textAlign = TextAlign.Center
                    )
                }

                if (state.hasLayer(CoverLayer.LOGO) && logoImageBitmap != null) {
                    Surface(
                        shape = CircleShape,
                        color = PaperWhite,
                        border = BorderStroke((2.2f * scale).dp, accentColor),
                        shadowElevation = (4f * scale).dp,
                        modifier = Modifier
                            .padding(top = (150f * scale).dp)
                            .size((88f * scale).dp)
                    ) {
                        Image(
                            bitmap = logoImageBitmap,
                            contentDescription = stringResource(R.string.cd_university_logo),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.padding((10f * scale).dp)
                        )
                    }
                }
            }

            // Middle Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = (40f * scale).dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy((16f * scale).dp)
            ) {
                if (state.hasLayer(CoverLayer.BADGE)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape((4f * scale).dp))
                            .background(accentColor)
                            .padding(horizontal = (18f * scale).dp, vertical = (6f * scale).dp)
                    ) {
                        Text(
                            text = state.docTypeHeading.ifBlank { "COVER PAGE" },
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(10.5f),
                            letterSpacing = pt(1f),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape((8f * scale).dp))
                        .background(
                            if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) accentTint.copy(alpha = 0.42f)
                            else Color.Transparent
                        )
                        .border(
                            width = if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) (1f * scale).dp else 0.dp,
                            color = if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) accentColor.copy(alpha = 0.35f) else Color.Transparent,
                            shape = RoundedCornerShape((8f * scale).dp)
                        )
                        .padding(horizontal = (16f * scale).dp, vertical = (14f * scale).dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.title,
                        fontFamily = LibreBaskervilleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(15.8f),
                        lineHeight = pt(22f),
                        color = PaperInk,
                        textAlign = TextAlign.Center
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.cover_course_label),
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(8f),
                        letterSpacing = pt(1f),
                        color = PaperLabelGray
                    )
                    Spacer(modifier = Modifier.height((3f * scale).dp))
                    Text(
                        text = state.combinedCourseLine(),
                        fontFamily = LibreBaskervilleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(12.8f),
                        lineHeight = pt(17f),
                        color = PaperInk,
                        textAlign = TextAlign.Center
                    )
                }

                if (state.hasLayer(CoverLayer.BATCH_SEMESTER)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(0.86f),
                        horizontalArrangement = Arrangement.spacedBy((12f * scale).dp)
                    ) {
                        MetaMiniCard(
                            label = stringResource(R.string.label_batch),
                            value = state.batch,
                            accentColor = accentColor,
                            scale = scale,
                            pt = pt,
                            modifier = Modifier.weight(1f)
                        )
                        MetaMiniCard(
                            label = stringResource(R.string.label_semester),
                            value = state.semester,
                            accentColor = accentColor,
                            scale = scale,
                            pt = pt,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (state.hasLayer(CoverLayer.SUBMISSION_TABLE)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy((12f * scale).dp)
                    ) {
                        PersonInfoCard(
                            heading = stringResource(R.string.cover_submitted_by),
                            name = state.studentName,
                            line1Label = stringResource(R.string.cover_id_label),
                            line1Value = state.studentId,
                            line2Label = stringResource(R.string.cover_dept_label),
                            line2Value = state.studentDept,
                            accentColor = accentColor,
                            scale = scale,
                            pt = pt,
                            modifier = Modifier.weight(1f)
                        )
                        PersonInfoCard(
                            heading = stringResource(R.string.cover_submitted_to),
                            name = state.teacherName,
                            line1Label = null,
                            line1Value = state.teacherDesignation,
                            line2Label = null,
                            line2Value = state.teacherDepartment,
                            accentColor = accentColor,
                            scale = scale,
                            pt = pt,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Bottom Footer Strip
            if (state.hasLayer(CoverLayer.DATE)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(accentTint.copy(alpha = 0.5f))
                        .padding(vertical = (16f * scale).dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.label_date),
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(8f),
                            letterSpacing = pt(1.1f),
                            color = accentColor
                        )
                        Spacer(modifier = Modifier.height((2f * scale).dp))
                        Text(
                            text = state.submissionDate,
                            fontFamily = LibreBaskervilleFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(12f),
                            color = PaperInk
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height((20f * scale).dp))
            }
        }
    }
}

@Composable
internal fun GeometricCardSheet(
    state: CoverPageState,
    logoImageBitmap: ImageBitmap?,
    accentColor: Color,
    accentTint: Color,
    scale: Float,
    pt: @Composable (Float) -> TextUnit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Corner geometric wedges
        if (state.hasLayer(CoverLayer.OUTER_BORDER)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawPath(
                    Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w * 0.28f, 0f)
                        lineTo(0f, h * 0.14f)
                        close()
                    },
                    color = accentColor
                )
                drawPath(
                    Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w * 0.34f, 0f)
                        lineTo(0f, h * 0.17f)
                        close()
                    },
                    color = accentColor.copy(alpha = 0.16f)
                )
                drawPath(
                    Path().apply {
                        moveTo(w, h)
                        lineTo(w * 0.72f, h)
                        lineTo(w, h * 0.86f)
                        close()
                    },
                    color = accentColor
                )
                drawPath(
                    Path().apply {
                        moveTo(w, h)
                        lineTo(w * 0.66f, h)
                        lineTo(w, h * 0.83f)
                        close()
                    },
                    color = accentColor.copy(alpha = 0.16f)
                )
            }
        }

        CoverWatermarkLayer(state, logoImageBitmap, accentColor, scale, pt)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding((32f * scale).dp)
                .then(
                    if (state.hasLayer(CoverLayer.OUTER_BORDER)) {
                        Modifier.border(
                            width = (1.3f * scale).dp,
                            color = accentColor.copy(alpha = 0.55f),
                            shape = RoundedCornerShape((10f * scale).dp)
                        )
                    } else Modifier
                )
                .padding(horizontal = (24f * scale).dp, vertical = (22f * scale).dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (state.hasLayer(CoverLayer.LOGO) && logoImageBitmap != null) {
                        Image(
                            bitmap = logoImageBitmap,
                            contentDescription = stringResource(R.string.cd_university_logo),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size((78f * scale).dp)
                                .padding(bottom = (6f * scale).dp)
                        )
                    }
                    Text(
                        text = state.universityName,
                        fontFamily = LibreBaskervilleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(23f),
                        lineHeight = pt(27f),
                        letterSpacing = pt(1.2f),
                        color = accentColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height((4f * scale).dp))
                    Text(
                        text = state.headerDepartment,
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(9.2f),
                        lineHeight = pt(13f),
                        letterSpacing = pt(0.55f),
                        color = PaperSubInk,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.hasLayer(CoverLayer.BADGE)) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(accentColor)
                                .padding(horizontal = (20f * scale).dp, vertical = (6f * scale).dp)
                        ) {
                            Text(
                                text = state.docTypeHeading.ifBlank { "COVER PAGE" },
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = pt(10.2f),
                                letterSpacing = pt(0.9f),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height((14f * scale).dp))
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape((10f * scale).dp),
                        color = if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) accentTint.copy(alpha = 0.35f) else Color.Transparent,
                        border = if (state.hasLayer(CoverLayer.TITLE_HIGHLIGHT)) BorderStroke((1f * scale).dp, accentColor.copy(alpha = 0.25f)) else null
                    ) {
                        Text(
                            text = state.title,
                            fontFamily = LibreBaskervilleFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(16f),
                            lineHeight = pt(22f),
                            color = PaperInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = (16f * scale).dp, vertical = (14f * scale).dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy((12f * scale).dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.combinedCourseLine(),
                        fontFamily = LibreBaskervilleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(12.8f),
                        lineHeight = pt(17f),
                        color = PaperInk,
                        textAlign = TextAlign.Center
                    )

                    if (state.hasLayer(CoverLayer.BATCH_SEMESTER)) {
                        Row(horizontalArrangement = Arrangement.spacedBy((10f * scale).dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .border((1f * scale).dp, accentColor.copy(alpha = 0.45f), CircleShape)
                                    .padding(horizontal = (14f * scale).dp, vertical = (5f * scale).dp)
                            ) {
                                Text(
                                    text = "Batch: ${state.batch}",
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = pt(9.5f),
                                    color = PaperInk
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .border((1f * scale).dp, accentColor.copy(alpha = 0.45f), CircleShape)
                                    .padding(horizontal = (14f * scale).dp, vertical = (5f * scale).dp)
                            ) {
                                Text(
                                    text = state.semester,
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = pt(9.5f),
                                    color = PaperInk
                                )
                            }
                        }
                    }
                }

                if (state.hasLayer(CoverLayer.SUBMISSION_TABLE)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape((10f * scale).dp),
                        color = PaperTint,
                        border = BorderStroke((1f * scale).dp, PaperRuleGray)
                    ) {
                        SubmissionBox(
                            state = state,
                            accentColor = accentColor,
                            scale = scale,
                            pt = pt,
                            showOuterBorder = false,
                            backgroundColor = Color.Transparent
                        )
                    }
                }

                if (state.hasLayer(CoverLayer.DATE)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.label_date),
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(7.8f),
                            letterSpacing = pt(1f),
                            color = accentColor
                        )
                        Spacer(modifier = Modifier.height((2f * scale).dp))
                        Text(
                            text = state.submissionDate,
                            fontFamily = LibreBaskervilleFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = pt(11.5f),
                            color = PaperInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaMiniCard(
    label: String,
    value: String,
    accentColor: Color,
    scale: Float,
    pt: @Composable (Float) -> TextUnit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape((5f * scale).dp),
        color = PaperWhite,
        border = BorderStroke((0.9f * scale).dp, PaperRuleGray)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = (10f * scale).dp, vertical = (7f * scale).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = pt(7.4f),
                letterSpacing = pt(0.8f),
                color = accentColor
            )
            Spacer(modifier = Modifier.height((2f * scale).dp))
            Text(
                text = value,
                fontFamily = LibreBaskervilleFamily,
                fontWeight = FontWeight.Bold,
                fontSize = pt(11f),
                color = PaperInk,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PersonInfoCard(
    heading: String,
    name: String,
    line1Label: String?,
    line1Value: String,
    line2Label: String?,
    line2Value: String,
    accentColor: Color,
    scale: Float,
    pt: @Composable (Float) -> TextUnit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape((6f * scale).dp),
        color = PaperWhite,
        border = BorderStroke((1f * scale).dp, PaperRuleGray)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = (10f * scale).dp, vertical = (9f * scale).dp)
        ) {
            Text(
                text = heading,
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = pt(8.2f),
                letterSpacing = pt(0.75f),
                color = accentColor
            )
            Spacer(modifier = Modifier.height((3f * scale).dp))
            HorizontalDivider(thickness = (0.8f * scale).dp, color = accentColor.copy(alpha = 0.25f))
            Spacer(modifier = Modifier.height((5f * scale).dp))
            Text(
                text = name,
                fontFamily = LibreBaskervilleFamily,
                fontWeight = FontWeight.Bold,
                fontSize = pt(11.4f),
                lineHeight = pt(14.5f),
                color = PaperInk
            )
            Spacer(modifier = Modifier.height((3.5f * scale).dp))
            Text(
                text = if (line1Label != null) "$line1Label $line1Value" else line1Value,
                fontFamily = LibreBaskervilleFamily,
                fontSize = pt(9.2f),
                lineHeight = pt(12.5f),
                color = PaperSubInk
            )
            Spacer(modifier = Modifier.height((2f * scale).dp))
            Text(
                text = if (line2Label != null) "$line2Label $line2Value" else line2Value,
                fontFamily = LibreBaskervilleFamily,
                fontSize = pt(9.2f),
                lineHeight = pt(12.5f),
                color = PaperSubInk
            )
        }
    }
}

@Composable
internal fun SubmissionBox(
    state: CoverPageState,
    accentColor: Color,
    scale: Float,
    pt: @Composable (Float) -> TextUnit,
    roundedDp: Float = 3f,
    showOuterBorder: Boolean = true,
    borderColor: Color = PaperBorderGray,
    backgroundColor: Color = PaperWhite
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape((roundedDp * scale).dp),
        color = backgroundColor,
        border = if (showOuterBorder) BorderStroke((1.2f * scale).dp, borderColor) else null
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = (12f * scale).dp, vertical = (10f * scale).dp)
            ) {
                Text(
                    text = stringResource(R.string.cover_submitted_by),
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = pt(8.6f),
                    letterSpacing = pt(0.8f),
                    color = accentColor
                )
                Spacer(modifier = Modifier.height((4f * scale).dp))
                HorizontalDivider(thickness = (0.8f * scale).dp, color = PaperRuleGray)
                Spacer(modifier = Modifier.height((6f * scale).dp))
                Text(
                    text = state.studentName,
                    fontFamily = LibreBaskervilleFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = pt(11.8f),
                    lineHeight = pt(15f),
                    color = PaperInk
                )
                Spacer(modifier = Modifier.height((4f * scale).dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.cover_id_label),
                        fontFamily = LibreBaskervilleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(9.5f),
                        lineHeight = pt(13f),
                        color = PaperSubInk,
                        modifier = Modifier.width((32f * scale).dp)
                    )
                    Text(
                        text = state.studentId,
                        fontFamily = LibreBaskervilleFamily,
                        fontSize = pt(9.5f),
                        lineHeight = pt(13f),
                        color = PaperInk
                    )
                }
                Spacer(modifier = Modifier.height((2.5f * scale).dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.cover_dept_label),
                        fontFamily = LibreBaskervilleFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = pt(9.5f),
                        lineHeight = pt(13f),
                        color = PaperSubInk,
                        modifier = Modifier.width((32f * scale).dp)
                    )
                    Text(
                        text = state.studentDept,
                        fontFamily = LibreBaskervilleFamily,
                        fontSize = pt(9.5f),
                        lineHeight = pt(13f),
                        color = PaperInk
                    )
                }
            }

            VerticalDivider(
                thickness = (0.85f * scale).dp,
                color = borderColor,
                modifier = Modifier.fillMaxHeight()
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = (12f * scale).dp, vertical = (10f * scale).dp)
            ) {
                Text(
                    text = stringResource(R.string.cover_submitted_to),
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = pt(8.6f),
                    letterSpacing = pt(0.8f),
                    color = accentColor
                )
                Spacer(modifier = Modifier.height((4f * scale).dp))
                HorizontalDivider(thickness = (0.8f * scale).dp, color = PaperRuleGray)
                Spacer(modifier = Modifier.height((6f * scale).dp))
                Text(
                    text = state.teacherName,
                    fontFamily = LibreBaskervilleFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = pt(11.8f),
                    lineHeight = pt(15f),
                    color = PaperInk
                )
                Spacer(modifier = Modifier.height((4f * scale).dp))
                Text(
                    text = state.teacherDesignation,
                    fontFamily = LibreBaskervilleFamily,
                    fontSize = pt(9.5f),
                    lineHeight = pt(13f),
                    color = PaperSubInk
                )
                Spacer(modifier = Modifier.height((2f * scale).dp))
                Text(
                    text = state.teacherDepartment,
                    fontFamily = LibreBaskervilleFamily,
                    fontSize = pt(9.5f),
                    lineHeight = pt(13f),
                    color = PaperSubInk
                )
            }
        }
    }
}
