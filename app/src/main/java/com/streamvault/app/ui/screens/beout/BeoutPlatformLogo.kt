package com.streamvault.app.ui.screens.beout

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.beout.BeoutConfig
import com.streamvault.app.tmdb.StreamPlatform
import com.streamvault.core.ui.design.AppColors

/** A platform's logo: the link set in the beOUT panel, else the logo in the app, else its name. */
@Composable
fun BeoutPlatformLogo(platform: StreamPlatform?, modifier: Modifier = Modifier.fillMaxSize()) {
    val link = platform?.let { BeoutConfig.platformLogos[it.id] }
    val bundled = platform?.logo
    when {
        link != null -> AsyncImage(
            model = link,
            contentDescription = platform?.displayName(),
            contentScale = ContentScale.Fit,
            modifier = modifier,
            error = bundled?.let { painterResource(it) }
        )
        bundled != null -> Image(
            painter = painterResource(bundled),
            contentDescription = platform?.displayName(),
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
        else -> Text(
            platform?.displayName().orEmpty(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = AppColors.Canvas
        )
    }
}
