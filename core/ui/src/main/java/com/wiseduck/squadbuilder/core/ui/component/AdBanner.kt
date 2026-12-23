package com.wiseduck.squadbuilder.core.ui.component

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerBox
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme

private enum class AdLoadState { Loading, Loaded, Failed }

/** 광고가 오기 전에도 배너 자리를 잡아 두고 쉬머를 보여주는 하단 배너. */
@SuppressLint("MissingPermission")
@Composable
fun AdBanner(
    modifier: Modifier = Modifier,
    adUnitId: String,
) {
    val shape = RoundedCornerShape(SquadBuilderTheme.radius.md)
    val isInPreview = LocalInspectionMode.current

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val context = LocalContext.current
        val adWidthDp = maxWidth.value.toInt()
        val adSize = remember(adWidthDp) {
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidthDp)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(adSize.height.dp)
                .clip(shape),
        ) {
            key(adUnitId, adSize) {
                var loadState by remember { mutableStateOf(AdLoadState.Loading) }

                if (!isInPreview) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext ->
                            AdView(viewContext).apply {
                                this.adUnitId = adUnitId
                                setAdSize(adSize)
                                adListener = object : AdListener() {
                                    override fun onAdLoaded() {
                                        loadState = AdLoadState.Loaded
                                    }

                                    override fun onAdFailedToLoad(error: LoadAdError) {
                                        loadState = AdLoadState.Failed
                                    }
                                }
                                loadAd(AdRequest.Builder().build())
                            }
                        },
                        onRelease = { adView -> adView.destroy() },
                    )
                }

                AnimatedVisibility(
                    visible = loadState != AdLoadState.Loaded,
                    modifier = Modifier.matchParentSize(),
                    enter = EnterTransition.None,
                    exit = fadeOut(),
                ) {
                    ShimmerBox(
                        modifier = Modifier.fillMaxSize(),
                        shape = shape,
                        animate = loadState == AdLoadState.Loading,
                    )
                }
            }
        }
    }
}

@ComponentPreview
@Composable
private fun AdBannerPreview() {
    SquadBuilderTheme {
        AdBanner(
            adUnitId = "ca-app-pub-3940256099942544/6300978111",
        )
    }
}
