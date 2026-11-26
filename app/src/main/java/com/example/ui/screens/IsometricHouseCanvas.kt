package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.data.model.FurnitureColor
import com.example.data.model.HouseFurnitureEntity
import com.example.data.model.HouseIssueEntity
import com.example.data.model.HouseRoomEntity
import com.example.data.model.HouseRoomType
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

internal fun roomGridPosition(roomType: HouseRoomType): Pair<Int, Int> = when (roomType) {
    HouseRoomType.BEDROOM_1 -> 0 to 0
    HouseRoomType.BATHROOM -> 1 to 0
    HouseRoomType.BEDROOM_2 -> 2 to 0
    HouseRoomType.LOUNGE -> 0 to 1
    HouseRoomType.DINING -> 1 to 1
    HouseRoomType.STUDY -> 2 to 1
}

internal fun roomFromGrid(gx: Int, gy: Int): HouseRoomType? = when (gx to gy) {
    0 to 0 -> HouseRoomType.BEDROOM_1
    1 to 0 -> HouseRoomType.BATHROOM
    2 to 0 -> HouseRoomType.BEDROOM_2
    0 to 1 -> HouseRoomType.LOUNGE
    1 to 1 -> HouseRoomType.DINING
    2 to 1 -> HouseRoomType.STUDY
    else -> null
}

private data class IsoMetrics(
    val originX: Float,
    val originY: Float,
    val tileHalfW: Float,
    val tileHalfH: Float,
    val wallH: Float,
    val baseH: Float
) {
    fun project(u: Float, v: Float, z: Float = 0f): Offset {
        val x = originX + (u - v) * tileHalfW
        val y = originY + (u + v) * tileHalfH - z
        return Offset(x, y)
    }

    fun hitTestRoom(tap: Offset): HouseRoomType? {
        // Test floor plane first, then slightly lifted furniture plane
        for (zLift in listOf(0f, wallH * 0.25f)) {
            val adjY = tap.y + zLift
            val a = (tap.x - originX) / tileHalfW
            val b = (adjY - originY) / tileHalfH
            val u = (a + b) * 0.5f
            val v = (b - a) * 0.5f
            if (u in 0f..3f && v in 0f..2f) {
                val gx = u.toInt().coerceIn(0, 2)
                val gy = v.toInt().coerceIn(0, 1)
                return roomFromGrid(gx, gy)
            }
        }
        return null
    }
}

private fun computeIsoMetrics(w: Float, h: Float): IsoMetrics {
    val maxTileByW = (w * 0.90f) / 5.0f
    val maxTileByH = (h * 0.86f) / 4.45f
    val tileHalfW = minOf(maxTileByW, maxTileByH)
    val tileHalfH = tileHalfW * 0.52f
    val wallH = tileHalfW * 0.95f
    val baseH = tileHalfW * 0.28f
    val totalHeight = 5f * tileHalfH + wallH + baseH + tileHalfW * 0.40f
    val originX = w * 0.5f - 0.5f * tileHalfW
    val originY = (h - totalHeight) * 0.5f + wallH + tileHalfW * 0.30f
    return IsoMetrics(originX, originY, tileHalfW, tileHalfH, wallH, baseH)
}

