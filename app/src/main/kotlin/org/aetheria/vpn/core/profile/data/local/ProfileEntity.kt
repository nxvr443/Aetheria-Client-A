package org.aetheria.vpn.core.profile.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.aetheria.hysteria.config.HysteriaConfig

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val config: HysteriaConfig,
    val createdAt: Long,
    val updatedAt: Long,
)
