package com.streamvault.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.streamvault.app.R
import com.streamvault.app.ui.components.shell.AppSectionHeader
import com.streamvault.app.ui.theme.FocusBorder
import com.streamvault.app.ui.theme.OnSurface
import com.streamvault.app.ui.theme.Primary
import com.streamvault.app.ui.theme.SurfaceElevated
import com.streamvault.app.ui.theme.SurfaceHighlight
import com.streamvault.app.ui.interaction.mouseClickable

// ── Netflix-style horizontal category row ─────────────────────────

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun <T : Any> CategoryRow(
    title: String,
    items: List<T>,
    modifier: Modifier = Modifier,
    onSeeAll: (() -> Unit)? = null,
    keySelector: ((T) -> Any)? = null,
    contentTypeSelector: ((T) -> Any?)? = null,
    itemContent: @Composable (T) -> Unit
) {
    val resolvedContentTypeSelector: (T) -> Any? = contentTypeSelector ?: { null }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .suppressParentVerticalScroll()
    ) {
        if (onSeeAll != null) {
            val seeAllFocusRequester = remember { FocusRequester() }
            // beOUT: "See all" is a small button on the title's line, not a line of its own
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 28.dp, end = 28.dp, top = 16.dp, bottom = 2.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AppSectionHeader(title = com.streamvault.app.tmdb.TitleText.group(title), modifier = Modifier.weight(1f, fill = false))
                Surface(
                    onClick = onSeeAll,
                    modifier = Modifier
                        .focusRequester(seeAllFocusRequester)
                        .mouseClickable(
                            focusRequester = seeAllFocusRequester,
                            onClick = onSeeAll
                        ),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = com.streamvault.app.ui.design.AppColors.Glass,
                        focusedContainerColor = com.streamvault.app.ui.design.AppColors.Focus,
                        contentColor = com.streamvault.app.ui.design.AppColors.BrandStrong,
                        focusedContentColor = com.streamvault.app.ui.design.AppColors.Canvas
                    ),
                    shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Button),
                    border = ClickableSurfaceDefaults.border(
                        focusedBorder = Border(
                            border = BorderStroke(2.dp, FocusBorder),
                            shape = com.streamvault.app.ui.design.BeoutShapes.Button
                        )
                    )
                ) {
                    Text(
                        text = stringResource(R.string.category_see_all),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        } else {
            AppSectionHeader(
                title = com.streamvault.app.tmdb.TitleText.group(title),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 28.dp, end = 20.dp, top = 16.dp, bottom = 4.dp)
            )
        }

        LazyRow(
            modifier = Modifier.focusRestorer(),
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = items,
                key = keySelector,  // null = index-based keys (safe default)
                contentType = resolvedContentTypeSelector
            ) { item ->
                itemContent(item)
            }
        }
    }
}
