package com.inoutin.app.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.inoutin.app.App
import com.inoutin.app.BuildConfig
import com.inoutin.app.Routes
import com.inoutin.app.data.ApiException
import com.inoutin.app.ui.common.Card
import com.inoutin.app.ui.common.LoadContent
import com.inoutin.app.ui.common.Notice
import com.inoutin.app.ui.common.Pill
import com.inoutin.app.ui.common.Stars
import com.inoutin.app.ui.common.openUrl
import com.inoutin.app.ui.common.rememberLoader
import com.inoutin.app.ui.common.shortDate
import com.inoutin.app.ui.theme.Brand
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(nav: NavHostController, then: String?) {
    val app = App.instance
    val signedIn by app.session.signedIn.collectAsState(initial = null)
    when (signedIn) {
        null -> Unit
        false -> SignIn(nav, then)
        true -> Profile(nav)
    }
}

/* ------------------------------------------------------------ sign in / join */

@Composable
private fun SignIn(nav: NavHostController, then: String?) {
    val app = App.instance
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    var adult by rememberSaveable { mutableStateOf(false) }
    var terms by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var message by remember { mutableStateOf<String?>(null) }
    var good by remember { mutableStateOf(false) }
    fun done() {
        if (then != null) nav.navigate(then) { popUpTo(Routes.ACCOUNT) { inclusive = true } }
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFFFFE9F0), MaterialTheme.colorScheme.background))).padding(20.dp)) {
            Column {
                Spacer(Modifier.height(8.dp))
                Text(if (tab == 0) "Welcome back" else "Join inoutin", style = MaterialTheme.typography.headlineLarge)
                Text(if (tab == 0) "Sign in to see your trips and reviews." else "Free. Keep your trips and review places you have been.",
                    style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.background, modifier = Modifier.padding(horizontal = 20.dp)) {
            Tab(selected = tab == 0, onClick = { tab = 0; errors = emptyMap(); message = null }, text = { Text("Sign in") })
            Tab(selected = tab == 1, onClick = { tab = 1; errors = emptyMap(); message = null }, text = { Text("Create account") })
        }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            message?.let { Notice(it, good = good) }
            if (tab == 1) {
                OutlinedTextField(name, { name = it.take(40) }, label = { Text("Your name") }, singleLine = true, isError = errors["name"] != null,
                    supportingText = { Text(errors["name"] ?: "Shown on your reviews. A first name or nickname is fine.") }, modifier = Modifier.fillMaxWidth())
            }
            OutlinedTextField(email, { email = it.trim() }, label = { Text("Email") }, singleLine = true, isError = errors["email"] != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), supportingText = errors["email"]?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true, isError = errors["password"] != null,
                visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = { IconButton(onClick = { show = !show }) { Icon(if (show) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, if (show) "Hide password" else "Show password") } },
                supportingText = { Text(errors["password"] ?: if (tab == 1) "At least 10 characters." else "") }, modifier = Modifier.fillMaxWidth())
            if (tab == 1) {
                CheckRow(adult, { adult = it }, "I am 18 or older.")
                CheckRow(terms, { terms = it }, "I agree to the Terms of use and have read the Privacy notice.")
                Row {
                    TextButton(onClick = { openUrl(ctx, "${BuildConfig.SITE}/terms") }) { Text("Terms of use") }
                    TextButton(onClick = { openUrl(ctx, "${BuildConfig.SITE}/privacy") }) { Text("Privacy notice") }
                }
                errors["terms"]?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
            Button(enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp), onClick = {
                busy = true; message = null; errors = emptyMap()
                scope.launch {
                    try {
                        if (tab == 0) app.api.signin(email, password)
                        else { val r = app.api.signup(name, email, password, adult, terms); r.message?.let { message = it; good = true } }
                        app.trips.clearAll()
                        done()
                    } catch (e: ApiException) { errors = e.fields; message = e.message; good = false } finally { busy = false }
                }
            }) { Text(if (busy) "One moment..." else if (tab == 0) "Sign in" else "Create account") }
            if (tab == 0) TextButton(onClick = {
                if (email.isBlank()) { message = "Type your email above, then press Forgot password."; good = false }
                else scope.launch { message = try { app.api.forgot(email).message } catch (e: ApiException) { e.message }; good = true }
            }) { Text("Forgot password?") }
        }
    }
}

@Composable
private fun CheckRow(checked: Boolean, onChange: (Boolean) -> Unit, text: String) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }, verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, onChange)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

/* ------------------------------------------------------------------ profile */

