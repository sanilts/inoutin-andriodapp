package com.inoutin.app.data

import com.inoutin.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/** An answer the app can show: the server's own message, and the fields it complained about */
class ApiException(val status: Int, override val message: String, val code: String? = null, val fields: Map<String, String> = emptyMap()) : Exception(message)

/** Talks to inoutin.com. Every call runs off the main thread and throws ApiException with a readable message. */
class Api(private val session: Session) {
    val json = Json { ignoreUnknownKeys = true; explicitNulls = false; coerceInputValues = true; isLenient = true }

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonType = "application/json; charset=utf-8".toMediaType()

    private suspend fun raw(method: String, path: String, body: JsonObject? = null): String = withContext(Dispatchers.IO) {
        val b = Request.Builder()
            .url(BuildConfig.API_BASE + path)
            .header("Accept", "application/json")
            .header("User-Agent", "inoutin-android/${BuildConfig.VERSION_NAME}")
        session.token()?.let { b.header("Authorization", "Bearer $it") }
        if (method == "POST") b.post((body ?: JsonObject(emptyMap())).toString().toRequestBody(jsonType)) else b.get()
        val res = try {
            http.newCall(b.build()).execute()
        } catch (e: IOException) {
            throw ApiException(0, "No connection. Check your internet and try again.", "offline")
        }
        res.use { r ->
            val text = r.body?.string().orEmpty()
            if (!r.isSuccessful) {
                val err = runCatching { json.decodeFromString(ApiError.serializer(), text) }.getOrNull()
                if (r.code == 401 && err?.code == "signin") session.clear()
                throw ApiException(r.code, err?.error ?: "The server had a problem (${r.code}). Please try again.", err?.code, err?.fields.orEmpty())
            }
            text
        }
    }

    private suspend inline fun <reified T> get(path: String): T = json.decodeFromString(raw("GET", path))
    private suspend inline fun <reified T> post(path: String, body: JsonObject? = null): T = json.decodeFromString(raw("POST", path, body))
    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    /* places */
    suspend fun config(): Config = get("/config")
    suspend fun home(): Home = get("/home")
    suspend fun search(q: String): SearchResult = get("/search?q=${enc(q)}")
    suspend fun countries(): Countries = get("/countries")
    suspend fun country(slug: String): CountryPage = get("/countries/${enc(slug)}")
    suspend fun destination(id: Int): Destination = get("/destinations/$id")
    suspend fun destinationThings(id: Int, page: Int): Paged<ThingCard> = get("/destinations/$id/things?page=$page")
    suspend fun destinationRestaurants(id: Int, page: Int): Paged<RestCard> = get("/destinations/$id/restaurants?page=$page")
    suspend fun thing(id: Int): Thing = get("/things/$id")
    suspend fun restaurant(id: Int): Restaurant = get("/restaurants/$id")

    /* reviews */
    suspend fun reviews(type: String, id: Int, page: Int, sort: String = "recent"): ReviewPage = get("/reviews?type=$type&id=$id&page=$page&sort=$sort")
    suspend fun saveReview(type: String, id: Int, rating: Int, visit: String, tripType: String, title: String, body: String, certify: Boolean): Message =
        post("/reviews", buildJsonObject {
            put("type", type); put("id", id); put("rating", rating); put("visit", visit); put("trip_type", tripType)
            put("title", title); put("body", body); put("certify", certify)
        })
    suspend fun deleteReview(id: Int): JsonObject = post("/reviews/$id/delete")
    suspend fun helpful(id: Int): JsonObject = post("/reviews/$id/helpful")
    suspend fun report(id: Int, reason: String, note: String): Message = post("/reviews/$id/report", buildJsonObject { put("reason", reason); put("note", note) })

    /* trips */
    suspend fun buildTrip(destId: Int, days: Int, start: String?, who: String, vibes: List<String>, pace: String): String =
        raw("POST", "/trips", buildJsonObject {
            putJsonObject("dest") { put("id", destId) }
            put("days", days); start?.let { put("start", it) }; put("who", who); put("pace", pace)
            putJsonArray("vibe") { vibes.forEach { add(it) } }
        })
    suspend fun tripRaw(token: String): String = raw("GET", "/trips/$token")
    suspend fun editTrip(token: String, layout: List<List<String>>): String = raw("POST", "/trips/$token/edit", buildJsonObject {
        put("layout", JsonArray(layout.map { day -> JsonArray(day.map { JsonPrimitive(it) }) }))
    })
    suspend fun saveTrip(token: String): SavedResult = post("/trips/$token/save")
    suspend fun deleteTrip(token: String): JsonObject = post("/trips/$token/delete")
    suspend fun myTrips(): TripList = get("/me/trips")
    fun parseTrip(text: String): Trip = json.decodeFromString(text)

    suspend fun dayOut(lat: Double, lon: Double, label: String, slot: String, reach: Int, transport: String, who: String, vibes: List<String>, tz: String): DayOut =
        post("/dayout", buildJsonObject {
            putJsonObject("origin") { put("lat", lat); put("lon", lon); put("label", label) }
            put("slot", slot); put("reach", reach); put("transport", transport); put("who", who); put("tz", tz)
            putJsonArray("vibe") { vibes.forEach { add(it) } }
        })

    /* blog */
    suspend fun blog(page: Int, category: String? = null): BlogPage = get("/blog?page=$page" + (category?.let { "&category=${enc(it)}" } ?: ""))
    suspend fun post(slug: String): Post = get("/blog/${enc(slug)}")

    /* account */
    suspend fun signin(email: String, password: String): AuthResult =
        post<AuthResult>("/auth/signin", buildJsonObject { put("email", email); put("password", password); put("device", device()) }).also { session.save(it.token, it.user) }
    suspend fun signup(name: String, email: String, password: String, adult: Boolean, terms: Boolean): AuthResult =
        post<AuthResult>("/auth/signup", buildJsonObject {
            put("name", name); put("email", email); put("password", password); put("adult", adult); put("terms", terms); put("device", device())
        }).also { session.save(it.token, it.user) }
    suspend fun forgot(email: String): Message = post("/auth/forgot", buildJsonObject { put("email", email) })
    suspend fun signout() {
        runCatching { post<JsonObject>("/auth/signout") }
        session.clear()
    }
    suspend fun me(): Me = get<Me>("/me").also { session.saveUser(it.user) }
    suspend fun myReviews(): MyReviews = get("/me/reviews")
    suspend fun setName(name: String): JsonObject = post("/me/name", buildJsonObject { put("name", name) })
    suspend fun setPassword(current: String, new: String): Message = post("/me/password", buildJsonObject { put("password", current); put("new_password", new) })
    suspend fun resend(): Message = post("/me/resend")
    suspend fun deleteAccount(password: String): Message = post<Message>("/me/delete", buildJsonObject { put("password", password) }).also { session.clear() }

    private fun device() = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}".trim().take(80)
}
