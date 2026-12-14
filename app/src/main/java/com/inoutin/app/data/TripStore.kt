package com.inoutin.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Trips kept on the phone so they open without a connection: each trip's JSON as the server sent it,
 * plus the last My trips list. Plain files in the app's private storage.
 */
class TripStore(context: Context, private val api: Api) {
    private val dir = File(context.filesDir, "trips").apply { mkdirs() }
    private val listFile = File(dir, "_list.json")

    /** The trip from the server, cached; or the cached copy when offline */
    suspend fun load(token: String): Pair<Trip, Boolean> {
        return try {
            val text = api.tripRaw(token)
            write(token, text)
            api.parseTrip(text) to false
        } catch (e: ApiException) {
            val cached = read(token)
            if (e.code == "offline" && cached != null) api.parseTrip(cached) to true else throw e
        }
    }

    suspend fun remember(token: String, text: String) = write(token, text)

    suspend fun myTrips(): Pair<List<TripSummary>, Boolean> {
        return try {
            val list = api.myTrips()
            withContext(Dispatchers.IO) { listFile.writeText(api.json.encodeToString(TripList.serializer(), list)) }
            // keep every kept trip on the phone for offline use
            list.items.forEach { t -> if (!File(dir, "${t.token}.json").exists()) runCatching { write(t.token, api.tripRaw(t.token)) } }
            list.items to false
        } catch (e: ApiException) {
            val cached = withContext(Dispatchers.IO) { if (listFile.exists()) listFile.readText() else null }
            if (e.code == "offline" && cached != null) api.json.decodeFromString(TripList.serializer(), cached).items to true else throw e
        }
    }

    suspend fun forget(token: String) = withContext(Dispatchers.IO) { File(dir, "$token.json").delete(); Unit }

    suspend fun clearAll() = withContext(Dispatchers.IO) { dir.listFiles()?.forEach { it.delete() }; Unit }

    private suspend fun write(token: String, text: String) = withContext(Dispatchers.IO) {
        if (token.matches(Regex("^[a-f0-9]{24}$"))) File(dir, "$token.json").writeText(text)
    }

    private suspend fun read(token: String): String? = withContext(Dispatchers.IO) {
        File(dir, "$token.json").takeIf { it.exists() }?.readText()
    }
}
