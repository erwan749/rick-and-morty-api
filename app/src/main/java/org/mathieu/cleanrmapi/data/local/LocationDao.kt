package org.mathieu.cleanrmapi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.mathieu.cleanrmapi.data.local.objects.LocationEntity

/**
 * Room access object exposing the queries the repository needs on the character table.
 *
 * This is the Room counterpart of the former Realm `LocationLocal`: the same four
 * operations (list as [Flow], get by id, single insert) with the same
 * presence semantics — [getLocation] returns `null` when the row is absent, and both
 * inserts replace an existing row with the same primary key
 */

@Dao
interface LocationDao {

    /**
     * Returns the location stored under [id], or `null` when no such row exists
     */
    @Query("select * from ${CharacterDatabase.LOCATION_TABLE} where id = :id")
    suspend fun getLocation(id: Int): LocationEntity?

    /**
     * Persists a single location, replacing an existing row with the same [LocationEntity.id].
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(location: LocationEntity)
}