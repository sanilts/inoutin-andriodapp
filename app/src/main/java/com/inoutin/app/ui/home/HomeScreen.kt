package com.inoutin.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.inoutin.app.App
import com.inoutin.app.R
import com.inoutin.app.Routes
import com.inoutin.app.data.PostCard
import com.inoutin.app.ui.common.LoadContent
import com.inoutin.app.ui.common.PhotoBox
import com.inoutin.app.ui.common.PhotoCard
import com.inoutin.app.ui.common.SectionHeader
import com.inoutin.app.ui.common.rememberLoader
import com.inoutin.app.ui.common.shortDate
import com.inoutin.app.ui.theme.Brand

@Composable
fun HomeScreen(nav: NavHostController) {
    val app = App.instance
    val loader = rememberLoader("home") { app.api.home() }
    val user by app.session.user.collectAsState(initial = null)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFFFFE9F0), Color(0xFFF3ECFF), MaterialTheme.colorScheme.background)))
                .windowInsetsPadding(WindowInsets.statusBars).padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)) {
                Column {
                    Icon(painterResource(R.drawable.logo_wordmark), contentDescription = "inoutin", tint = Color.Unspecified, modifier = Modifier.height(30.dp))
                    Spacer(Modifier.height(18.dp))
                    Text(user?.let { "Hi ${it.name.substringBefore(' ')}, where to next?" } ?: "Where to next?", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(6.dp))
                    Text("Trip plans with real travel times, things to do and honest reviews.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    Surface(onClick = { nav.navigate(Routes.SEARCH) }, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(10.dp))
                            Text("Search places, things to do, restaurants", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Action(Icons.Filled.Map, "Plan a trip", "Day by day", Modifier.weight(1f)) { nav.navigate(Routes.PLAN) }
                        Action(Icons.Filled.NearMe, "Day out near me", "From where you are", Modifier.weight(1f)) { nav.navigate(Routes.DAYOUT) }
                    }
                }
            }
        }
        item {
            LoadContent(loader, Modifier.height(320.dp)) { home ->
                Column {
                    if (home.featured.isNotEmpty()) {
                        SectionHeader("Popular places", "See all") { nav.navigate(Routes.EXPLORE) }
                        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(home.featured, key = { it.id }) { d ->
                                PhotoCard(d.name, d.country, d.photo, d.rating) { nav.navigate(Routes.dest(d.id)) }
                            }
                        }
                    }
                    if (home.things.isNotEmpty()) {
                        SectionHeader("Top things to do")
                        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(home.things, key = { it.id }) { t ->
                                PhotoCard(t.name, t.where, t.photo, t.rating, width = 180.dp) { nav.navigate(Routes.thing(t.id)) }
                            }
                        }
                    }
                    if (home.posts.isNotEmpty()) {
                        SectionHeader("From the travel blog", "All stories") { nav.navigate(Routes.BLOG) }
                        home.posts.forEach { p -> PostRow(p) { nav.navigate(Routes.post(p.slug)) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun Action(icon: ImageVector, title: String, sub: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(18.dp), color = Brand.HibiscusButton) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
fun PostRow(p: PostCard, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        PhotoBox(p.cover, Modifier.width(118.dp).aspectRatio(4f / 3f).clip(RoundedCornerShape(14.dp)), p.cover_alt)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            p.category?.let { Text(it.uppercase(), style = MaterialTheme.typography.labelSmall, color = Brand.HibiscusDark) }
            Text(p.title, style = MaterialTheme.typography.titleSmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text(listOf(shortDate(p.published_at), "${p.reading_min} min read").filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
