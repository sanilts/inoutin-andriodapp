package com.inoutin.app.ui.reviews

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.inoutin.app.App
import com.inoutin.app.Routes
import com.inoutin.app.data.ApiException
import com.inoutin.app.data.Review
import com.inoutin.app.ui.common.BackBar
import com.inoutin.app.ui.common.Card
import com.inoutin.app.ui.common.EmptyState
import com.inoutin.app.ui.common.LoadContent
import com.inoutin.app.ui.common.Notice
import com.inoutin.app.ui.common.Stars
import com.inoutin.app.ui.common.monthName
import com.inoutin.app.ui.common.openUrl
import com.inoutin.app.ui.common.rememberLoader
import com.inoutin.app.ui.common.shortDate
import com.inoutin.app.ui.theme.Brand
import kotlinx.coroutines.launch

private val tripTypes = mapOf("couples" to "Couples", "family" to "Family", "friends" to "Friends", "solo" to "Solo", "business" to "Business")
private val reportReasons = mapOf(
    "fake" to "Not a real experience, or written for payment", "conflict" to "Written by the owner, staff or a competitor",
    "offensive" to "Hateful, threatening or abusive", "private" to "Shares someone's private information",
    "offtopic" to "Not about this place", "other" to "Something else",
)

@Composable
fun ReviewCard(r: Review, modifier: Modifier = Modifier, onHelpful: (() -> Unit)? = null, onReport: (() -> Unit)? = null) {
    Card(modifier) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
                    com.inoutin.app.ui.common.IconBadge(Icons.Outlined.RateReview, 36.dp)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(r.author + if (r.mine) " (you)" else "", style = MaterialTheme.typography.titleSmall)
                    Text("${r.author_reviews} review" + (if (r.author_reviews == 1) "" else "s"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(10.dp))
            Stars(r.rating.toDouble())
            Spacer(Modifier.height(4.dp))
            Text(r.title, style = MaterialTheme.typography.titleMedium)
            Text(listOfNotNull(monthName(r.visit).takeIf { it.isNotBlank() }?.let { "Visited $it" }, r.trip_type?.let { tripTypes[it] ?: it }).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(r.body, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Written ${shortDate(r.published_at)}" + if (r.edited) " · edited" else "", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                if (onHelpful != null && !r.mine) {
                    TextButton(onClick = onHelpful) {
                        Icon(if (r.voted) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Helpful" + if (r.helpful > 0) " (${r.helpful})" else "")
                    }
                } else if (r.helpful > 0) Text("${r.helpful} found this helpful", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (onReport != null && !r.mine) IconButton(onClick = onReport) { Icon(Icons.Filled.Flag, "Report this review", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}

@Composable
fun ReviewsScreen(nav: NavHostController, type: String, id: Int, name: String, back: () -> Unit) {
    val api = App.instance.api
    val scope = rememberCoroutineScope()
    var sort by rememberSaveable { mutableStateOf("recent") }
    val rows = remember(sort) { mutableStateListOf<Review>() }
    var page by remember(sort) { mutableIntStateOf(0) }
    var more by remember(sort) { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    var reporting by remember { mutableStateOf<Review?>(null) }
    suspend fun next() {
        if (busy || !more) return
        busy = true
        try { val r = api.reviews(type, id, page + 1, sort); rows += r.items; more = r.more; page += 1 } catch (e: ApiException) { msg = e.message } finally { busy = false }
    }
    LaunchedEffect(sort) { next() }
    fun needSignIn(e: ApiException) = if (e.code == "signin") { nav.navigate(Routes.account()); true } else false
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BackBar("Reviews of $name", back)
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("recent" to "Newest", "helpful" to "Most helpful", "highest" to "Highest", "lowest" to "Lowest").forEach { (k, l) ->
                FilterChip(selected = sort == k, onClick = { sort = k }, label = { Text(l) })
            }
        }
        msg?.let { Notice(it, modifier = Modifier.padding(16.dp)) }
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            itemsIndexed(rows, key = { _, r -> r.id }) { i, r ->
                ReviewCard(r, Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    onHelpful = {
                        scope.launch {
                            try { val res = api.helpful(r.id); val n = res["helpful"]?.toString()?.toIntOrNull() ?: r.helpful
                                rows[i] = r.copy(voted = !r.voted, helpful = n) } catch (e: ApiException) { if (!needSignIn(e)) msg = e.message }
                        }
                    },
                    onReport = { reporting = r })
                if (i >= rows.size - 3) LaunchedEffect(rows.size) { next() }
            }
            item {
                Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    if (busy) CircularProgressIndicator(color = Brand.Hibiscus)
                    else if (rows.isEmpty()) EmptyState(Icons.Outlined.RateReview, "No reviews yet", "Been here? Your review helps other travellers.", "Write a review") {
                        nav.navigate(Routes.write(type, id, name))
                    }
                }
            }
        }
    }
    reporting?.let { r ->
        var reason by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        AlertDialog(onDismissRequest = { reporting = null }, title = { Text("Report this review") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    reportReasons.forEach { (k, l) ->
                        Row(Modifier.fillMaxWidth().clickable { reason = k }, verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = reason == k, onClick = { reason = k }); Text(l)
                        }
                    }
                    OutlinedTextField(note, { note = it.take(500) }, label = { Text("Anything else? (optional)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(enabled = reason.isNotEmpty(), onClick = {
                    scope.launch {
                        try { msg = api.report(r.id, reason, note).message } catch (e: ApiException) { if (!needSignIn(e)) msg = e.message }
                        reporting = null
                    }
                }) { Text("Send") }
            },
            dismissButton = { TextButton(onClick = { reporting = null }) { Text("Cancel") } })
    }
}

/* ------------------------------------------------------------ write review */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WriteReviewScreen(nav: NavHostController, type: String, id: Int, name: String, back: () -> Unit) {
    val app = App.instance
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val signedIn by app.session.signedIn.collectAsState(initial = null)
    if (signedIn == null) return
    if (signedIn == false) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            BackBar("Write a review", back)
            EmptyState(Icons.Outlined.RateReview, "Sign in to write a review", "Reviews are written by members, so other travellers know who wrote them.", "Sign in or join") {
                nav.navigate(Routes.account(Routes.write(type, id, name)))
            }
        }
        return
    }
    // load the existing review, if any, from the place page data
    val loader = rememberLoader("mine-$type-$id") {
        when (type) {
            "destination" -> app.api.destination(id).reviews.mine
            "attraction" -> app.api.thing(id).reviews.mine
            else -> app.api.restaurant(id).reviews.mine
        }
    }
    LoadContent(loader, Modifier.statusBarsPadding()) { mine ->
        var rating by rememberSaveable { mutableIntStateOf(mine?.rating ?: 0) }
        var visit by rememberSaveable { mutableStateOf(mine?.visit ?: "") }
        var trip by rememberSaveable { mutableStateOf(mine?.trip_type ?: "") }
        var title by rememberSaveable { mutableStateOf(mine?.title ?: "") }
        var body by rememberSaveable { mutableStateOf(mine?.body ?: "") }
        var certify by rememberSaveable { mutableStateOf(false) }
        var busy by remember { mutableStateOf(false) }
        var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
        var message by remember { mutableStateOf<String?>(null) }
        var done by remember { mutableStateOf(false) }
        val months = remember {
            val now = java.time.YearMonth.now()
            (0 until 36).map { now.minusMonths(it.toLong()) }.map { it.toString() to it.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")) }
        }
        Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
            BackBar(if (mine != null) "Edit your review" else "Write a review", back)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                Text(name, style = MaterialTheme.typography.headlineSmall)
                if (done) {
                    Spacer(Modifier.height(16.dp))
                    Notice(message ?: "Thanks for your review.", good = true)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = back, modifier = Modifier.fillMaxWidth()) { Text("Done") }
                    return@Column
                }
                message?.let { Spacer(Modifier.height(12.dp)); Notice(it) }
                Spacer(Modifier.height(18.dp))
                Text("Your rating", style = MaterialTheme.typography.titleSmall)
                Row {
                    for (i in 1..5) IconButton(onClick = { rating = i }) {
                        Icon(if (i <= rating) Icons.Filled.Star else Icons.Filled.StarOutline, "$i stars", tint = if (i <= rating) Brand.Star else Brand.Line, modifier = Modifier.size(36.dp))
                    }
                }
                errors["rating"]?.let { Err(it) }
                Spacer(Modifier.height(12.dp))
                Text("When did you go?", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    months.take(12).forEach { (k, l) -> FilterChip(selected = visit == k, onClick = { visit = k }, label = { Text(l) }) }
                }
                errors["visit"]?.let { Err(it) }
                Spacer(Modifier.height(12.dp))
                Text("Who did you go with? (optional)", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tripTypes.forEach { (k, l) -> FilterChip(selected = trip == k, onClick = { trip = if (trip == k) "" else k }, label = { Text(l) }) }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(title, { title = it.take(120) }, label = { Text("Title") }, placeholder = { Text("Sum up your visit") }, singleLine = true,
                    isError = errors["title"] != null, modifier = Modifier.fillMaxWidth())
                errors["title"]?.let { Err(it) }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(body, { body = it.take(5000) }, label = { Text("Your review") }, minLines = 6, isError = errors["body"] != null,
                    placeholder = { Text("What was it like? Best time to go, how long to spend, tickets, crowds, food, access?") }, modifier = Modifier.fillMaxWidth())
                Text("${body.length} characters, at least 100. No links, phone numbers or email addresses.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                errors["body"]?.let { Err(it) }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Top, modifier = Modifier.clickable { certify = !certify }) {
                    Checkbox(certify, { certify = it })
                    Text("This review is based on my own visit and is my honest opinion. I have no connection with this place or its competitors, and nobody offered me anything to write it.",
                        style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 12.dp))
                }
                errors["certify"]?.let { Err(it) }
                TextButton(onClick = { openUrl(ctx, "https://inoutin.com/review-guidelines") }) { Text("Review guidelines") }
                Spacer(Modifier.height(80.dp))
            }
            if (!done) Box(Modifier.navigationBarsPadding().padding(16.dp)) {
                Button(enabled = !busy, modifier = Modifier.fillMaxWidth(), onClick = {
                    busy = true; message = null
                    scope.launch {
                        try {
                            val r = app.api.saveReview(type, id, rating, visit, trip, title, body, certify)
                            message = r.message; done = true; errors = emptyMap()
                        } catch (e: ApiException) {
                            errors = e.fields; message = e.message
                            if (e.code == "signin") nav.navigate(Routes.account(Routes.write(type, id, name)))
                        } finally { busy = false }
                    }
                }) { Text(if (busy) "Sending..." else if (mine != null) "Save changes" else "Post review") }
            }
        }
    }
}

@Composable
private fun Err(text: String) = Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))

