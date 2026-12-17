package org.mathieu.cleanrmapi.data.repositories

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.mathieu.cleanrmapi.data.local.CharacterDao
import org.mathieu.cleanrmapi.data.local.LocationDao
import org.mathieu.cleanrmapi.data.local.objects.LocationEntity
import org.mathieu.cleanrmapi.data.local.objects.toEntity
import org.mathieu.cleanrmapi.data.local.objects.toModel
import org.mathieu.cleanrmapi.data.remote.CharacterApi
import org.mathieu.cleanrmapi.data.remote.LocationApi
import org.mathieu.cleanrmapi.data.remote.responses.CharacterResponse
import org.mathieu.cleanrmapi.domain.models.character.Character
import org.mathieu.cleanrmapi.domain.repositories.CharacterRepository

private const val CHARACTER_PREFS = "character_repository_preferences"
private val nextPage = intPreferencesKey("next_characters_page_to_load")

private val Context.dataStore by preferencesDataStore(
    name = CHARACTER_PREFS
)

internal class CharacterRepositoryImpl(
    private val context: Context,
    private val characterApi: CharacterApi,
    private val characterDao: CharacterDao,
    private val locationDao: LocationDao,
    private val locationApi: LocationApi
) : CharacterRepository {

    /**
     * We pass a null value to toModel to avoid sending too many requests for an element that isn't displayed
     */

    override suspend fun getCharacters(): Flow<List<Character>> =
        characterDao
            .getCharacters()
            .mapElement(transform = { entity -> entity.toModel(null) } )
            .also { if (it.first().isEmpty()) fetchNext() }


    /**
     * Fetches the next batch of characters and saves them to local storage.
     *
     * This function works as follows:
     * 1. Reads the next page number from the data store.
     * 2. If there's a valid next page (i.e., page is not -1), it fetches characters from the API for that page.
     * 3. Extracts the next page number from the API response and updates the data store with it.
     * 4. Transforms the fetched character data into their corresponding local entities.
     * 5. Saves the transformed entities to the local database.
     *
     * Note: If the `next` attribute from the API response is null or missing, the page number is set to -1, indicating there's no more data to fetch.
     */
    private suspend fun fetchNext() {

        val page = context.dataStore.data.map { prefs -> prefs[nextPage] }.first()

        if (page != -1) {

            val response = characterApi.getCharacters(page)

            val nextPageToLoad = response.info.next?.split("?page=")?.last()?.toInt() ?: -1

            context.dataStore.edit { prefs -> prefs[nextPage] = nextPageToLoad }

            val objects = response.results.map(transform = CharacterResponse::toEntity)

            characterDao.saveCharacters(objects)
        }

    }

    /**
     * Retrieves the location with the specified ID.
     *
     * The function follows these steps:
     * 1. It checks whether [id] equals -1 and returns null
     * 2. It checks whether location exists locally
     * 3. If it does not find it locally, it retrieves it via the API.
     * 4. Once location has been retrieved via the API, it saves it to local storage.
     *
     * @param id The unique identifier of the location to retrieve.
     * @return The [LocationEntity] object representing the location details.
     */

    private suspend fun getOrFetchLocationEntity(id: Int): LocationEntity?{
        if(id == -1) return null
        return locationDao.getLocation(id)?:
            locationApi.getLocation(id = id)?.let { response ->
                val obj = response.toEntity()
                locationDao.insert(obj)
                obj
            }
    }


    override suspend fun loadMore() = fetchNext()


    /**
     * Retrieves the character with the specified ID.
     *
     * The function follows these steps:
     * 1. Tries to fetch the character from the local storage.
     * 2. If not found locally, it fetches the character from the API.
     * 3. Upon successful API retrieval, it saves the character to local storage.
     * 4. If the character is still not found, it throws an exception.
     *
     * @param id The unique identifier of the character to retrieve.
     * @return The [Character] object representing the character details.
     * @throws Exception If the character cannot be found both locally and via the API.
     */
    override suspend fun getCharacter(id: Int): Character =
        characterDao.getCharacter(id)?.let { entity -> entity.toModel(getOrFetchLocationEntity(entity.locationId))}
            ?: characterApi.getCharacter(id = id)?.let { response ->
                val obj = response.toEntity()
                characterDao.insert(obj)
                obj.toModel(getOrFetchLocationEntity(obj.locationId))
            }
            ?: throw Exception("Character not found.")


}


fun <T> tryOrNull(block: () -> T) = try {
    block()
} catch (_: Exception) {
    null
}

inline fun <T, R> Flow<List<T>>.mapElement(crossinline transform: suspend (value: T) -> R): Flow<List<R>> =
    this.map { list ->
        list.map { element -> transform(element) }
    }