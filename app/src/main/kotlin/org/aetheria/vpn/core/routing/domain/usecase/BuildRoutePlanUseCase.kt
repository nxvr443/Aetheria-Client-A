package org.aetheria.vpn.core.routing.domain.usecase

import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.core.appfilter.domain.repository.AppFilterRepository
import org.aetheria.vpn.core.routing.domain.model.RoutePlan
import org.aetheria.vpn.core.routing.domain.repository.RoutingRepository
import org.aetheria.vpn.core.routing.engine.RoutePlanner

@Inject
class BuildRoutePlanUseCase(
    private val routingRepository: RoutingRepository,
    private val appFilterRepository: AppFilterRepository,
    private val planner: RoutePlanner,
) {
    suspend operator fun invoke(): RoutePlan =
        planner.plan(routingRepository.get(), appFilterRepository.get())
}
