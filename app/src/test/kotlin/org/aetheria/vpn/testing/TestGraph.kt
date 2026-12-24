package org.aetheria.vpn.testing

import android.content.Context
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import org.aetheria.vpn.core.appfilter.data.AppIconLoader
import org.aetheria.vpn.core.appfilter.domain.usecase.GetInstalledAppsUseCase
import org.aetheria.vpn.core.appfilter.domain.usecase.ObserveAppFilterUseCase
import org.aetheria.vpn.core.appfilter.domain.usecase.SetAppFilterModeUseCase
import org.aetheria.vpn.core.appfilter.domain.usecase.ToggleAppFilterPackageUseCase
import org.aetheria.vpn.core.latency.PingProfileUseCase
import org.aetheria.vpn.core.profile.domain.usecase.DeleteProfileUseCase
import org.aetheria.vpn.core.profile.domain.usecase.GetProfilesUseCase
import org.aetheria.vpn.core.profile.domain.usecase.ImportProfileUseCase
import org.aetheria.vpn.core.profile.domain.usecase.ObserveActiveProfileIdUseCase
import org.aetheria.vpn.core.profile.domain.usecase.ObserveProfileUseCase
import org.aetheria.vpn.core.profile.domain.usecase.SaveProfileUseCase
import org.aetheria.vpn.core.profile.domain.usecase.SetActiveProfileUseCase
import org.aetheria.vpn.core.routing.domain.usecase.AddPresetUseCase
import org.aetheria.vpn.core.routing.domain.usecase.AddRouteSourceUseCase
import org.aetheria.vpn.core.routing.domain.usecase.RefreshRouteSourcesUseCase
import org.aetheria.vpn.core.vpn.ReconcileConnectionStateUseCase
import org.aetheria.vpn.core.vpn.VpnRuntimeStateRepository
import org.aetheria.vpn.core.vpn.VpnServiceLauncher
import org.aetheria.vpn.feature.appselection.presentation.AppSelectionComponentFactory
import org.aetheria.vpn.feature.appselection.presentation.AppSelectionStoreFactory
import org.aetheria.vpn.feature.dashboard.presentation.DashboardBootstrapper
import org.aetheria.vpn.feature.dashboard.presentation.DashboardComponentFactory
import org.aetheria.vpn.feature.dashboard.presentation.DashboardContainerComponentFactory
import org.aetheria.vpn.feature.dashboard.presentation.DashboardStoreFactory
import org.aetheria.vpn.feature.logs.data.LogBuffer
import org.aetheria.vpn.feature.logs.data.LogExporter
import org.aetheria.vpn.feature.logs.presentation.LogsComponentFactory
import org.aetheria.vpn.feature.logs.presentation.LogsStoreFactory
import org.aetheria.vpn.feature.profileconfig.presentation.ProfileConfigComponentFactory
import org.aetheria.vpn.feature.profileconfig.presentation.ProfileConfigStoreFactory
import org.aetheria.vpn.feature.routing.presentation.RoutingComponentFactory
import org.aetheria.vpn.feature.routing.presentation.RoutingStoreFactory
import org.aetheria.vpn.feature.session.presentation.SessionComponentFactory
import org.aetheria.vpn.feature.session.presentation.SessionStoreFactory
import org.aetheria.vpn.feature.settings.presentation.SettingsComponentFactory
import org.aetheria.vpn.feature.settings.presentation.SettingsStoreFactory
import org.aetheria.vpn.feature.update.domain.usecase.CheckForUpdateUseCase
import org.aetheria.vpn.feature.update.domain.usecase.DownloadUpdateUseCase
import org.aetheria.vpn.feature.update.domain.usecase.FetchUpdateUseCase
import org.aetheria.vpn.feature.update.domain.usecase.ObserveAvailableVersionUseCase
import org.aetheria.vpn.feature.update.domain.usecase.SkipUpdateUseCase
import org.aetheria.vpn.feature.update.presentation.UpdateComponentFactory
import org.aetheria.vpn.feature.update.presentation.UpdateStoreFactory
import org.aetheria.vpn.navigation.RootComponent
import org.aetheria.vpn.navigation.RootComponentFactory

