package com.inoutin.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.inoutin.app.data.Api
import com.inoutin.app.data.Session
import com.inoutin.app.data.TripStore

/** One place that holds the app's shared objects */
class App : Application(), ImageLoaderFactory {
    lateinit var session: Session
        private set
    lateinit var api: Api
        private set
    lateinit var trips: TripStore
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        session = Session(this)
        api = Api(session)
        trips = TripStore(this, api)
    }

    // photos are cached on the phone so places and kept trips look right offline
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .memoryCache { MemoryCache.Builder(this).maxSizePercent(0.2).build() }
        .diskCache { DiskCache.Builder().directory(cacheDir.resolve("photos")).maxSizeBytes(150L * 1024 * 1024).build() }
        .crossfade(true)
        .respectCacheHeaders(false)
        .build()

    companion object {
        lateinit var instance: App
            private set
    }
}
