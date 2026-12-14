package com.inoutin.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/* Shapes of the inoutin app API (/api/app/v1). Unknown fields are ignored, so the site can add more. */

@Serializable
data class Photo(val url: String, val author: String? = null, val license: String? = null, val license_url: String? = null) {
    /** "Photo: Jane Doe, CC BY-SA 4.0" (every photo is shown with its credit) */
    val credit: String get() = listOfNotNull(author, license).joinToString(", ").let { if (it.isBlank()) "" else "Photo: $it" }
}

@Serializable
data class Rating(val avg: Double, val count: Int)

@Serializable
data class DestCard(val id: Int, val name: String, val country: String? = null, val things: Int = 0, val rating: Rating? = null, val photo: Photo? = null)

@Serializable
data class ThingCard(val id: Int, val name: String, val category: String? = null, val heritage: Boolean = false, val where: String? = null, val rating: Rating? = null, val photo: Photo? = null)

@Serializable
data class RestCard(val id: Int, val name: String, val cuisine: String? = null, val kind: String? = null, val where: String? = null, val rating: Rating? = null, val photo: Photo? = null)

@Serializable
data class PostCard(
    val slug: String, val title: String, val excerpt: String? = null, val category: String? = null, val author: String? = null,
    val published_at: String? = null, val reading_min: Int = 1, val cover: String? = null, val cover_alt: String? = null,
)

@Serializable
data class Home(val featured: List<DestCard> = emptyList(), val things: List<ThingCard> = emptyList(), val posts: List<PostCard> = emptyList())

@Serializable
data class SearchResult(val destinations: List<DestCard> = emptyList(), val things: List<ThingCard> = emptyList(), val restaurants: List<RestCard> = emptyList())

@Serializable
data class CountryItem(val slug: String, val name: String, val iso2: String, val places: Int = 0, val photo: String? = null)

@Serializable
data class Continent(val continent: String, val countries: List<CountryItem>)

@Serializable
data class Countries(val continents: List<Continent> = emptyList())

@Serializable
data class CountryInfo(val slug: String, val name: String, val iso2: String, val capital: String? = null)

@Serializable
data class CountryPage(val country: CountryInfo, val destinations: List<DestCard> = emptyList())

@Serializable
data class Review(
    val id: Int, val author: String, val author_reviews: Int = 0, val rating: Int, val title: String, val body: String,
    val visit: String? = null, val trip_type: String? = null, val helpful: Int = 0, val voted: Boolean = false,
    val published_at: String? = null, val edited: Boolean = false, val mine: Boolean = false,
)

@Serializable
data class MyReview(
    val id: Int, val rating: Int, val title: String, val body: String, val visit: String? = null, val trip_type: String? = null,
    val status: String, val reason: String? = null,
)

@Serializable
data class ReviewBlock(val total: Int = 0, val items: List<Review> = emptyList(), val mine: MyReview? = null)

@Serializable
data class Ref(val id: Int, val name: String)

@Serializable
data class Destination(
    val id: Int, val name: String, val country: String, val country_slug: String, val type: String? = null,
    val description: String? = null, val summary: String? = null, val lat: Double, val lon: Double, val photo: Photo? = null,
    val url: String, val rating: Rating? = null, val things_count: Int = 0, val restaurants_count: Int = 0,
    val things: List<ThingCard> = emptyList(), val restaurants: List<RestCard> = emptyList(),
    val reviews: ReviewBlock = ReviewBlock(), val posts: List<PostCard> = emptyList(),
)

@Serializable
data class Thing(
    val id: Int, val name: String, val category: String? = null, val type: String? = null, val heritage: Boolean = false,
    val description: String? = null, val summary: String? = null, val website: String? = null, val lat: Double? = null, val lon: Double? = null,
    val destination: Ref? = null, val country: String? = null, val photo: Photo? = null, val url: String, val rating: Rating? = null,
    val reviews: ReviewBlock = ReviewBlock(), val nearby: List<ThingCard> = emptyList(),
)

@Serializable
data class BookLink(val name: String, val url: String)

@Serializable
data class Restaurant(
    val id: Int, val name: String, val kind: String? = null, val cuisine: String? = null, val diets: List<String> = emptyList(),
    val address: String? = null, val phone: String? = null, val website: String? = null, val hours: List<String> = emptyList(),
    val reservation: String? = null, val outdoor: String? = null, val wheelchair: String? = null, val lat: Double, val lon: Double,
    val description: String? = null, val destination: Ref? = null, val country: String? = null, val photo: Photo? = null,
    val url: String, val rating: Rating? = null, val book: List<BookLink> = emptyList(), val reviews: ReviewBlock = ReviewBlock(),
)

@Serializable
data class Paged<T>(val total: Int = 0, val page: Int = 1, val more: Boolean = false, val items: List<T> = emptyList())

