package com.inoutin.app.ui.blog

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import com.inoutin.app.App
import com.inoutin.app.BuildConfig
import com.inoutin.app.Routes
import com.inoutin.app.data.ApiException
import com.inoutin.app.data.BlogCategory
import com.inoutin.app.data.PostCard
import com.inoutin.app.ui.common.BackBar
import com.inoutin.app.ui.common.LoadContent
import com.inoutin.app.ui.common.PhotoBox
import com.inoutin.app.ui.common.openUrl
import com.inoutin.app.ui.common.rememberLoader
import com.inoutin.app.ui.common.share
import com.inoutin.app.ui.common.shortDate
import com.inoutin.app.ui.home.PostRow
import com.inoutin.app.ui.theme.Brand

@Composable
fun BlogScreen(nav: NavHostController, back: () -> Unit) {
    val api = App.instance.api
    var cat by rememberSaveable { mutableStateOf<String?>(null) }
    val rows = remember(cat) { mutableStateListOf<PostCard>() }
    var cats by remember { mutableStateOf<List<BlogCategory>>(emptyList()) }
    var page by remember(cat) { mutableIntStateOf(0) }
    var more by remember(cat) { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    suspend fun next() {
        if (busy || !more) return
        busy = true
        try { val r = api.blog(page + 1, cat); rows += r.items; more = r.more; page += 1; if (cats.isEmpty()) cats = r.categories; err = null }
        catch (e: ApiException) { err = e.message } finally { busy = false }
    }
    LaunchedEffect(cat) { next() }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BackBar("Travel blog", back)
        if (cats.isNotEmpty()) LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected = cat == null, onClick = { cat = null }, label = { Text("All") }) }
            items(cats, key = { it.slug }) { c -> FilterChip(selected = cat == c.slug, onClick = { cat = c.slug }, label = { Text(c.name) }) }
        }
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            itemsIndexed(rows, key = { _, p -> p.slug }) { i, p ->
                if (i == 0 && cat == null) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                        PhotoBox(p.cover, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(20.dp)), p.cover_alt)
                        Spacer(Modifier.height(10.dp))
                        p.category?.let { Text(it.uppercase(), style = MaterialTheme.typography.labelSmall, color = Brand.HibiscusDark) }
                        Text(p.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 2.dp))
                        p.excerpt?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        AssistChip(onClick = { nav.navigate(Routes.post(p.slug)) }, label = { Text("Read the story") })
                    }
                } else PostRow(p) { nav.navigate(Routes.post(p.slug)) }
                if (i >= rows.size - 3) LaunchedEffect(rows.size) { next() }
            }
            item {
                Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    if (busy) CircularProgressIndicator(color = Brand.Hibiscus) else err?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PostScreen(nav: NavHostController, slug: String, back: () -> Unit) {
    val ctx = LocalContext.current
    val loader = rememberLoader("post-$slug") { App.instance.api.post(slug) }
    val dark = isSystemInDarkTheme()
    LoadContent(loader, Modifier.statusBarsPadding()) { p ->
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            BackBar(p.category ?: "Travel blog", back) {
                IconButton(onClick = { share(ctx, p.title, p.url) }) { Icon(Icons.Filled.Share, "Share") }
            }
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text(p.title, style = MaterialTheme.typography.headlineMedium)
                    p.excerpt?.let { Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp)) }
                    Text(listOfNotNull(p.author?.let { "By $it" }, shortDate(p.published_at), "${p.reading_min} min read").joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 10.dp))
                }
                if (p.cover != null) {
                    PhotoBox(p.cover.replace("?s=m", ""), Modifier.fillMaxWidth().aspectRatio(16f / 9f), p.cover_alt)
                    p.cover_credit?.let { Text("Photo: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) }
                }
                // the article body is cleaned HTML from inoutin.com, shown without scripts
                val css = """
                    body{font-family:sans-serif;font-size:17px;line-height:1.7;color:${if (dark) "#ECEDF5" else "#1E2138"};background:transparent;margin:0;padding:8px 20px 24px}
                    h2{font-size:22px;line-height:1.25;margin:28px 0 8px} h3{font-size:19px} a{color:${if (dark) "#FF8FB1" else "#B3134A"}}
                    img{max-width:100%;height:auto;border-radius:14px} figure{margin:20px 0} figcaption{font-size:13px;color:#6B6F88;text-align:center}
                    blockquote{margin:20px 0;padding:6px 16px;border-left:4px solid #F0306E;background:${if (dark) "#1C2042" else "#FFF5F8"};border-radius:0 12px 12px 0}
                    ul,ol{padding-left:22px} li{margin:6px 0}
                """.trimIndent()
                val html = "<!DOCTYPE html><html><head><meta name=viewport content='width=device-width,initial-scale=1'><style>$css</style></head><body>${p.body_html}</body></html>"
                AndroidView(factory = { c ->
                    WebView(c).apply {
                        setBackgroundColor(0)
                        settings.javaScriptEnabled = false
                        settings.allowFileAccess = false
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                                val u = request.url.toString()
                                val m = Regex("^${Regex.escape(BuildConfig.SITE)}/blog/([a-z0-9-]+)$").find(u)
                                if (m != null) nav.navigate(Routes.post(m.groupValues[1])) else openUrl(c, u)
                                return true
                            }
                        }
                        loadDataWithBaseURL(BuildConfig.SITE, html, "text/html", "utf-8", null)
                    }
                }, modifier = Modifier.fillMaxWidth())
                if (p.places.isNotEmpty()) {
                    Text("Places in this story", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 8.dp))
                    p.places.forEach { pl ->
                        AssistChip(onClick = { nav.navigate(Routes.dest(pl.id)) }, label = { Text("${pl.name}, ${pl.country}") }, modifier = Modifier.padding(horizontal = 20.dp))
                    }
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}
