package org.mathieu.cleanrmapi.ui.screens.locationdetails

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.mathieu.cleanrmapi.domain.models.character.CharacterPreview
import org.mathieu.cleanrmapi.domain.models.character.CharacterStatus
import org.mathieu.cleanrmapi.domain.models.location.Location
import org.mathieu.cleanrmapi.domain.models.location.LocationPreview
import org.mathieu.cleanrmapi.ui.core.composables.LocationCard
import org.mathieu.cleanrmapi.ui.core.composables.PreviewContent
import org.mathieu.cleanrmapi.ui.core.theme.Purple40
import org.mathieu.cleanrmapi.ui.navigation.NavScreen
import org.mathieu.projet2.R

private typealias UIState = LocationDetailsState


/**
 * Location details as a navigation key: the location id travels in the constructor, and the
 * screen renders itself through [MainComponent].
 *
 * Pushed on the back stack when the user taps the location card of a character; shows the
 * same card as the previous screen, followed by the list of the location's residents.
 *
 * @property locationId Identifier of the location to display.
 */
data class LocationDetailsScreen(val locationId: Int) : NavScreen {

    @Composable
    override fun MainComponent(modifier: Modifier) {
        val viewModel: LocationDetailsViewModel = viewModel()
        val state by viewModel.state.collectAsState()

        viewModel.init(locationId = locationId)

        LocationDetailsContent(
            modifier = modifier,
            state = state,
            onClickBack = viewModel::onBackClicked
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LocationDetailsContent(
    modifier: Modifier = Modifier,
    state: UIState = UIState(),
    onClickBack: () -> Unit = { }
) = Scaffold(modifier = modifier, topBar = {
    Row(
        modifier = Modifier
            .background(Purple40)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier
                .padding(16.dp)
                .clickable(onClick = onClickBack),
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "",
            colorFilter = ColorFilter.tint(Color.White)
        )

        Text(
            text = state.location?.location?.name ?: "",
            textAlign = TextAlign.Center,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}) { paddingValues ->
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        when {
            state.isLoading -> CircularProgressIndicator()

            state.error != null -> Text(text = state.error, color = Purple40)

            state.location != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                LocationCard(location = state.location.location)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.location_details_residents),
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (state.location.residents.isEmpty()) {
                    Text(text = stringResource(R.string.location_details_no_resident))
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(items = state.location.residents, key = { it.id }) { resident ->
                            ResidentRow(resident = resident)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResidentRow(resident: CharacterPreview, modifier: Modifier = Modifier) =
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = resident.name, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "${resident.species} · ${resident.status}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }

@Preview
@Composable
private fun LocationDetailsPreview() = PreviewContent {
    LocationDetailsContent(
        state = UIState(
            isLoading = false,
            location = Location(
                location = LocationPreview(
                    id = 3,
                    name = "Citadel of Ricks",
                    type = "Space station",
                    dimension = "unknown"
                ),
                residents = listOf(
                    CharacterPreview(
                        id = 8,
                        name = "Adjudicator Rick",
                        status = CharacterStatus.Dead,
                        species = "Human"
                    ),
                    CharacterPreview(
                        id = 14,
                        name = "Alien Morty",
                        status = CharacterStatus.Unknown,
                        species = "Alien"
                    )
                )
            )
        )
    )
}
