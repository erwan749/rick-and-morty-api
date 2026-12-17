package org.mathieu.cleanrmapi.data.repositories

import org.mathieu.cleanrmapi.data.local.objects.toEntity
import org.mathieu.cleanrmapi.data.local.objects.toPreview
import org.mathieu.cleanrmapi.data.remote.CharacterApi
import org.mathieu.cleanrmapi.data.remote.LocationApi
import org.mathieu.cleanrmapi.data.remote.responses.CharacterResponse
import org.mathieu.cleanrmapi.domain.models.character.CharacterPreview
import org.mathieu.cleanrmapi.domain.models.character.CharacterStatus
import org.mathieu.cleanrmapi.domain.models.location.Location
import org.mathieu.cleanrmapi.domain.repositories.LocationRepository


/**
 * Data-layer implementation of [LocationRepository].
 *
 * Builds a full [Location] for the location details screen by combining two network calls:
 * the location itself through [LocationApi], then its residents through [CharacterApi],
 * whose ids are extracted from the resident URLs returned by the API.
 *
 * Residents are fetched in a single grouped request (`character/1,2,3`), except when there is
 * only one: the API then answers with an object instead of a list, so the single-character
 * endpoint is used. Nothing is cached here on purpose: the resident list is only needed by
 * this screen and is always read fresh.
 *
 * @property locationApi Remote service used to fetch the location.
 * @property characterApi Remote service used to fetch the residents of the location.
 */

internal class LocationRepositoryImpl(
    private val locationApi: LocationApi,
    private val characterApi : CharacterApi
) : LocationRepository {


    /**
     * Get a [Location] and a list of [CharacterPreview] living here
     *
     * One [id] make only a simple api call, getCharactersByIds with one id the api will return only one item and not a list
     * @param id of the location
     * @return [Location] whit a list of residents
     * @throws Exception if the location cannot be found.
     */
    override suspend fun getLocation(id: Int): Location {
        val response = locationApi.getLocation(id) ?: throw Exception("Location not found.")

        val residentIds = response.residents.mapNotNull { it.substringAfterLast("/").toIntOrNull() }

        val residents = when (residentIds.size){
            0 -> emptyList<CharacterResponse>()
            1 -> listOfNotNull(characterApi.getCharacter(residentIds.first()))
            else -> characterApi.getCharactersByIds(residentIds)
        }
        return Location(
            location = response.toEntity().toPreview(),
            residents = residents.map { it.toPreview() }
        )

    }

    /**
     * Maps a [CharacterResponse] to [CharacterPreview].
     * Unknown status set to [CharacterStatus.Unknown].
     */
    private fun CharacterResponse.toPreview() = CharacterPreview(
        id = id,
        name = name,
        status = tryOrNull { CharacterStatus.valueOf(status) } ?: CharacterStatus.Unknown,
        species = species
    )
}