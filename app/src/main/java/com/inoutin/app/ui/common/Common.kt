package com.inoutin.app.ui.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import com.inoutin.app.data.ApiException
import com.inoutin.app.data.Photo
import com.inoutin.app.data.Rating
import com.inoutin.app.ui.theme.Brand
import kotlinx.coroutines.launch

/* ---------------------------------------------------------------- loading */

sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Ok<T>(val data: T) : Load<T>
    data class Err(val message: String, val offline: Boolean) : Load<Nothing>
}

/** Loads one thing for a screen, keeps it across rotation, and can reload */
class Loader<T>(private val fetch: suspend () -> T) : ViewModel() {
    var state by mutableStateOf<Load<T>>(Load.Loading)
        private set

    init { reload() }

    fun reload(quiet: Boolean = false) {
        if (!quiet) state = Load.Loading
        viewModelScope.launch {
            state = try {
                Load.Ok(fetch())
            } catch (e: ApiException) {
                Load.Err(e.message, e.code == "offline")
            } catch (e: Exception) {
                Load.Err("Something went wrong. Please try again.", false)
            }
        }
    }

    fun set(value: T) { state = Load.Ok(value) }
}

@Composable
fun <T> rememberLoader(key: String, fetch: suspend () -> T): Loader<T> = viewModel(key = key) { Loader(fetch) }

@Composable
fun <T> LoadContent(loader: Loader<T>, modifier: Modifier = Modifier, content: @Composable (T) -> Unit) {
    when (val s = loader.state) {
        is Load.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Brand.Hibiscus) }
        is Load.Err -> ErrorState(s.message, s.offline, modifier) { loader.reload() }
        is Load.Ok -> content(s.data)
    }
}

@Composable
fun ErrorState(message: String, offline: Boolean, modifier: Modifier = Modifier, retry: () -> Unit) {
    Column(modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        IconBadge(if (offline) Icons.Filled.CloudOff else Icons.Outlined.Image, size = 64.dp)
        Spacer(Modifier.height(16.dp))
        Text(if (offline) "You are offline" else "Could not load this", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(18.dp))
        Button(onClick = retry) { Text("Try again") }
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, text: String, action: String? = null, modifier: Modifier = Modifier, onAction: () -> Unit = {}) {
    Column(modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        IconBadge(icon, size = 68.dp)
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(18.dp))
            Button(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
fun IconBadge(icon: ImageVector, size: Dp = 44.dp, tint: Color = Brand.HibiscusDark, bg: Color = MaterialTheme.colorScheme.primaryContainer) {
    Box(Modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.45f))
    }
}

/* ----------------------------------------------------------------- photos */

private val placeholder = Brush.linearGradient(listOf(Color(0xFFFFE7EF), Color(0xFFE6EEFF)))

/** A photo, or a soft placeholder when there is none */
@Composable
fun PhotoBox(url: String?, modifier: Modifier = Modifier, description: String? = null) {
    Box(modifier.background(placeholder), contentAlignment = Alignment.Center) {
        if (url == null) {
            Icon(Icons.Outlined.Image, null, tint = Brand.Hibiscus.copy(alpha = 0.45f), modifier = Modifier.size(32.dp))
        } else {
            SubcomposeAsyncImage(model = url, contentDescription = description, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(),
                error = { Icon(Icons.Outlined.Image, null, tint = Brand.Hibiscus.copy(alpha = 0.45f), modifier = Modifier.size(32.dp)) })
        }
    }
}

/** Every photo is shown with its author and licence, linked to the licence */
@Composable
fun CreditLine(photo: Photo?, modifier: Modifier = Modifier) {
    if (photo == null || photo.credit.isBlank()) return
    val ctx = LocalContext.current
    Text(photo.credit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis,
        modifier = modifier.then(if (photo.license_url != null) Modifier.clickable { openUrl(ctx, photo.license_url) } else Modifier))
}

/* ---------------------------------------------------------------- ratings */

@Composable
fun Stars(value: Double, size: Dp = 16.dp) {
    Row {
        for (i in 1..5) {
            val icon = when {
                value >= i -> Icons.Filled.Star
                value >= i - 0.5 -> Icons.Filled.StarHalf
                else -> Icons.Filled.StarOutline
            }
            Icon(icon, null, tint = if (value >= i - 0.5) Brand.Star else Brand.Line, modifier = Modifier.size(size))
        }
    }
}

@Composable
fun RatingRow(r: Rating?, small: Boolean = false) {
    if (r == null) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Stars(r.avg, if (small) 13.dp else 16.dp)
        Spacer(Modifier.width(6.dp))
        Text("${"%.1f".format(r.avg)} (${r.count})", style = if (small) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}



/* ------------------------------------------------------------------ cards */

@Composable
fun SectionHeader(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 22.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (action != null) TextButton(onClick = onAction) { Text(action, color = Brand.HibiscusDark) }
    }
}

/** A photo card for horizontal rows */
@Composable
fun PhotoCard(title: String, sub: String?, photo: Photo?, rating: Rating? = null, width: Dp = 210.dp, fill: Boolean = false, onClick: () -> Unit) {
    Column((if (fill) Modifier.fillMaxWidth() else Modifier.width(width)).clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick)) {
        PhotoBox(photo?.url, Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(18.dp)), title)
        Spacer(Modifier.height(8.dp))
        // padded so the card's rounded bottom corners never clip the text
        Column(Modifier.padding(start = 6.dp, end = 6.dp, bottom = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!sub.isNullOrBlank()) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            RatingRow(rating, small = true)
        }
    }
}

