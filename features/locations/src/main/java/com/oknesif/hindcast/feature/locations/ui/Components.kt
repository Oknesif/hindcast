package com.oknesif.hindcast.feature.locations.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oknesif.hindcast.core.designsystem.icon.weatherIcon
import com.oknesif.hindcast.core.designsystem.theme.HindcastTextStyles
import com.oknesif.hindcast.core.designsystem.theme.HindcastTheme
import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.feature.locations.R
import com.oknesif.hindcast.domain.model.CachedWeather

@Composable
fun SectionOverline(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = HindcastTextStyles.overline,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(vertical = 8.dp),
    )
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp)),
        singleLine = true,
        placeholder = { Text(stringResource(R.string.locations_search_placeholder)) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.locations_clear)
                    )
                }
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

/** A selectable location row (current location or a saved city). */
@Composable
@Suppress("LongMethod")
fun LocationRow(
    city: City,
    weather: CachedWeather?,
    selected: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val onContainer = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        color = container,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (isCurrent) {
                Icon(
                    Icons.Rounded.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            } else if (weather != null) {
                Icon(
                    painter = weatherIcon(weather.snapshot.condition),
                    contentDescription = null,
                    modifier = Modifier.size(34.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                Box(Modifier.size(34.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(city.name, fontSize = 17.sp, fontWeight = FontWeight.W600, color = onContainer)
                if (weather != null) {
                    val delta = weather.snapshot.delta
                    val tone = compactDeltaTone(delta)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            weather.snapshot.condition.label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.W500,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (tone != null && delta != null) {
                            val toneColor = when (tone) {
                                DeltaTone.WARM -> HindcastTheme.colors.warm
                                DeltaTone.COOL -> HindcastTheme.colors.cool
                                DeltaTone.NEUTRAL -> HindcastTheme.colors.neutralDelta
                            }
                            val text = when (tone) {
                                DeltaTone.WARM -> stringResource(R.string.locations_vs_yest_warmer, delta)
                                DeltaTone.COOL -> stringResource(R.string.locations_vs_yest_cooler, delta)
                                DeltaTone.NEUTRAL -> stringResource(R.string.locations_vs_yest_neutral)
                            }
                            Text(
                                text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.W600,
                                color = toneColor
                            )
                        }
                    }
                } else {
                    Text(
                        city.region,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.W500,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (weather != null) {
                Text(
                    "${weather.snapshot.currentTemp}°",
                    style = HindcastTextStyles.savedCityTemp,
                    color = onContainer
                )
            }
        }
    }
}

/** A search result row with a trailing add affordance. */
@Composable
fun SearchResultRow(city: City, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onAdd)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(city.name, fontSize = 16.sp, fontWeight = FontWeight.W600)
            if (city.region.isNotBlank()) {
                Text(
                    city.region,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(
            Icons.Rounded.Add,
            contentDescription = stringResource(R.string.locations_add),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}
