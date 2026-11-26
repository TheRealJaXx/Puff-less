package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.analytics.DashboardSnapshot
import com.example.data.model.FurnitureColor
import com.example.data.model.HouseFurnitureEntity
import com.example.data.model.HouseIssueEntity
import com.example.data.model.HouseRoomEntity
import com.example.data.model.HouseRoomType
import com.example.ui.components.HairlineCard
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.ThinTrackBar
import com.example.ui.theme.LocalPuffLessColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HouseScreen(
    snapshot: DashboardSnapshot,
    onRepairRoom: (HouseRoomType) -> Unit,
    onBuyOrRecolorFurniture: (String, String, FurnitureColor) -> Unit,
    onFixIssueWithCredits: (Long) -> Unit,
    onFixIssueWithAd: (Long) -> Unit,
    onOpenBreatheWithCompanion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalPuffLessColors.current
    var selectedRoomType by remember { mutableStateOf(HouseRoomType.LOUNGE) }
    var renRoomType by remember { mutableStateOf(HouseRoomType.LOUNGE) }
    var activeAdIssue by remember { mutableStateOf<HouseIssueEntity?>(null) }

    val roomsById = snapshot.houseRooms.associateBy { it.roomId }
    val furnitureByRoom = snapshot.houseFurniture.groupBy { it.roomId }
    val issuesByRoom = snapshot.activeHouseIssues.groupBy { it.roomId }

    // Ren lives in the house: walks to tapped rooms, and wanders among restored/issue rooms
    LaunchedEffect(selectedRoomType) {
        renRoomType = selectedRoomType
    }

    LaunchedEffect(snapshot.activeHouseIssues, snapshot.houseRooms) {
        while (true) {
            delay(7_000L)
            val issueRoom = snapshot.activeHouseIssues.firstOrNull()?.let { issue ->
                HouseRoomType.entries.firstOrNull { it.name == issue.roomId }
            }
            if (issueRoom != null) {
                renRoomType = issueRoom
            } else {
                val candidates = HouseRoomType.entries.filter {
                    roomsById[it.name]?.isRepaired == true
                }.ifEmpty { HouseRoomType.entries }
                val nextIndex = (candidates.indexOf(renRoomType) + 1) % candidates.size
                renRoomType = candidates[nextIndex]
            }
        }
    }

    activeAdIssue?.let { issue ->
        RewardedAdRepairDialog(
            issue = issue,
            onDismiss = { activeAdIssue = null },
            onClaimFreeFix = {
                onFixIssueWithAd(issue.id)
                activeAdIssue = null
            }
        )
    }

    val selectedRoomEntity = roomsById[selectedRoomType.name]
        ?: HouseRoomEntity(selectedRoomType.name, isRepaired = false, selectedRoomType.repairCostCredits)
    val selectedFurniture = furnitureByRoom[selectedRoomType.name].orEmpty()
    val selectedIssues = issuesByRoom[selectedRoomType.name].orEmpty()

    val renIsInBrokenRoom = roomsById[renRoomType.name]?.isRepaired != true
    val renStatusLine = when {
        snapshot.activeHouseIssues.isNotEmpty() ->
            "Ren spotted a mishap in ${renRoomType.displayName}—let's patch it up!"
        renIsInBrokenRoom ->
            "Ren is sweeping the ${renRoomType.displayName}. Restore it with credits to furnish it!"
        renRoomType == HouseRoomType.LOUNGE -> "Ren is relaxing on the tatami in the Lounge."
        renRoomType == HouseRoomType.DINING -> "Ren is brewing roasted green tea in the Dining Room."
        renRoomType == HouseRoomType.STUDY -> "Ren is reading quietly in the Study."
        renRoomType == HouseRoomType.BATHROOM -> "Ren is checking the warm cedar Bathroom."
        renRoomType == HouseRoomType.BEDROOM_1 -> "Ren is airing out the shoji screens in Bedroom 1."
        else -> "Ren is tidying up Bedroom 2."
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial Masthead
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SectionEyebrow(
                        text = "ANIME SANCTUARY · 2B 1BA",
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Your House",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.deepBanner
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        SectionEyebrow(text = "CREDITS", color = Color(0xFF93ADA3))
                        Text(
                            text = "${snapshot.availableCredits} CR",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFE5A93B)
                        )
                    }
                }
            }
        }

        // Unified 2.5D Isometric House Diorama with Ren living inside
        item {
            HairlineCard {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(276.dp)
                    ) {
                        IsometricAnimeHouseCanvas(
                            roomsById = roomsById,
                            furnitureByRoom = furnitureByRoom,
                            issuesByRoom = issuesByRoom,
                            selectedRoom = selectedRoomType,
                            renRoom = renRoomType,
                            hasActiveIssues = snapshot.activeHouseIssues.isNotEmpty(),
                            onSelectRoom = { room ->
                                selectedRoomType = room
                                renRoomType = room
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("isometric_house_canvas")
                        )

                        // Floating corner status pill
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, ext.hairline),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "TAP A ROOM IN THE HOUSE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = ext.deepBanner.copy(alpha = 0.90f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "${snapshot.repairedRoomCount}/6 RESTORED",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF45D1A1),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = ext.hairline)

                    // Live Resident Strip (Ren + Breathe Together CTA)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_anime_companion),
                            contentDescription = "Anime house resident Ren",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            contentScale = ContentScale.Crop
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            SectionEyebrow(
                                text = "RESIDENT · REN IN ${renRoomType.displayName.uppercase()}",
                                color = if (snapshot.activeHouseIssues.isNotEmpty()) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                            Text(
                                text = renStatusLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenBreatheWithCompanion,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("breathe_with_character_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Air,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Breathe", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Relapse Damage / Repair Banner
        if (snapshot.activeHouseIssues.isNotEmpty()) {
            item {
                HairlineCard(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = "House damage alert",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            SectionEyebrow(
                                text = "RELAPSE REPAIRS NEEDED (${snapshot.activeHouseIssues.size})",
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }

                        snapshot.activeHouseIssues.forEachIndexed { idx, issue ->
                            if (idx > 0) HorizontalDivider(color = ext.hairline)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = issue.title,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = issue.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onFixIssueWithCredits(issue.id) },
                                        enabled = snapshot.availableCredits >= issue.fixCostCredits,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("fix_issue_credits_${issue.id}")
                                    ) {
                                        Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Fix · ${issue.fixCostCredits} CR")
                                    }

                                    OutlinedButton(
                                        onClick = { activeAdIssue = issue },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("fix_issue_ad_${issue.id}")
                                    ) {
                                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Watch Ad · Free")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Accessible Room Selector Pills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionEyebrow(text = "SELECT ROOM TO RESTORE OR STYLE")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HouseRoomType.entries.forEach { roomType ->
                        val roomEntity = roomsById[roomType.name]
                        val isRepaired = roomEntity?.isRepaired == true
                        val hasIssue = issuesByRoom[roomType.name].orEmpty().isNotEmpty()
                        val isSelected = selectedRoomType == roomType

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                hasIssue -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    hasIssue -> MaterialTheme.colorScheme.tertiary
                                    else -> ext.hairline
                                }
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedRoomType = roomType
                                    renRoomType = roomType
                                }
                                .testTag("room_tile_${roomType.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isSelected -> Color.White
                                                hasIssue -> MaterialTheme.colorScheme.tertiary
                                                isRepaired -> ext.vitality
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                            }
                                        )
                                )
                                Text(
                                    text = roomType.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Selected Room Inspector & 5-Color Furniture Customizer
        item {
            HairlineCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SectionEyebrow(
                                text = if (selectedRoomEntity.isRepaired) "RESTORED ROOM" else "BROKEN DOWN ROOM",
                                color = if (selectedRoomEntity.isRepaired) ext.vitality else MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = selectedRoomType.displayName,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = selectedRoomType.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (selectedIssues.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "${selectedIssues.size} Issue",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SectionEyebrow(text = "FURNITURE")
                            Text(
                                text = "${selectedFurniture.count { it.isOwned }}/${selectedFurniture.size} Placed",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        VerticalDivider(
                            color = ext.hairline,
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = 12.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            SectionEyebrow(text = "ROOM STATUS")
                            Text(
                                text = if (selectedRoomEntity.isRepaired) "Livable & Bright" else "Needs Repair",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selectedRoomEntity.isRepaired) ext.vitality else MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

                    if (!selectedRoomEntity.isRepaired) {
                        Button(
                            onClick = { onRepairRoom(selectedRoomType) },
                            enabled = snapshot.availableCredits >= selectedRoomEntity.repairCostCredits,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("repair_room_button")
                        ) {
                            Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (snapshot.availableCredits >= selectedRoomEntity.repairCostCredits) {
                                    "Restore ${selectedRoomType.displayName} (${selectedRoomEntity.repairCostCredits} CR)"
                                } else {
                                    "Need ${selectedRoomEntity.repairCostCredits} CR to Restore"
                                }
                            )
                        }
                    } else {
                        HorizontalDivider(color = ext.hairline)
                        SectionEyebrow(text = "FURNITURE & COLOR VARIANTS")
                        selectedFurniture.forEachIndexed { idx, item ->
                            if (idx > 0) HorizontalDivider(color = ext.hairline)
                            FurnitureColorRow(
                                item = item,
                                availableCredits = snapshot.availableCredits,
                                onSelectColor = { color ->
                                    onBuyOrRecolorFurniture(item.id, item.itemName, color)
                                }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun FurnitureColorRow(
    item: HouseFurnitureEntity,
    availableCredits: Int,
    onSelectColor: (FurnitureColor) -> Unit
) {
    val activeColor = FurnitureColor.entries.firstOrNull { it.name == item.colorKey } ?: FurnitureColor.MATCHA

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.itemName, style = MaterialTheme.typography.titleSmall)
                SectionEyebrow(
                    text = if (item.isOwned) "OWNED · ${activeColor.displayName}" else "BUY & PLACE · ${item.costCredits} CR",
                    color = if (item.isOwned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!item.isOwned) {
                OutlinedButton(
                    onClick = { onSelectColor(activeColor) },
                    enabled = availableCredits >= item.costCredits,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("buy_furniture_${item.id.lowercase()}")
                ) {
                    Text("Buy · ${item.costCredits} CR")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FurnitureColor.entries.forEach { colorOption ->
                val isSelected = item.colorKey == colorOption.name && item.isOwned
                val enabled = item.isOwned || availableCredits >= item.costCredits
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(enabled = enabled) {
                            onSelectColor(colorOption)
                        }
                        .testTag("color_swatch_${item.id.lowercase()}_${colorOption.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(colorOption.primaryHex).copy(alpha = if (enabled) 1f else 0.35f))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Black.copy(alpha = 0.15f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "${colorOption.displayName} active",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardedAdRepairDialog(
    issue: HouseIssueEntity,
    onDismiss: () -> Unit,
    onClaimFreeFix: () -> Unit
) {
    var secondsLeft by remember { mutableIntStateOf(15) }
    val progress = (15 - secondsLeft) / 15f

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1_000L)
            secondsLeft--
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SectionEyebrow(text = "REWARDED AD BREAK", color = MaterialTheme.colorScheme.primary)
                Text("Free Repair: ${issue.title}", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = LocalPuffLessColors.current.deepBanner,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (secondsLeft > 0) "${secondsLeft}s" else "Reward Ready",
                            style = MaterialTheme.typography.displayMedium,
                            color = if (secondsLeft > 0) Color.White else Color(0xFF45D1A1)
                        )
                        ThinTrackBar(
                            progress = progress,
                            color = Color(0xFF45D1A1),
                            trackColor = Color.White.copy(alpha = 0.18f),
                            height = 6.dp
                        )
                        Text(
                            text = "Sponsored Wellness Ad Slot · Keep PuffLess free while restoring your home.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA7C4B8)
                        )
                    }
                }
                Text(
                    text = if (secondsLeft > 0) {
                        "Watch the full ${secondsLeft}s break to repair '${issue.title}' at 0 credit cost."
                    } else {
                        "Ad break complete! Tap below to repair your house for free."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onClaimFreeFix,
                enabled = secondsLeft == 0,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("claim_ad_repair_button")
            ) {
                Text(if (secondsLeft == 0) "Claim Free Repair" else "Wait ${secondsLeft}s")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
