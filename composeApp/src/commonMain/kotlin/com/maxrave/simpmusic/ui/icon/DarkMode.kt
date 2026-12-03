package com.maxrave.simpmusic.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * The crescent moon — Material's `brightness_2` — for Blackout, the one control on the Now Playing
 * page that means "this page goes dark". It is NOT [MusicOff]: that glyph reads as the sound being
 * switched off, which is the one thing Blackout leaves alone.
 */
@Suppress("CheckReturnValue")
val SimpIcons.DarkMode: ImageVector
  get() {
    if (_DarkMode != null) {
      return _DarkMode!!
    }
    _DarkMode =
      ImageVector.Builder(
          name = "DarkMode",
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
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(10f, 2f)
            curveTo(8.18f, 2f, 6.47f, 2.5f, 5f, 3.35f)
            curveTo(7.99f, 5.08f, 10f, 8.3f, 10f, 12f)
            reflectiveCurveTo(7.99f, 18.92f, 5f, 20.65f)
            curveTo(6.47f, 21.5f, 8.18f, 22f, 10f, 22f)
            curveTo(15.52f, 22f, 20f, 17.52f, 20f, 12f)
            reflectiveCurveTo(15.52f, 2f, 10f, 2f)
            close()
          }
        }
        .buildSimpIcon()
    return _DarkMode!!
  }

private var _DarkMode: ImageVector? = null
