package com.android.finance.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

object Motion {
    // Apple-style smooth easing
    val PremiumEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    
    // Physics-based spring for responsive micro-interactions (press, scale)
    fun <T> responsiveSpring() = spring<T>(
        dampingRatio = 0.8f, // Minimal bounce, mostly settling
        stiffness = 400f    // Fast response
    )

    // Physics-based spring for smooth entry/settling (cards, list items)
    fun <T> gentleSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow
    )

    // Standard duration-based tween for fades/blurs
    fun <T> smoothTween(duration: Int = 240) = tween<T>(
        durationMillis = duration,
        easing = PremiumEasing
    )
}
