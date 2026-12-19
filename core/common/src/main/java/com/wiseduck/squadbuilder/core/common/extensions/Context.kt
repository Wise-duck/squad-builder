package com.wiseduck.squadbuilder.core.common.extensions

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.app.ShareCompat
import androidx.core.net.toUri
import com.wiseduck.squadbuilder.core.common.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

fun Context.goToPlayStore() {
    val playStoreUri = "market://details?id=${BuildConfig.PACKAGE_NAME}".toUri()
    val webUri = "https://play.google.com/store/apps/details?id=${BuildConfig.PACKAGE_NAME}".toUri()

    val playStoreIntent =
        Intent(Intent.ACTION_VIEW, playStoreUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    try {
        startActivity(playStoreIntent)
    } catch (e: Exception) {
        val webIntent =
            Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        try {
            startActivity(webIntent)
        } catch (webException: Exception) {
            Log.e("PLAY_STORE_ERROR", "웹 브라우저도 찾을 수 없음")
        }
    }
}

/** 카카오톡 패키지명. 설치돼 있으면 공유 화면으로 바로 보낸다. */
const val KAKAO_TALK_PACKAGE = "com.kakao.talk"

/**
 * 이미지 공유. [targetPackage]를 주면 그 앱으로 바로 보내고, 설치돼 있지 않으면 시스템 공유창을 띄운다.
 */
fun Context.shareImages(
    imageUris: List<Uri>,
    targetPackage: String? = null,
) {
    if (imageUris.isEmpty()) return

    val builder = ShareCompat.IntentBuilder(this).setType("image/*")
    imageUris.forEach { builder.addStream(it) }
    val intent = builder.intent.apply {
        action = if (imageUris.size == 1) Intent.ACTION_SEND else Intent.ACTION_SEND_MULTIPLE
        if (imageUris.size == 1) putExtra(Intent.EXTRA_STREAM, imageUris.first())
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    try {
        if (targetPackage != null) {
            try {
                startActivity(Intent(intent).setPackage(targetPackage))
                return
            } catch (e: ActivityNotFoundException) {
                Log.i("ShareImages", "$targetPackage not installed, falling back to chooser")
            }
        }
        startActivity(Intent.createChooser(intent, null))
    } catch (e: Exception) {
        Log.e("ShareImages", "Error sharing images", e)
    }
}

/**
 * 캐시에 저장한 이미지 파일들을 갤러리(Pictures/SquadBuilder)에 복사한다. 저장한 개수를 돌려준다.
 * Android 9 이하는 WRITE_EXTERNAL_STORAGE 권한이 있어야 한다(호출하는 쪽에서 요청).
 */
suspend fun Context.saveImagesToGallery(files: List<File>): Int = withContext(Dispatchers.IO) {
    files.count { file ->
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, file.name)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$GALLERY_ALBUM")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("MediaStore insert failed")
                contentResolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(uri, values, null, null)
            } else {
                @Suppress("DEPRECATION")
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), GALLERY_ALBUM)
                    .apply { mkdirs() }
                val target = File(dir, file.name)
                file.copyTo(target, overwrite = true)
                MediaScannerConnection.scanFile(this@saveImagesToGallery, arrayOf(target.absolutePath), arrayOf("image/png"), null)
            }
        }.onFailure { Log.e("SaveImages", "Error saving ${file.name}", it) }.isSuccess
    }
}

private const val GALLERY_ALBUM = "SquadBuilder"
