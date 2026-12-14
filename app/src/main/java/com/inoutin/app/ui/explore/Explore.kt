package com.inoutin.app.ui.explore

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.inoutin.app.App
import com.inoutin.app.Routes
import com.inoutin.app.data.ApiException
import com.inoutin.app.data.SearchResult
import com.inoutin.app.ui.common.BackBar
import com.inoutin.app.ui.common.EmptyState
import com.inoutin.app.ui.common.ListCard
import com.inoutin.app.ui.common.LoadContent
import com.inoutin.app.ui.common.PhotoBox
import com.inoutin.app.ui.common.PhotoCard
import com.inoutin.app.ui.common.rememberLoader
import kotlinx.coroutines.delay

@Composable
fun ExploreScreen(nav: NavHostController) {
    val loader = rememberLoader("countries") { App.instance.api.countries() }
    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
            Text("Explore", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(12.dp))
            Surface(onClick = { nav.navigate(Routes.SEARCH) }, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(10.dp))
                    Text("Search a place", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        LoadContent(loader) { data ->
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                data.continents.forEach { c ->
                    item(key = "h-" + c.continent) {
                        Text(c.continent, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 20.dp, top = 22.dp, bottom = 8.dp))
                    }
                    items(c.countries, key = { it.slug }) { k ->
                        Row(Modifier.fillMaxWidth().clickable { nav.navigate(Routes.country(k.slug)) }.padding(horizontal = 20.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            PhotoBox(k.photo, Modifier.size(48.dp).clip(CircleShape), k.name)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(k.name, style = MaterialTheme.typography.titleSmall)
                                Text("${k.places} places", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CountryScreen(nav: NavHostController, slug: String, back: () -> Unit) {
    val loader = rememberLoader("country-$slug") { App.instance.api.country(slug) }
    Column(Modifier.fillMaxSize()) {
        BackBar((loader.state as? com.inoutin.app.ui.common.Load.Ok)?.data?.country?.name ?: "", back)
        LoadContent(loader) { page ->
            LazyVerticalGrid(GridCells.Adaptive(160.dp), contentPadding = PaddingValues(20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("Places to visit in ${page.country.name}", style = MaterialTheme.typography.headlineSmall)
                }
                items(page.destinations, key = { it.id }) { d ->
                    PhotoCard(d.name, if (d.things > 0) "${d.things} things to do" else null, d.photo, d.rating, fill = true) { nav.navigate(Routes.dest(d.id)) }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(nav: NavHostController, back: () -> Unit) {
    var q by rememberSaveable { mutableStateOf("") }
    var res by remember { mutableStateOf<SearchResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    LaunchedEffect(q) {
        if (q.trim().length < 2) { res = null; return@LaunchedEffect }
        delay(300)
        try { res = App.instance.api.search(q.trim()); err = null } catch (e: ApiException) { err = e.message }
    }
    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        Row(Modifier.padding(start = 4.dp, end = 16.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            OutlinedTextField(q, { q = it }, Modifier.weight(1f).focusRequester(focus), placeholder = { Text("Places, things to do, restaurants") },
                singleLine = true, shape = RoundedCornerShape(14.dp), keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = { if (q.isNotEmpty()) IconButton(onClick = { q = "" }) { Icon(Icons.Filled.Clear, "Clear") } })
        }
        val r = res
        when {
            err != null -> Text(err!!, Modifier.padding(20.dp), color = MaterialTheme.colorScheme.error)
            r == null -> EmptyState(Icons.Outlined.TravelExplore, "Find your next trip", "Type at least two letters of a place, sight or restaurant.")
            r.destinations.isEmpty() && r.things.isEmpty() && r.restaurants.isEmpty() ->
                EmptyState(Icons.Outlined.TravelExplore, "Nothing found", "Try another spelling or a nearby town.")
            else -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                if (r.destinations.isNotEmpty()) item { Header("Places") }
                items(r.destinations, key = { "d" + it.id }) { d -> ListCard(d.name, d.country, d.photo?.url, d.rating) { nav.navigate(Routes.dest(d.id)) } }
                if (r.things.isNotEmpty()) item { Header("Things to do") }
                items(r.things, key = { "t" + it.id }) { t -> ListCard(t.name, t.where, t.photo?.url, t.rating) { nav.navigate(Routes.thing(t.id)) } }
                if (r.restaurants.isNotEmpty()) item { Header("Restaurants") }
                items(r.restaurants, key = { "r" + it.id }) { x -> ListCard(x.name, listOfNotNull(x.cuisine, x.where).joinToString(" · "), x.photo?.url, x.rating) { nav.navigate(Routes.rest(x.id)) } }
            }
        }
    }
}

@Composable
private fun Header(t: String) = Text(t, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 4.dp))
