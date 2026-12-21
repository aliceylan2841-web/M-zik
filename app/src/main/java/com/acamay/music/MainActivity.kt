package com.acamay.music

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.app.Activity
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

class MainActivity : Activity() {
    private var controller: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private lateinit var status: TextView
    private lateinit var list: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        if (hasAudioPermission()) connectController() else requestAudioPermission()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(0xFF090A0D.toInt())
        }
        val brand = TextView(this).apply {
            text = "ACAMAY MUSIC"
            textSize = 25f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            letterSpacing = 0.16f
        }
        val subtitle = TextView(this).apply {
            text = "OFFLINE PLAYER"
            textSize = 11f
            setTextColor(0xFFE34B55.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        }
        status = TextView(this).apply {
            text = "Müzik dosyaları hazırlanıyor..."
            textSize = 14f
            setTextColor(0xFFB8BBC4.toInt())
            setPadding(0, 8, 0, 18)
        }
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        fun controlButton(label: String, action: () -> Unit): Button =
            Button(this).apply { text = label; setOnClickListener { action() } }

        controls.addView(controlButton("ÖNCEKİ") { controller?.seekToPreviousMediaItem() })
        controls.addView(controlButton("OYNAT / DURAKLAT") {
            controller?.let { if (it.isPlaying) it.pause() else it.play() }
        })
        controls.addView(controlButton("SONRAKİ") { controller?.seekToNextMediaItem() })

        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(brand, LinearLayout.LayoutParams(-1, -2))
        page.addView(subtitle, LinearLayout.LayoutParams(-1, -2))
        page.addView(status, LinearLayout.LayoutParams(-1, -2))
        page.addView(controls, LinearLayout.LayoutParams(-1, -2))
        page.addView(list, LinearLayout.LayoutParams(-1, -1))
        setContentView(page)
    }

    private fun hasAudioPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= 33)
            Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        return checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestAudioPermission() {
        val permission = if (Build.VERSION.SDK_INT >= 33)
            Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        requestPermissions(arrayOf(permission), 100)
    }

    private fun connectController() {
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync()
        controllerFuture?.addListener({
            try {
                controller = controllerFuture?.get()
                showSongs()
            } catch (e: Exception) {
                status.text = "Müzik servisine bağlanılamadı."
            }
        }, mainExecutor)
    }

    private fun showSongs() {
        val songs = mutableListOf<MediaItem>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST
        )
        contentResolver.query(
            collection, projection,
            "${MediaStore.Audio.Media.IS_MUSIC} != 0", null,
            "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            while (cursor.moveToNext()) {
                val uri = android.content.ContentUris.withAppendedId(collection, cursor.getLong(idCol))
                val title = cursor.getString(titleCol) ?: "Bilinmeyen şarkı"
                val artist = cursor.getString(artistCol) ?: "Bilinmeyen sanatçı"
                songs += MediaItem.Builder().setMediaId(uri.toString()).setUri(uri)
                    .setMediaMetadata(
                        androidx.media3.common.MediaMetadata.Builder()
                            .setTitle(title).setArtist(artist).build()
                    ).build()
                val songIndex = songs.lastIndex
                val row = TextView(this).apply {
                    text = "$title\n$artist"
                    textSize = 15f
                    setTextColor(0xFFFFFFFF.toInt())
                    setPadding(8, 16, 8, 16)
                    setOnClickListener { playSongs(songs.toList(), songIndex) }
                }
                list.addView(row, ViewGroup.LayoutParams(-1, -2))
            }
        }
        status.text = if (songs.isEmpty()) "Telefonda müzik bulunamadı." else "${songs.size} şarkı bulundu"
        controller?.setMediaItems(songs)
        controller?.prepare()
    }

    private fun playSongs(items: List<MediaItem>, index: Int) {
        controller?.setMediaItems(items, index, 0L)
        controller?.prepare()
        controller?.play()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            connectController()
        } else {
            status.text = "Müzik dosyalarını görmek için ses izni gerekli."
        }
    }

    override fun onDestroy() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
        super.onDestroy()
    }
}
