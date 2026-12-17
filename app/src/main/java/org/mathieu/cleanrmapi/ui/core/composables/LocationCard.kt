package org.mathieu.cleanrmapi.ui.core.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.mathieu.cleanrmapi.domain.models.location.LocationPreview

/**
 * Displays a card with location information
 * @param [location]
 * @param [onClick]
 */
@Composable
fun LocationCard(
    location: LocationPreview,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = { }
){
    Card(onClick = onClick, modifier = modifier){
        Column(Modifier.padding(16.dp)) {
            Text(text = location.name, style = MaterialTheme.typography.titleMedium)
            Text(text = location.type, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview
@Composable
private fun LocationCardPreview() = PreviewContent {
    LocationCard(location = LocationPreview(id = 3, name = "Citadel of Ricks", type = "Space station", dimension = "unknown"))
}