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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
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
private val PageDotSize = 5.dp
private val PageDotSpacing = 4.dp
private val PageDotsTopGap = 14.dp
private val PageDotsAreaHeight = PageDotsTopGap + PageDotSize
private val KakaoYellow = SquadColorTokens.BrandKakao
private val KakaoText = Color(0xFF191600)

/**
 * 공유 화면(전체 화면). 위에서 실제 공유될 카드를 미리 보고, 쿼터별 카드와 4쿼터 모아보기를 각각 켜고 끈다.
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
    onToggleAllQuarters: () -> Unit,
    onExport: (ShareTarget) -> Unit,
    onExported: (ShareTarget, List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val quarterCards = content.quarters.filter { it.quarter in selection.quarters }
    val cards: List<QuarterShareCard?> = if (selection.isAllQuartersOn) listOf(null) + quarterCards else quarterCards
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

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    SharePreview(content = content, cards = cards, modifier = Modifier.weight(1f, fill = false))

                    ShareOptions(selection = selection, onToggleQuarter = onToggleQuarter, onToggleAllQuarters = onToggleAllQuarters)
                }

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
    BoxWithConstraints(modifier = modifier.fillMaxWidth().padding(top = 8.dp)) {
        val availableWidth = maxWidth
        val maxCardHeight = maxHeight - PageDotsAreaHeight
        val singleCardScale = shareCardScale(availableWidth - SingleSidePadding * 2, maxCardHeight)
        Box(
            modifier = Modifier.fillMaxWidth().height(ShareCardHeight * singleCardScale + PageDotsAreaHeight),
            contentAlignment = Alignment.BottomCenter,
        ) {
            when (cards.size) {
                0 -> Text(
                    text = stringResource(R.string.share_hint_quarters),
                    modifier = Modifier.align(Alignment.Center),
                    style = SquadBuilderTheme.typography.label1Medium,
                    color = SquadColorTokens.TextTertiary,
                )

                else -> ShareCardPager(
                    content = content,
                    cards = cards,
                    availableWidth = availableWidth,
                    cardScale = if (cards.size > 1) shareCardScale(availableWidth - PeekSidePadding * 2, maxCardHeight) else singleCardScale,
                )
            }
        }
    }
}

private fun shareCardScale(maxWidth: Dp, maxHeight: Dp): Float =
    minOf(maxWidth / ShareCardWidth, maxHeight / ShareCardHeight, 1f)

@Composable
private fun ShareCardPager(
    content: ShareContent,
    cards: List<QuarterShareCard?>,
    availableWidth: Dp,
    cardScale: Float,
) {
    val pagerState = rememberPagerState { cards.size }
    val scope = rememberCoroutineScope()
    val cardWidth = ShareCardWidth * cardScale
    val cardHeight = ShareCardHeight * cardScale
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().height(cardHeight),
            contentPadding = PaddingValues(horizontal = (availableWidth - cardWidth) / 2),
            pageSpacing = CardSpacing,
        ) { page ->
            Box(
                modifier = Modifier
                    .size(cardWidth, cardHeight)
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
        if (cards.size > 1) {
            PageDots(
                pageCount = cards.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier.padding(top = PageDotsTopGap),
            )
        }
    }
}

@Composable
private fun PageDots(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.share_page_indicator, currentPage + 1, pageCount)
    Row(
        modifier = modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(PageDotSpacing),
    ) {
        repeat(pageCount) { page ->
            Box(
                modifier = Modifier
                    .size(PageDotSize)
                    .background(
                        color = if (page == currentPage) SquadColorTokens.Accent else SquadColorTokens.TextTertiary,
                        shape = CircleShape,
                    ),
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
    onToggleAllQuarters: () -> Unit,
) {
    // 쿼터 칩은 가운데 정렬. 화면이 좁아 넘치면 가로로 스크롤된다
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 24.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        for (quarter in 1..4) {
            SquadPill(
                text = stringResource(R.string.share_option_quarter, quarter),
                selected = quarter in selection.quarters,
                role = Role.Checkbox,
                onClick = { onToggleQuarter(quarter) },
            )
        }
        SquadPill(
            text = stringResource(R.string.share_option_all),
            selected = selection.isAllQuartersOn,
            role = Role.Checkbox,
            onClick = onToggleAllQuarters,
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

@Preview(widthDp = 360, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PageDotsPreview() {
    SquadBuilderTheme {
        PageDots(pageCount = 4, currentPage = 1, modifier = Modifier.padding(16.dp))
    }
}

@Preview(widthDp = 360, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun ShareOptionsPreview() {
    SquadBuilderTheme {
        ShareOptions(selection = ShareSelection(isAllQuartersOn = true), onToggleQuarter = {}, onToggleAllQuarters = {})
    }
}
