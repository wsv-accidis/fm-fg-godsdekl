package se.accidis.fmfg.app.ui

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import se.accidis.fmfg.app.ui.documents.DocumentEditScreen
import se.accidis.fmfg.app.ui.materials.MaterialLoadScreen
import se.accidis.fmfg.app.ui.materials.MaterialsScreen
import se.accidis.fmfg.app.ui.references.ReferenceDetailScreen
import se.accidis.fmfg.app.ui.references.ReferencesScreen
import se.accidis.fmfg.app.ui.settings.SettingsScreen
import se.accidis.fmfg.app.ui.theme.AppTheme

private val COMPACT_WIDTH_BREAKPOINT = 600.dp

/**
 * Main activity. Container for the Compose UI and top-level navigation.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            AppTheme {
                MainView()
            }
        }
    }
}

@Composable
fun MainView() {
    var currentTab by rememberSaveable { mutableStateOf(TopLevelDestination.MATERIALS) }
    val materialsBackStack = rememberNavBackStack(Materials)
    val documentBackStack = rememberNavBackStack(DocumentEdit)
    val referencesBackStack = rememberNavBackStack(References)
    val settingsBackStack = rememberNavBackStack(Settings)

    val activeBackStack: NavBackStack<NavKey> = when (currentTab) {
        TopLevelDestination.MATERIALS -> materialsBackStack
        TopLevelDestination.DOCUMENT -> documentBackStack
        TopLevelDestination.REFERENCES -> referencesBackStack
        TopLevelDestination.SETTINGS -> settingsBackStack
    }
    val currentDestination = (activeBackStack.lastOrNull() as? NavDestination) ?: currentTab.route
    val showTopLevelNav = currentDestination !is MaterialLoad && currentDestination !is ReferenceDetail

    BackHandler(enabled = activeBackStack.size == 1 && currentTab != TopLevelDestination.MATERIALS) {
        currentTab = TopLevelDestination.MATERIALS
    }

    val onSelectTab: (TopLevelDestination) -> Unit = { tab ->
        if (tab == currentTab) {
            while (activeBackStack.size > 1) {
                activeBackStack.removeLastOrNull()
            }
        } else {
            currentTab = tab
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= COMPACT_WIDTH_BREAKPOINT

        Scaffold(
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    FmFgNavigationBar(
                        currentTab = currentTab,
                        onSelectTab = onSelectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                if (showTopLevelNav && useNavRail) {
                    FmFgNavigationRail(
                        currentTab = currentTab,
                        onSelectTab = onSelectTab
                    )
                }

                NavDisplay(
                    backStack = activeBackStack,
                    onBack = {
                        if (activeBackStack.size > 1) {
                            activeBackStack.removeLastOrNull()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    entryProvider = entryProvider {
                        entry<Materials> {
                            MaterialsScreen(
                                onMaterialClick = { material ->
                                    activeBackStack.add(MaterialLoad(material))
                                }
                            )
                        }

                        entry<DocumentEdit> {
                            DocumentEditScreen(
                                onRowClick = { index, row ->
                                    activeBackStack.add(
                                        MaterialLoad(
                                            material = row.material,
                                            rowIndex = index
                                        )
                                    )
                                }
                            )
                        }

                        entry<References> {
                            ReferencesScreen(
                                onPageClick = { page ->
                                    activeBackStack.add(ReferenceDetail(page))
                                }
                            )
                        }

                        entry<ReferenceDetail> { dest ->
                            ReferenceDetailScreen(
                                page = dest.page,
                                onBack = {
                                    if (activeBackStack.size > 1) {
                                        activeBackStack.removeLastOrNull()
                                    }
                                }
                            )
                        }

                        entry<Settings> {
                            SettingsScreen()
                        }

                        entry<MaterialLoad> { dest ->
                            MaterialLoadScreen(
                                material = dest.material,
                                rowIndex = dest.rowIndex,
                                sessionId = dest.sessionId,
                                onBack = {
                                    if (activeBackStack.size > 1) {
                                        activeBackStack.removeLastOrNull()
                                    }
                                }
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun FmFgNavigationBar(
    currentTab: TopLevelDestination,
    onSelectTab: (TopLevelDestination) -> Unit
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { item ->
            NavigationBarItem(
                selected = currentTab == item,
                onClick = { onSelectTab(item) },
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(stringResource(item.labelTextId)) }
            )
        }
    }
}

@Composable
private fun FmFgNavigationRail(
    currentTab: TopLevelDestination,
    onSelectTab: (TopLevelDestination) -> Unit
) {
    NavigationRail {
        TopLevelDestination.entries.forEach { item ->
            NavigationRailItem(
                selected = currentTab == item,
                onClick = { onSelectTab(item) },
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(stringResource(item.labelTextId)) }
            )
        }
    }
}
