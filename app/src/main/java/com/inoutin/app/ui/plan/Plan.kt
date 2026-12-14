package com.inoutin.app.ui.plan

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.inoutin.app.App
import com.inoutin.app.Routes
import com.inoutin.app.data.ApiException
import com.inoutin.app.data.DayOut
import com.inoutin.app.data.DestCard
import com.inoutin.app.data.Trip
import com.inoutin.app.data.TripDay
import com.inoutin.app.data.TripItem
import com.inoutin.app.ui.common.BackBar
import com.inoutin.app.ui.common.Card
import com.inoutin.app.ui.common.EmptyState
import com.inoutin.app.ui.common.Load
import com.inoutin.app.ui.common.LoadContent
import com.inoutin.app.ui.common.Notice
import com.inoutin.app.ui.common.PhotoBox
import com.inoutin.app.ui.common.minutes
import com.inoutin.app.ui.common.openUrl
import com.inoutin.app.ui.common.rememberLoader
import com.inoutin.app.ui.common.share
import com.inoutin.app.ui.theme.Brand
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val defaultVibes = linkedMapOf(
    "nature" to "Nature", "beach" to "Beaches", "waterfall" to "Lakes and waterfalls", "food" to "Food", "culture" to "History and culture",
    "spiritual" to "Temples", "adventure" to "Adventure", "relax" to "Relaxing", "wildlife" to "Wildlife", "kids" to "Kids", "shopping" to "Shopping", "night" to "Nightlife",
)
private val whoOptions = linkedMapOf("solo" to "Solo", "couple" to "Couple", "family" to "Family with kids", "friends" to "Friends")

@Composable
fun Label(text: String) = Text(text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))

/* ---------------------------------------------------------- trip builder */

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PlanScreen(nav: NavHostController, destId: Int, destName: String) {
    val app = App.instance
    val scope = rememberCoroutineScope()
    var dest by rememberSaveable { mutableIntStateOf(destId) }
    var name by rememberSaveable { mutableStateOf(destName) }
    var query by rememberSaveable { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<DestCard>>(emptyList()) }
    var days by rememberSaveable { mutableIntStateOf(3) }
    var start by rememberSaveable { mutableStateOf<String?>(null) }
    var who by rememberSaveable { mutableStateOf("couple") }
    var vibes by rememberSaveable { mutableStateOf(listOf<String>()) }
    var pace by rememberSaveable { mutableStateOf("balanced") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var picking by remember { mutableStateOf(false) }
    LaunchedEffect(query) {
        if (query.trim().length < 2) { hits = emptyList(); return@LaunchedEffect }
        delay(250)
        hits = runCatching { app.api.search(query.trim()).destinations }.getOrDefault(emptyList())
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(16.dp))
            Text("Plan a trip", style = MaterialTheme.typography.headlineLarge)
            Text("A day-by-day plan with real travel times between stops.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Label("Where to?")
            if (dest > 0) {
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Row(Modifier.padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(name, style = MaterialTheme.typography.titleSmall, color = Brand.HibiscusDark)
                        IconButton(onClick = { dest = 0; name = "" }) { Icon(Icons.Filled.Close, "Change place", tint = Brand.HibiscusDark) }
                    }
                }
            } else {
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = { Text("A town, city or region") }, singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, null) }, shape = RoundedCornerShape(14.dp))
                hits.take(6).forEach { h ->
                    Row(Modifier.fillMaxWidth().clickable { dest = h.id; name = h.name; query = ""; hits = emptyList() }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        PhotoBox(h.photo?.url, Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)))
                        Spacer(Modifier.width(12.dp))
                        Column { Text(h.name, style = MaterialTheme.typography.titleSmall); Text(h.country.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
            Label("How many days?")
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.OutlinedIconButton(onClick = { if (days > 1) days-- }, enabled = days > 1) { Icon(Icons.Filled.Remove, "Fewer days") }
                Text("$days ${if (days == 1) "day" else "days"}", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 20.dp))
                androidx.compose.material3.OutlinedIconButton(onClick = { if (days < 14) days++ }, enabled = days < 14) { Icon(Icons.Filled.Add, "More days") }
            }
            Label("When do you start? (optional)")
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { picking = true }) { Text(start?.let { LocalDate.parse(it).format(DateTimeFormatter.ofPattern("EEE d MMM yyyy")) } ?: "Choose a date") }
                if (start != null) TextButton(onClick = { start = null }) { Text("Clear") }
            }
            Label("Who is going?")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                whoOptions.forEach { (k, l) -> FilterChip(selected = who == k, onClick = { who = k }, label = { Text(l) }) }
            }
            Label("What do you enjoy? (up to 4)")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                defaultVibes.forEach { (k, l) ->
                    FilterChip(selected = k in vibes, onClick = { vibes = if (k in vibes) vibes - k else if (vibes.size < 4) vibes + k else vibes }, label = { Text(l) })
                }
            }
            Label("Pace")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("relaxed" to "Relaxed", "balanced" to "Balanced", "packed" to "Packed").forEach { (k, l) ->
                    FilterChip(selected = pace == k, onClick = { pace = k }, label = { Text(l) })
                }
            }
            error?.let { Spacer(Modifier.height(14.dp)); Notice(it) }
            Spacer(Modifier.height(90.dp))
        }
        Box(Modifier.padding(16.dp)) {
            Button(enabled = dest > 0 && !busy, modifier = Modifier.fillMaxWidth().height(52.dp), onClick = {
                busy = true; error = null
                scope.launch {
                    try {
                        val text = app.api.buildTrip(dest, days, start, who, vibes, pace)
                        val trip = app.api.parseTrip(text)
                        app.trips.remember(trip.token, text)
                        nav.navigate(Routes.trip(trip.token))
                    } catch (e: ApiException) { error = e.message } finally { busy = false }
                }
            }) { Text(if (busy) "Building your plan..." else if (dest > 0) "Build my trip" else "Choose a place first") }
        }
    }
    if (picking) {
        val state = rememberDatePickerState(selectableDates = object : androidx.compose.material3.SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= System.currentTimeMillis() - 86_400_000L
        })
        DatePickerDialog(onDismissRequest = { picking = false },
            confirmButton = { TextButton(onClick = {
                state.selectedDateMillis?.let { start = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString() }
                picking = false
            }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { picking = false }) { Text("Cancel") } }) { DatePicker(state) }
    }
}

