package com.inoutin.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.store by preferencesDataStore(name = "session")

/** The signed-in member: the sign-in key from inoutin.com and their name, kept on this phone only */
class Session(private val context: Context) {
    private val tokenKey = stringPreferencesKey("token")
    private val userKey = stringPreferencesKey("user")
    private val json = Json { ignoreUnknownKeys = true }

    @Volatile private var cachedToken: String? = null
    @Volatile private var loaded = false

    val user: Flow<User?> = context.store.data.map { p -> p[userKey]?.let { runCatching { json.decodeFromString(User.serializer(), it) }.getOrNull() } }

    /** null while unknown at start-up, then true or false */
    val signedIn: Flow<Boolean> = context.store.data.map { it[tokenKey] != null }

    suspend fun token(): String? {
        if (!loaded) {
            cachedToken = context.store.data.first()[tokenKey]
            loaded = true
        }
        return cachedToken
    }

    suspend fun save(token: String, user: User) {
        context.store.edit { it[tokenKey] = token; it[userKey] = json.encodeToString(User.serializer(), user) }
        cachedToken = token
        loaded = true
    }

    suspend fun saveUser(user: User) {
        context.store.edit { it[userKey] = json.encodeToString(User.serializer(), user) }
    }

    suspend fun clear() {
        context.store.edit { it.remove(tokenKey); it.remove(userKey) }
        cachedToken = null
        loaded = true
    }
}
