package com.linguaflow.app.presentation.navigation

import com.linguaflow.app.R

/**
 * Bottom navigation destinations.
 */
enum class BottomNavDestination(
    val route: Screen,
    val iconRes: Int,
    val selectedIconRes: Int
) {
    HOME(
        route = Screen.Home,
        iconRes = R.drawable.ic_home_outline,
        selectedIconRes = R.drawable.ic_home_filled
    ),
    LEARN(
        route = Screen.Learn,
        iconRes = R.drawable.ic_book_outline,
        selectedIconRes = R.drawable.ic_book_filled
    ),
    REVIEW(
        route = Screen.Practice,
        iconRes = R.drawable.ic_practice_outline,
        selectedIconRes = R.drawable.ic_practice_filled
    ),
    PROFILE(
        route = Screen.Profile,
        iconRes = R.drawable.ic_profile_outline,
        selectedIconRes = R.drawable.ic_profile_filled
    )
}
