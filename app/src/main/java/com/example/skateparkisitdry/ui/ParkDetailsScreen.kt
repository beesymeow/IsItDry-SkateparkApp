package com.example.skateparkisitdry.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.skateparkisitdry.model.ParkStatus
import com.example.skateparkisitdry.R
import com.example.skateparkisitdry.data.testParks
import com.example.skateparkisitdry.model.ParkType
import com.example.skateparkisitdry.ui.theme.SkateparkIsItDryTheme
import java.time.format.DateTimeFormatter

private val TIME_FORMAT = DateTimeFormatter.ofPattern("EEE HH:mm") // shows "Wed 1630"
@Composable
fun ParkDetailRoute(
    modifier: Modifier = Modifier,
    viewModel: SkateparkDetailsViewModel = viewModel(factory = SkateparkDetailsViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ParkDetailScreen(uiState = uiState, onWetClick = viewModel::reportWet, modifier = modifier)
}

@Composable
fun ParkDetailScreen(  // Draw the screen
    uiState: ParkDetailUiState,
    onWetClick: () -> Unit,
    modifier: Modifier = Modifier

){
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(30.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            val park = uiState.park
            if (park == null) {
                Text(text = stringResource(R.string.no_park_selected))
            } else {
                val statusText = when (uiState.status) { // What state to show for current skatepark
                    ParkStatus.UNKNOWN -> R.string.status_unknown
                    ParkStatus.DRY -> R.string.status_dry
                    ParkStatus.WET -> R.string.status_wet
                }
                Text(text = park.name,             // Name
                    style = MaterialTheme.typography.headlineMedium)

                var parkTypeString = when(park.parkType){            // Park Type
                    ParkType.OUTDOOR -> stringResource(R.string.outdoor_park)
                    else -> stringResource(R.string.indoor_park)
                }
                Text(text = stringResource(R.string.park_type_label, parkTypeString),
                    style = MaterialTheme.typography.bodyLarge)

                Text(text = stringResource(R.string.address_label, park.address),      // Address                             //Address
                    style = MaterialTheme.typography.bodyMedium)

                park.what3words?.let { Text(text = "| what3words\n$it",
                    style = MaterialTheme.typography.bodyMedium) } // If what3words is null then dont show

                val hoursAgo = uiState.lastRainHoursAgo  // When last rained?
                val rainText = when {
                    park.parkType == ParkType.INDOOR -> null   // not for indoor park
                    uiState.weather == null -> null          //if failed
                    uiState.rainNow -> stringResource(R.string.raining_now) // if raining now
                    hoursAgo == null -> stringResource(R.string.no_recent_rain) // not rained recenty
                    hoursAgo == 1 -> stringResource(R.string.last_rained_just_now) //rained just now
                    else -> stringResource(R.string.last_rained_hours, hoursAgo) //how long ago last rain
                }

                rainText?.let {
                    Text(text = it, style = MaterialTheme.typography.bodyLarge)
                }

                if(uiState.weatherError){  // Show weather error on screen
                    Text(
                        text = stringResource(R.string.weather_failed),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                if(uiState.reportError){  //show report error on screen
                    Text(
                        text = stringResource(R.string.report_failed),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }


                uiState.reportedTimeHoursAgo?.let { hours ->  // Show how long ago depending on the datetime val
                    val text = when {
                        hours <= 1L -> stringResource(R.string.reported_wet_recently)
                        else -> stringResource(R.string.reported_wet_time, hours)
                    }
                    Text(text = text, style = MaterialTheme.typography.bodyLarge)
                }


                Text(text = stringResource(statusText))

                uiState.nextDry?.let { next -> // only draws when there is value
                    Text(
                        text = stringResource(R.string.next_dry, next.format(TIME_FORMAT)), // viewmodel holds the time, screen formats it
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                if (uiState.status == ParkStatus.WET && uiState.nextDry == null && !uiState.weatherError) {
                    Text(
                        text = stringResource(R.string.not_dry_soon),  // Shows text for when raining for next 2 days.
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                if(park.parkType != ParkType.INDOOR) { // Only show wet button if outdoor park since indoor cant be wet
                    Button(
                        onClick = onWetClick, // When user clicks "Wet?"
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text(stringResource(R.string.wet_questionmark))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ParkDetailScreenPreview() {
    SkateparkIsItDryTheme {
        ParkDetailScreen(uiState = ParkDetailUiState(park = testParks.first()), onWetClick = {})
    }
}