class TestGraph(
    val storeFactory: StoreFactory = SkippingBootstrapperStoreFactory { it is DashboardBootstrapper },
    logScope: CoroutineScope = CoroutineScope(Dispatchers.Main),
) {

    val client = FakeHysteriaClient()
    val profiles = FakeProfileRepository()
    val routing = FakeRoutingRepository()
    val resolver = FakeDirectRouteResolver()
    val appFilter = FakeAppFilterRepository()
    val installedApps = FakeInstalledAppsRepository()
    val power = FakePowerReliabilityRepository()
    val tile = FakeQuickSettingsTileRepository()
    val sessionInfo = FakeSessionInfoRepository()
    val updates = FakeUpdateRepository()
    val installer = FakeUpdateInstaller()

    private val android: Context = StubAndroidContext()
    private val addSource = AddRouteSourceUseCase(routing, resolver)

    val appSelectionFactory = AppSelectionComponentFactory(
        AppSelectionStoreFactory(
            storeFactory,
            ObserveAppFilterUseCase(appFilter),
            GetInstalledAppsUseCase(installedApps),
            SetAppFilterModeUseCase(appFilter),
            ToggleAppFilterPackageUseCase(appFilter),
        ),
        AppIconLoader(android),
    )

    val routingFactory = RoutingComponentFactory(
        RoutingStoreFactory(
            storeFactory,
            routing,
            addSource,
            AddPresetUseCase(addSource),
            RefreshRouteSourcesUseCase(routing, resolver),
        )
    )

    val settingsFactory = SettingsComponentFactory(
        appSelectionFactory,
        routingFactory,
        SettingsStoreFactory(
            storeFactory,
            power,
            tile,
            ObserveAvailableVersionUseCase(updates),
            FetchUpdateUseCase(updates),
        ),
    )

    val sessionFactory = SessionComponentFactory(
        SessionStoreFactory(storeFactory, sessionInfo, client)
    )

    val profileConfigFactory = ProfileConfigComponentFactory(
        ProfileConfigStoreFactory(
            storeFactory,
            ObserveProfileUseCase(profiles),
            SaveProfileUseCase(profiles),
            DeleteProfileUseCase(profiles),
            client,
            idleReconnectProfile(client, profiles),
        )
    )

    val updateFactory = UpdateComponentFactory(
        UpdateStoreFactory(
            storeFactory,
            updates,
            DownloadUpdateUseCase(updates),
            SkipUpdateUseCase(updates),
            installer,
        )
    )

    val logBuffer by lazy { LogBuffer(client, logScope) }

    val logsFactory by lazy {
        LogsComponentFactory(
            LogsStoreFactory(storeFactory, logBuffer),
            LogExporter(logBuffer, client, routing, appFilter, profiles),
        )
    }

    val dashboardFactory by lazy {
        val runtimeState = VpnRuntimeStateRepository(android)
        DashboardComponentFactory(
            DashboardStoreFactory(
                storeFactory,
                GetProfilesUseCase(profiles),
                ObserveActiveProfileIdUseCase(profiles),
                SetActiveProfileUseCase(profiles),
                ImportProfileUseCase(profiles, client),
                client,
                PingProfileUseCase(android),
                runtimeState,
                ReconcileConnectionStateUseCase(
                    client,
                    VpnServiceLauncher(android, profiles, Json),
                    runtimeState,
                ),
                idleReconnectProfile(client, profiles),
            )
        )
    }

    val dashboardContainerFactory by lazy {
        DashboardContainerComponentFactory(dashboardFactory, sessionFactory, profileConfigFactory)
    }

    fun root(
        context: ComponentContext,
        onStartVpn: RootComponent.OnStartVpn = RootComponent.OnStartVpn {},
        onStopVpn: RootComponent.OnStopVpn = RootComponent.OnStopVpn {},
    ): RootComponent = RootComponentFactory(
        dashboardContainerFactory,
        settingsFactory,
        logsFactory,
        updateFactory,
        CheckForUpdateUseCase(updates),
    ).create(context, onStartVpn, onStopVpn)
}
