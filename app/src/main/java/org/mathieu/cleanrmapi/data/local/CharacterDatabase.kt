package org.mathieu.cleanrmapi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import org.mathieu.cleanrmapi.data.local.objects.CharacterEntity
import org.mathieu.cleanrmapi.data.local.objects.LocationEntity

/**
 * Room database of the application's local character store.
 *
 * Successor of the former Realm `RMDatabase` / `RealmDatabase` pair: 2 entity
 * table, schema version 2, destructive fallback instead of Realm's
 * `deleteRealmIfMigrationNeeded()` — the same "no production migration yet" posture the
 * Realm configuration documented. Provisioned by the Koin `dataModule` through
 * `Room.databaseBuilder`.
 */
@Database(entities = [CharacterEntity::class, LocationEntity::class], version = 2, exportSchema = false)
abstract class CharacterDatabase : RoomDatabase() {

    /** Access point to the character table. */
    abstract fun characterDao(): CharacterDao
    /** Access point to the location table. */
    abstract fun locationDao(): LocationDao

    companion object {
        /** Persisted table name (carried over verbatim from the proven Room wiring). */
        const val CHARACTER_TABLE = "character_table"
        /** Persisted table name (carried over verbatim from the proven Room wiring). */
        const val LOCATION_TABLE = "location_table"
    }

}
