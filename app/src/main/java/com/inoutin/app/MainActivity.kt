package com.inoutin.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.inoutin.app.ui.account.AccountScreen
import com.inoutin.app.ui.blog.BlogScreen
import com.inoutin.app.ui.blog.PostScreen
import com.inoutin.app.ui.explore.CountryScreen
import com.inoutin.app.ui.explore.ExploreScreen
import com.inoutin.app.ui.explore.SearchScreen
import com.inoutin.app.ui.home.HomeScreen
import com.inoutin.app.ui.place.DestinationScreen
import com.inoutin.app.ui.place.ListScreen
import com.inoutin.app.ui.place.RestaurantScreen
import com.inoutin.app.ui.place.ThingScreen
import com.inoutin.app.ui.plan.DayOutScreen
import com.inoutin.app.ui.plan.PlanScreen
import com.inoutin.app.ui.plan.TripScreen
import com.inoutin.app.ui.reviews.ReviewsScreen
import com.inoutin.app.ui.reviews.WriteReviewScreen
import com.inoutin.app.ui.theme.Brand
import com.inoutin.app.ui.theme.InoutinTheme
import com.inoutin.app.ui.trips.MyTripsScreen

class MainActivity : ComponentActivity() {
    private val link = mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        link.value = intent?.data
        setContent { InoutinTheme { AppRoot(link.value) } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        link.value = intent.data
    }
}

/** Screen addresses */
object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val PLAN = "plan"
    const val TRIPS = "trips"
    const val ACCOUNT = "account"
    fun dest(id: Int) = "dest/$id"
    fun thing(id: Int) = "thing/$id"
    fun rest(id: Int) = "rest/$id"
    fun country(slug: String) = "country/${Uri.encode(slug)}"
    fun list(kind: String, id: Int, name: String) = "list/$kind/$id?name=${Uri.encode(name)}"
    fun reviews(type: String, id: Int, name: String) = "reviews/$type/$id?name=${Uri.encode(name)}"
    fun write(type: String, id: Int, name: String) = "write/$type/$id?name=${Uri.encode(name)}"
    fun trip(token: String) = "trip/$token"
    fun planFor(id: Int, name: String) = "plan?dest=$id&name=${Uri.encode(name)}"
    fun post(slug: String) = "post/${Uri.encode(slug)}"
    const val DAYOUT = "dayout"
    const val SEARCH = "search"
    const val BLOG = "blog"
    fun account(then: String? = null) = if (then == null) ACCOUNT else "$ACCOUNT?then=${Uri.encode(then)}"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector, val selected: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, "Home", Icons.Outlined.Home, Icons.Filled.Home),
    Tab(Routes.EXPLORE, "Explore", Icons.Outlined.Explore, Icons.Filled.Explore),
    Tab(Routes.PLAN, "Plan", Icons.Outlined.Map, Icons.Filled.Map),
    Tab(Routes.TRIPS, "My trips", Icons.Outlined.Luggage, Icons.Filled.Luggage),
    Tab(Routes.ACCOUNT, "Account", Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle),
)

@Composable
fun AppRoot(link: Uri? = null) {
    val nav = rememberNavController()
    // debug builds: inoutin-debug://open/<route> jumps straight to a screen (used for automated screenshots)
    LaunchedEffect(link) {
        if (BuildConfig.DEBUG && link?.scheme == "inoutin-debug") {
            val route = (link.path.orEmpty().trimStart('/') + (link.query?.let { "?$it" } ?: "")).ifBlank { Routes.HOME }
            runCatching { nav.navigate(route) }
        }
    }
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route?.substringBefore("?")?.substringBefore("/")
    val showBar = route in tabs.map { it.route }
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBar) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEach { t ->
                    val on = route == t.route
                    NavigationBarItem(
                        selected = on,
                        onClick = { nav.tab(t.route) },
                        icon = { Icon(if (on) t.selected else t.icon, contentDescription = null) },
                        label = { Text(t.label, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Brand.HibiscusDark, selectedTextColor = Brand.HibiscusDark, indicatorColor = MaterialTheme.colorScheme.primaryContainer),
                    )
                }
            }
        },
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) { Graph(nav) }
    }
}