@Composable
fun IsometricAnimeHouseCanvas(
    roomsById: Map<String, HouseRoomEntity>,
    furnitureByRoom: Map<String, List<HouseFurnitureEntity>>,
    issuesByRoom: Map<String, List<HouseIssueEntity>>,
    selectedRoom: HouseRoomType,
    renRoom: HouseRoomType,
    hasActiveIssues: Boolean,
    onSelectRoom: (HouseRoomType) -> Unit,
    modifier: Modifier = Modifier
) {
    val targetGrid = roomGridPosition(renRoom)
    val renU = remember { Animatable(targetGrid.first + 0.52f) }
    val renV = remember { Animatable(targetGrid.second + 0.52f) }

    LaunchedEffect(renRoom) {
        val (gx, gy) = roomGridPosition(renRoom)
        val spotOffset = when (renRoom) {
            HouseRoomType.LOUNGE -> 0.58f to 0.68f
            HouseRoomType.DINING -> 0.35f to 0.72f
            HouseRoomType.STUDY -> 0.36f to 0.66f
            HouseRoomType.BATHROOM -> 0.62f to 0.65f
            HouseRoomType.BEDROOM_1 -> 0.62f to 0.66f
            HouseRoomType.BEDROOM_2 -> 0.38f to 0.66f
        }
        coroutineScope {
            launch {
                renU.animateTo(
                    targetValue = gx + spotOffset.first,
                    animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
                )
            }
            launch {
                renV.animateTo(
                    targetValue = gy + spotOffset.second,
                    animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "house_life")
    val idlePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "idle_bob"
    )
    val lanternGlow by infinite.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lantern_glow"
    )

    val isWalking = renU.isRunning || renV.isRunning
    val currentOnSelectRoom by rememberUpdatedState(onSelectRoom)

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures { offset ->
                val metrics = computeIsoMetrics(size.width.toFloat(), size.height.toFloat())
                metrics.hitTestRoom(offset)?.let(currentOnSelectRoom)
            }
        }
    ) {
        val metrics = computeIsoMetrics(size.width, size.height)
        val ink = Color(0xFF212925)

        // 1. Soft Anime Garden Backdrop & Ground Shadow
        drawRect(color = Color(0xFFE7EFE8))
        drawIsoQuad(
            metrics = metrics,
            u0 = -0.18f, v0 = -0.18f, u1 = 3.22f, v1 = 2.22f, z = -metrics.baseH,
            fill = Color(0xFFCFDCD2)
        )

        // 2. Wooden Engawa Porch along front-left edge (Lounge & Dining)
        drawIsoBox(
            metrics = metrics,
            u0 = 0.05f, v0 = 2.0f, z0 = -metrics.baseH * 0.45f,
            u1 = 2.0f, v1 = 2.22f, z1 = 0.01f,
            topColor = Color(0xFFC59B6D),
            leftColor = Color(0xFF9C764D),
            rightColor = Color(0xFF83613D),
            ink = ink
        )

        // 3. Foundation Diorama Plinth (Full 3x2 house footprint)
        drawIsoFoundation(metrics = metrics, ink = ink)

        // 4. Exterior Back Walls (u=0 and v=0) + Japanese Kawara Roof Eaves
        drawOuterBackWallsAndRoof(
            metrics = metrics,
            roomsById = roomsById,
            ink = ink
        )

        // 5. Render Rooms + Interior Cutaway Partitions + 3D Furniture + Ren in Painter's Order (d = gx + gy)
        val renGridX = renU.value.toInt().coerceIn(0, 2)
        val renGridY = renV.value.toInt().coerceIn(0, 1)
        val roomsOrdered = listOf(
            0 to 0,
            1 to 0, 0 to 1,
            2 to 0, 1 to 1,
            2 to 1
        )

        roomsOrdered.forEach { (gx, gy) ->
            val roomType = roomFromGrid(gx, gy) ?: return@forEach
            val roomEntity = roomsById[roomType.name]
            val isRepaired = roomEntity?.isRepaired == true
            val hasIssue = issuesByRoom[roomType.name].orEmpty().isNotEmpty()
            val isSelected = selectedRoom == roomType
            val roomFurniture = furnitureByRoom[roomType.name].orEmpty()

            // Room Floor Diamond
            drawRoomFloor(
                metrics = metrics,
                gx = gx,
                gy = gy,
                roomType = roomType,
                isRepaired = isRepaired,
                isSelected = isSelected,
                hasIssue = hasIssue,
                ink = ink
            )

            // Interior Cutaway Walls along gx (if gx > 0) and gy (if gy > 0)
            drawInteriorCutawayPartitions(
                metrics = metrics,
                gx = gx,
                gy = gy,
                isRepaired = isRepaired,
                ink = ink
            )

            // 3D Isometric Furniture (or dusty repair state)
            drawRoomFurniture(
                metrics = metrics,
                gx = gx,
                gy = gy,
                roomType = roomType,
                isRepaired = isRepaired,
                furniture = roomFurniture,
                lanternGlow = lanternGlow,
                ink = ink
            )

            // Relapse Issue Alert Floating Marker inside the room
            if (hasIssue) {
                drawRelapseIssueMarker(
                    metrics = metrics,
                    gx = gx,
                    gy = gy,
                    bob = sin(idlePhase * 1.4f) * 3.dp.toPx(),
                    ink = ink
                )
            }

            // Draw Ren if currently in this room cell (layered cleanly in 3D!)
            if (renGridX == gx && renGridY == gy) {
                drawAnimeCharacterRen(
                    metrics = metrics,
                    u = renU.value,
                    v = renV.value,
                    idlePhase = idlePhase,
                    isWalking = isWalking,
                    isRoomBroken = !isRepaired,
                    hasAlert = hasActiveIssues,
                    ink = ink
                )
            }
        }
    }
}

