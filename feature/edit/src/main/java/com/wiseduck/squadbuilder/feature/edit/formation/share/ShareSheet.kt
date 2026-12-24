package com.wiseduck.squadbuilder.feature.edit.formation.share

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.wiseduck.squadbuilder.core.common.extensions.saveToDisk
import com.wiseduck.squadbuilder.core.designsystem.component.pill.SquadPill
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBar
import com.wiseduck.squadbuilder.feature.edit.R
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import com.wiseduck.squadbuilder.core.designsystem.R as DesignSystemR

/** 내보내기 대상: 갤러리 저장 또는 카카오톡 공유. */
enum class ShareTarget { GALLERY, KAKAO }

private const val FRAMES_TO_WAIT_BEFORE_CAPTURE = 2
private const val NEIGHBOR_SCALE = 0.9f
private const val NEIGHBOR_ALPHA = 0.5f
private val SingleSidePadding = 18.dp
private val PeekSidePadding = 34.dp
private val CardSpacing = 10.dp
private val KakaoYellow = SquadColorTokens.BrandKakao
private val KakaoText = Color(0xFF191600)

/**
 * 공유 화면(전체 화면). 위에서 실제 공유될 카드를 미리 보고, 쿼터 토글 또는 4쿼터 모아보기를 고른다.
 * 캡처는 보드가 아니라 공유 카드만 화면에 보이지 않게 그려서 하므로 편집용 UI가 찍히지 않는다.
 *
 * @param exportTarget null이 아니면 캡처를 시작한다. 끝나면 [onExported]로 캐시 파일 경로를 넘긴다.
 */
@Composable
fun ShareSheet(
    content: ShareContent,
    selection: ShareSelection,
    exportTarget: ShareTarget?,
    onToggleQuarter: (Int) -> Unit,
    onSelectAllQuarters: () -> Unit,
    onExport: (ShareTarget) -> Unit,
    onExported: (ShareTarget, List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val cards: List<QuarterShareCard?> = when (selection) {
        ShareSelection.AllQuarters -> listOf(null)
        is ShareSelection.Quarters -> selection.quarters.mapNotNull { q -> content.quarters.firstOrNull { it.quarter == q } }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            onExport(ShareTarget.GALLERY)
        } else {
            Toast.makeText(context, R.string.share_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }
    val onSaveClick = {
        val needsPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE) else onExport(ShareTarget.GALLERY)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // 캡처용 카드: 미리보기 뒤에 같은 크기로 배치하고 녹화만 한다(화면에는 그리지 않음)
            if (exportTarget != null) {
                CaptureLayer(content = content, cards = cards, onCaptured = { paths -> onExported(exportTarget, paths) })
            }

            Column(modifier = Modifier.fillMaxSize()) {
                SquadTopBar(
                    title = stringResource(R.string.share_title),
                    navigationIcon = R.drawable.ic_close,
                    navigationDescription = stringResource(R.string.share_close_description),
                    onNavigationClick = onDismiss,
                )

                SharePreview(content = content, cards = cards, modifier = Modifier.weight(1f))

                ShareOptions(selection = selection, onToggleQuarter = onToggleQuarter, onSelectAllQuarters = onSelectAllQuarters)

                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val enabled = selection.imageCount > 0 && exportTarget == null
                    Button(
                        onClick = onSaveClick,
                        enabled = enabled,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                        colors = ButtonDefaults.buttonColors(containerColor = SquadColorTokens.Surface2, contentColor = Color.White),
                    ) {
                        if (exportTarget == ShareTarget.GALLERY) {
                            Progress()
                        } else {
                            Text(stringResource(R.string.share_save), style = SquadBuilderTheme.typography.label14Bold)
                        }
                    }
                    Button(
                        onClick = { onExport(ShareTarget.KAKAO) },
                        enabled = enabled,
                        modifier = Modifier.weight(1.4f).height(46.dp),
                        shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                        colors = ButtonDefaults.buttonColors(containerColor = KakaoYellow, contentColor = KakaoText),
                    ) {
                        if (exportTarget == ShareTarget.KAKAO) {
                            Progress(KakaoText)
                        } else {
                            Icon(
                                painter = painterResource(DesignSystemR.drawable.ic_kakao),
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = KakaoText,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.share_kakao), style = SquadBuilderTheme.typography.label14Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SharePreview(content: ShareContent, cards: List<QuarterShareCard?>, modifier: Modifier = Modifier) {
    if (cards.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.share_hint_quarters),
                style = SquadBuilderTheme.typography.label1Medium,
                color = SquadColorTokens.TextTertiary,
            )
        }
        return
    }
    val pagerState = rememberPagerState { cards.size }
    val scope = rememberCoroutineScope()
    val sidePadding = if (cards.size > 1) PeekSidePadding else SingleSidePadding
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 8.dp)) {
            val cardScale = minOf((maxWidth - sidePadding * 2) / ShareCardWidth, maxHeight / ShareCardHeight, 1f)
            val cardWidth = ShareCardWidth * cardScale
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = (maxWidth - cardWidth) / 2),
                pageSpacing = CardSpacing,
            ) { page ->
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(cardWidth, ShareCardHeight * cardScale)
                            .graphicsLayer {
                                val offset = (page - pagerState.currentPage - pagerState.currentPageOffsetFraction).coerceIn(-1f, 1f)
                                val distance = offset.absoluteValue
                                scaleX = 1f - (1f - NEIGHBOR_SCALE) * distance
                                scaleY = scaleX
                                alpha = 1f - (1f - NEIGHBOR_ALPHA) * distance
                                transformOrigin = TransformOrigin(if (offset > 0f) 0f else 1f, 0.5f)
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = null,
                                indication = null,
                                enabled = page != pagerState.currentPage,
                                onClick = { scope.launch { pagerState.animateScrollToPage(page) } },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .requiredSize(ShareCardWidth, ShareCardHeight)
                                .graphicsLayer {
                                    scaleX = cardScale
                                    scaleY = cardScale
                                },
                        ) {
                            CardFor(content = content, card = cards[page])
                        }
                    }
                }
            }
        }
        if (cards.size > 1) {
            Text(
                text = stringResource(R.string.share_page_indicator, pagerState.currentPage + 1, cards.size),
                modifier = Modifier.padding(top = 8.dp),
                style = SquadBuilderTheme.typography.caption1Regular,
                color = SquadColorTokens.TextTertiary,
            )
        }
    }
}

