package org.mathieu.cleanrmapi.presentation.navigation

/**
 * Navigation intentions of the location-details feature.
 *
 * Implemented by the scope in `ui.navigation.impl` over its internal router; the
 * [org.mathieu.cleanrmapi.ui.screens.locationdetails.LocationDetailsViewModel] receives it
 * by injection and never sees the router type.
 */
interface LocationDetailsNavigation {

    /** Closes the details screen; a no-op while only the root screen is on the stack. */
    fun goBack()


}