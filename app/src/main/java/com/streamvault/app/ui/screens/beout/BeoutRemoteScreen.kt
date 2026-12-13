package com.streamvault.app.ui.screens.beout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streamvault.app.R
import com.streamvault.app.beout.BeoutPhoneRemote
import com.streamvault.app.ui.components.shell.AppNavigationChrome
import com.streamvault.app.ui.components.shell.AppScreenScaffold
import com.streamvault.core.ui.components.PhoneAddQrPanel

/** beOUT: Phone remote. Shows the QR code of the remote page; the phone must be on the same Wi-Fi. */
@Composable
fun BeoutRemoteScreen(
    currentRoute: String,
    onNavigate: (String) -> Unit,
) {
    val context = LocalContext.current
    val url by BeoutPhoneRemote.url.collectAsStateWithLifecycle()
    var noNetwork by remember { mutableStateOf(false) }
    AppScreenScaffold(
        currentRoute = currentRoute,
        onNavigate = onNavigate,
        title = stringResource(R.string.beout_remote_title),
        navigationChrome = AppNavigationChrome.TopBar,
        showScreenHeader = true
    ) {
        Box(Modifier.widthIn(max = 560.dp).padding(top = 12.dp)) {
            PhoneAddQrPanel(
                url = url,
                title = stringResource(R.string.beout_remote_title),
                description = stringResource(R.string.beout_remote_description),
                status = when {
                    url != null -> url
                    noNetwork -> stringResource(R.string.beout_remote_no_network)
                    else -> null
                },
                startLabel = stringResource(R.string.beout_remote_start),
                stopLabel = stringResource(R.string.beout_remote_stop),
                onStart = { noNetwork = !BeoutPhoneRemote.start(context) },
                onStop = { BeoutPhoneRemote.stop() },
            )
        }
    }
}
