package com.aquib.nuzhat.di

import android.content.Context
import androidx.room.Room
import com.aquib.nuzhat.data.db.NuzhatDatabase
import com.aquib.nuzhat.data.db.dao.ChatSessionDao
import com.aquib.nuzhat.data.db.dao.ConversationDao
import com.aquib.nuzhat.data.db.dao.MacroDao
import com.aquib.nuzhat.data.db.dao.MemoryDao
import com.aquib.nuzhat.data.db.dao.PlanDao
import com.aquib.nuzhat.data.db.dao.NotificationDao
import com.aquib.nuzhat.data.db.dao.TaskHistoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

import com.aquib.nuzhat.data.db.dao.CrashLogDao
import com.aquib.nuzhat.data.db.dao.ModelDao
import com.aquib.nuzhat.data.db.dao.UnknownActionDao
import com.aquib.nuzhat.data.db.dao.HabitDao
import com.aquib.nuzhat.data.crash.CrashLogRepository
import com.aquib.nuzhat.data.crash.RoomCrashLogSink

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NuzhatDatabase {
        return Room.databaseBuilder(
            context,
            NuzhatDatabase::class.java,
            "nuzhat_database"
        )
        .addMigrations(
            NuzhatDatabase.MIGRATION_1_2,
            NuzhatDatabase.MIGRATION_2_3,
            NuzhatDatabase.MIGRATION_3_4,
            NuzhatDatabase.MIGRATION_4_5,
            NuzhatDatabase.MIGRATION_5_6,
            NuzhatDatabase.MIGRATION_6_7,
            NuzhatDatabase.MIGRATION_7_8,
            NuzhatDatabase.MIGRATION_8_9,
            NuzhatDatabase.MIGRATION_9_10,
            NuzhatDatabase.MIGRATION_10_11
        )
        .build()
    }

    @Provides
    @Singleton
    fun provideConversationDao(db: NuzhatDatabase): ConversationDao = db.conversationDao()

    @Provides
    @Singleton
    fun provideChatSessionDao(db: NuzhatDatabase): ChatSessionDao = db.chatSessionDao()

    @Provides
    @Singleton
    fun providePlanDao(db: NuzhatDatabase): PlanDao = db.planDao()

    @Provides
    @Singleton
    fun provideMemoryDao(db: NuzhatDatabase): MemoryDao = db.memoryDao()

    @Provides
    @Singleton
    fun provideTaskHistoryDao(db: NuzhatDatabase): TaskHistoryDao = db.taskHistoryDao()

    @Provides
    @Singleton
    fun provideMacroDao(db: NuzhatDatabase): MacroDao = db.macroDao()

    @Provides
    @Singleton
    fun provideUnknownActionDao(db: NuzhatDatabase): UnknownActionDao = db.unknownActionDao()

    @Provides
    @Singleton
    fun provideNotificationDao(db: NuzhatDatabase): NotificationDao = db.notificationDao()

    @Provides
    @Singleton
    fun provideModelDao(db: NuzhatDatabase): ModelDao = db.modelDao()

    @Provides
    @Singleton
    fun provideCrashLogDao(db: NuzhatDatabase): CrashLogDao = db.crashLogDao()

    @Provides
    @Singleton
    fun provideHabitDao(db: NuzhatDatabase): HabitDao = db.habitDao()

    @Provides
    @Singleton
    fun provideCrashLogRepository(dao: CrashLogDao): CrashLogRepository =
        RoomCrashLogSink(dao)

    @Provides
    @Singleton
    fun provideSocialAccountDao(db: NuzhatDatabase): com.aquib.nuzhat.data.db.dao.SocialAccountDao =
        db.socialAccountDao()

    @Provides
    @Singleton
    fun provideSocialPostDao(db: NuzhatDatabase): com.aquib.nuzhat.data.db.dao.SocialPostDao =
        db.socialPostDao()

    @Provides
    @Singleton
    fun provideSocialCommentDao(db: NuzhatDatabase): com.aquib.nuzhat.data.db.dao.SocialCommentDao =
        db.socialCommentDao()

    @Provides
    @Singleton
    fun provideSocialInteractionDao(db: NuzhatDatabase): com.aquib.nuzhat.data.db.dao.SocialInteractionDao =
        db.socialInteractionDao()

    @Provides
    @Singleton
    fun provideSocialAnalyticsDao(db: NuzhatDatabase): com.aquib.nuzhat.data.db.dao.SocialAnalyticsDao =
        db.socialAnalyticsDao()

    @Provides
    @Singleton
    fun provideSocialCampaignDao(db: NuzhatDatabase): com.aquib.nuzhat.data.db.dao.SocialCampaignDao =
        db.socialCampaignDao()

    @Provides
    @Singleton
    fun provideSocialAutomationRuleDao(db: NuzhatDatabase): com.aquib.nuzhat.data.db.dao.SocialAutomationRuleDao =
        db.socialAutomationRuleDao()

    @Provides
    @Singleton
    fun provideSocialAuditLogDao(db: NuzhatDatabase): com.aquib.nuzhat.data.db.dao.SocialAuditLogDao =
        db.socialAuditLogDao()
}
