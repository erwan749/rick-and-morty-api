package org.mathieu.cleanrmapi.ui.screens.locationdetails

import android.app.Application
import org.koin.core.component.inject
import org.mathieu.cleanrmapi.domain.models.location.Location
import org.mathieu.cleanrmapi.domain.repositories.LocationRepository
import org.mathieu.cleanrmapi.presentation.navigation.LocationDetailsNavigation
import org.mathieu.cleanrmapi.ui.core.ViewModel

sealed interface UiEvent

/**
 * View model of the location details screen.
 *
 * Loads the full [Location] (its light info and its residents as character previews) through
 * the injected [LocationRepository], and exposes it in [LocationDetailsState].
 *
 * Unlike the character details screen, a failed load does not close the screen: the error is
 * kept in the state and displayed, so the user can see what went wrong before going back.
 * Closing the screen goes through the [LocationDetailsNavigation] intention, never through the
 * router itself.
 */

class LocationDetailsViewModel(application: Application) :
    ViewModel<LocationDetailsState, UiEvent>(LocationDetailsState(), application) {

    private val locationRepository: LocationRepository by inject()

    private val locationDetailsNavigation: LocationDetailsNavigation by inject()

    /**
     * Ask for the location who equal the id
     *
     * If Success the location is place in state
     * Else in error
     * In both case the loading is set to false
     * @param [locationId] the id of the location
     */
    fun init(locationId: Int) {
        fetchData(
            source = { locationRepository.getLocation(id = locationId) }
        ){
            onSuccess {
                updateState { copy(location  = it, error = null) }
            }

            onFailure {
                updateState { copy( error = it.toString() ) }
            }

            updateState { copy(isLoading = false) }
        }
    }

    /**
     * On click go back to the previous screen
     */
    fun onBackClicked(){
        locationDetailsNavigation.goBack()
    }

}

/**
 * The state shown by locationDetailScreen
 *
 * @property [isLoading] is set by default as true while the screen is not loaded
 * @property [location] is set by default as null while the location is not loaded or in error
 * @property [error] is set default as null while there is no error in the loading
 */

data class LocationDetailsState(
    val isLoading: Boolean = true,
    val location: Location? = null,
    val error: String? = null
)