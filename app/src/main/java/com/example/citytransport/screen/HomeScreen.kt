package com.example.citytransport.screen

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.fontscaling.MathUtils.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.screen.state.intent.HomeIntent
import com.example.citytransport.ui.theme.cardGradients
import com.example.citytransport.viewmodel.HomeViewModel
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.absoluteValue


@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(modifier = modifier
        .fillMaxSize()
        .systemBarsPadding()) {
        CarouselCard(state.cards, viewModel)
    }
}

@SuppressLint("RestrictedApi", "FrequentlyChangingValue")
@Composable
fun CarouselCard(cards: List<CardEntity>, viewModel: HomeViewModel) {
    val pagerState = rememberPagerState { cards.size + 1 }

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 40.dp),
        pageSpacing = 12.dp
    ) { page ->
        val pageOffset = (
                (pagerState.currentPage - page) + pagerState
                    .currentPageOffsetFraction
                ).absoluteValue

        val scale = lerp(0.88f, 1f, 1f - pageOffset)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .height(190.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    alpha = lerp(0.6f, 1f, 1f - pageOffset)
                }
        ) {
            if (page < cards.size) CardItem(cards[page]) else AddCardItem(viewModel)
        }
    }
}

@Composable
fun CardItem(card: CardEntity) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(card.colorStart.toULong()),
                        Color(card.colorEnd.toULong())
                    )
                )
            )
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Транспортна картка", color = Color.White)
            Icon(
                modifier = Modifier.rotate(90f),
                imageVector = Icons.Default.Wifi,
                contentDescription = null,
                tint = Color.White
            )
        }
        Spacer(Modifier.weight(1f))
        Text("**** **** **** ${card.number}", color = Color.White, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))
        Text("${card.month}/${card.year}", color = Color.White.copy(alpha = 0.8f))
    }
}

@Composable
fun AddCardItem(viewModel: HomeViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable {
                val gradient = cardGradients.random()
                viewModel.handleIntent(
                    HomeIntent.AddCard(
                        CardEntity(
                            number = (1000..9999).random(),
                            cvv = (100..999).random(),
                            month = (1..12).random(),
                            year = (26..30).random(),
                            colorStart = gradient.first.value.toLong(),
                            colorEnd = gradient.second.value.toLong()
                        )
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(8.dp))
            Text("Додати картку")
        }
    }
}