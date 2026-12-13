package com.streamvault.app.ui.screens.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.streamvault.app.R
import com.streamvault.app.ui.design.AppColors
import com.streamvault.domain.repository.ProviderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val providerRepository: ProviderRepository
) : ViewModel() {

    private val _hasProviders = MutableStateFlow<Boolean?>(null)
    val hasProviders: StateFlow<Boolean?> = _hasProviders.asStateFlow()

    init {
        viewModelScope.launch {
            providerRepository.getProviders()
                .map { it.isNotEmpty() }
                .collect { _hasProviders.value = it }
        }
    }
}

@Composable
fun WelcomeScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToSetup: () -> Unit,
    viewModel: WelcomeViewModel = hiltViewModel()
) {
    val hasProviders by viewModel.hasProviders.collectAsStateWithLifecycle()

    // beOUT Cinema splash: the emblem grows in over a violet glow, then the wordmark rises in.
    // It stays at least 1.1 s so the animation is seen, then goes on as before.
    val appear = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    val pulse = androidx.compose.animation.core.rememberInfiniteTransition(label = "splashPulse")
    val glow by pulse.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(1200),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "splashGlow"
    )
    LaunchedEffect(Unit) {
        appear.animateTo(1f, androidx.compose.animation.core.tween(900, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }
    LaunchedEffect(hasProviders) {
        if (hasProviders == null) return@LaunchedEffect
        kotlinx.coroutines.delay(1100)
        when (hasProviders) {
            true -> onNavigateToHome()
            false -> onNavigateToSetup()
            null -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Canvas),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(520.dp)
                .graphicsLayer { alpha = appear.value * glow }
                .background(
                    Brush.radialGradient(
                        colors = listOf(AppColors.Brand.copy(alpha = 0.42f), AppColors.VioletDeep.copy(alpha = 0.25f), Color.Transparent)
                    )
                )
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // beOUT 1.10.1: the logo turns in, then the name settles from wide letter spacing to its place
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(R.drawable.beout_mark),
                contentDescription = null,
                modifier = Modifier
                    .size(132.dp)
                    .graphicsLayer {
                        val v = appear.value
                        alpha = v
                        scaleX = 0.6f + 0.4f * v
                        scaleY = 0.6f + 0.4f * v
                        rotationZ = (1f - v) * -60f
                    }
            )
            Spacer(modifier = Modifier.height(26.dp))
            val nameIn = ((appear.value - 0.35f) / 0.65f).coerceIn(0f, 1f)
            com.streamvault.app.ui.components.shell.BeoutWordmark(
                size = 40.sp,
                streams = true,
                letterSpacing = (2.4f + (1f - nameIn) * 14f).sp,
                modifier = Modifier.graphicsLayer { alpha = nameIn }
            )
            Spacer(modifier = Modifier.height(34.dp))
            // thin loading bar
            Box(
                modifier = Modifier
                    .size(width = 180.dp, height = 4.dp)
                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(99.dp))
            ) {
                Box(
                    modifier = Modifier
                        .size(width = (180 * glow).dp, height = 4.dp)
                        .background(AppColors.Brand, RoundedCornerShape(99.dp))
                )
            }
        }
    }
}
