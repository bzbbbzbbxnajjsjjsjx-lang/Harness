package io.github.aedev.flow.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Expressive shape scale for the starter template.
 *
 * Maps named shape roles to MaterialTheme.shapes so every component uses
 * theme tokens rather than inline corner radii.
 */
object Shape {
    /** No corner radius — sharp corners. */
    val none = RoundedCornerShape(0.dp)

    /** Extra small radius — chips, small badges, avatar overlays. */
    val extraSmall = MaterialTheme.shapes.extraSmall

    /** Small radius — buttons, small cards, input fields. */
    val small = MaterialTheme.shapes.small

    /** Medium radius — standard cards, dialogs, sheets. */
    val medium = MaterialTheme.shapes.medium

    /** Large radius — prominent cards, hero containers. */
    val large = MaterialTheme.shapes.large

    /** Extra large radius — full-surface containers, modal bottom sheets. */
    val extraLarge = MaterialTheme.shapes.extraLarge

    /** Full circle radius — avatars, circular buttons. */
    val full = CircleShape

    /**
     * Builds a [Shapes] instance with this template's scale.
     * Use when configuring [MaterialExpressiveTheme] directly.
     */
    fun toShapes(): Shapes = Shapes(
        none = none,
        extraSmall = extraSmall,
        small = small,
        medium = medium,
        large = large,
        extraLarge = extraLarge,
    )
}
