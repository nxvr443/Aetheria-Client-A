package org.aetheria.vpn.navigation

import com.arkivanov.decompose.ComponentContext
import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.feature.dashboard.presentation.DashboardContainerComponentFactory
import org.aetheria.vpn.feature.logs.presentation.LogsComponentFactory
import org.aetheria.vpn.feature.settings.presentation.SettingsComponentFactory
import org.aetheria.vpn.feature.update.domain.usecase.CheckForUpdateUseCase
import org.aetheria.vpn.feature.update.presentation.UpdateComponentFactory

@Inject
class RootComponentFactory(
    private val dashboardContainerFactory: DashboardContainerComponentFactory,
    private val settingsFactory: SettingsComponentFactory,
    private val logsFactory: LogsComponentFactory,
    private val updateFactory: UpdateComponentFactory,
    private val checkForUpdate: CheckForUpdateUseCase,
) {
    fun create(
        componentContext: ComponentContext,
        onStartVpn: RootComponent.OnStartVpn,
        onStopVpn: RootComponent.OnStopVpn,
    ): RootComponent = RootComponent(
        componentContext,
        dashboardContainerFactory,
        settingsFactory,
        logsFactory,
        updateFactory,
        checkForUpdate,
        onStartVpn,
        onStopVpn,
    )
}