@Serializable
data class ReviewPage(val total: Int = 0, val page: Int = 1, val more: Boolean = false, val items: List<Review> = emptyList())

@Serializable
data class BlogPage(val total: Int = 0, val page: Int = 1, val more: Boolean = false, val items: List<PostCard> = emptyList(), val categories: List<BlogCategory> = emptyList())

@Serializable
data class BlogCategory(val slug: String, val name: String)

@Serializable
data class Post(
    val slug: String, val title: String, val excerpt: String? = null, val category: String? = null, val author: String? = null,
    val published_at: String? = null, val reading_min: Int = 1, val cover: String? = null, val cover_alt: String? = null,
    val body_html: String = "", val cover_credit: String? = null, val url: String = "", val places: List<PostPlace> = emptyList(),
)

@Serializable
data class PostPlace(val id: Int, val name: String, val country: String)

/* ---- trips ---- */

@Serializable
data class Leg(val min: Int? = null, val km: Double? = null, val mode: String? = null, val source: String? = null)

@Serializable
data class TripItem(
    val kind: String = "place", val key: String? = null, val name: String = "", val sub: String? = null, val desc: String? = null,
    val url: String? = null, val photo: String? = null, val heritage: Boolean = false, val why: List<String> = emptyList(),
    val area: String? = null, val lat: Double? = null, val lon: Double? = null, val at: String? = null, val stay: Int? = null,
    val leg: Leg? = null, val label: String? = null, val text: String? = null,
)

@Serializable
data class TripDay(
    val n: Int = 1, val title: String? = null, val date: String? = null, val start: String? = null, val end: String? = null,
    val drive_min: Int? = null, val maps: String? = null, val items: List<TripItem> = emptyList(),
)

@Serializable
data class TripPlace(val id: Int, val name: String, val country: String? = null, val url: String? = null, val photo: String? = null, val lat: Double? = null, val lon: Double? = null)

@Serializable
data class Plan(
    val title: String = "", val place: TripPlace? = null, val days_count: Int = 0, val start: String? = null, val who: String? = null,
    val pace: String? = null, val vibe: List<String> = emptyList(), val days: List<TripDay> = emptyList(), val spare: List<TripItem> = emptyList(),
    val notes: List<String> = emptyList(),
)

@Serializable
data class Trip(val token: String, val saved: Boolean = false, val mine: Boolean = false, val share_url: String = "", val plan: Plan)

@Serializable
data class TripSummary(val token: String, val title: String, val days: Int = 0, val place: String? = null, val country: String? = null, val photo: String? = null, val updated_at: String? = null)

@Serializable
data class TripList(val items: List<TripSummary> = emptyList())

@Serializable
data class SavedResult(val token: String, val saved: Boolean = true)

@Serializable
data class Travel(val min: Int? = null, val km: Double? = null, val source: String? = null)

@Serializable
data class DayIdea(
    val type: String = "attraction", val name: String, val sub: String? = null, val desc: String? = null, val url: String? = null,
    val photo: String? = null, val heritage: Boolean = false, val why: List<String> = emptyList(), val travel: Travel? = null, val km: Double? = null,
    val ref_type: String? = null, val ref_id: Int? = null,
)

@Serializable
data class DayOut(val kind: String = "day", val headline: String = "", val leave: String? = null, val results: List<DayIdea> = emptyList(), val notes: List<String> = emptyList())

/* ---- account ---- */

@Serializable
data class User(val id: Int, val name: String, val email: String, val email_confirmed: Boolean = false, val member_since: String? = null)

@Serializable
data class AuthResult(val token: String, val user: User, val message: String? = null)

@Serializable
data class MeCounts(val trips: Int = 0, val live: Int = 0, val waiting: Int = 0)

@Serializable
data class Me(val user: User, val counts: MeCounts = MeCounts())

@Serializable
data class MyReviewItem(
    val id: Int, val type: String, val subject_id: Int, val place: String, val rating: Int, val title: String, val body: String,
    val visit: String? = null, val trip_type: String? = null, val status: String, val reason: String? = null,
)

@Serializable
data class MyReviews(val items: List<MyReviewItem> = emptyList())

@Serializable
data class Message(val message: String? = null, val status: String? = null)

@Serializable
data class Config(
    val links: Map<String, String> = emptyMap(),
    val who: Map<String, String> = emptyMap(),
    val pace: Map<String, String> = emptyMap(),
    val vibes: Map<String, String> = emptyMap(),
    val transport: Map<String, String> = emptyMap(),
    val slots: Map<String, String> = emptyMap(),
    val trip_types: Map<String, String> = emptyMap(),
    val min_build: Int = 1,
)

@Serializable
data class ApiError(val error: String = "Something went wrong.", val code: String? = null, val fields: Map<String, String>? = null)

/** Raw JSON, for answers the app only stores */
typealias Raw = JsonElement