fun NavHostController.tab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
private fun Graph(nav: NavHostController) {
    val back: () -> Unit = { nav.popBackStack() }
    val site = BuildConfig.SITE
    NavHost(nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) { HomeScreen(nav) }
        composable(Routes.EXPLORE) { ExploreScreen(nav) }
        composable(Routes.SEARCH) { SearchScreen(nav, back) }
        composable("country/{slug}", listOf(navArgument("slug") { type = NavType.StringType })) {
            CountryScreen(nav, it.arguments?.getString("slug").orEmpty(), back)
        }
        composable("dest/{id}", listOf(navArgument("id") { type = NavType.IntType })) { DestinationScreen(nav, it.arguments!!.getInt("id"), back) }
        composable("thing/{id}", listOf(navArgument("id") { type = NavType.IntType })) { ThingScreen(nav, it.arguments!!.getInt("id"), back) }
        composable("rest/{id}", listOf(navArgument("id") { type = NavType.IntType })) { RestaurantScreen(nav, it.arguments!!.getInt("id"), back) }
        composable("list/{kind}/{id}?name={name}", listOf(navArgument("kind") { type = NavType.StringType }, navArgument("id") { type = NavType.IntType },
            navArgument("name") { type = NavType.StringType; defaultValue = "" })) {
            ListScreen(nav, it.arguments!!.getString("kind").orEmpty(), it.arguments!!.getInt("id"), it.arguments!!.getString("name").orEmpty(), back)
        }
        composable("reviews/{type}/{id}?name={name}", listOf(navArgument("type") { type = NavType.StringType }, navArgument("id") { type = NavType.IntType },
            navArgument("name") { type = NavType.StringType; defaultValue = "" })) {
            ReviewsScreen(nav, it.arguments!!.getString("type").orEmpty(), it.arguments!!.getInt("id"), it.arguments!!.getString("name").orEmpty(), back)
        }
        composable("write/{type}/{id}?name={name}", listOf(navArgument("type") { type = NavType.StringType }, navArgument("id") { type = NavType.IntType },
            navArgument("name") { type = NavType.StringType; defaultValue = "" })) {
            WriteReviewScreen(nav, it.arguments!!.getString("type").orEmpty(), it.arguments!!.getInt("id"), it.arguments!!.getString("name").orEmpty(), back)
        }
        composable("plan?dest={dest}&name={name}", listOf(navArgument("dest") { type = NavType.IntType; defaultValue = 0 },
            navArgument("name") { type = NavType.StringType; defaultValue = "" })) {
            PlanScreen(nav, it.arguments!!.getInt("dest"), it.arguments!!.getString("name").orEmpty())
        }
        composable("trip/{token}", listOf(navArgument("token") { type = NavType.StringType }),
            deepLinks = listOf(navDeepLink { uriPattern = "$site/trip/{token}" })) {
            TripScreen(nav, it.arguments?.getString("token").orEmpty(), back)
        }
        composable(Routes.DAYOUT) { DayOutScreen(nav, back) }
        composable(Routes.TRIPS) { MyTripsScreen(nav) }
        composable("account?then={then}", listOf(navArgument("then") { type = NavType.StringType; nullable = true; defaultValue = null })) {
            AccountScreen(nav, it.arguments?.getString("then"))
        }
        composable(Routes.BLOG) { BlogScreen(nav, back) }
        composable("post/{slug}", listOf(navArgument("slug") { type = NavType.StringType }),
            deepLinks = listOf(navDeepLink { uriPattern = "$site/blog/{slug}" })) {
            PostScreen(nav, it.arguments?.getString("slug").orEmpty(), back)
        }
    }
}
