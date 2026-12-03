package xyz.cocuylabs.nonno.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import xyz.cocuylabs.nonno.AppContainer
import xyz.cocuylabs.nonno.help.HelpScreen
import xyz.cocuylabs.nonno.help.PinScreen
import xyz.cocuylabs.nonno.help.PinViewModel
import xyz.cocuylabs.nonno.home.HomeScreen
import xyz.cocuylabs.nonno.home.HomeViewModel

@Serializable
data object HomeKey : NavKey

@Serializable
data object PinKey : NavKey

@Serializable
data object ChangePinKey : NavKey

@Serializable
data object HelpKey : NavKey

@Composable
fun NonnoNavHost(container: AppContainer) {
    val backStack = rememberNavBackStack(HomeKey)

    NavDisplay(
        backStack = backStack,
        // Home is the root of a launcher: Back there must do nothing.
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        entryProvider =
            entryProvider {
                entry<HomeKey> {
                    val viewModel: HomeViewModel =
                        viewModel(
                            factory =
                                viewModelFactory {
                                    initializer { HomeViewModel(container.clockSource, container.appLauncher) }
                                },
                        )
                    val state by viewModel.state.collectAsState()
                    HomeScreen(
                        state = state,
                        onAppTile = viewModel::onAppTile,
                        onFamilyTile = viewModel::onFamilyTile,
                        onHelp = { backStack.add(PinKey) },
                        onDialogDismissed = viewModel::onDialogDismissed,
                    )
                }
                entry<PinKey> {
                    PinRoute(
                        container = container,
                        replacing = false,
                        onLeave = { backStack.removeLastOrNull() },
                        onDone = {
                            backStack.removeLastOrNull()
                            backStack.add(HelpKey)
                        },
                    )
                }
                entry<ChangePinKey> {
                    PinRoute(
                        container = container,
                        replacing = true,
                        onLeave = { backStack.removeLastOrNull() },
                        onDone = { backStack.removeLastOrNull() },
                    )
                }
                entry<HelpKey> {
                    HelpScreen(
                        onBack = { backStack.removeLastOrNull() },
                        onChangePin = { backStack.add(ChangePinKey) },
                    )
                }
            },
    )
}

@Composable
private fun PinRoute(
    container: AppContainer,
    replacing: Boolean,
    onLeave: () -> Unit,
    onDone: () -> Unit,
) {
    val viewModel: PinViewModel =
        viewModel(
            key = if (replacing) "change-pin" else "unlock-pin",
            factory = viewModelFactory { initializer { PinViewModel(container.pinStore, replacing) } },
        )
    val state by viewModel.state.collectAsState()
    PinScreen(
        state = state,
        onDigit = viewModel::onDigit,
        onDelete = viewModel::onDelete,
        onConfirm = viewModel::onConfirm,
        onForgot = viewModel::onForgot,
        onRecoveryAcknowledged = viewModel::onRecoveryAcknowledged,
        onDone = {
            viewModel.onDoneHandled()
            onDone()
        },
        onBack = { if (!viewModel.onBack()) onLeave() },
    )
}
