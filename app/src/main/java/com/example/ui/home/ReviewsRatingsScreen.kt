package com.example.ui.home

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.Review
import com.example.ui.components.BrandedSubScreenHeader
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.CatElectricianAmber
import java.util.Locale

@Composable
fun ReviewsRatingsScreen(
    lang: AppLanguage,
    reviewsState: UiState<List<Review>>,
    customerBookingsState: UiState<List<Booking>>,
    onSubmitReview: (Booking, Long, String, (Result<Unit>) -> Unit) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var selectedStarFilter by rememberSaveable { mutableIntStateOf(0) } // 0 = All, 1..5 = star
    var showWriteDialog by remember { mutableStateOf(false) }

    val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()
    val filteredReviews = remember(reviews, selectedStarFilter) {
        if (selectedStarFilter == 0) reviews else reviews.filter { it.rating.toInt() == selectedStarFilter }
    }

    val unreviewedCompletedBookings = remember(customerBookingsState) {
        (customerBookingsState as? UiState.Success)?.data.orEmpty()
            .filter {
                BookingStatus.fromRaw(it.status) == BookingStatus.COMPLETED && !it.reviewed
            }
    }

    val avgRating = remember(reviews) {
        if (reviews.isEmpty()) 0.0 else reviews.map { it.rating.coerceIn(1L, 5L) }.average()
    }
    val breakdownCounts = remember(reviews) {
        (5 downTo 1).map { star ->
            val count = reviews.count { it.rating.toInt().coerceIn(1, 5) == star }
            val pct = if (reviews.isEmpty()) 0 else (count * 100) / reviews.size
            star to pct
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BrandedSubScreenHeader(
                lang = lang,
                onBack = onBack,
                backTestTag = "reviews_back_btn",
                screenTitle = MadadStrings.reviewsRatingsTitle.get(lang),
                screenSubtitle = MadadStrings.reviewsRatingsSubtitle.get(lang),
                screenTitleIcon = Icons.Rounded.Star
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Overall Rating + 5-bar Histogram Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = CatElectricianAmber,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Column {
                                        Text(
                                            text = String.format(Locale.US, "%.1f", avgRating),
                                            style = MaterialTheme.typography.headlineLarge.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = MadadStrings.outOfFiveLabel.get(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(48.dp)
                                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                )

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "(${reviews.size} ${MadadStrings.reviewsRatingsTitle.get(lang).substringBefore(" ")})",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        val filled = avgRating.toInt().coerceIn(0, 5)
                                        repeat(5) { idx ->
                                            Icon(
                                                imageVector = if (idx < filled) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                                                contentDescription = null,
                                                tint = CatElectricianAmber,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                breakdownCounts.forEach { (star, pct) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "$star ★",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.width(34.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                        ) {
                                            val fraction = (pct / 100f).coerceIn(0f, 1f)
                                            if (fraction > 0f) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(fraction.coerceAtLeast(0.03f))
                                                        .fillMaxHeight()
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(MaterialTheme.colorScheme.primary)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "$pct%",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.width(36.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Filter chips row
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedStarFilter == 0,
                            onClick = { selectedStarFilter = 0 },
                            label = { Text(MadadStrings.allRatingsChip.get(lang)) },
                            modifier = Modifier.testTag("reviews_filter_all")
                        )
                        (5 downTo 1).forEach { star ->
                            FilterChip(
                                selected = selectedStarFilter == star,
                                onClick = { selectedStarFilter = star },
                                label = { Text("$star ★") },
                                modifier = Modifier.testTag("reviews_filter_$star")
                            )
                        }
                    }
                }

                // Recent Reviews heading
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Forum,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = MadadStrings.recentReviewsTitle.get(lang),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }

                if (reviewsState is UiState.Loading) {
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
                } else if (filteredReviews.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = MadadStrings.noReviewsYet.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(20.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(filteredReviews, key = { it.id }) { review ->
                        ReviewCardItem(review = review)
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

            // Bottom Write a Review CTA
            Box(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                GradientPrimaryButton(
                    text = MadadStrings.writeAReviewCta.get(lang),
                    leadingIcon = Icons.Outlined.Edit,
                    onClick = {
                        if (unreviewedCompletedBookings.isEmpty()) {
                            Toast.makeText(
                                context,
                                MadadStrings.noCompletedBookingToReview.get(lang),
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            showWriteDialog = true
                        }
                    },
                    testTag = "write_review_btn"
                )
            }
        }
    }

    if (showWriteDialog && unreviewedCompletedBookings.isNotEmpty()) {
        WriteReviewDialog(
            lang = lang,
            bookings = unreviewedCompletedBookings,
            onDismiss = { showWriteDialog = false },
            onSubmit = { booking, stars, comment ->
                onSubmitReview(booking, stars, comment) { res ->
                    res.onSuccess {
                        showWriteDialog = false
                        Toast.makeText(
                            context,
                            MadadStrings.reviewSubmittedToast.get(lang),
                            Toast.LENGTH_SHORT
                        ).show()
                    }.onFailure { err ->
                        Toast.makeText(
                            context,
                            err.message ?: "Failed to submit review",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }
}

@Composable
private fun ReviewCardItem(review: Review) {
    val initials = remember(review.customerName) {
        review.customerName
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.take(1).uppercase() }
            .ifBlank { "T" }
    }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = review.customerName.ifBlank { "Trust Service Customer" },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = MadadStrings.formatPktTimestamp(review.createdAt).substringBefore(","),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    val count = review.rating.toInt().coerceIn(1, 5)
                    repeat(5) { idx ->
                        Icon(
                            imageVector = if (idx < count) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            tint = CatElectricianAmber,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (review.comment.isNotBlank()) {
                    Text(
                        text = review.comment,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun WriteReviewDialog(
    lang: AppLanguage,
    bookings: List<Booking>,
    onDismiss: () -> Unit,
    onSubmit: (Booking, Long, String) -> Unit
) {
    var selectedBookingIdx by remember { mutableIntStateOf(0) }
    var selectedStars by remember { mutableLongStateOf(5L) }
    var commentText by remember { mutableStateOf("") }
    val activeBooking = bookings.getOrNull(selectedBookingIdx) ?: bookings.first()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = MadadStrings.submitReviewTitle.get(lang),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (bookings.size > 1) {
                    Text(
                        text = MadadStrings.selectBookingToReviewTitle.get(lang),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        bookings.take(3).forEachIndexed { idx, bk ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (idx == selectedBookingIdx) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (idx == selectedBookingIdx) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedBookingIdx = idx }
                            ) {
                                Text(
                                    text = "${bk.serviceTitle} • ${bk.providerName}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "${activeBooking.serviceTitle} • ${activeBooking.providerName}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    for (star in 1L..5L) {
                        IconButton(
                            onClick = { selectedStars = star },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (star <= selectedStars) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                                contentDescription = "$star stars",
                                tint = CatElectricianAmber,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it.take(400) },
                    placeholder = { Text(MadadStrings.reviewCommentHint.get(lang)) },
                    minLines = 3,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("write_review_comment_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(activeBooking, selectedStars, commentText) },
                modifier = Modifier.testTag("write_review_submit_btn")
            ) {
                Text(MadadStrings.submitReviewBtn.get(lang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(MadadStrings.cancelLinkBtn.get(lang))
            }
        }
    )
}