@Composable
private fun Profile(nav: NavHostController) {
    val app = App.instance
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val loader = rememberLoader("me") { app.api.me() }
    var dialog by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf<String?>(null) }
    LoadContent(loader, Modifier.statusBarsPadding()) { me ->
        Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFFFFE9F0), Color(0xFFF3ECFF), Color(0xFFE6F0FF)))).padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(68.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Brand.Hibiscus, Color(0xFF7A2EA8)))), contentAlignment = Alignment.Center) {
                        Text(me.user.name.take(1).uppercase(), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(me.user.name, style = MaterialTheme.typography.headlineSmall)
                        Text(me.user.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        if (me.user.email_confirmed) Pill("Email confirmed", Color(0xFFE3F6EF), Color(0xFF0B5A43)) else Pill("Email not confirmed", Color(0xFFFFF1DB), Color(0xFF8A4B00))
                    }
                }
            }
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("${me.counts.trips}", if (me.counts.trips == 1) "Trip kept" else "Trips kept", Modifier.weight(1f)) { nav.navigate(Routes.TRIPS) }
                Stat("${me.counts.live}", "Reviews live", Modifier.weight(1f)) { dialog = "reviews" }
                Stat("${me.counts.waiting}", "Waiting", Modifier.weight(1f)) { dialog = "reviews" }
            }
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                note?.let { Notice(it, good = true) }
                if (!me.user.email_confirmed) {
                    Notice("Please confirm your email to write reviews. We sent a link to ${me.user.email}.")
                    OutlinedButton(onClick = { scope.launch { note = try { app.api.resend().message } catch (e: ApiException) { e.message } } }, modifier = Modifier.fillMaxWidth()) {
                        Text("Send a new link")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            MenuRow(Icons.Filled.RateReview, "My reviews") { dialog = "reviews" }
            MenuRow(Icons.Filled.Person, "Change my name") { dialog = "name" }
            MenuRow(Icons.Filled.Lock, "Change my password") { dialog = "password" }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            MenuRow(Icons.Filled.Description, "Travel blog") { nav.navigate(Routes.BLOG) }
            MenuRow(Icons.Filled.Policy, "Privacy notice") { openUrl(ctx, "${BuildConfig.SITE}/privacy") }
            MenuRow(Icons.Filled.Description, "Terms of use") { openUrl(ctx, "${BuildConfig.SITE}/terms") }
            MenuRow(Icons.Filled.Info, "Photo credits and sources") { openUrl(ctx, "${BuildConfig.SITE}/credits") }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            MenuRow(Icons.AutoMirrored.Filled.Logout, "Sign out") {
                scope.launch { app.api.signout(); app.trips.clearAll() }
            }
            MenuRow(Icons.Filled.Delete, "Delete my account", danger = true) { dialog = "delete" }
            Text("inoutin ${BuildConfig.VERSION_NAME} · Member since ${shortDate(me.user.member_since)}\nFont: Plus Jakarta Sans (SIL Open Font License)",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(20.dp))
        }
    }
    when (dialog) {
        "reviews" -> MyReviewsDialog(nav) { dialog = null }
        "name" -> FieldDialog("Change my name", "Name", false, { dialog = null }) { v ->
            app.api.setName(v); loader.reload(quiet = true); note = "Your name has been updated."
        }
        "password" -> PasswordDialog({ dialog = null }) { cur, new -> note = app.api.setPassword(cur, new).message }
        "delete" -> FieldDialog("Delete your account?", "Type your password to confirm", true, { dialog = null }, danger = true,
            info = "This removes your account, reviews and kept trips straight away. It cannot be undone.") { v ->
            app.api.deleteAccount(v); app.trips.clearAll()
        }
    }
}

@Composable
private fun Stat(n: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick)) {
        Column { Text(n, style = MaterialTheme.typography.headlineSmall); Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun MenuRow(icon: ImageVector, text: String, danger: Boolean = false, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = if (danger) MaterialTheme.colorScheme.error else Brand.HibiscusDark)
        Spacer(Modifier.width(16.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FieldDialog(title: String, label: String, secret: Boolean, close: () -> Unit, danger: Boolean = false, info: String? = null, save: suspend (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var v by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = close, title = { Text(title) },
        text = {
            Column {
                info?.let { Text(it); Spacer(Modifier.height(12.dp)) }
                OutlinedTextField(v, { v = it }, label = { Text(label) }, singleLine = true, isError = err != null,
                    visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None, supportingText = err?.let { { Text(it) } })
            }
        },
        confirmButton = {
            TextButton(enabled = v.isNotBlank() && !busy, onClick = {
                busy = true
                scope.launch { try { save(v); close() } catch (e: ApiException) { err = e.message } finally { busy = false } }
            }) { Text(if (danger) "Delete" else "Save", color = if (danger) MaterialTheme.colorScheme.error else Brand.HibiscusDark) }
        },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } })
}

@Composable
private fun PasswordDialog(close: () -> Unit, save: suspend (String, String) -> Unit) {
    val scope = rememberCoroutineScope()
    var cur by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    AlertDialog(onDismissRequest = close, title = { Text("Change my password") },
        text = {
            Column {
                OutlinedTextField(cur, { cur = it }, label = { Text("Current password") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(new, { new = it }, label = { Text("New password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(),
                    supportingText = { Text(err ?: "At least 10 characters. Other devices will be signed out.") }, isError = err != null)
            }
        },
        confirmButton = { TextButton(enabled = cur.isNotBlank() && new.length >= 10, onClick = {
            scope.launch { try { save(cur, new); close() } catch (e: ApiException) { err = e.message } }
        }) { Text("Save") } },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } })
}

@Composable
private fun MyReviewsDialog(nav: NavHostController, close: () -> Unit) {
    val loader = rememberLoader("myreviews") { App.instance.api.myReviews() }
    AlertDialog(onDismissRequest = close, title = { Text("My reviews") },
        text = {
            Box(Modifier.height(420.dp)) {
                LoadContent(loader) { data ->
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (data.items.isEmpty()) Text("You have not written any reviews yet. Find a place you have been and press \"Write a review\".")
                        data.items.forEach { r ->
                            Column(Modifier.fillMaxWidth().clickable {
                                close()
                                nav.navigate(when (r.type) { "destination" -> Routes.dest(r.subject_id); "attraction" -> Routes.thing(r.subject_id); else -> Routes.rest(r.subject_id) })
                            }) {
                                Text(r.place, style = MaterialTheme.typography.titleSmall)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Stars(r.rating.toDouble(), 14.dp); Spacer(Modifier.width(8.dp))
                                    Text(when (r.status) { "published" -> "Live"; "pending" -> "Waiting for a check"; "rejected" -> "Not published"; else -> "Removed" },
                                        style = MaterialTheme.typography.labelMedium, color = if (r.status == "published") Brand.Green else Brand.Amber)
                                }
                                Text(r.title, style = MaterialTheme.typography.bodyMedium)
                                r.reason?.let { Text("Reason: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = close) { Text("Close") } })
}