private fun DrawScope.drawIsoQuad(
    metrics: IsoMetrics,
    u0: Float,
    v0: Float,
    u1: Float,
    v1: Float,
    z: Float = 0f,
    fill: Color,
    stroke: Color? = null,
    strokeWidthPx: Float = 1.2.dp.toPx()
) {
    val p0 = metrics.project(u0, v0, z)
    val p1 = metrics.project(u1, v0, z)
    val p2 = metrics.project(u1, v1, z)
    val p3 = metrics.project(u0, v1, z)
    val path = Path().apply {
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }
    drawPath(path, color = fill)
    if (stroke != null) {
        drawPath(path, color = stroke, style = Stroke(width = strokeWidthPx, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawIsoWallFace(
    p0: Offset,
    p1: Offset,
    height: Float,
    fill: Color,
    ink: Color,
    strokeWidthPx: Float = 1.1.dp.toPx()
) {
    val path = Path().apply {
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p1.x, p1.y - height)
        lineTo(p0.x, p0.y - height)
        close()
    }
    drawPath(path, color = fill)
    drawPath(path, color = ink, style = Stroke(width = strokeWidthPx, join = StrokeJoin.Round))
}

private fun DrawScope.drawIsoBox(
    metrics: IsoMetrics,
    u0: Float,
    v0: Float,
    z0: Float,
    u1: Float,
    v1: Float,
    z1: Float,
    topColor: Color,
    leftColor: Color,
    rightColor: Color,
    ink: Color,
    strokeWidthPx: Float = 1.0.dp.toPx()
) {
    val b01 = metrics.project(u0, v1, z0)
    val b11 = metrics.project(u1, v1, z0)
    val b10 = metrics.project(u1, v0, z0)

    val t00 = metrics.project(u0, v0, z1)
    val t10 = metrics.project(u1, v0, z1)
    val t11 = metrics.project(u1, v1, z1)
    val t01 = metrics.project(u0, v1, z1)

    // Front-left face (v = v1)
    val leftFace = Path().apply {
        moveTo(b01.x, b01.y)
        lineTo(b11.x, b11.y)
        lineTo(t11.x, t11.y)
        lineTo(t01.x, t01.y)
        close()
    }
    drawPath(leftFace, color = leftColor)
    drawPath(leftFace, color = ink, style = Stroke(width = strokeWidthPx, join = StrokeJoin.Round))

    // Front-right face (u = u1)
    val rightFace = Path().apply {
        moveTo(b11.x, b11.y)
        lineTo(b10.x, b10.y)
        lineTo(t10.x, t10.y)
        lineTo(t11.x, t11.y)
        close()
    }
    drawPath(rightFace, color = rightColor)
    drawPath(rightFace, color = ink, style = Stroke(width = strokeWidthPx, join = StrokeJoin.Round))

    // Top face (z = z1)
    val topFace = Path().apply {
        moveTo(t00.x, t00.y)
        lineTo(t10.x, t10.y)
        lineTo(t11.x, t11.y)
        lineTo(t01.x, t01.y)
        close()
    }
    drawPath(topFace, color = topColor)
    drawPath(topFace, color = ink, style = Stroke(width = strokeWidthPx, join = StrokeJoin.Round))
}

private fun DrawScope.drawIsoFoundation(metrics: IsoMetrics, ink: Color) {
    val fl0 = metrics.project(0f, 2f, -metrics.baseH)
    val fl1 = metrics.project(3f, 2f, -metrics.baseH)
    drawIsoWallFace(fl0, fl1, metrics.baseH, fill = Color(0xFF8E867B), ink = ink)

    val fr0 = metrics.project(3f, 2f, -metrics.baseH)
    val fr1 = metrics.project(3f, 0f, -metrics.baseH)
    drawIsoWallFace(fr0, fr1, metrics.baseH, fill = Color(0xFF6F685E), ink = ink)
}

private fun DrawScope.drawOuterBackWallsAndRoof(
    metrics: IsoMetrics,
    roomsById: Map<String, HouseRoomEntity>,
    ink: Color
) {
    val wallH = metrics.wallH

    // Back-left wall (u = 0): Bedroom 1 (v=0..1) and Lounge (v=1..2)
    listOf(
        0 to HouseRoomType.BEDROOM_1,
        1 to HouseRoomType.LOUNGE
    ).forEach { (gy, roomType) ->
        val repaired = roomsById[roomType.name]?.isRepaired == true
        val p0 = metrics.project(0f, gy.toFloat(), 0f)
        val p1 = metrics.project(0f, (gy + 1).toFloat(), 0f)
        drawIsoWallFace(
            p0 = p0,
            p1 = p1,
            height = wallH,
            fill = if (repaired) Color(0xFFF3EBDD) else Color(0xFF8C867F),
            ink = ink
        )
        drawShojiWindowOnUWall(
            metrics = metrics,
            u = 0f,
            vCenter = gy + 0.5f,
            repaired = repaired,
            ink = ink
        )
    }

    // Back-right wall (v = 0): Bedroom 1 (u=0..1), Bathroom (u=1..2), Bedroom 2 (u=2..3)
    listOf(
        0 to HouseRoomType.BEDROOM_1,
        1 to HouseRoomType.BATHROOM,
        2 to HouseRoomType.BEDROOM_2
    ).forEach { (gx, roomType) ->
        val repaired = roomsById[roomType.name]?.isRepaired == true
        val p0 = metrics.project(gx.toFloat(), 0f, 0f)
        val p1 = metrics.project((gx + 1).toFloat(), 0f, 0f)
        drawIsoWallFace(
            p0 = p0,
            p1 = p1,
            height = wallH,
            fill = if (repaired) Color(0xFFEBE2D1) else Color(0xFF7B756F),
            ink = ink
        )
        drawShojiWindowOnVWall(
            metrics = metrics,
            uCenter = gx + 0.5f,
            v = 0f,
            repaired = repaired,
            ink = ink
        )
    }

    // Japanese Kawara Roof Beam & Eave Trim atop back walls
    val roofH = wallH * 0.24f
    val r00 = metrics.project(-0.08f, -0.08f, wallH)
    val r02 = metrics.project(-0.08f, 2.04f, wallH)
    val r30 = metrics.project(3.04f, -0.08f, wallH)

    // Left roof fascia
    drawIsoWallFace(r00, r02, roofH, fill = Color(0xFF394E48), ink = ink)
    // Back roof fascia
    drawIsoWallFace(r00, r30, roofH, fill = Color(0xFF2D3E39), ink = ink)
}

private fun DrawScope.drawShojiWindowOnUWall(
    metrics: IsoMetrics,
    u: Float,
    vCenter: Float,
    repaired: Boolean,
    ink: Color
) {
    val w0 = metrics.project(u, vCenter - 0.24f, metrics.wallH * 0.30f)
    val w1 = metrics.project(u, vCenter + 0.24f, metrics.wallH * 0.30f)
    val winH = metrics.wallH * 0.44f
    drawIsoWallFace(
        p0 = w0,
        p1 = w1,
        height = winH,
        fill = if (repaired) Color(0xFFCDEAF7) else Color(0xFF565B5D),
        ink = ink
    )
    if (!repaired) {
        // Boarded plank
        drawLine(
            color = Color(0xFF7C5E42),
            start = Offset(w0.x, w0.y - winH * 0.3f),
            end = Offset(w1.x, w1.y - winH * 0.7f),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawShojiWindowOnVWall(
    metrics: IsoMetrics,
    uCenter: Float,
    v: Float,
    repaired: Boolean,
    ink: Color
) {
    val w0 = metrics.project(uCenter - 0.24f, v, metrics.wallH * 0.30f)
    val w1 = metrics.project(uCenter + 0.24f, v, metrics.wallH * 0.30f)
    val winH = metrics.wallH * 0.44f
    drawIsoWallFace(
        p0 = w0,
        p1 = w1,
        height = winH,
        fill = if (repaired) Color(0xFFD7EFFA) else Color(0xFF4F5456),
        ink = ink
    )
    if (!repaired) {
        drawLine(
            color = Color(0xFF7C5E42),
            start = Offset(w0.x, w0.y - winH * 0.65f),
            end = Offset(w1.x, w1.y - winH * 0.35f),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawRoomFloor(
    metrics: IsoMetrics,
    gx: Int,
    gy: Int,
    roomType: HouseRoomType,
    isRepaired: Boolean,
    isSelected: Boolean,
    hasIssue: Boolean,
    ink: Color
) {
    val u0 = gx.toFloat()
    val v0 = gy.toFloat()
    val u1 = u0 + 1f
    val v1 = v0 + 1f

    val floorFill = when {
        !isRepaired -> Color(0xFF756F67)
        roomType == HouseRoomType.BATHROOM -> Color(0xFFD6E4E1)
        roomType == HouseRoomType.LOUNGE || roomType == HouseRoomType.BEDROOM_1 -> Color(0xFFD9C99B)
        else -> Color(0xFFDDBB8A)
    }

    drawIsoQuad(
        metrics = metrics,
        u0 = u0,
        v0 = v0,
        u1 = u1,
        v1 = v1,
        fill = floorFill,
        stroke = ink.copy(alpha = 0.65f),
        strokeWidthPx = 1.dp.toPx()
    )

    if (!isRepaired) {
        // Floorboards crack lines
        val c0 = metrics.project(u0 + 0.22f, v0 + 0.25f)
        val c1 = metrics.project(u0 + 0.48f, v0 + 0.42f)
        val c2 = metrics.project(u0 + 0.40f, v0 + 0.72f)
        drawLine(ink.copy(alpha = 0.5f), c0, c1, strokeWidth = 1.3.dp.toPx())
        drawLine(ink.copy(alpha = 0.5f), c1, c2, strokeWidth = 1.3.dp.toPx())
    } else {
        // Tatami / Wood grain line accent
        val g0 = metrics.project(u0 + 0.5f, v0)
        val g1 = metrics.project(u0 + 0.5f, v1)
        drawLine(ink.copy(alpha = 0.16f), g0, g1, strokeWidth = 0.9.dp.toPx())

        // Soft sunlit patch
        drawIsoQuad(
            metrics = metrics,
            u0 = u0 + 0.12f,
            v0 = v0 + 0.14f,
            u1 = u0 + 0.55f,
            v1 = v0 + 0.55f,
            fill = Color(0xFFFFF7D6).copy(alpha = 0.24f)
        )
    }

    if (hasIssue) {
        drawIsoQuad(
            metrics = metrics,
            u0 = u0 + 0.03f,
            v0 = v0 + 0.03f,
            u1 = u1 - 0.03f,
            v1 = v1 - 0.03f,
            fill = Color(0xFFC44D34).copy(alpha = 0.18f),
            stroke = Color(0xFFC44D34),
            strokeWidthPx = 1.8.dp.toPx()
        )
    }

    if (isSelected) {
        drawIsoQuad(
            metrics = metrics,
            u0 = u0 + 0.02f,
            v0 = v0 + 0.02f,
            u1 = u1 - 0.02f,
            v1 = v1 - 0.02f,
            fill = Color(0xFF1E7A5C).copy(alpha = 0.10f),
            stroke = Color(0xFF1E7A5C),
            strokeWidthPx = 2.4.dp.toPx()
        )
    }
}

private fun DrawScope.drawInteriorCutawayPartitions(
    metrics: IsoMetrics,
    gx: Int,
    gy: Int,
    isRepaired: Boolean,
    ink: Color
) {
    val cutH = metrics.wallH * 0.42f
    val wallColor = if (isRepaired) Color(0xFFF2EADF) else Color(0xFF837D75)

    // Left partition of this room (at u = gx), split to leave an open doorway
    if (gx > 0) {
        val u = gx.toFloat()
        drawIsoWallFace(
            metrics.project(u, gy.toFloat()),
            metrics.project(u, gy + 0.30f),
            cutH,
            wallColor,
            ink
        )
        drawIsoWallFace(
            metrics.project(u, gy + 0.72f),
            metrics.project(u, gy + 1.0f),
            cutH,
            wallColor,
            ink
        )
    }

    // Back partition of this room (at v = gy), split to leave an open doorway
    if (gy > 0) {
        val v = gy.toFloat()
        drawIsoWallFace(
            metrics.project(gx.toFloat(), v),
            metrics.project(gx + 0.32f, v),
            cutH,
            wallColor.copy(alpha = 0.96f),
            ink
        )
        drawIsoWallFace(
            metrics.project(gx + 0.72f, v),
            metrics.project(gx + 1.0f, v),
            cutH,
            wallColor.copy(alpha = 0.96f),
            ink
        )
    }
}

private fun furnitureColors(item: HouseFurnitureEntity?): Pair<Color, Color> {
    val fc = FurnitureColor.entries.firstOrNull { it.name == item?.colorKey } ?: FurnitureColor.MATCHA
    return Color(fc.primaryHex) to Color(fc.shadowHex)
}

private fun DrawScope.drawRoomFurniture(
    metrics: IsoMetrics,
    gx: Int,
    gy: Int,
    roomType: HouseRoomType,
    isRepaired: Boolean,
    furniture: List<HouseFurnitureEntity>,
    lanternGlow: Float,
    ink: Color
) {
    val u0 = gx.toFloat()
    val v0 = gy.toFloat()

    if (!isRepaired) {
        // Dusty wooden crate waiting for room restoration
        drawIsoBox(
            metrics = metrics,
            u0 = u0 + 0.25f, v0 = v0 + 0.25f, z0 = 0f,
            u1 = u0 + 0.52f, v1 = v0 + 0.52f, z1 = metrics.wallH * 0.22f,
            topColor = Color(0xFF9F8466),
            leftColor = Color(0xFF836B50),
            rightColor = Color(0xFF6B563F),
            ink = ink
        )
        return
    }

    val primary = furniture.firstOrNull { it.slotKey == "PRIMARY" }
    val secondary = furniture.firstOrNull { it.slotKey == "SECONDARY" }
    val accent = furniture.firstOrNull { it.slotKey == "ACCENT" }

    when (roomType) {
        HouseRoomType.LOUNGE -> {
            if (secondary?.isOwned == true) {
                val (c, s) = furnitureColors(secondary)
                drawIsoQuad(metrics, u0 + 0.24f, v0 + 0.32f, u0 + 0.80f, v0 + 0.84f, fill = c, stroke = s)
            }
            if (primary?.isOwned == true) {
                val (c, s) = furnitureColors(primary)
                // Low anime sofa base + backrest
                drawIsoBox(metrics, u0 + 0.16f, v0 + 0.22f, 0f, u0 + 0.44f, v0 + 0.78f, metrics.wallH * 0.20f, c, s, s, ink)
                drawIsoBox(metrics, u0 + 0.16f, v0 + 0.22f, metrics.wallH * 0.20f, u0 + 0.26f, v0 + 0.78f, metrics.wallH * 0.38f, c, s, s, ink)
            }
            if (accent?.isOwned == true) {
                val (c, _) = furnitureColors(accent)
                drawIsoLamp(metrics, u0 + 0.80f, v0 + 0.22f, c, lanternGlow, ink)
            }
        }
        HouseRoomType.DINING -> {
            if (secondary?.isOwned == true) {
                val (c, s) = furnitureColors(secondary)
                // Two dining stools/chairs
                drawIsoBox(metrics, u0 + 0.22f, v0 + 0.38f, 0f, u0 + 0.34f, v0 + 0.56f, metrics.wallH * 0.18f, c, s, s, ink)
                drawIsoBox(metrics, u0 + 0.68f, v0 + 0.38f, 0f, u0 + 0.80f, v0 + 0.56f, metrics.wallH * 0.18f, c, s, s, ink)
            }
            if (primary?.isOwned == true) {
                val (c, s) = furnitureColors(primary)
                // Timber table top & base
                drawIsoBox(metrics, u0 + 0.38f, v0 + 0.28f, metrics.wallH * 0.16f, u0 + 0.66f, v0 + 0.68f, metrics.wallH * 0.26f, c, s, s, ink)
                drawIsoBox(metrics, u0 + 0.46f, v0 + 0.42f, 0f, u0 + 0.58f, v0 + 0.54f, metrics.wallH * 0.16f, s, s, s, ink)
            }
            if (accent?.isOwned == true) {
                val (c, _) = furnitureColors(accent)
                drawIsoLamp(metrics, u0 + 0.82f, v0 + 0.80f, c, lanternGlow, ink)
            }
        }
        HouseRoomType.STUDY -> {
            if (secondary?.isOwned == true) {
                val (c, s) = furnitureColors(secondary)
                // Tall bookcase against back divider
                drawIsoBox(metrics, u0 + 0.14f, v0 + 0.12f, 0f, u0 + 0.58f, v0 + 0.28f, metrics.wallH * 0.52f, c, s, s, ink)
            }
            if (primary?.isOwned == true) {
                val (c, s) = furnitureColors(primary)
                // Writing desk
                drawIsoBox(metrics, u0 + 0.46f, v0 + 0.34f, 0f, u0 + 0.84f, v0 + 0.62f, metrics.wallH * 0.26f, c, s, s, ink)
            }
            if (accent?.isOwned == true) {
                val (c, _) = furnitureColors(accent)
                drawIsoLamp(metrics, u0 + 0.76f, v0 + 0.42f, c, lanternGlow, ink, baseZ = metrics.wallH * 0.26f)
            }
        }
        HouseRoomType.BATHROOM -> {
            if (accent?.isOwned == true) {
                val (c, s) = furnitureColors(accent)
                drawIsoQuad(metrics, u0 + 0.22f, v0 + 0.52f, u0 + 0.56f, v0 + 0.82f, fill = c, stroke = s)
            }
            if (primary?.isOwned == true) {
                val (c, s) = furnitureColors(primary)
                // Hinoki soaking tub + water surface
                drawIsoBox(metrics, u0 + 0.20f, v0 + 0.14f, 0f, u0 + 0.78f, v0 + 0.46f, metrics.wallH * 0.26f, c, s, s, ink)
                drawIsoQuad(metrics, u0 + 0.26f, v0 + 0.19f, u0 + 0.72f, v0 + 0.41f, z = metrics.wallH * 0.265f, fill = Color(0xFF77C9E6))
            }
            if (secondary?.isOwned == true) {
                val (c, s) = furnitureColors(secondary)
                // Vanity cabinet
                drawIsoBox(metrics, u0 + 0.14f, v0 + 0.58f, 0f, u0 + 0.34f, v0 + 0.84f, metrics.wallH * 0.28f, c, s, s, ink)
            }
        }
        HouseRoomType.BEDROOM_1 -> {
            if (secondary?.isOwned == true) {
                val (c, s) = furnitureColors(secondary)
                // Tansu dresser
                drawIsoBox(metrics, u0 + 0.64f, v0 + 0.14f, 0f, u0 + 0.88f, v0 + 0.34f, metrics.wallH * 0.34f, c, s, s, ink)
            }
            if (primary?.isOwned == true) {
                val (c, s) = furnitureColors(primary)
                // Platform futon + pillow
                drawIsoBox(metrics, u0 + 0.16f, v0 + 0.22f, 0f, u0 + 0.56f, v0 + 0.74f, metrics.wallH * 0.18f, c, s, s, ink)
                drawIsoBox(metrics, u0 + 0.20f, v0 + 0.24f, metrics.wallH * 0.18f, u0 + 0.50f, v0 + 0.38f, metrics.wallH * 0.25f, Color(0xFFFDFBF6), Color(0xFFDCD6C9), Color(0xFFCBC4B6), ink)
            }
            if (accent?.isOwned == true) {
                val (c, _) = furnitureColors(accent)
                drawIsoLamp(metrics, u0 + 0.80f, v0 + 0.22f, c, lanternGlow, ink, baseZ = metrics.wallH * 0.34f)
            }
        }
        HouseRoomType.BEDROOM_2 -> {
            if (secondary?.isOwned == true) {
                val (c, s) = furnitureColors(secondary)
                // Side table
                drawIsoBox(metrics, u0 + 0.16f, v0 + 0.22f, 0f, u0 + 0.36f, v0 + 0.42f, metrics.wallH * 0.22f, c, s, s, ink)
            }
            if (primary?.isOwned == true) {
                val (c, s) = furnitureColors(primary)
                // Guest daybed
                drawIsoBox(metrics, u0 + 0.44f, v0 + 0.20f, 0f, u0 + 0.86f, v0 + 0.66f, metrics.wallH * 0.20f, c, s, s, ink)
            }
            if (accent?.isOwned == true) {
                val (c, s) = furnitureColors(accent)
                // Floor zabuton cushion
                drawIsoBox(metrics, u0 + 0.56f, v0 + 0.72f, 0f, u0 + 0.80f, v0 + 0.90f, metrics.wallH * 0.08f, c, s, s, ink)
            }
        }
    }
}

private fun DrawScope.drawIsoLamp(
    metrics: IsoMetrics,
    u: Float,
    v: Float,
    color: Color,
    glowAlpha: Float,
    ink: Color,
    baseZ: Float = 0f
) {
    val base = metrics.project(u, v, baseZ)
    val top = metrics.project(u, v, baseZ + metrics.wallH * 0.36f)
    drawLine(ink, base, top, strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
    drawCircle(
        color = color.copy(alpha = 0.26f * glowAlpha),
        radius = 12.dp.toPx(),
        center = top
    )
    drawCircle(
        color = color,
        radius = 5.5.dp.toPx(),
        center = top
    )
    drawCircle(
        color = ink,
        radius = 5.5.dp.toPx(),
        center = top,
        style = Stroke(width = 1.1.dp.toPx())
    )
}

private fun DrawScope.drawRelapseIssueMarker(
    metrics: IsoMetrics,
    gx: Int,
    gy: Int,
    bob: Float,
    ink: Color
) {
    val center = metrics.project(gx + 0.50f, gy + 0.50f, metrics.wallH * 0.56f) + Offset(0f, bob)
    drawCircle(color = Color(0xFFC44D34), radius = 10.dp.toPx(), center = center)
    drawCircle(color = ink, radius = 10.dp.toPx(), center = center, style = Stroke(1.3.dp.toPx()))
    drawLine(
        color = Color.White,
        start = Offset(center.x, center.y - 4.5.dp.toPx()),
        end = Offset(center.x, center.y + 1.5.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawCircle(color = Color.White, radius = 1.2.dp.toPx(), center = Offset(center.x, center.y + 4.5.dp.toPx()))
}

private fun DrawScope.drawAnimeCharacterRen(
    metrics: IsoMetrics,
    u: Float,
    v: Float,
    idlePhase: Float,
    isWalking: Boolean,
    isRoomBroken: Boolean,
    hasAlert: Boolean,
    ink: Color
) {
    val bob = if (isWalking) {
        abs(sin(idlePhase * 3.5f)) * 4.dp.toPx()
    } else {
        sin(idlePhase) * 1.6.dp.toPx()
    }
    val foot = metrics.project(u, v, 0f)
    val scale = (metrics.tileHalfW / 44.dp.toPx()).coerceIn(0.75f, 1.35f)
    val p = { d: Float -> d.dp.toPx() * scale }

    // Ground Shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.22f),
        topLeft = Offset(foot.x - p(9f), foot.y - p(4f)),
        size = Size(p(18f), p(8f))
    )

    val charFoot = Offset(foot.x, foot.y - bob)

    // Legs (dark cropped trousers)
    val stride = if (isWalking) sin(idlePhase * 3.5f) * p(2.5f) else 0f
    drawLine(ink, Offset(charFoot.x - p(3f), charFoot.y - p(9f)), Offset(charFoot.x - p(3f) - stride, charFoot.y), strokeWidth = p(2.8f), cap = StrokeCap.Round)
    drawLine(ink, Offset(charFoot.x + p(3f), charFoot.y - p(9f)), Offset(charFoot.x + p(3f) + stride, charFoot.y), strokeWidth = p(2.8f), cap = StrokeCap.Round)

    // Anime Haori / Sage Jacket Body
    val bodyTop = charFoot.y - p(21f)
    val bodyPath = Path().apply {
        moveTo(charFoot.x - p(7f), charFoot.y - p(7f))
        lineTo(charFoot.x - p(5.5f), bodyTop)
        lineTo(charFoot.x + p(5.5f), bodyTop)
        lineTo(charFoot.x + p(7f), charFoot.y - p(7f))
        close()
    }
    drawPath(bodyPath, color = Color(0xFF1E7A5C))
    drawPath(bodyPath, color = ink, style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round))

    // White inner collar V
    drawLine(Color.White, Offset(charFoot.x, bodyTop + p(5f)), Offset(charFoot.x - p(2.5f), bodyTop), strokeWidth = p(1.4f))
    drawLine(Color.White, Offset(charFoot.x, bodyTop + p(5f)), Offset(charFoot.x + p(2.5f), bodyTop), strokeWidth = p(1.4f))

    // Head (Chibi anime proportions)
    val headCenter = Offset(charFoot.x, bodyTop - p(7.5f))
    val headR = p(8.2f)
    drawCircle(color = Color(0xFFFADBC6), radius = headR, center = headCenter)
    drawCircle(color = ink, radius = headR, center = headCenter, style = Stroke(1.2.dp.toPx()))

    // Tousled Dark Navy-Charcoal Anime Hair
    val hairPath = Path().apply {
        moveTo(headCenter.x - headR * 1.02f, headCenter.y - p(1f))
        cubicTo(
            headCenter.x - headR * 0.9f, headCenter.y - headR * 1.35f,
            headCenter.x + headR * 0.9f, headCenter.y - headR * 1.35f,
            headCenter.x + headR * 1.02f, headCenter.y - p(0.5f)
        )
        // Anime spiky bangs
        lineTo(headCenter.x + p(3.5f), headCenter.y - p(2.5f))
        lineTo(headCenter.x + p(1f), headCenter.y - p(0.5f))
        lineTo(headCenter.x - p(2f), headCenter.y - p(3f))
        lineTo(headCenter.x - p(5f), headCenter.y - p(0.8f))
        close()
    }
    drawPath(hairPath, color = Color(0xFF28323B))
    drawPath(hairPath, color = ink, style = Stroke(1.1.dp.toPx(), join = StrokeJoin.Round))

    // Anime Eyes + Rosy Cheek Blush
    drawCircle(color = ink, radius = p(1.2f), center = Offset(headCenter.x - p(3f), headCenter.y + p(1.2f)))
    drawCircle(color = ink, radius = p(1.2f), center = Offset(headCenter.x + p(3f), headCenter.y + p(1.2f)))
    drawCircle(color = Color(0xFFE38B7B).copy(alpha = 0.6f), radius = p(1.4f), center = Offset(headCenter.x - p(4.8f), headCenter.y + p(2.8f)))
    drawCircle(color = Color(0xFFE38B7B).copy(alpha = 0.6f), radius = p(1.4f), center = Offset(headCenter.x + p(4.8f), headCenter.y + p(2.8f)))

    // Mood Sparkle / Dusting Broom cue
    if (hasAlert) {
        val alertCenter = Offset(headCenter.x + p(10f), headCenter.y - p(9f))
        drawCircle(color = Color(0xFFE5A93B), radius = p(4f), center = alertCenter)
        drawCircle(color = ink, radius = p(4f), center = alertCenter, style = Stroke(1.dp.toPx()))
    } else if (isRoomBroken) {
        // Tiny broom handle in Ren's hand while tidying broken room
        drawLine(
            color = Color(0xFF8C6B4A),
            start = Offset(charFoot.x + p(6f), charFoot.y - p(15f)),
            end = Offset(charFoot.x + p(11f), charFoot.y - p(2f)),
            strokeWidth = p(1.6f),
            cap = StrokeCap.Round
        )
    }
}
