package org.mathieu.cleanrmapi.domain.models.character

/**
 * Represents a preview characterization.
 *
 * @property id The unique identifier for the character.
 * @property name The name of the character.
 * @property status The current status of the character (Alive, Dead, or Unknown).
 * @property species The species or classification of the character.
 */

data class CharacterPreview (
    val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
)