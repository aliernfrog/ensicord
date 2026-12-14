package com.aliernfrog.ensicord.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.aliernfrog.ensicord.BuildConfig
import com.aliernfrog.ensicord.R
import com.aliernfrog.ensicord.ui.component.BasicIconButtonWithTooltip
import com.aliernfrog.ensicord.ui.component.SquareButton
import com.aliernfrog.ensicord.ui.component.chat.Message
import com.aliernfrog.ensicord.ui.theme.AppRoundnessSize
import com.aliernfrog.ensicord.ui.viewmodel.ChatViewModel
import com.aliernfrog.ensicord.util.AppSettingsDestination
import com.aliernfrog.ensicord.util.Destination
import com.aliernfrog.ensicord.util.extension.isAtBeginning
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.material3.Material3
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.aliernfrog.shared.ui.component.HorizontalSegmentor
import io.github.aliernfrog.shared.ui.component.IconButtonWithTooltip
import io.github.aliernfrog.shared.ui.screen.settings.SettingsDestination
import io.github.aliernfrog.shared.util.toggledHazeBlur
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    vm: ChatViewModel = koinViewModel()
) {
    val scope = rememberCoroutineScope()
    val versionName = remember {
        "v" + BuildConfig.VERSION_NAME
    }

    BackHandler(!vm.savedCurrentChannel) {
        vm.saveCurrentChannel()
    }

    LaunchedEffect(vm.drawerState.currentValue) {
        if (!vm.savedCurrentChannel) vm.saveCurrentChannel()
    }

    LaunchedEffect(vm.channels) {
        if (vm.currentChannelKey == null) vm.currentChannelKey = vm.channels.keys.firstOrNull()
    }

    ModalNavigationDrawer(
        drawerContent = {
            ModalDrawerSheet(
                windowInsets = WindowInsets(0,0,0,0)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .statusBarsPadding()
                        .clickable { /* TODO */ },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(start = 12.dp, top = 8.dp, bottom = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = versionName,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    IconButtonWithTooltip(
                        icon = rememberVectorPainter(Icons.Default.MoreVert),
                        contentDescription = stringResource(R.string.action_more),
                        tooltipPositioning = TooltipAnchorPosition.Below,
                        onClick = { /* TODO */ }
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(Modifier.height(12.dp))
                    vm.channels.forEach { [key, channel] ->
                        val selected = vm.currentChannelKey == key
                        NavigationDrawerItem(
                            label = { Text(channel?.name ?: key) },
                            icon = { Icon(Icons.Default.Tag, null) },
                            selected = selected,
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                            onClick = { scope.launch {
                                vm.currentChannelKey = key
                                vm.drawerState.close()
                            } }
                        )
                    }
                }
                HorizontalSegmentor(
                    {
                        SquareButton(
                            modifier = Modifier.fillMaxWidth(),
                            label = stringResource(R.string.settings_profile),
                            icon = {
                                AsyncImage(
                                    model = vm.user.avatarModel,
                                    contentDescription = stringResource(R.string.avatar),
                                    modifier = Modifier.size(32.dp).clip(CircleShape)
                                )
                            },
                            onClick = {
                                vm.navigationBackStack.add(AppSettingsDestination.profile)
                            }
                        )
                    },
                    {
                        SquareButton(
                            modifier = Modifier.fillMaxWidth(),
                            label = stringResource(R.string.reels),
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Theaters,
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp)
                                )
                            },
                            onClick = {
                                vm.navigationBackStack.add(Destination.Reels)
                            }
                        )
                    },
                    {
                        SquareButton(
                            modifier = Modifier.fillMaxWidth(),
                            label = stringResource(R.string.settings),
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp)
                                )
                            },
                            onClick = {
                                vm.navigationBackStack.add(SettingsDestination.root)
                            }
                        )
                    },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        },
        drawerState = vm.drawerState
    ) {
        ChatPanel(vm)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatPanel(vm: ChatViewModel) {
    val density = LocalDensity.current
    val hazeState = rememberHazeState()
    val scope = rememberCoroutineScope()
    var chatInputBarHeight by remember { mutableStateOf(0.dp) }

    val surfaceColor = MaterialTheme.colorScheme.surface
    val edgeGradientColors = listOf(
        surfaceColor, surfaceColor.copy(alpha = 0.8f), Color.Transparent
    )

    @Composable
    fun blurStyleWithRadius(radius: Dp): HazeBlurStyle = HazeBlurStyle.Material3 {
        blurRadius(radius)
    }

    val topBlurStyle = blurStyleWithRadius(6.dp)
    val bottomBlurStyle = blurStyleWithRadius(10.dp)

    LaunchedEffect(Unit) {
        vm.uiScope = scope
    }

    LaunchedEffect(vm.currentMessages) {
        vm.lazyListState.animateScrollToItem(0)
    }
    
    Scaffold(
        topBar = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(
                        colors = edgeGradientColors
                    ))
                    .padding(
                        start = 12.dp, end = 12.dp
                    )
                    .statusBarsPadding()
            ) {
                BasicIconButtonWithTooltip(
                    icon = rememberVectorPainter(Icons.Default.Menu),
                    contentDescription = stringResource(R.string.chat_menu),
                    tooltipPositioning = TooltipAnchorPosition.Below,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    containerSize = DpSize(48.dp, 48.dp),
                    onClick = { scope.launch {
                        vm.drawerState.open()
                    } },
                    modifier = Modifier
                        .clip(CircleShape)
                        .toggledHazeBlur(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            containerOpacity = 0.7f,
                            input = HazeInput.Backdrop(hazeState),
                            style = topBlurStyle
                        )
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .height(48.dp)
                        .toggledHazeBlur(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            containerOpacity = 0.7f,
                            input = HazeInput.Backdrop(hazeState),
                            style = topBlurStyle
                        )
                        .padding(
                            start = 12.dp, end = 16.dp
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Tag,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = vm.currentChannel?.name ?: vm.currentChannelKey ?: "",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        },
        modifier = Modifier
            .imePadding()
            .fillMaxSize()
    ) { paddingValues ->
        Box {
            LazyColumn(
                state = vm.lazyListState,
                verticalArrangement = Arrangement.aligned(Alignment.Bottom),
                reverseLayout = true,
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState)
            ) {
                item {
                    Spacer(Modifier.height(
                        chatInputBarHeight + 8.dp
                    ))
                }

                items(vm.currentMessages?.reversed() ?: emptyList()) { message ->
                    Message(
                        message = message,
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable { /* TODO */ }
                            .padding(
                                horizontal = 12.dp
                            )
                    )
                }

                vm.currentChannel?.let { currentChannel ->
                    item {
                        Text(
                            text = stringResource(R.string.chat_beginning)
                                .replace("{CHANNEL}", "#"+currentChannel.name),
                            style = MaterialTheme.typography.headlineSmallEmphasized,
                            modifier = Modifier
                                .padding(16.dp)
                                .padding(bottom = 56.dp)
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(
                        paddingValues.calculateTopPadding()
                    ))
                }
            }

            Column(
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                AnimatedVisibility(
                    visible = !vm.lazyListState.isAtBeginning(),
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically(),
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(12.dp),
                ) {
                    SmallFloatingActionButton(
                        onClick = { scope.launch {
                            vm.lazyListState.animateScrollToItem(0)
                        } },
                        shape = RoundedCornerShape(12.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.chat_jumpToBottom)
                        )
                    }
                }

                ChatInputBar(
                    hazeState = hazeState,
                    bottomBlurStyle = bottomBlurStyle,
                    edgeGradientColors = edgeGradientColors,
                    chatInputState = vm.chatInputState,
                    chatInputEnabled = vm.currentChannel?.let {
                        !it.readOnly
                    } ?: false,
                    onSendMessageRequest = { vm.sendMessageFromUserInput() },
                    modifier = Modifier.onSizeChanged {
                        chatInputBarHeight = with(density) {
                            it.height.toDp()
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatInputBar(
    hazeState: HazeState,
    bottomBlurStyle: HazeBlurStyle,
    edgeGradientColors: List<Color>,
    chatInputState: TextFieldState,
    chatInputEnabled: Boolean,
    onSendMessageRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(Brush.verticalGradient(
                colors = edgeGradientColors.reversed()
            ))
            .padding(
                start = 12.dp, end = 12.dp, bottom = 12.dp
            )
            .navigationBarsPadding(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChatTextInput(
            state = chatInputState,
            hazeState = hazeState,
            blurStyle = bottomBlurStyle,
            enabled = chatInputEnabled,
            modifier = Modifier.weight(1f)
        )

        Spacer(Modifier.width(4.dp))

        Crossfade(targetState = chatInputState.text.isNotBlank()) { enabled ->
            val containerColor by animateColorAsState(
                if (enabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceContainer
            )
            val contentColor by animateColorAsState(
                if (enabled) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface
            )

            BasicIconButtonWithTooltip(
                icon = rememberVectorPainter(Icons.AutoMirrored.Rounded.Send),
                contentDescription = stringResource(R.string.chat_textInput_send),
                containerColor = Color.Transparent,
                contentColor = contentColor,
                enabled = enabled,
                containerSize = DpSize(44.dp, 44.dp),
                onClick = onSendMessageRequest,
                modifier = Modifier
                    .clip(CircleShape)
                    .toggledHazeBlur(
                        containerColor = containerColor,
                        containerOpacity = 0.9f,
                        input = HazeInput.Backdrop(hazeState),
                        style = bottomBlurStyle
                    )
            )
        }
    }
}

@Composable
private fun ChatTextInput(
    state: TextFieldState,
    hazeState: HazeState,
    blurStyle: HazeBlurStyle,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val textFieldContainerColor = MaterialTheme.colorScheme.surfaceContainer
    val textFieldTextStyle = LocalTextStyle.current.copy(
        color = contentColorFor(textFieldContainerColor)
    )

    val isMultiLine = remember(state.text) {
        state.text.contains("\n")
    }
    val roundness by animateDpAsState(
        if (isMultiLine) AppRoundnessSize else 500.dp
    )

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 200.dp)
            .clip(RoundedCornerShape(roundness))
            .toggledHazeBlur(
                containerColor = textFieldContainerColor,
                containerOpacity = 0.8f,
                input = HazeInput.Backdrop(hazeState),
                style = blurStyle
            )
            .padding(
                horizontal = 16.dp,
                vertical = 12.dp
            )
    ) {
        BasicTextField(
            state = state,
            textStyle = textFieldTextStyle,
            cursorBrush = SolidColor(TextFieldDefaults.colors().cursorColor),
            enabled = enabled,
            modifier = Modifier
                .animateContentSize()
                .fillMaxWidth()
                .heightIn(max = 200.dp)
        )
        if (state.text.isEmpty() || !enabled) Text(
            text = stringResource(
                if (enabled) R.string.chat_textInput_hint else R.string.chat_isReadOnly
            ),
            style = textFieldTextStyle,
            modifier = Modifier.alpha(0.7f)
        )
    }
}