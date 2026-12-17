package org.mathieu.cleanrmapi.domain.repositories

import org.mathieu.cleanrmapi.domain.models.location.Location

/**
 * Domain contract to obtain a full [Location]: its light information and its residents.
 *
 * Declared in the domain so that the presentation layer depends only on this abstraction;
 * the data layer provides the implementation, injected by Koin. The domain never knows
 * whether the data comes from the network, a local cache or a mock.
 */
interface LocationRepository {

    /**
     * Return the location of the id
     *
     * @param id of the location
     * @return [Location] with its residents
     * @throws Exception if the location cannot be found.
     */
    suspend fun getLocation(id: Int): Location
}