/* -------------------------------------------------------------- trip view */

@Composable
fun TripScreen(nav: NavHostController, token: String, back: () -> Unit) {
    val app = App.instance
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val loader = rememberLoader("trip-$token") { app.trips.load(token) }
    val signedIn by app.session.signedIn.collectAsState(initial = null)
    var editing by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        val title = ((loader.state as? Load.Ok)?.data?.first?.plan?.title).orEmpty()
        BackBar(title, back) {
            (loader.state as? Load.Ok)?.data?.first?.let { t ->
                IconButton(onClick = { share(ctx, t.plan.title, t.share_url) }) { Icon(Icons.Filled.Share, "Share") }
            }
        }
        LoadContent(loader) { (trip, offline) ->
            fun apply(text: String) {
                val t = app.api.parseTrip(text)
                scope.launch { app.trips.remember(t.token, text) }
                loader.set(t to false)
            }
            fun relayout(days: List<List<String>>) {
                busy = true
                scope.launch {
                    try { apply(app.api.editTrip(trip.token, days)) } catch (e: ApiException) { note = e.message } finally { busy = false }
                }
            }
            val layout = trip.plan.days.map { d -> d.items.mapNotNull { it.key } }
            LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
                item {
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        PhotoBox(trip.plan.place?.photo, Modifier.fillMaxWidth().aspectRatio(2f).clip(RoundedCornerShape(20.dp)), trip.plan.title)
                        Spacer(Modifier.height(12.dp))
                        Text(trip.plan.title, style = MaterialTheme.typography.headlineMedium)
                        Text(listOfNotNull(trip.plan.place?.let { listOfNotNull(it.name, it.country).joinToString(", ") }, trip.plan.who, trip.plan.pace?.replaceFirstChar { it.uppercase() })
                            .joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (offline) { Spacer(Modifier.height(10.dp)); Notice("You are offline. This is the copy saved on your phone.") }
                        note?.let { Spacer(Modifier.height(10.dp)); Notice(it) }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (trip.saved) {
                                FilledTonalButton(onClick = {}) { Icon(Icons.Filled.Bookmark, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("In My trips") }
                            } else {
                                Button(enabled = !busy && !offline, onClick = {
                                    if (signedIn != true) nav.navigate(Routes.account(Routes.trip(trip.token))) else {
                                    busy = true
                                    scope.launch {
                                        try {
                                            val r = app.api.saveTrip(trip.token)
                                            if (r.token != trip.token) nav.navigate(Routes.trip(r.token)) else loader.set(trip.copy(saved = true, mine = true) to false)
                                            note = "Kept in My trips. It opens even without a connection."
                                        } catch (e: ApiException) { note = e.message } finally { busy = false }
                                    }
                                    }
                                }) { Icon(Icons.Filled.BookmarkBorder, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Keep in My trips") }
                            }
                            if (trip.mine && !offline) OutlinedButton(onClick = { editing = !editing }) {
                                Icon(Icons.Filled.Edit, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(if (editing) "Done" else "Change")
                            }
                        }
                    }
                }
                trip.plan.days.forEachIndexed { di, day ->
                    item(key = "day-$di") { DayHeader(day) { day.maps?.let { openUrl(ctx, it) } } }
                    items(day.items.size, key = { "d$di-$it" }) { ii ->
                        val it = day.items[ii]
                        StopRow(it, editing && it.key != null,
                            onOpen = { it.key?.removePrefix("a")?.toIntOrNull()?.let { id -> nav.navigate(Routes.thing(id)) } },
                            onUp = { move(layout, di, it.key, -1)?.let(::relayout) },
                            onDown = { move(layout, di, it.key, 1)?.let(::relayout) },
                            onRemove = { relayout(layout.mapIndexed { i, d -> if (i == di) d - it.key!! else d }) })
                    }
                }
                if (trip.plan.spare.isNotEmpty()) {
                    item { Text(if (editing) "More ideas you can add" else "More ideas nearby", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 6.dp)) }
                    items(trip.plan.spare.take(12), key = { "s" + (it.key ?: it.name) }) { s ->
                        Row(Modifier.fillMaxWidth().clickable { s.key?.removePrefix("a")?.toIntOrNull()?.let { id -> nav.navigate(Routes.thing(id)) } }
                            .padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            PhotoBox(s.photo, Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) { Text(s.name, style = MaterialTheme.typography.titleSmall); Text(s.sub.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            if (editing && s.key != null && layout.isNotEmpty()) {
                                TextButton(onClick = { relayout(layout.mapIndexed { i, d -> if (i == layout.indices.minBy { layout[it].size }) d + s.key else d }) }) {
                                    Icon(Icons.Filled.Add, null, Modifier.size(16.dp)); Text("Add")
                                }
                            }
                        }
                    }
                }
                if (trip.plan.notes.isNotEmpty()) item {
                    Column(Modifier.padding(20.dp)) { trip.plan.notes.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
                }
            }
        }
    }
}

private fun move(layout: List<List<String>>, day: Int, key: String?, by: Int): List<List<String>>? {
    if (key == null) return null
    val list = layout[day].toMutableList()
    val i = list.indexOf(key)
    val j = i + by
    if (i < 0) return null
    if (j in list.indices) {
        list[i] = list[j].also { list[j] = list[i] }
        return layout.mapIndexed { n, d -> if (n == day) list else d }
    }
    // past the end of the day: move to the next or previous day
    val other = day + by
    if (other !in layout.indices) return null
    return layout.mapIndexed { n, d ->
        when (n) {
            day -> d - key
            other -> if (by > 0) listOf(key) + d else d + key
            else -> d
        }
    }
}

@Composable
private fun DayHeader(day: TripDay, onMap: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 22.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Day ${day.n}" + (day.title?.let { ": $it" } ?: ""), style = MaterialTheme.typography.titleLarge)
            Text(listOfNotNull(day.date?.let { runCatching { LocalDate.parse(it).format(DateTimeFormatter.ofPattern("EEE d MMM")) }.getOrNull() },
                if (day.start != null && day.end != null) "${day.start} to ${day.end}" else null,
                day.drive_min?.let { "${minutes(it)} travelling" }).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (day.maps != null) TextButton(onClick = onMap) { Icon(Icons.Filled.Map, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("Route") }
    }
}

@Composable
private fun StopRow(s: TripItem, editing: Boolean, onOpen: () -> Unit, onUp: () -> Unit, onDown: () -> Unit, onRemove: () -> Unit) {
    if (s.kind == "break") {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(s.at.orEmpty(), style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(52.dp))
            Icon(Icons.Filled.Restaurant, null, tint = Brand.Muted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(s.name.ifBlank { "Break" } + (s.stay?.let { " · ${minutes(it)}" } ?: ""), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
        s.leg?.min?.let { m ->
            Row(Modifier.padding(start = 52.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DirectionsCar, null, tint = Brand.Muted, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(minutes(m) + (s.leg?.km?.let { k -> " · ${"%.1f".format(k)} km" } ?: "") + if (s.leg?.source == "estimate") " (estimate)" else "",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card(padding = PaddingValues(10.dp)) {
            Row(Modifier.clickable(onClick = onOpen), verticalAlignment = Alignment.CenterVertically) {
                Text(s.at.orEmpty(), style = MaterialTheme.typography.labelLarge, color = Brand.HibiscusDark, modifier = Modifier.width(48.dp))
                PhotoBox(s.photo, Modifier.size(58.dp).clip(RoundedCornerShape(12.dp)), s.name)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(listOfNotNull(s.sub, s.stay?.let { "about ${minutes(it)}" }).joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (editing) {
                    Column {
                        IconButton(onClick = onUp, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.KeyboardArrowUp, "Move earlier") }
                        IconButton(onClick = onDown, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.KeyboardArrowDown, "Move later") }
                    }
                    IconButton(onClick = onRemove) { Icon(Icons.Filled.Close, "Remove") }
                }
            }
        }
    }
}

/* ---------------------------------------------------------- day out near me */

@OptIn(ExperimentalLayoutApi::class)
@SuppressLint("MissingPermission")
@Composable
fun DayOutScreen(nav: NavHostController, back: () -> Unit) {
    val app = App.instance
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var lat by rememberSaveable { mutableStateOf<Double?>(null) }
    var lon by rememberSaveable { mutableStateOf<Double?>(null) }
    var label by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<DestCard>>(emptyList()) }
    var slot by rememberSaveable { mutableStateOf("morning") }
    var reach by rememberSaveable { mutableIntStateOf(90) }
    var transport by rememberSaveable { mutableStateOf("car") }
    var who by rememberSaveable { mutableStateOf("couple") }
    var vibes by rememberSaveable { mutableStateOf(listOf<String>()) }
    var busy by remember { mutableStateOf(false) }
    var locating by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<DayOut?>(null) }

    fun locate() {
        locating = true; error = null
        scope.launch {
            try {
                val client = LocationServices.getFusedLocationProviderClient(ctx)
                val loc = client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, CancellationTokenSource().token).await()
                    ?: client.lastLocation.await()
                if (loc == null) error = "Could not find your location. Turn on location, or type a place instead."
                else { lat = loc.latitude; lon = loc.longitude; label = "Your location" }
            } catch (e: Exception) { error = "Could not find your location. Type a place instead." } finally { locating = false }
        }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.any { it }) locate() else error = "Location is off for inoutin. You can type a place instead."
    }
    LaunchedEffect(query) {
        if (query.trim().length < 2) { hits = emptyList(); return@LaunchedEffect }
        delay(250)
        hits = runCatching { app.api.search(query.trim()).destinations }.getOrDefault(emptyList())
    }

    val r = result
    if (r != null) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            BackBar("Ideas for your day out", { result = null })
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                item {
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        Text(r.headline, style = MaterialTheme.typography.titleMedium)
                        Text("From $label", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (r.results.isEmpty()) item {
                    EmptyState(Icons.Outlined.CloudOff, "Nothing fits yet", "Try a longer travel time or fewer interests.", "Change my answers") { result = null }
                }
                items(r.results, key = { it.name + (it.ref_id ?: 0) }) { x ->
                    Card(Modifier.padding(horizontal = 20.dp, vertical = 7.dp), padding = PaddingValues(0.dp)) {
                        Column(Modifier.clickable {
                            when (x.ref_type) {
                                "attraction" -> x.ref_id?.let { nav.navigate(Routes.thing(it)) }
                                "destination" -> x.ref_id?.let { nav.navigate(Routes.dest(it)) }
                                else -> x.url?.let { openUrl(ctx, it) }
                            }
                        }) {
                            PhotoBox(x.photo, Modifier.fillMaxWidth().aspectRatio(2.2f), x.name)
                            Column(Modifier.padding(14.dp)) {
                                Text(x.name, style = MaterialTheme.typography.titleMedium)
                                Text(listOfNotNull(x.sub, x.travel?.min?.let { "${minutes(it)} away" + if (x.travel?.source == "estimate") " (estimate)" else "" }).joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                x.desc?.let { Text(it.replaceFirstChar { c -> c.uppercase() }, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp)) }
                                if (x.why.isNotEmpty()) Text("Good for " + x.why.joinToString(", "), style = MaterialTheme.typography.labelMedium, color = Brand.HibiscusDark, modifier = Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                }
                if (r.notes.isNotEmpty()) item { Column(Modifier.padding(20.dp)) { r.notes.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } } }
            }
        }
        return
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        BackBar("Day out near me", back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Text("Tell us where you start and how far you want to go. We suggest places that fit, with travel times.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Label("Starting from")
            if (lat != null) {
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Row(Modifier.padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, style = MaterialTheme.typography.titleSmall, color = Brand.HibiscusDark)
                        IconButton(onClick = { lat = null; lon = null; label = "" }) { Icon(Icons.Filled.Close, "Change", tint = Brand.HibiscusDark) }
                    }
                }
            } else {
                Button(enabled = !locating, onClick = {
                    val ok = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (ok) locate() else permission.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.MyLocation, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text(if (locating) "Finding you..." else "Use my location")
                }
                Text("Your location is only used to plan this outing. We do not store it.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp, bottom = 10.dp))
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = { Text("Or type a town or city") }, singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, null) }, shape = RoundedCornerShape(14.dp))
                hits.take(5).forEach { h ->
                    Text("${h.name}, ${h.country.orEmpty()}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxWidth().clickable {
                        scope.launch {
                            try { val d = app.api.destination(h.id); lat = d.lat; lon = d.lon; label = "${d.name}, ${d.country}"; query = ""; hits = emptyList() }
                            catch (e: ApiException) { error = e.message }
                        }
                    }.padding(vertical = 12.dp))
                }
            }
            Label("When?")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("morning" to "Morning", "afternoon" to "Afternoon", "evening" to "Evening", "full" to "Full day").forEach { (k, l) ->
                    FilterChip(selected = slot == k, onClick = { slot = k }, label = { Text(l) })
                }
            }
            Label("How far will you travel each way?")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 60, 90, 120, 180).forEach { m -> FilterChip(selected = reach == m, onClick = { reach = m }, label = { Text(minutes(m)) }) }
            }
            Label("Getting there")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("car" to "Car", "two-wheeler" to "Two-wheeler", "transit" to "Bus or train", "cab" to "Taxi").forEach { (k, l) ->
                    FilterChip(selected = transport == k, onClick = { transport = k }, label = { Text(l) })
                }
            }
            Label("Who is going?")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                whoOptions.forEach { (k, l) -> FilterChip(selected = who == k, onClick = { who = k }, label = { Text(l) }) }
            }
            Label("In the mood for (up to 3)")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                defaultVibes.forEach { (k, l) ->
                    FilterChip(selected = k in vibes, onClick = { vibes = if (k in vibes) vibes - k else if (vibes.size < 3) vibes + k else vibes }, label = { Text(l) })
                }
            }
            error?.let { Spacer(Modifier.height(14.dp)); Notice(it) }
            Spacer(Modifier.height(90.dp))
        }
        Box(Modifier.padding(16.dp)) {
            Button(enabled = lat != null && !busy, modifier = Modifier.fillMaxWidth().height(52.dp), onClick = {
                busy = true; error = null
                scope.launch {
                    try {
                        result = app.api.dayOut(lat!!, lon!!, label, slot, reach, transport, if (who == "family") "family-kids" else who, vibes, java.util.TimeZone.getDefault().id)
                    } catch (e: ApiException) { error = e.message } finally { busy = false }
                }
            }) { Text(if (busy) "Finding ideas..." else if (lat != null) "Find ideas" else "Choose where you start") }
        }
    }
}
