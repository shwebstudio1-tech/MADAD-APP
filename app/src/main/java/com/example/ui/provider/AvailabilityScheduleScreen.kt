package com.example.ui.provider

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.MadadStrings
import com.example.data.firebase.UiState
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.ProviderProfile
import com.example.ui.components.BrandedSubScreenHeader
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandOnPrimary
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWarning
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val WEEK_DAY_CODES = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

private val HOURS_PRESETS = listOf(
    "8:00 AM - 6:00 PM",
    "9:00 AM - 9:00 PM",
    "10:00 AM - 8:00 PM",
    "12:00 PM - 10:00 PM",
    "24 Hours"
)

private data class WeekDayChip(
    val code: String,
    val shortLabel: String,
    val dayNumber: String
)

private fun buildCurrentWeekDays(): Pair<List<WeekDayChip>, Int> {
    val cal = Calendar.getInstance()
    val todayCode = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> "MON"
        Calendar.TUESDAY -> "TUE"
        Calendar.WEDNESDAY -> "WED"
        Calendar.THURSDAY -> "THU"
        Calendar.FRIDAY -> "FRI"
        Calendar.SATURDAY -> "SAT"
        else -> "SUN"
    }
    // Shift to Monday of current week
    cal.firstDayOfWeek = Calendar.MONDAY
    val dow = cal.get(Calendar.DAY_OF_WEEK)
    val diffFromMon = if (dow == Calendar.SUNDAY) -6 else Calendar.MONDAY - dow
    cal.add(Calendar.DAY_OF_MONTH, diffFromMon)

    val dayFormat = SimpleDateFormat("EEE", Locale.US)
    val numFormat = SimpleDateFormat("d", Locale.US)
    val list = WEEK_DAY_CODES.map { code ->
        val chip = WeekDayChip(
            code = code,
            shortLabel = dayFormat.format(cal.time),
            dayNumber = numFormat.format(cal.time)
        )
        cal.add(Calendar.DAY_OF_MONTH, 1)
        chip
    }
    val todayIndex = WEEK_DAY_CODES.indexOf(todayCode).coerceAtLeast(0)
    return list to todayIndex
}

