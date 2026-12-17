package org.mathieu.cleanrmapi.domain.models.location

import org.mathieu.cleanrmapi.domain.models.character.CharacterPreview

/**
 * Represents a specific location within a universe or dimension.
 *
 * @property location [LocationPreview] a light preview of where the character live
 * @property residents A list of [CharacterPreview] who have been known to reside or appear in this location.
 */
data class Location(
    val location: LocationPreview,
    val residents: List<CharacterPreview>
)