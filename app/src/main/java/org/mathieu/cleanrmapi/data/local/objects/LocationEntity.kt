package org.mathieu.cleanrmapi.data.local.objects

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.mathieu.cleanrmapi.data.local.CharacterDatabase
import org.mathieu.cleanrmapi.data.remote.responses.LocationResponse
import org.mathieu.cleanrmapi.domain.models.location.LocationPreview


/**
 * Room entity of a location stored in the local database.
 *
 * @property id the id of the location
 * @property name The name of location
 * @property type Further description of the location.
 * @property dimension The dimension where is the location
*/

@Entity(tableName = CharacterDatabase.LOCATION_TABLE)
class LocationEntity (
    @PrimaryKey
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String
)

/**
 * Maps [LocationEntity] to [LocationPreview].
 */

internal fun LocationEntity.toPreview() = LocationPreview(
    id = id,
    name = name,
    type = type,
    dimension = dimension
)

/**
 * Maps [LocationResponse] to [LocationEntity].
 */
internal fun LocationResponse.toEntity() = LocationEntity(
    id = id,
    name = name,
    type = type,
    dimension = dimension
)