/** A list row with a square photo */
@Composable
fun ListCard(title: String, sub: String?, photo: String?, rating: Rating? = null, badge: String? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        PhotoBox(photo, Modifier.size(76.dp).clip(RoundedCornerShape(14.dp)), title)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            if (badge != null) Text(badge.uppercase(), style = MaterialTheme.typography.labelSmall, color = Brand.HibiscusDark)
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!sub.isNullOrBlank()) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            RatingRow(rating, small = true)
        }
    }
}

@Composable
fun Pill(text: String, color: Color = MaterialTheme.colorScheme.secondaryContainer, textColor: Color = MaterialTheme.colorScheme.onSecondaryContainer) {
    Surface(shape = RoundedCornerShape(99.dp), color = color) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = textColor, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
    }
}

@Composable
fun Card(modifier: Modifier = Modifier, padding: PaddingValues = PaddingValues(18.dp), content: @Composable () -> Unit) {
    Box(modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
        .background(MaterialTheme.colorScheme.surface).padding(padding)) { content() }
}

@Composable
fun Notice(text: String, good: Boolean = false, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = if (good) Color(0xFFECFBF4) else Color(0xFFFFF4DB)) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = if (good) Color(0xFF0B5A43) else Color(0xFF7A4A00), modifier = Modifier.padding(14.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackBar(title: String, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier) { Text(text, fontWeight = FontWeight.Bold) }
}

/* ------------------------------------------------------------------ links */

/** Opens a web page in an in-app browser tab (partner sites, the website, licences) */
fun openUrl(ctx: Context, url: String) {
    val intent = CustomTabsIntent.Builder()
        .setDefaultColorSchemeParams(CustomTabColorSchemeParams.Builder().setToolbarColor(0xFFFFFFFF.toInt()).build())
        .setShowTitle(true)
        .build()
    try {
        intent.launchUrl(ctx, Uri.parse(url))
    } catch (e: ActivityNotFoundException) {
        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
}

/** Opens a place in the phone's map app */
fun openMap(ctx: Context, lat: Double, lon: Double, label: String) {
    val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon(${Uri.encode(label)})")
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (e: ActivityNotFoundException) {
        openUrl(ctx, "https://www.openstreetmap.org/?mlat=$lat&mlon=$lon#map=15/$lat/$lon")
    }
}

fun share(ctx: Context, title: String, url: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_SUBJECT, title).putExtra(Intent.EXTRA_TEXT, "$title\n$url")
    ctx.startActivity(Intent.createChooser(send, "Share"))
}

fun call(ctx: Context, phone: String) {
    runCatching { ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.filter { it.isDigit() || it == '+' }))) }
}

/** "2026-12-14T05:11:38Z" as "14 Dec 2026" */
fun shortDate(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return runCatching {
        val d = java.time.OffsetDateTime.parse(iso)
        d.format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy"))
    }.getOrDefault(iso.take(10))
}

/** "2025-03" as "March 2025" */
fun monthName(ym: String?): String {
    if (ym.isNullOrBlank() || ym.length < 7) return ""
    return runCatching { java.time.YearMonth.parse(ym.take(7)).format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")) }.getOrDefault(ym)
}

fun minutes(m: Int?): String {
    if (m == null) return ""
    return if (m < 60) "$m min" else "${m / 60} h" + (if (m % 60 > 0) " ${m % 60} min" else "")
}
