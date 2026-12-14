package com.inoutin.app.ui.trips

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.inoutin.app.App
import com.inoutin.app.Routes
import com.inoutin.app.data.ApiException
import com.inoutin.app.data.TripSummary
import com.inoutin.app.ui.common.Card
import com.inoutin.app.ui.common.EmptyState
import com.inoutin.app.ui.common.LoadContent
import com.inoutin.app.ui.common.Notice
import com.inoutin.app.ui.common.PhotoBox
import com.inoutin.app.ui.common.rememberLoader
import com.inoutin.app.ui.common.shortDate
import kotlinx.coroutines.launch

@Composable
fun MyTripsScreen(nav: NavHostController) {
    val app = App.instance
    val signedIn by app.session.signedIn.collectAsState(initial = null)
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Text("My trips", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        when (signedIn) {
            null -> Unit
            false -> EmptyState(Icons.Outlined.Luggage, "Keep your trips here", "Sign in to keep the trips you plan. They open on your phone even without a connection.",
                "Sign in or join") { nav.navigate(Routes.account(Routes.TRIPS)) }
            true -> TripList(nav)
        }
    }
}

@Composable
private fun TripList(nav: NavHostController) {
    val app = App.instance
    val scope = rememberCoroutineScope()
    val loader = rememberLoader("mytrips") { app.trips.myTrips() }
    var removing by remember { mutableStateOf<TripSummary?>(null) }
    var note by remember { mutableStateOf<String?>(null) }
    LoadContent(loader) { (list, offline) ->
        if (list.isEmpty()) {
            EmptyState(Icons.Outlined.Luggage, "No trips kept yet", "Plan a trip, then press \"Keep in My trips\".", "Plan a trip") { nav.navigate(Routes.PLAN) }
        } else LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp, top = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (offline) item { Notice("You are offline. These trips are the copies on your phone.") }
            note?.let { item { Notice(it) } }
            items(list, key = { it.token }) { t ->
                Card(padding = PaddingValues(0.dp)) {
                    Column(Modifier.clickable { nav.navigate(Routes.trip(t.token)) }) {
                        PhotoBox(t.photo, Modifier.fillMaxWidth().aspectRatio(2.4f).clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)), t.title)
                        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(t.title, style = MaterialTheme.typography.titleMedium)
                                Text(listOfNotNull(listOfNotNull(t.place, t.country).joinToString(", ").ifBlank { null },
                                    if (t.days > 0) "${t.days} ${if (t.days == 1) "day" else "days"}" else null,
                                    t.updated_at?.let { "changed ${shortDate(it)}" }).joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!offline) IconButton(onClick = { removing = t }) { Icon(Icons.Filled.Delete, "Remove from My trips", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
    removing?.let { t ->
        AlertDialog(onDismissRequest = { removing = null }, title = { Text("Remove this trip?") }, text = { Text("\"${t.title}\" will be deleted from My trips. This cannot be undone.") },
            confirmButton = { TextButton(onClick = {
                scope.launch {
                    try { app.api.deleteTrip(t.token); app.trips.forget(t.token); loader.reload(quiet = true) } catch (e: ApiException) { note = e.message }
                    removing = null
                }
            }) { Text("Remove") } },
            dismissButton = { TextButton(onClick = { removing = null }) { Text("Keep it") } })
    }
}
