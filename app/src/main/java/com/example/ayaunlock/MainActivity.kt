package com.example.ayaunlock

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.core.content.ContextCompat
import java.io.File

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }

        val folder = File(getExternalFilesDir(null), "ayahs")
        if (!folder.exists()) {
            folder.mkdirs()
        }

        val svc = Intent(this, AyaService::class.java)
        ContextCompat.startForegroundService(this, svc)

        val tv = TextView(this).apply {
            text = "Aya Unlock запущен!\n\nПоложите аудиофайлы (.mp3 / .ogg / .m4a / .wav) в папку:\n${folder.absolutePath}\n\nОтключите оптимизацию батареи для этого приложения в настройках Honor."
            textSize = 16f
            setPadding(48, 64, 48, 48)
        }
        setContentView(tv)
    }
}
