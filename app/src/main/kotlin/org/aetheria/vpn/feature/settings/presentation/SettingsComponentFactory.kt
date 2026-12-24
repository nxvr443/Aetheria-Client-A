package org.aetheria.vpn.feature.settings.presentation

import com.arkivanov.decompose.ComponentContext
import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.feature.appselection.presentation.AppSelectionComponentFactory
import org.aetheria.vpn.feature.routing.presentation.RoutingComponentFactory

@Inject
class SettingsComponentFactory(
    private val appSelectionFactory: AppSelectionComponentFactory,
    private val routingFactory: RoutingComponentFactory,
    private val storeFactory: SettingsStoreFactory,
) {
    fun create(
        componentContext: ComponentContext,
        onOpenUpdate: SettingsComponent.OnOpenUpdate,
    ): SettingsComponent =
        SettingsComponent(
            componentContext = componentContext,
            appSelectionFactory = appSelectionFactory,
            routingFactory = routingFactory,
            storeFactory = storeFactory,
            onOpenUpdate = onOpenUpdate,
        )
}
