package org.mathieu.cleanrmapi.domain.models.location

/**
 * Represents a specific location within a universe or dimension.
 *
 * @property id the id of the location
 * @property name The name of location
 * @property type Further description of the location.
 * @property dimension The dimension where is the location
 */
data class LocationPreview (
    val id : Int,
    val name : String,
    val type : String,
    val dimension: String
)