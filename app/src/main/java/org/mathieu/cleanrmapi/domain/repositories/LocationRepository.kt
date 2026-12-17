package org.mathieu.cleanrmapi.domain.repositories

import org.mathieu.cleanrmapi.domain.models.location.Location

interface LocationRepository {

    /**
     * Load the interface ask with the id
     *
     * @return [Location]
     */

    suspend fun getLocation(id: Int): Location
}