package org.aetheria.vpn.core.profile.data.mapper

import org.aetheria.vpn.core.profile.data.local.ProfileEntity
import org.aetheria.vpn.core.profile.domain.model.Profile

fun ProfileEntity.toDomain(): Profile = Profile(
    id = id,
    name = name,
    config = config,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Profile.toEntity(): ProfileEntity = ProfileEntity(
    id = id,
    name = name,
    config = config,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
