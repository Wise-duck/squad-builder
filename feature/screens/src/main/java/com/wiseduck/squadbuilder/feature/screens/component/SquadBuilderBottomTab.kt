package com.wiseduck.squadbuilder.feature.screens.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.slack.circuit.runtime.screen.Screen
import com.wiseduck.squadbuilder.feature.screens.HomeScreen
import com.wiseduck.squadbuilder.feature.screens.ProfileScreen
import com.wiseduck.squadbuilder.feature.screens.R

enum class SquadBuilderBottomTab(
    @StringRes val labelResId: Int,
    val screen: Screen,
    @DrawableRes val iconResId: Int? = null,
    @DrawableRes val selectedIconResId: Int? = null,
) {
    HOME(
        labelResId = R.string.home_label,
        screen = HomeScreen,
        iconResId = R.drawable.ic_home,
        selectedIconResId = R.drawable.ic_home_filled,
    ),
    PROFILE(
        labelResId = R.string.profile_label,
        screen = ProfileScreen,
    ),
}