private fun bookingIconForTitle(title: String): ImageVector {
    val lower = title.lowercase()
    return when {
        "plumb" in lower || "pipe" in lower || "sink" in lower || "water" in lower -> Icons.Rounded.Plumbing
        "electr" in lower || "wire" in lower || "ac " in lower || "solar" in lower -> Icons.Rounded.ElectricBolt
        "clean" in lower || "sofa" in lower || "wash" in lower -> Icons.Rounded.CleaningServices
        "carpent" in lower || "door" in lower || "wood" in lower -> Icons.Rounded.Handyman
        else -> Icons.Rounded.Build
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvailabilityScheduleScreen(
    lang: AppLanguage,
    provider: ProviderProfile?,
    bookingsState: UiState<List<Booking>>,
    busy: Boolean,
    errorText: String?,
    onSaveSchedule: (available: Boolean, workingDays: List<String>, workingHoursLabel: String, onSaved: () -> Unit) -> Unit,
    onOpenBookings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = My Schedule, 1 = Set Availability
    val (weekDays, todayIndex) = remember { buildCurrentWeekDays() }
    var selectedDayIndex by rememberSaveable { mutableIntStateOf(todayIndex) }

    var isAvailable by remember(provider?.available) {
        mutableStateOf(provider?.available ?: true)
    }
    var selectedWorkingDays by remember(provider?.workingDays) {
        mutableStateOf(
            provider?.workingDays
                ?.map { it.uppercase() }
                ?.filter { it in WEEK_DAY_CODES }
                ?.toSet()
                ?.ifEmpty { WEEK_DAY_CODES.dropLast(1).toSet() }
                ?: WEEK_DAY_CODES.dropLast(1).toSet()
        )
    }
    var hoursLabel by remember(provider?.workingHoursLabel) {
        mutableStateOf(provider?.workingHoursLabel?.ifBlank { "9:00 AM - 9:00 PM" } ?: "9:00 AM - 9:00 PM")
    }

    val allBookings = (bookingsState as? UiState.Success)?.data.orEmpty()
        .filter {
            val st = BookingStatus.fromRaw(it.status)
            st != BookingStatus.CANCELLED && st != BookingStatus.DECLINED
        }
    val selectedDayCode = weekDays.getOrNull(selectedDayIndex)?.code ?: "MON"
    val isDayOff = selectedDayCode !in selectedWorkingDays

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BrandedSubScreenHeader(
                lang = lang,
                onBack = onBack,
                backTestTag = "availability_back_btn",
                trailingIcon = Icons.Outlined.EventAvailable,
                trailingContentDesc = MadadStrings.availabilityTitle.get(lang),
                screenTitle = MadadStrings.availabilityTitle.get(lang),
                screenSubtitle = MadadStrings.availabilitySubtitle.get(lang),
                screenTitleIcon = Icons.Outlined.CalendarMonth
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Segmented pill toggle (My Schedule / Set Availability)
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    val tabs = listOf(
                        MadadStrings.myScheduleTab.get(lang),
                        MadadStrings.setAvailabilityTab.get(lang)
                    )
                    tabs.forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary else Color.Transparent
                                )
                                .clickable { selectedTab = idx }
                                .padding(vertical = 10.dp)
                                .testTag("availability_tab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (active) BrandOnPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // This Week Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarMonth,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = MadadStrings.thisWeekLabel.get(lang),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                    }
                                    TextButton(
                                        onClick = onOpenBookings,
                                        modifier = Modifier.testTag("availability_view_all_btn")
                                    ) {
                                        Text(
                                            text = "${MadadStrings.viewAll.get(lang)} ›",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    weekDays.forEachIndexed { idx, day ->
                                        val isSelected = idx == selectedDayIndex
                                        val isWorking = day.code in selectedWorkingDays
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 2.dp)
                                                .minimumInteractiveComponentSize()
                                                .clickable { selectedDayIndex = idx }
                                                .testTag("week_day_${day.code}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = day.shortLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isSelected) BrandOnPrimary.copy(alpha = 0.9f)
                                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = day.dayNumber,
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    color = if (isSelected) BrandOnPrimary
                                                    else MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            when {
                                                                isSelected && isWorking -> BrandOnPrimary
                                                                isWorking -> BrandSecondary
                                                                else -> Color.Transparent
                                                            }
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AccessTime,
                                        contentDescription = null,
                                        tint = if (isDayOff) BrandWarning else BrandSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isDayOff) {
                                            "${weekDays[selectedDayIndex].shortLabel} • ${MadadStrings.availabilityOffline.get(lang)}"
                                        } else {
                                            "${weekDays[selectedDayIndex].shortLabel} • $hoursLabel"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (isDayOff) BrandWarning else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Bookings list for provider
                    if (bookingsState is UiState.Loading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = BrandPrimary)
                            }
                        }
                    } else if (allBookings.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                        modifier = Modifier.size(38.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = MadadStrings.noBookingsForDay.get(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(allBookings, key = { it.id }) { booking ->
                            val st = BookingStatus.fromRaw(booking.status)
                            val (statusLabel, statusColor) = when (st) {
                                BookingStatus.ACCEPTED -> MadadStrings.statusAcceptedLabel.get(lang) to BrandSecondary
                                BookingStatus.IN_PROGRESS -> MadadStrings.statusFilterInProgress.get(lang) to BrandPrimary
                                BookingStatus.COMPLETED -> MadadStrings.statusFilterCompleted.get(lang) to BrandSecondary
                                BookingStatus.TIME_PROPOSED -> MadadStrings.statusTimeProposedLabel.get(lang) to BrandWarning
                                BookingStatus.DISPUTED -> MadadStrings.statusDisputedLabel.get(lang) to BrandError
                                else -> MadadStrings.statusFilterPending.get(lang) to BrandWarning
                            }
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenBookings() }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        modifier = Modifier.size(46.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = bookingIconForTitle(booking.serviceTitle),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = booking.serviceTitle,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = statusColor.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = statusLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = statusColor,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.AccessTime,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = booking.proposedAtText ?: booking.preferredAtText.ifBlank { "—" },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.LocationOn,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = booking.areaLabel.ifBlank { "Pakistan" },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(6.dp)) }
                }

                // Bottom Set New Availability button
                Box(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    GradientPrimaryButton(
                        text = MadadStrings.setNewAvailabilityCta.get(lang),
                        leadingIcon = Icons.Outlined.EventAvailable,
                        onClick = { selectedTab = 1 },
                        testTag = "set_new_availability_btn"
                    )
                }
            } else {
                // Set Availability Editor Tab
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = MadadStrings.acceptingBookingsLabel.get(lang),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = MadadStrings.acceptingBookingsSub.get(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = isAvailable,
                                    onCheckedChange = { isAvailable = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = BrandSecondary,
                                        checkedBorderColor = BrandSecondary,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f),
                                        uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                    ),
                                    modifier = Modifier.testTag("availability_online_switch")
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = MadadStrings.workingDaysLabel.get(lang),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    WEEK_DAY_CODES.forEach { code ->
                                        val selected = code in selectedWorkingDays
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                selectedWorkingDays = if (selected && selectedWorkingDays.size > 1) {
                                                    selectedWorkingDays - code
                                                } else {
                                                    selectedWorkingDays + code
                                                }
                                            },
                                            leadingIcon = if (selected) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            } else null,
                                            label = { Text(code) },
                                            modifier = Modifier.testTag("working_day_chip_$code")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = MadadStrings.workingHoursLabel.get(lang),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    HOURS_PRESETS.forEach { preset ->
                                        FilterChip(
                                            selected = hoursLabel.equals(preset, ignoreCase = true),
                                            onClick = { hoursLabel = preset },
                                            label = { Text(preset) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = hoursLabel,
                                    onValueChange = { hoursLabel = it.take(60) },
                                    label = { Text(MadadStrings.workingHoursLabel.get(lang)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("working_hours_input")
                                )
                            }
                        }
                    }

                    if (!errorText.isNullOrBlank()) {
                        item {
                            Text(
                                text = errorText,
                                color = BrandError,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    GradientPrimaryButton(
                        text = MadadStrings.saveAvailabilityCta.get(lang),
                        leadingIcon = Icons.Rounded.Save,
                        loading = busy,
                        onClick = {
                            onSaveSchedule(
                                isAvailable,
                                selectedWorkingDays.toList(),
                                hoursLabel
                            ) {
                                Toast.makeText(
                                    context,
                                    MadadStrings.availabilitySavedToast.get(lang),
                                    Toast.LENGTH_SHORT
                                ).show()
                                selectedTab = 0
                            }
                        },
                        testTag = "save_availability_btn"
                    )
                }
            }
        }
    }
}
