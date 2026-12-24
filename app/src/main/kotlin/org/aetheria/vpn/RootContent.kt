package org.aetheria.vpn

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.fade
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import org.aetheria.vpn.feature.dashboard.ui.DashboardContainerContent
import org.aetheria.vpn.feature.logs.ui.LogsContent
import org.aetheria.vpn.feature.settings.ui.SettingsContent
import org.aetheria.vpn.feature.update.ui.UpdateContent
import org.aetheria.vpn.navigation.RootComponent
import org.aetheria.vpn.navigation.RootComponent.Child
import org.aetheria.vpn.navigation.RootComponent.Tab
import org.aetheria.vpn.feature.dashboard.presentation.DashboardContainerComponent.Child as DashboardChild
import org.aetheria.vpn.feature.settings.presentation.SettingsComponent.Child as SettingsChild

@Composable
fun RootContent(component: RootComponent, modifier: Modifier = Modifier) {
    val stack by component.childStack.subscribeAsState()
    val activeChild = stack.active.instance
    val activeTab = activeChild.tab
    val showBottomNavigation = activeChild.shouldShowBottomNavigation()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomNavigation) {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { component.onTabSelected(tab) },
                            icon = { TabIcon(tab) },
                            label = { Text(stringResource(tab.labelRes())) },
                            alwaysShowLabel = false,
                        )
                    }
                }
            }
        },
    ) { padding ->
        Children(
            stack = stack,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding),
            animation = stackAnimation(fade()),
        ) { created ->
            when (val child = created.instance) {
                is Child.Dashboard -> DashboardContainerContent(child.component)
                is Child.Settings -> SettingsContent(child.component)
                is Child.Logs -> LogsContent(child.component)
                is Child.Update -> UpdateContent(child.component)
            }
        }
    }
}

@Composable
private fun Child.shouldShowBottomNavigation(): Boolean = when (this) {
    is Child.Dashboard -> {
        val dashboardStack by component.childStack.subscribeAsState()
        dashboardStack.active.instance is DashboardChild.Root
    }

    is Child.Logs -> true
    is Child.Settings -> {
        val settingsStack by component.childStack.subscribeAsState()
        settingsStack.active.instance == SettingsChild.Root
    }

    is Child.Update -> false
}

private fun Tab.labelRes(): Int = when (this) {
    Tab.Dashboard -> R.string.nav_tab_home
    Tab.Settings -> R.string.nav_tab_settings
    Tab.Logs -> R.string.nav_tab_logs
}

@Composable
private fun TabIcon(tab: Tab) {
    when (tab) {
        Tab.Dashboard -> Icon(painterResource(R.drawable.ic_home), contentDescription = null)
        Tab.Settings -> Icon(painterResource(R.drawable.ic_settings), contentDescription = null)
        Tab.Logs -> Icon(painterResource(R.drawable.ic_notes), contentDescription = null)
    }
}
