package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SubscriptionPlan(
    val title: String,
    val price: String,
    val aiCredits: Int,
    val maxResolution: String
) {
    FREE("Free Plan", "$0", 15, "1080p FHD"),
    PRO_MONTHLY("INAM Pro Monthly", "$9.99/mo", 500, "4K UHD 60fps"),
    PRO_ANNUAL("INAM Pro Annual (Save 45%)", "$59.99/yr", 9999, "4K UHD + Raw Export")
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String = "user_inam_default",
    val fullName: String = "Muhammad Inam",
    val email: String = "muhammadinam5118@gmail.com",
    val avatarUrl: String? = null,
    val bio: String = "AI Video & Photo Creator",
    val plan: SubscriptionPlan = SubscriptionPlan.PRO_ANNUAL,
    val aiCreditsRemaining: Int = 450,
    val totalExports: Int = 24,
    val totalProjects: Int = 18,
    val storageUsedMb: Float = 142.5f,
    val isGoogleLinked: Boolean = true,
    val joinedDate: Long = System.currentTimeMillis() - 86400000L * 30
)
