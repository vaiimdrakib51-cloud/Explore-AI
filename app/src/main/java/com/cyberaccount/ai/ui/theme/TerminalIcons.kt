package com.cyberaccount.ai.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object TerminalIcons {

    val Home: ImageVector by lazy { buildIcon("IconHome") {
        moveTo(3f, 11f); lineTo(12f, 3f); lineTo(21f, 11f)
        moveTo(6f, 9f); lineTo(6f, 20f); lineTo(18f, 20f); lineTo(18f, 9f)
        moveTo(10f, 20f); lineTo(10f, 14f); lineTo(14f, 14f); lineTo(14f, 20f)
    } }

    val Website: ImageVector by lazy { buildIcon("IconWebsite") {
        moveTo(3f, 4f); lineTo(21f, 4f); lineTo(21f, 20f); lineTo(3f, 20f); close()
        moveTo(3f, 9f); lineTo(21f, 9f)
        moveTo(9f, 9f); lineTo(9f, 20f)
        moveTo(13f, 13f); lineTo(18f, 13f)
        moveTo(13f, 16.5f); lineTo(17f, 16.5f)
    } }

    val Automation: ImageVector by lazy { buildIcon("IconAutomation") {
        moveTo(3f, 4f); lineTo(21f, 4f); lineTo(21f, 20f); lineTo(3f, 20f); close()
        moveTo(7f, 9f); lineTo(11f, 12f); lineTo(7f, 15f)
        moveTo(13f, 15f); lineTo(17.5f, 15f)
    } }

    val History: ImageVector by lazy { buildIcon("IconHistory") {
        moveTo(4f, 3.5f); lineTo(20f, 3.5f); lineTo(20f, 20.5f); lineTo(4f, 20.5f); close()
        moveTo(7.5f, 8f); lineTo(16.5f, 8f)
        moveTo(7.5f, 12f); lineTo(16.5f, 12f)
        moveTo(7.5f, 16f); lineTo(13f, 16f)
    } }

    val Settings: ImageVector by lazy { buildIcon("IconSettings") {
        moveTo(4f, 6f); lineTo(20f, 6f)
        moveTo(4f, 12f); lineTo(20f, 12f)
        moveTo(4f, 18f); lineTo(20f, 18f)
        moveTo(8f, 4f); lineTo(8f, 8f)
        moveTo(15f, 10f); lineTo(15f, 14f)
        moveTo(10f, 16f); lineTo(10f, 20f)
    } }

    val AndroidDevice: ImageVector by lazy { buildIcon("IconAndroidDevice") {
        moveTo(7f, 3f); lineTo(17f, 3f); lineTo(17f, 21f); lineTo(7f, 21f); close()
        moveTo(7f, 6.5f); lineTo(17f, 6.5f)
        moveTo(7f, 17f); lineTo(17f, 17f)
        moveTo(11f, 19f); lineTo(13f, 19f)
    } }

    val VerifyShield: ImageVector by lazy { buildIcon("IconVerifyShield") {
        moveTo(12f, 3f); lineTo(20f, 6f); lineTo(20f, 13f)
        lineTo(12f, 21f); lineTo(4f, 13f); lineTo(4f, 6f); close()
        moveTo(8.5f, 12f); lineTo(11f, 14.5f); lineTo(15.5f, 9.5f)
    } }

    val BackArrow: ImageVector by lazy { buildIcon("IconBackArrow") {
        moveTo(19f, 12f); lineTo(5f, 12f)
        moveTo(11f, 6f); lineTo(5f, 12f); lineTo(11f, 18f)
    } }

    private inline fun buildIcon(
        name: String,
        crossinline commands: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Square,
            strokeLineJoin = StrokeJoin.Miter
        ) {
            commands()
        }
    }.build()
}
