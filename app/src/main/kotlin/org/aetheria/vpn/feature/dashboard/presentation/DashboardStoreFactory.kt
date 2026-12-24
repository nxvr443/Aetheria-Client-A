package org.aetheria.vpn.feature.dashboard.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.core.latency.PingProfileUseCase
import org.aetheria.vpn.core.profile.domain.usecase.GetProfilesUseCase
import org.aetheria.vpn.core.profile.domain.usecase.ImportProfileUseCase
import org.aetheria.vpn.core.profile.domain.usecase.ObserveActiveProfileIdUseCase
import org.aetheria.vpn.core.profile.domain.usecase.SetActiveProfileUseCase
import org.aetheria.vpn.core.vpn.ReconcileConnectionStateUseCase
import org.aetheria.vpn.core.vpn.ReconnectProfileUseCase
import org.aetheria.vpn.core.vpn.VpnRuntimeStateRepository
import org.aetheria.hysteria.api.HysteriaClient

@Inject
class DashboardStoreFactory(
    private val storeFactory: StoreFactory,
    private val getProfiles: GetProfilesUseCase,
    private val observeActiveId: ObserveActiveProfileIdUseCase,
    private val setActiveProfile: SetActiveProfileUseCase,
    private val importProfile: ImportProfileUseCase,
    private val client: HysteriaClient,
    private val pingProfile: PingProfileUseCase,
    private val runtimeStateRepository: VpnRuntimeStateRepository,
    private val reconcileConnectionState: ReconcileConnectionStateUseCase,
    private val reconnectProfile: ReconnectProfileUseCase,
) {
    fun create(): DashboardStore =
        object : DashboardStore,
            Store<DashboardStore.Intent, DashboardStore.State, DashboardStore.Label>
            by storeFactory.create(
                name = "DashboardStore",
                initialState = DashboardStore.State(connectionState = client.state.value),
                bootstrapper = DashboardBootstrapper(
                    getProfiles,
                    observeActiveId,
                    client,
                    runtimeStateRepository,
                    reconcileConnectionState,
                ),
                executorFactory = {
                    DashboardExecutor(
                        setActiveProfile,
                        importProfile,
                        pingProfile::invoke,
                        reconnectProfile::switchTo,
                    )
                },
                reducer = DashboardReducer,
            ) {}
}
