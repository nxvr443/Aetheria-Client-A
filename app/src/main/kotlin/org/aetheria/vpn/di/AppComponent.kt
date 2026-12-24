package org.aetheria.vpn.di

import android.app.Application
import android.content.Context
import kotlinx.serialization.json.Json
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import org.aetheria.vpn.core.appfilter.di.AppFilterModule
import org.aetheria.vpn.core.appfilter.domain.repository.AppFilterRepository
import org.aetheria.vpn.core.log.AppLog
import org.aetheria.vpn.core.power.di.PowerModule
import org.aetheria.vpn.core.power.domain.repository.PowerReliabilityRepository
import org.aetheria.vpn.core.profile.di.ProfileModule
import org.aetheria.vpn.core.profile.domain.repository.ProfileRepository
import org.aetheria.vpn.core.routing.di.RoutingModule
import org.aetheria.vpn.core.routing.domain.repository.RoutingRepository
import org.aetheria.vpn.core.routing.domain.usecase.AddPresetUseCase
import org.aetheria.vpn.core.routing.domain.usecase.AddRouteSourceUseCase
import org.aetheria.vpn.core.routing.domain.usecase.BuildRoutePlanUseCase
import org.aetheria.vpn.core.routing.domain.usecase.RefreshRouteSourcesUseCase
import org.aetheria.vpn.core.routing.engine.RoutePlanApplier
import org.aetheria.vpn.core.vpn.ReconcileConnectionStateUseCase
import org.aetheria.vpn.core.vpn.VpnRuntimeStateRepository
import org.aetheria.vpn.core.vpn.VpnServiceLauncher
import org.aetheria.vpn.core.vpn.tile.di.QuickSettingsTileModule
import org.aetheria.vpn.core.vpn.tile.domain.repository.QuickSettingsTileRepository
import org.aetheria.vpn.feature.logs.data.LogBuffer
import org.aetheria.vpn.feature.session.di.SessionModule
import org.aetheria.vpn.feature.update.data.ApkInstallerImpl
import org.aetheria.vpn.feature.update.di.UpdateModule
import org.aetheria.vpn.navigation.RootComponentFactory
import org.aetheria.hysteria.HysteriaClientImpl
import org.aetheria.hysteria.api.HysteriaClient

@AppScope
@Component
abstract class AppComponent(
    @get:Provides val application: Application,
) : DatabaseModule,
    ProfileModule,
    PresentationModule,
    AppFilterModule,
    SessionModule,
    RoutingModule,
    PowerModule,
    QuickSettingsTileModule,
    UpdateModule {

    abstract val hysteriaClient: HysteriaClient
    abstract val json: Json
    abstract val profileRepository: ProfileRepository
    abstract val appFilterRepository: AppFilterRepository
    abstract val routingRepository: RoutingRepository
    abstract val buildRoutePlan: BuildRoutePlanUseCase
    abstract val routePlanApplier: RoutePlanApplier
    abstract val vpnRuntimeStateRepository: VpnRuntimeStateRepository
    abstract val addRouteSource: AddRouteSourceUseCase
    abstract val addPreset: AddPresetUseCase
    abstract val refreshRouteSources: RefreshRouteSourcesUseCase
    abstract val vpnServiceLauncher: VpnServiceLauncher
    abstract val reconcileConnectionState: ReconcileConnectionStateUseCase
    abstract val powerReliabilityRepository: PowerReliabilityRepository
    abstract val quickSettingsTileRepository: QuickSettingsTileRepository
    abstract val logBuffer: LogBuffer
    abstract val appLog: AppLog
    abstract val apkInstaller: ApkInstallerImpl

    abstract val rootComponentFactory: RootComponentFactory

    @get:Provides
    val context: Context
        get() = application

    @AppScope
    @Provides
    fun provideHysteriaClient(): HysteriaClient = HysteriaClientImpl()
}