@Composable
private fun CardFor(content: ShareContent, card: QuarterShareCard?) {
    if (card == null) AllQuartersShareCardView(content = content) else QuarterShareCardView(content = content, card = card)
}

@Composable
private fun ShareOptions(
    selection: ShareSelection,
    onToggleQuarter: (Int) -> Unit,
    onSelectAllQuarters: () -> Unit,
) {
    val selectedQuarters = (selection as? ShareSelection.Quarters)?.quarters.orEmpty()
    // 쿼터 칩은 가운데 정렬. 화면이 좁아 넘치면 가로로 스크롤된다
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        for (quarter in 1..4) {
            SquadPill(
                text = stringResource(R.string.share_option_quarter, quarter),
                selected = quarter in selectedQuarters,
                role = Role.Checkbox,
                onClick = { onToggleQuarter(quarter) },
            )
        }
        SquadPill(
            text = stringResource(R.string.share_option_all),
            selected = selection == ShareSelection.AllQuarters,
            role = Role.RadioButton,
            onClick = onSelectAllQuarters,
        )
    }
}

@Composable
private fun Progress(color: Color = Color.White) {
    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = color, strokeWidth = 2.dp)
}

/** 선택된 카드들을 녹화만 하고 화면에는 그리지 않은 뒤, PNG로 캐시에 저장해 경로를 넘긴다. */
@Composable
private fun CaptureLayer(
    content: ShareContent,
    cards: List<QuarterShareCard?>,
    onCaptured: (List<String>) -> Unit,
) {
    val context = LocalContext.current
    val layers: List<GraphicsLayer> = cards.map { rememberGraphicsLayer() }
    cards.forEachIndexed { index, card ->
        Box(
            modifier = Modifier
                .requiredSize(ShareCardWidth, ShareCardHeight)
                .drawWithContent { layers[index].record { this@drawWithContent.drawContent() } },
        ) {
            CardFor(content = content, card = card)
        }
    }
    val names = remember(cards) { cards.map { it?.let { card -> "lineup_q${card.quarter}" } ?: "lineup_all" } }
    LaunchedEffect(cards) {
        repeat(FRAMES_TO_WAIT_BEFORE_CAPTURE) { withFrameNanos { } }
        val paths = layers.mapIndexedNotNull { index, layer ->
            runCatching { layer.toImageBitmap().saveToDisk(context, names[index]) }.getOrNull()
        }
        onCaptured(paths)
    }
}

@Preview(widthDp = 360, heightDp = 520, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SharePreviewSinglePreview() {
    SquadBuilderTheme {
        SharePreview(content = previewContent, cards = previewContent.quarters)
    }
}

@Preview(widthDp = 360, heightDp = 520, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SharePreviewMultiplePreview() {
    SquadBuilderTheme {
        val first = previewContent.quarters.first()
        SharePreview(content = previewContent, cards = listOf(first, first.copy(quarter = 2), first.copy(quarter = 3)))
    }
}
