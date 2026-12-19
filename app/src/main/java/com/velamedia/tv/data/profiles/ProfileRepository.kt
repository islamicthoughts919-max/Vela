package com.velamedia.tv.data.profiles

import com.velamedia.tv.core.models.UserProfile
import com.velamedia.tv.core.storage.ProfileDao
import com.velamedia.tv.core.storage.ProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.UUID

class ProfileRepository(private val profileDao: ProfileDao) {

    val profilesFlow: Flow<List<UserProfile>> = profileDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureDefaultProfile() {
        if (profileDao.count() == 0) {
            profileDao.upsert(
                ProfileEntity(
                    id = "default",
                    name = "Viewer",
                    avatarColorHex = 0xFF75DED2,
                    avatarInitials = "V",
                    pinHash = null,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun createProfile(
        name: String,
        avatarColorHex: Long = 0xFF75DED2,
        pin: String? = null
    ): UserProfile {
        val cleanName = name.trim().ifBlank { "Profile" }
        val profile = UserProfile(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            avatarColorHex = avatarColorHex,
            avatarInitials = cleanName.take(1).uppercase(),
            pinHash = pin?.takeIf { it.isNotBlank() }?.let { hashPin(it) },
            createdAt = System.currentTimeMillis()
        )
        profileDao.upsert(profile.toEntity())
        return profile
    }

    suspend fun renameProfile(id: String, newName: String) {
        val existing = profileDao.getById(id) ?: return
        val cleanName = newName.trim().ifBlank { return }
        profileDao.upsert(
            existing.copy(
                name = cleanName,
                avatarInitials = cleanName.take(1).uppercase()
            )
        )
    }

    suspend fun updatePin(id: String, pin: String?) {
        val existing = profileDao.getById(id) ?: return
        val hash = pin?.takeIf { it.isNotBlank() }?.let { hashPin(it) }
        profileDao.upsert(existing.copy(pinHash = hash))
    }

    suspend fun verifyPin(profile: UserProfile, enteredPin: String): Boolean {
        val stored = profile.pinHash ?: return true
        return stored == hashPin(enteredPin)
    }

    suspend fun deleteProfile(id: String): Boolean {
        if (profileDao.count() <= 1) return false
        profileDao.deleteById(id)
        return true
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("vela_tv_pin:$pin".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun ProfileEntity.toDomain() = UserProfile(
        id = id,
        name = name,
        avatarColorHex = avatarColorHex,
        avatarInitials = avatarInitials,
        pinHash = pinHash,
        createdAt = createdAt
    )

    private fun UserProfile.toEntity() = ProfileEntity(
        id = id,
        name = name,
        avatarColorHex = avatarColorHex,
        avatarInitials = avatarInitials,
        pinHash = pinHash,
        createdAt = createdAt
    )
}
