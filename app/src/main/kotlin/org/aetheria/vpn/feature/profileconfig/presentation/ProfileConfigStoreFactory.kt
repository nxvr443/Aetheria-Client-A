package org.aetheria.vpn.feature.profileconfig.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.core.profile.domain.usecase.DeleteProfileUseCase
import org.aetheria.vpn.core.profile.domain.usecase.ObserveProfileUseCase
import org.aetheria.vpn.core.profile.domain.usecase.SaveProfileUseCase
import org.aetheria.vpn.core.vpn.ReconnectProfileUseCase
import org.aetheria.hysteria.api.HysteriaClient

@Inject
class ProfileConfigStoreFactory(
    private val storeFactory: StoreFactory,
    private val observeProfile: ObserveProfileUseCase,
    private val saveProfile: SaveProfileUseCase,
    private val deleteProfile: DeleteProfileUseCase,
    private val client: HysteriaClient,
    private val reconnectProfile: ReconnectProfileUseCase,
) {
    fun create(profileId: String): ProfileConfigStore =
        object : ProfileConfigStore,
            Store<ProfileConfigStore.Intent, ProfileConfigStore.State, Nothing>
            by storeFactory.create(
                name = "ProfileConfigStore",
                initialState = ProfileConfigStore.State(profileId = profileId),
                bootstrapper = ProfileConfigBootstrapper(profileId, observeProfile),
                executorFactory = {
                    ProfileConfigExecutor(
                        saveProfile,
                        deleteProfile,
                        client,
                        reconnectProfile::isTunnelUsing,
                        reconnectProfile::invoke,
                    )
                },
                reducer = ProfileConfigReducer,
            ) {}
}
