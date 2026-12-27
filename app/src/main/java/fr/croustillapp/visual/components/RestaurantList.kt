package fr.croustillapp.visual.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.croustillapp.R
import fr.croustillapp.data.model.Restaurant
import fr.croustillapp.ui.theme.AppDimens

@Composable
fun RestaurantList(
    restaurants: List<Restaurant>,
    isLoading: Boolean,
    isInitialLoading: Boolean,
    isInitError: Boolean,
    isDeepLinkPending: Boolean,
    favoriteIds: Set<String>,
    newRestaurantIds: Set<String>,
    isPrecisionExact: Boolean,
    maxDistanceSetting: String,
    onRestaurantClick: (Restaurant) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyGridState = rememberLazyGridState(),
    isFiltered: Boolean = false
) {
    val shimmerBrush = rememberShimmerBrush()

    val displayedRestaurants = remember(restaurants, favoriteIds) {
        restaurants.sortedByDescending { it.id in favoriteIds }
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        BoxWithConstraints(
            modifier = Modifier.widthIn(max = AppDimens.MaxContentWidth)
        ) {
            val columns = remember(maxWidth) {
                val calculated = ((maxWidth + AppDimens.cardSpacing) / (AppDimens.cardMinWidth + AppDimens.cardSpacing)).toInt()
                calculated.coerceIn(AppDimens.CARD_LINE_MIN, AppDimens.CARD_LINE_MAX)
            }

            when {
                isInitError -> {
                    InitialErrorState(onRetry = onRetry)
                }

                isLoading || isInitialLoading || restaurants.isEmpty() -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        userScrollEnabled = false,
                        horizontalArrangement = Arrangement.spacedBy(AppDimens.cardSpacing),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.cardSpacing)
                    ) {
                        items(10) {
                            RestaurantCardSkeleton(brush = shimmerBrush)
                        }
                    }
                }

                isFiltered -> {
                    EmptyState()
                }

                else -> {
                    LazyVerticalGrid(
                        state = listState,
                        columns = GridCells.Fixed(columns),
                        horizontalArrangement = Arrangement.spacedBy(AppDimens.cardSpacing),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.cardSpacing)
                    ) {
                        items(
                            items = displayedRestaurants,
                            key = { restaurant ->
                                val isFav = restaurant.id in favoriteIds
                                val isNew = restaurant.id in newRestaurantIds
                                "${restaurant.id}_fav_${isFav}_new_$isNew"
                            }
                        ) { restaurant ->
                            RestaurantCard(
                                restaurant = restaurant,
                                isFavorite = restaurant.id in favoriteIds,
                                isNew = restaurant.id in newRestaurantIds,
                                isPrecisionExact = isPrecisionExact,
                                maxDistanceSettingKey = maxDistanceSetting,
                                onClick = onRestaurantClick,
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = isDeepLinkPending,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.expandVertically(),
                exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.inverseSurface,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.error_deeplink_waiting),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}