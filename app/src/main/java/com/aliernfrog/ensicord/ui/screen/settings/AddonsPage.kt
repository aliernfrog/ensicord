package com.aliernfrog.ensicord.ui.screen.settings

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.aliernfrog.ensicord.R
import com.aliernfrog.ensicord.data.AddonType
import com.aliernfrog.ensicord.impl.Addon
import com.aliernfrog.ensicord.ui.theme.AppComponentShape
import com.aliernfrog.ensicord.ui.viewmodel.AddonsViewModel
import io.github.aliernfrog.shared.ui.component.AppScaffold
import io.github.aliernfrog.shared.ui.component.AppSmallTopBarNoBlur
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AddonsPage(
    vm: AddonsViewModel = koinViewModel(),
    onNavigateBackRequest: () -> Unit
) {
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        vm.fetchAddons()
    }

    AppScaffold(
        topBar = { scrollBehavior ->
            AppSmallTopBarNoBlur(
                title = stringResource(R.string.settings_addons),
                scrollBehavior = scrollBehavior,
                onNavigationClick = onNavigateBackRequest
            )
        },
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    ) {
        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
        ) {
            if (vm.addons.isEmpty()) item {
                if (vm.isFetching) LoadingIndicator(
                    modifier = Modifier.padding(16.dp)
                ) else Text(
                    text = stringResource(R.string.settings_addons_noAddons),
                    modifier = Modifier.padding(16.dp)
                )
            }

            items(vm.addons) {
                AddonCard(
                    addon = it,
                    onApplyRequest = {
                        scope.launch { vm.applyAddon(it) }
                    }
                )
            }

            item {
                Spacer(Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun AddonCard(
    addon: Addon,
    onApplyRequest: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 4.dp
            ),
        shape = AppComponentShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        onClick = onApplyRequest
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 8.dp
            )
        ) {
            Row(
                modifier = Modifier.padding(bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                addon.thumbnailURL?.let { thumbnailURL ->
                    AsyncImage(
                        model = thumbnailURL,
                        contentDescription = stringResource(R.string.settings_addons_thumbnail),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(56.dp)
                            .clip(RoundedCornerShape(15.dp))
                    )
                }
                Text(
                    text = addon.meta.name,
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Text(
                text = addon.meta.description,
                style = MaterialTheme.typography.bodyMedium
            )

            if (addon.meta.type == AddonType.Behavior) Text(
                text = stringResource(R.string.settings_addons_behavior),
                style = MaterialTheme.typography.labelSmall
            )

            addon.meta.authors?.let { authors ->
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    authors.forEach { username ->
                        AssistChip(
                            onClick = {
                                uriHandler.openUri("https://github.com/$username")
                            },
                            label = {
                                Text(username)
                            },
                            leadingIcon = {
                                // TODO display avatar
                                Icon(
                                    Icons.Default.Person, null
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}