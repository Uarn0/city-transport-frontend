package com.example.citytransport.screen

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.fontscaling.MathUtils.lerp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.citytransport.data.entities.CardEntity
import com.example.citytransport.screen.state.HomeState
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
    var isEditMode by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) {

        DeleteHint(visible = isEditMode)

        CarouselCard(
            state = state,
            viewModel = viewModel,
            isEditMode = isEditMode,
            onEnterEditMode = { isEditMode = true },
            onExitEditMode = { isEditMode = false }
        )

    }
}

@SuppressLint("RestrictedApi", "FrequentlyChangingValue", "AutoboxingStateValueProperty")
@Composable
fun CarouselCard(
    viewModel: HomeViewModel, isEditMode: Boolean,
    onEnterEditMode: () -> Unit,
    onExitEditMode: () -> Unit,
    state: HomeState,
) {
    val pagerState = rememberPagerState { if (state.canAddCard) state.cards.size + 1 else state.cards.size }
    HorizontalPager(
        state = pagerState,
        key = { page -> state.cards.getOrNull(page)?.id ?: Int.MIN_VALUE },
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 40.dp),
        pageSpacing = 12.dp
    ) { page ->
        val pageOffset = (
                (pagerState.currentPage - page) + pagerState
                    .currentPageOffsetFraction
                ).absoluteValue

        val scale = lerp(0.88f, 1f, 1f - pageOffset)
        val card = state.cards.getOrNull(page)
        val isCard = card != null
        var offsetY by remember { mutableFloatStateOf(0f) }

        val threshold = with(LocalDensity.current) { 120.dp.toPx() }

        val shake = rememberInfiniteTransition(label = "shake")

        val angle by shake.animateFloat(
            initialValue = -1.5f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                tween(110, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "angle"
        )

        val dragProgress = (-offsetY / threshold).coerceIn(0f, 1f)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(1.dp))
                .height(190.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationY = offsetY
                    alpha = lerp(0.6f, 1f, 1f - pageOffset) * (1f - dragProgress * 0.6f)
                    rotationZ = if (isEditMode && isCard) angle else 0f

                }
                .then(
                    if (isCard) Modifier.combinedClickable(
                        onClick = { if (isEditMode) onExitEditMode() },
                        onLongClick = { onEnterEditMode() },
                        onDoubleClick = {
                            val gradient = cardGradients.random()
                            viewModel.handleIntent(
                                HomeIntent.UpdateCard(
                                    card.copy(
                                        colorStart = gradient.first.value.toLong(),
                                        colorEnd = gradient.second.value.toLong()
                                    )
                                )
                            )
                        }
                    ) else Modifier
                )
                .then(
                    if (isEditMode && isCard) Modifier.pointerInput(card.id) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                offsetY = (offsetY + dragAmount).coerceAtMost(0f)
                            },
                            onDragEnd = {
                                if (offsetY < -threshold) {
                                    viewModel.handleIntent(HomeIntent.DeleteCard(card))
                                }
                                offsetY = 0f
                            },
                            onDragCancel = { offsetY = 0f }
                        )
                    } else Modifier
                )
        ) {
            if (card != null) CardItem(card) else AddCardItem(viewModel)
        }
    }
}

@Composable
fun CardItem(card: CardEntity) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(1.dp))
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
fun DeleteHint(visible: Boolean) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowUp,
                contentDescription = null,
                tint = Color(0xFFC0392B),
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = "Видалити",
                color = Color(0xFFC0392B),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun AddCardItem(viewModel: HomeViewModel) {

    /*Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = {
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
            }
        ) {
            Text("Додати картку")
        }
    }*/
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(1.dp))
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