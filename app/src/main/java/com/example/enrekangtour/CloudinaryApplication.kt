package com.example.enrekangtour

import android.app.Application
import com.cloudinary.android.MediaManager

class CloudinaryApplication: Application() {
    override fun onCreate() {
        super.onCreate()

        val config: HashMap<String, String> = HashMap()
        config["cloud_name"] = "dwmd11tyx"
        config["api_key"] = "562837171624248"
        config["api_secret"] = "5r1rQlzg69tmoj_UJav8uCe6YQU"

        MediaManager.init(this, config)
    }
}