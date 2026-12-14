package com.inoutin.app.ui.place

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.inoutin.app.App
import com.inoutin.app.Routes
import com.inoutin.app.data.ApiException
import com.inoutin.app.data.Photo
import com.inoutin.app.data.Rating
import com.inoutin.app.data.ReviewBlock
import com.inoutin.app.ui.home.PostRow
import com.inoutin.app.ui.common.BackBar
import com.inoutin.app.ui.common.CreditLine
import com.inoutin.app.ui.common.ListCard
import com.inoutin.app.ui.common.LoadContent
import com.inoutin.app.ui.common.Notice
import com.inoutin.app.ui.common.PhotoBox
import com.inoutin.app.ui.common.PhotoCard
import com.inoutin.app.ui.common.RatingRow
import com.inoutin.app.ui.common.SectionHeader
import com.inoutin.app.ui.common.call
import com.inoutin.app.ui.common.openMap
import com.inoutin.app.ui.common.openUrl
import com.inoutin.app.ui.common.rememberLoader
import com.inoutin.app.ui.common.share
import com.inoutin.app.ui.reviews.ReviewCard
import com.inoutin.app.ui.theme.Brand

/** Big photo with a back button and share on top, the credit under it */
@Composable
fun Hero(photo: Photo?, title: String, back: () -> Unit, shareUrl: String) {
    val ctx = LocalContext.current
    Box {
        PhotoBox(photo?.url, Modifier.fillMaxWidth().aspectRatio(4f / 3f), title)
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp)) {
            RoundIcon(Icons.AutoMirrored.Filled.ArrowBack, "Back", back)
            Spacer(Modifier.weight(1f))
            RoundIcon(Icons.Filled.Share, "Share") { share(ctx, title, shareUrl) }
        }
    }
    CreditLine(photo, Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
}

@Composable
private fun RoundIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.92f), contentColor = Brand.Ink)) {
        Icon(icon, contentDescription = label)
    }
}

@Composable
fun TitleBlock(kicker: String?, title: String, sub: String?, rating: Rating?) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
        if (!kicker.isNullOrBlank()) Text(kicker.uppercase(), style = MaterialTheme.typography.labelSmall, color = Brand.HibiscusDark)
        Text(title, style = MaterialTheme.typography.headlineMedium)
        if (!sub.isNullOrBlank()) Text(sub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (rating != null) { Spacer(Modifier.height(6.dp)); RatingRow(rating) }
    }
}

@Composable
fun InfoRow(icon: ImageVector, text: String, onClick: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 20.dp, vertical = 9.dp),
        verticalAlignment = Alignment.Top) {
        Icon(icon, null, tint = Brand.HibiscusDark, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = if (onClick != null) Brand.HibiscusDark else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f))
    }
}

@Composable
fun ActionsRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) { content() }
}

@Composable
fun ReviewsSection(nav: NavHostController, type: String, id: Int, name: String, block: ReviewBlock) {
    SectionHeader("Reviews" + if (block.total > 0) " (${block.total})" else "", if (block.total > block.items.size) "See all" else null) {
        nav.navigate(Routes.reviews(type, id, name))
    }
    val mine = block.mine
    Column(Modifier.padding(horizontal = 20.dp)) {
        if (mine != null) {
            Notice(when (mine.status) {
                "published" -> "Your review is live."
                "pending" -> "Your review is waiting for a person to read it."
                else -> "Your review is not published" + (mine.reason?.let { ": $it" } ?: ".")
            }, good = mine.status == "published")
            Spacer(Modifier.height(10.dp))
        }
        OutlinedButton(onClick = { nav.navigate(Routes.write(type, id, name)) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.RateReview, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (mine != null) "Edit your review" else "Write a review")
        }
        if (block.items.isEmpty()) {
            Text("No reviews yet. Been here? Be the first to help other travellers.", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp))
        }
    }
    block.items.take(3).forEach { r -> ReviewCard(r, Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) }
}

