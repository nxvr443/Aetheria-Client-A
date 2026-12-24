package org.aetheria.vpn.feature.update.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.feature.update.domain.model.AppUpdate
import org.aetheria.vpn.feature.update.domain.repository.UpdateInstaller
import org.aetheria.vpn.feature.update.domain.repository.UpdateRepository
import org.aetheria.vpn.feature.update.domain.usecase.DownloadUpdateUseCase
import org.aetheria.vpn.feature.update.domain.usecase.SkipUpdateUseCase

@Inject
class UpdateStoreFactory(
    private val storeFactory: StoreFactory,
    private val repository: UpdateRepository,
    private val downloadUpdate: DownloadUpdateUseCase,
    private val skipUpdate: SkipUpdateUseCase,
    private val installer: UpdateInstaller,
) {
    fun create(update: AppUpdate, trigger: UpdateTrigger): UpdateStore =
        object : UpdateStore, Store<UpdateStore.Intent, UpdateStore.State, UpdateStore.Label>
        by storeFactory.create(
            name = "UpdateStore",
            initialState = UpdateStore.State(
                update = update,
                currentVersion = repository.installedVersion(),
            ),
            bootstrapper = UpdateBootstrapper(update, trigger, repository, installer),
            executorFactory = { UpdateExecutor(trigger, downloadUpdate, skipUpdate, installer) },
            reducer = UpdateReducer,
        ) {}
}
