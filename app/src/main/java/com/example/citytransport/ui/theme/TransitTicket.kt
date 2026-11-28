package com.example.citytransport.ui.theme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

public val transit_ticket: ImageVector
    get() {
        if (_transit_ticket != null) {
            return _transit_ticket!!
        }
        _transit_ticket =
            ImageVector.Builder(
                name = "transit_ticket",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.NonZero,
                    ) {
                        moveTo(9f, 17f)
                        horizontalLineToRelative(6f)
                        verticalLineTo(16f)
                        lineTo(14f, 15.5f)
                        quadToRelative(0.83f, 0f, 1.41f, -0.59f)
                        reflectiveQuadTo(16f, 13.5f)
                        verticalLineTo(9f)
                        quadTo(16f, 7.93f, 15.08f, 7.46f)
                        reflectiveQuadTo(12f, 7f)
                        quadTo(9.93f, 7f, 8.96f, 7.47f)
                        reflectiveQuadTo(8f, 9f)
                        verticalLineToRelative(4.5f)
                        quadToRelative(0f, 0.82f, 0.59f, 1.41f)
                        reflectiveQuadTo(10f, 15.5f)
                        lineTo(9f, 16f)
                        verticalLineToRelative(1f)
                        close()
                        moveTo(9.71f, 14.29f)
                        quadTo(9.5f, 14.08f, 9.5f, 13.75f)
                        reflectiveQuadTo(9.71f, 13.21f)
                        reflectiveQuadTo(10.25f, 13f)
                        reflectiveQuadToRelative(0.54f, 0.21f)
                        quadTo(11f, 13.43f, 11f, 13.75f)
                        reflectiveQuadToRelative(-0.21f, 0.54f)
                        reflectiveQuadTo(10.25f, 14.5f)
                        quadToRelative(-0.32f, 0f, -0.54f, -0.21f)
                        close()
                        moveToRelative(3.5f, 0f)
                        quadTo(13f, 14.08f, 13f, 13.75f)
                        reflectiveQuadToRelative(0.21f, -0.54f)
                        reflectiveQuadTo(13.75f, 13f)
                        reflectiveQuadToRelative(0.54f, 0.21f)
                        quadToRelative(0.21f, 0.21f, 0.21f, 0.54f)
                        reflectiveQuadToRelative(-0.21f, 0.54f)
                        reflectiveQuadTo(13.75f, 14.5f)
                        reflectiveQuadTo(13.21f, 14.29f)
                        close()
                        moveTo(9.5f, 12f)
                        verticalLineTo(9f)
                        horizontalLineToRelative(5f)
                        verticalLineToRelative(3f)
                        horizontalLineToRelative(-5f)
                        close()
                        moveTo(4f, 20f)
                        quadTo(3.18f, 20f, 2.59f, 19.41f)
                        reflectiveQuadTo(2f, 18f)
                        verticalLineTo(14.63f)
                        quadTo(2f, 14.35f, 2.18f, 14.15f)
                        reflectiveQuadTo(2.63f, 13.9f)
                        quadToRelative(0.6f, -0.2f, 0.99f, -0.72f)
                        reflectiveQuadTo(4f, 12f)
                        reflectiveQuadTo(3.61f, 10.83f)
                        reflectiveQuadTo(2.63f, 10.1f)
                        quadTo(2.35f, 10.05f, 2.18f, 9.85f)
                        reflectiveQuadTo(2f, 9.38f)
                        verticalLineTo(6f)
                        quadTo(2f, 5.18f, 2.59f, 4.59f)
                        reflectiveQuadTo(4f, 4f)
                        horizontalLineTo(20f)
                        quadToRelative(0.83f, 0f, 1.41f, 0.59f)
                        quadTo(22f, 5.18f, 22f, 6f)
                        verticalLineTo(9.38f)
                        quadToRelative(0f, 0.27f, -0.17f, 0.47f)
                        reflectiveQuadTo(21.38f, 10.1f)
                        quadToRelative(-0.6f, 0.2f, -0.99f, 0.72f)
                        reflectiveQuadTo(20f, 12f)
                        reflectiveQuadToRelative(0.39f, 1.17f)
                        reflectiveQuadToRelative(0.99f, 0.72f)
                        quadToRelative(0.28f, 0.05f, 0.45f, 0.25f)
                        reflectiveQuadTo(22f, 14.63f)
                        verticalLineTo(18f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(20f, 20f)
                        horizontalLineTo(4f)
                        close()
                        moveTo(4f, 18f)
                        horizontalLineTo(20f)
                        verticalLineTo(15.45f)
                        quadTo(19.08f, 14.9f, 18.54f, 13.99f)
                        quadTo(18f, 13.08f, 18f, 12f)
                        reflectiveQuadToRelative(0.54f, -1.99f)
                        reflectiveQuadTo(20f, 8.55f)
                        verticalLineTo(6f)
                        horizontalLineTo(4f)
                        verticalLineTo(8.55f)
                        quadTo(4.93f, 9.1f, 5.46f, 10.01f)
                        reflectiveQuadTo(6f, 12f)
                        reflectiveQuadTo(5.46f, 13.99f)
                        reflectiveQuadTo(4f, 15.45f)
                        verticalLineTo(18f)
                        close()
                        moveToRelative(8f, -6f)
                        close()
                    }
                }
                .build()
        return _transit_ticket!!
    }

private var _transit_ticket: ImageVector? = null