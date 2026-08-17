package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.AIJobEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TemplateCategory
import com.example.data.model.TemplateEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProjectEntity::class,
        AIJobEntity::class,
        TemplateEntity::class,
        UserEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(InamTypeConverters::class)
abstract class InamDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun aiJobDao(): AIJobDao
    abstract fun templateDao(): TemplateDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: InamDatabase? = null

        fun getInstance(context: Context): InamDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    InamDatabase::class.java,
                    "inam_ai_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance

                // Pre-populate default templates and user
                CoroutineScope(Dispatchers.IO).launch {
                    instance.seedInitialData()
                }

                instance
            }
        }
    }

    suspend fun seedInitialData() {
        val currentUser = userDao().getCurrentUser()
        if (currentUser == null) {
            userDao().insertUser(
                UserEntity(
                    id = "user_inam_default",
                    fullName = "Muhammad Inam",
                    email = "muhammadinam5118@gmail.com",
                    bio = "AI Video & Photo Creator",
                    aiCreditsRemaining = 450
                )
            )
        }

        val defaultTemplates = listOf(
            TemplateEntity(
                id = "tpl_birthday_neon",
                title = "Neon Birthday Bash",
                category = TemplateCategory.BIRTHDAY,
                previewGradientHex = "#EC4899",
                durationSeconds = 15,
                aspectRatio = "9:16",
                description = "Energetic party glow with 3D confetti and birthday rhythm",
                musicTitle = "Upbeat Birthday Anthem",
                photoSlotsCount = 5,
                useCount = 3840,
                defaultText = "Happy Birthday! 🎉"
            ),
            TemplateEntity(
                id = "tpl_wedding_cinematic",
                title = "Cinematic Royal Wedding",
                category = TemplateCategory.WEDDING,
                previewGradientHex = "#F59E0B",
                durationSeconds = 30,
                aspectRatio = "9:16",
                description = "Slow romantic cross-dissolves, gold particles & soft violin",
                musicTitle = "Eternal Love Waltz",
                photoSlotsCount = 8,
                isPro = true,
                useCount = 5120,
                defaultText = "Together Forever ❤️"
            ),
            TemplateEntity(
                id = "tpl_eid_mubarak",
                title = "Eid Mubarak Greetings",
                category = TemplateCategory.EID,
                previewGradientHex = "#10B981",
                durationSeconds = 12,
                aspectRatio = "9:16",
                description = "Golden crescent, glowing lanterns & festive calligraphy",
                musicTitle = "Joyous Celebration Oud",
                photoSlotsCount = 4,
                useCount = 9800,
                defaultText = "Eid Mubarak! ✨"
            ),
            TemplateEntity(
                id = "tpl_ramadan_kareem",
                title = "Ramadan Kareem Peace",
                category = TemplateCategory.RAMADAN,
                previewGradientHex = "#6366F1",
                durationSeconds = 15,
                aspectRatio = "9:16",
                description = "Night sky stars, calm ambient melody & spiritual transitions",
                musicTitle = "Peaceful Reflection",
                photoSlotsCount = 4,
                useCount = 8400,
                defaultText = "Ramadan Mubarak 🌙"
            ),
            TemplateEntity(
                id = "tpl_travel_vlog",
                title = "Travel Wanderlust Beat",
                category = TemplateCategory.TRAVEL,
                previewGradientHex = "#06B6D4",
                durationSeconds = 20,
                aspectRatio = "9:16",
                description = "Fast glitch whip-pans synced with energetic tropical house",
                musicTitle = "Summer Breeze Beats",
                photoSlotsCount = 6,
                useCount = 7200,
                defaultText = "Explore The World ✈️"
            ),
            TemplateEntity(
                id = "tpl_business_promo",
                title = "Modern Tech Promo",
                category = TemplateCategory.BUSINESS,
                previewGradientHex = "#8B5CF6",
                durationSeconds = 15,
                aspectRatio = "16:9",
                description = "Clean lower thirds, kinetic typography & sleek cyber grid",
                musicTitle = "Corporate Innovation",
                photoSlotsCount = 5,
                isPro = true,
                useCount = 4100,
                defaultText = "Scale Your Brand 🚀"
            ),
            TemplateEntity(
                id = "tpl_tiktok_trending",
                title = "TikTok Viral Beat Sync",
                category = TemplateCategory.TIKTOK,
                previewGradientHex = "#EC4899",
                durationSeconds = 10,
                aspectRatio = "9:16",
                description = "Flash beat sync, chromatic aberration & bass drops",
                musicTitle = "Hyper Bass Drop",
                photoSlotsCount = 7,
                useCount = 15400,
                defaultText = "Trending Now 🔥"
            ),
            TemplateEntity(
                id = "tpl_reels_aesthetic",
                title = "Aesthetic Minimal Reels",
                category = TemplateCategory.REELS,
                previewGradientHex = "#A855F7",
                durationSeconds = 14,
                aspectRatio = "9:16",
                description = "Vintage film grain, warm pastel tones and lo-fi audio",
                musicTitle = "Lo-Fi Coffee Vibes",
                photoSlotsCount = 4,
                useCount = 11200,
                defaultText = "Daily Moments 🌿"
            )
        )
        templateDao().insertTemplates(defaultTemplates)

        // Seed a sample project if empty
        val sampleProject = ProjectEntity(
            title = "Sunset Cyber Vibes",
            type = com.example.data.model.ProjectType.PHOTO,
            filterName = "Cyber Neon",
            brightness = 10f,
            contrast = 1.2f,
            saturation = 1.3f,
            vignette = 25f
        )
        projectDao().insertProject(sampleProject)
    }
}
