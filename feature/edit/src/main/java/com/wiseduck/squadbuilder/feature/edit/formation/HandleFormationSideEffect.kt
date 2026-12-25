package com.wiseduck.squadbuilder.feature.edit.formation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.skydoves.compose.effects.RememberedEffect
import com.wiseduck.squadbuilder.core.common.extensions.KAKAO_TALK_PACKAGE
import com.wiseduck.squadbuilder.core.common.extensions.saveImagesToGallery
import com.wiseduck.squadbuilder.core.common.extensions.shareImages
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.formation.share.ShareTarget
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun HandleFormationSideEffect(
    state: FormationUiState,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    RememberedEffect(state.sideEffect) {
        val effect = state.sideEffect ?: return@RememberedEffect

        when (effect) {
            is FormationSideEffect.ShowToast -> {
                Toast.makeText(context, effect.message.asString(context), Toast.LENGTH_SHORT).show()
            }

            is FormationSideEffect.ExportShareImages -> {
                val files = effect.filePaths.map(::File)
                when (effect.target) {
                    ShareTarget.KAKAO -> {
                        val uris = files.map { FileProvider.getUriForFile(context, "${context.packageName}.provider", it) }
                        context.shareImages(uris, targetPackage = KAKAO_TALK_PACKAGE)
                    }

                    ShareTarget.GALLERY -> scope.launch {
                        val saved = context.saveImagesToGallery(files)
                        val message = if (saved > 0) {
                            context.getString(R.string.share_saved, saved)
                        } else {
                            context.getString(R.string.share_save_failed)
                        }
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        state.eventSink(FormationUiEvent.InitSideEffect)
    }
}
