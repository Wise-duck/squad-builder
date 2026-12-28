package com.wiseduck.squadbuilder.feature.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.slack.circuit.backstack.rememberSaveableBackStack
import com.slack.circuit.foundation.Circuit
import com.slack.circuit.foundation.CircuitCompositionLocals
import com.slack.circuit.foundation.NavigableCircuitContent
import com.slack.circuit.foundation.rememberCircuitNavigator
import com.slack.circuit.runtime.Navigator
import com.slack.circuitx.gesturenavigation.GestureNavigationDecorationFactory
import com.wiseduck.squadbuilder.core.common.analytics.AnalyticsService
import com.wiseduck.squadbuilder.core.common.events.DialogSpec
import com.wiseduck.squadbuilder.core.common.events.EventHandler
import com.wiseduck.squadbuilder.core.common.events.SquadBuilderEvent
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderDialog
import com.wiseduck.squadbuilder.feature.screens.LoginScreen
import com.wiseduck.squadbuilder.feature.screens.SplashScreen
import com.wiseduck.squadbuilder.feature.screens.SquadBuilderScreen
import com.wiseduck.squadbuilder.feature.screens.analyticsName
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var circuit: Circuit

    @Inject
    lateinit var analyticsService: AnalyticsService

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        // 앱이 다크 고정이라 시스템이 라이트 모드여도 상태바·내비게이션바 아이콘을 밝게 둔다
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        setContent {
            SquadBuilderTheme {
                val backStack = rememberSaveableBackStack(SplashScreen)
                val navigator = rememberCircuitNavigator(backStack)

                // 백스택 맨 위 화면이 바뀔 때마다(push, pop, 뒤로가기) screen_view를 남긴다
                val topRecord = backStack.topRecord
                LaunchedEffect(topRecord?.key) {
                    (topRecord?.screen as? SquadBuilderScreen)?.let { screen ->
                        analyticsService.logScreenView(
                            screenName = screen.analyticsName,
                            screenClass = screen::class.java.simpleName,
                        )
                    }
                }

                val dialogSpec = remember { mutableStateOf<DialogSpec?>(null) }

                LaunchedEffect(navigator) {
                    EventHandler.eventFlow.collect { event ->
                        when (event) {
                            is SquadBuilderEvent.ShowDialog -> dialogSpec.value = event.dialogSpec
                            SquadBuilderEvent.LoginRequired -> {
                                navigator.resetRoot(LoginScreen, Navigator.StateOptions(clear = true))
                            }
                        }
                    }
                }

                dialogSpec.value?.let { spec ->
                    SquadBuilderDialog(
                        onDismissRequest = { dialogSpec.value = null },
                        onConfirmRequest = {
                            spec.onConfirm()
                            dialogSpec.value = null
                        },
                        dismissButtonText = spec.dismissButton,
                        confirmButtonText = spec.confirmButton.asString(),
                        title = spec.title?.asString(),
                        description = spec.message.asString(),
                    )
                }

                CircuitCompositionLocals(circuit) {
                    NavigableCircuitContent(
                        modifier = Modifier.fillMaxSize(),
                        backStack = backStack,
                        navigator = navigator,
                        decoratorFactory = remember(navigator) {
                            GestureNavigationDecorationFactory(
                                onBackInvoked = navigator::pop,
                            )
                        },
                    )
                }
            }
        }
    }
}