/* ------------------------------------------------------------- destination */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DestinationScreen(nav: NavHostController, id: Int, back: () -> Unit) {
    val loader = rememberLoader("dest-$id") { App.instance.api.destination(id) }
    val ctx = LocalContext.current
    LoadContent(loader, Modifier.statusBarsPadding()) { d ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
            item { Hero(d.photo, d.name, back, d.url) }
            item { TitleBlock(d.type, d.name, d.country, d.rating) }
            item {
                ActionsRow {
                    Button(onClick = { nav.navigate(Routes.planFor(d.id, d.name)) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.CalendarMonth, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Plan a trip")
                    }
                    OutlinedButton(onClick = { openMap(ctx, d.lat, d.lon, d.name) }) {
                        Icon(Icons.Filled.Map, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Map")
                    }
                }
            }
            val about = d.summary ?: d.description
            if (!about.isNullOrBlank()) item {
                Text(about, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            }
            if (d.things.isNotEmpty()) {
                item {
                    SectionHeader("Things to do (${d.things_count})", if (d.things_count > d.things.size) "See all" else null) { nav.navigate(Routes.list("things", d.id, d.name)) }
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(d.things, key = { it.id }) { t -> PhotoCard(t.name, t.category?.replaceFirstChar { it.uppercase() }, t.photo, t.rating, width = 180.dp) { nav.navigate(Routes.thing(t.id)) } }
                    }
                }
            }
            if (d.restaurants.isNotEmpty()) {
                item { SectionHeader("Places to eat (${d.restaurants_count})", "See all") { nav.navigate(Routes.list("restaurants", d.id, d.name)) } }
                items(d.restaurants.take(5), key = { "r" + it.id }) { r ->
                    ListCard(r.name, r.cuisine ?: r.kind?.replaceFirstChar { it.uppercase() }, r.photo?.url, r.rating) { nav.navigate(Routes.rest(r.id)) }
                }
            }
            item { ReviewsSection(nav, "destination", d.id, d.name, d.reviews) }
            if (d.posts.isNotEmpty()) {
                item { SectionHeader("From the blog") }
                items(d.posts, key = { "p" + it.slug }) { p -> PostRow(p) { nav.navigate(Routes.post(p.slug)) } }
            }
        }
    }
}

/* ------------------------------------------------------------ thing to do */

@Composable
fun ThingScreen(nav: NavHostController, id: Int, back: () -> Unit) {
    val loader = rememberLoader("thing-$id") { App.instance.api.thing(id) }
    val ctx = LocalContext.current
    LoadContent(loader, Modifier.statusBarsPadding()) { t ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
            item { Hero(t.photo, t.name, back, t.url) }
            item { TitleBlock(if (t.heritage) "World Heritage" else t.type ?: t.category, t.name, listOfNotNull(t.destination?.name, t.country).joinToString(", "), t.rating) }
            item {
                ActionsRow {
                    if (t.lat != null && t.lon != null) {
                        Button(onClick = { openMap(ctx, t.lat, t.lon, t.name) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Map, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Directions")
                        }
                    }
                    t.destination?.let { dd ->
                        OutlinedButton(onClick = { nav.navigate(Routes.planFor(dd.id, dd.name)) }) { Text("Plan ${dd.name}") }
                    }
                }
            }
            val about = t.summary ?: t.description
            if (!about.isNullOrBlank()) item { Text(about, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) }
            t.website?.let { w -> item { InfoRow(Icons.Filled.Language, "Official website") { openUrl(ctx, w) } } }
            item { ReviewsSection(nav, "attraction", t.id, t.name, t.reviews) }
            if (t.nearby.isNotEmpty()) {
                item {
                    SectionHeader("Nearby")
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(t.nearby, key = { it.id }) { n -> PhotoCard(n.name, n.category?.replaceFirstChar { it.uppercase() }, n.photo, n.rating, width = 170.dp) { nav.navigate(Routes.thing(n.id)) } }
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------- restaurant */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestaurantScreen(nav: NavHostController, id: Int, back: () -> Unit) {
    val loader = rememberLoader("rest-$id") { App.instance.api.restaurant(id) }
    val ctx = LocalContext.current
    LoadContent(loader, Modifier.statusBarsPadding()) { r ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
            item { Hero(r.photo, r.name, back, r.url) }
            item { TitleBlock(r.cuisine ?: r.kind, r.name, listOfNotNull(r.destination?.name, r.country).joinToString(", "), r.rating) }
            if (r.diets.isNotEmpty()) item {
                FlowRow(Modifier.padding(horizontal = 20.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    r.diets.forEach { com.inoutin.app.ui.common.Pill(it) }
                }
            }
            item {
                ActionsRow {
                    Button(onClick = { openMap(ctx, r.lat, r.lon, r.name) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Map, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Directions")
                    }
                    r.phone?.let { p -> OutlinedButton(onClick = { call(ctx, p) }) { Icon(Icons.Filled.Call, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Call") } }
                }
            }
            if (r.book.isNotEmpty()) item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                    r.book.forEach { b ->
                        Button(onClick = { openUrl(ctx, b.url) }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Icon(Icons.Filled.CalendarMonth, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Reserve on ${b.name}")
                        }
                    }
                    Text("Booking happens on the partner's site. inoutin may earn a commission, at no extra cost to you.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            r.description?.let { item { Text(it, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) } }
            item { Spacer(Modifier.height(6.dp)) }
            r.address?.let { a -> item { InfoRow(Icons.Filled.Place, a) } }
            if (r.hours.isNotEmpty()) item { InfoRow(Icons.Filled.Schedule, r.hours.joinToString("\n")) }
            r.website?.let { w -> item { InfoRow(Icons.Filled.Language, "Website") { openUrl(ctx, w) } } }
            item {
                Text("Restaurant details from OpenStreetMap contributors. Check opening hours with the restaurant before you go.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            }
            item { ReviewsSection(nav, "restaurant", r.id, r.name, r.reviews) }
        }
    }
}

/* -------------------------------------------------------------- full lists */

@Composable
fun ListScreen(nav: NavHostController, kind: String, destId: Int, name: String, back: () -> Unit) {
    val api = App.instance.api
    val rows = remember { mutableStateListOf<Triple<Int, String, Triple<String?, String?, Rating?>>>() }
    var page by remember { mutableIntStateOf(0) }
    var more by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    suspend fun next() {
        if (busy || !more) return
        busy = true
        try {
            val p = page + 1
            if (kind == "things") {
                val r = api.destinationThings(destId, p)
                rows += r.items.map { Triple(it.id, it.name, Triple(it.category?.replaceFirstChar { c -> c.uppercase() }, it.photo?.url, it.rating)) }
                more = r.more
            } else {
                val r = api.destinationRestaurants(destId, p)
                rows += r.items.map { Triple(it.id, it.name, Triple(it.cuisine ?: it.kind, it.photo?.url, it.rating)) }
                more = r.more
            }
            page = p
            err = null
        } catch (e: ApiException) { err = e.message } finally { busy = false }
    }
    LaunchedEffect(Unit) { if (page == 0) next() }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BackBar((if (kind == "things") "Things to do in " else "Places to eat in ") + name, back)
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            itemsIndexed(rows, key = { _, r -> r.first }) { i, r ->
                ListCard(r.second, r.third.first, r.third.second, r.third.third) { nav.navigate(if (kind == "things") Routes.thing(r.first) else Routes.rest(r.first)) }
                if (i >= rows.size - 4) LaunchedEffect(rows.size) { next() }
            }
            item {
                Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    when {
                        busy -> CircularProgressIndicator(color = Brand.Hibiscus)
                        err != null -> Text(err!!, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
