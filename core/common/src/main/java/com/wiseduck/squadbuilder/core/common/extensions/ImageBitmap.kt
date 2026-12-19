package com.wiseduck.squadbuilder.core.common.extensions

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val SHARED_IMAGES_DIR = "shared_images"

/**
 * 비트맵을 캐시 디렉터리에 PNG로 저장하고 절대 경로를 반환합니다.
 *
 * - 압축/쓰기는 IO 디스패처에서 수행합니다.
 * - 같은 [baseName]으로 저장된 이전 파일은 삭제해 캐시가 무한히 쌓이지 않도록 합니다.
 */
suspend fun ImageBitmap.saveToDisk(
    context: Context,
    baseName: String,
): String = withContext(Dispatchers.IO) {
    val cacheDir = File(context.cacheDir, SHARED_IMAGES_DIR).apply { mkdirs() }

    cacheDir.listFiles { file -> file.name.startsWith("${baseName}_") }
        ?.forEach { it.delete() }

    val file = File(cacheDir, "${baseName}_${System.currentTimeMillis()}.png")
    file.outputStream().use { outputStream ->
        asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, outputStream)
    }

    file.absolutePath
}
