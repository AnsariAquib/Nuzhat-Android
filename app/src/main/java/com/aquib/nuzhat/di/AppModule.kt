package com.aquib.nuzhat.di

import android.content.Context
import com.aquib.nuzhat.core.security.AndroidProviderCredentialStore
import com.aquib.nuzhat.core.security.AndroidSensitiveMemoryStore
import com.aquib.nuzhat.core.security.AndroidUserProfileStore
import com.aquib.nuzhat.core.security.ProviderCredentialStore
import com.aquib.nuzhat.core.security.SensitiveMemoryStore
import com.aquib.nuzhat.core.security.UserProfileStore
import com.aquib.nuzhat.core.settings.AndroidAppSettingsStore
import com.aquib.nuzhat.core.settings.AppSettingsStore
import com.aquib.nuzhat.accessibility.AndroidCallFlowVerifier
import com.aquib.nuzhat.accessibility.CallFlowVerifier
import com.aquib.nuzhat.actions.AndroidMediaPlaybackVerifier
import com.aquib.nuzhat.actions.ActionDispatcher
import com.aquib.nuzhat.actions.MediaPlaybackVerifier
import com.aquib.nuzhat.core.agent.ActionSequenceExecutor
import com.aquib.nuzhat.core.agent.AgentLoop
import com.aquib.nuzhat.core.agent.ChatAgent
import com.aquib.nuzhat.core.llm.OnDeviceEngineReleaser
import com.aquib.nuzhat.core.llm.providers.LiteRTLMProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }

    @Provides
    @Singleton
    fun provideProviderCredentialStore(@ApplicationContext context: Context): ProviderCredentialStore {
        return AndroidProviderCredentialStore(context)
    }

    @Provides
    @Singleton
    fun provideUserProfileStore(@ApplicationContext context: Context): UserProfileStore {
        return AndroidUserProfileStore(context)
    }

    @Provides
    @Singleton
    fun provideSensitiveMemoryStore(@ApplicationContext context: Context): SensitiveMemoryStore {
        return AndroidSensitiveMemoryStore(context)
    }

    @Provides
    @Singleton
    fun provideAppSettingsStore(@ApplicationContext context: Context): AppSettingsStore {
        return AndroidAppSettingsStore(context)
    }

    @Provides
    @Singleton
    fun provideSocialCredentialStore(@ApplicationContext context: Context): com.aquib.nuzhat.core.security.SocialCredentialStore {
        return com.aquib.nuzhat.core.security.AndroidSocialCredentialStore(context)
    }

    @Provides
    @Singleton
    fun provideCallFlowVerifier(): CallFlowVerifier = AndroidCallFlowVerifier()

    @Provides
    @Singleton
    fun provideMediaPlaybackVerifier(): MediaPlaybackVerifier = AndroidMediaPlaybackVerifier()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    // Lazy: LiteRTLMProvider itself depends on ModelRepository, which takes this releaser.
    @Provides
    @Singleton
    fun provideOnDeviceEngineReleaser(
        liteRTProvider: dagger.Lazy<LiteRTLMProvider>
    ): OnDeviceEngineReleaser = OnDeviceEngineReleaser { modelDir ->
        liteRTProvider.get().releaseIfLoadedFrom(modelDir)
    }

    @Provides
    @Singleton
    fun provideActionSequenceExecutor(
        actionDispatcher: dagger.Lazy<ActionDispatcher>
    ): ActionSequenceExecutor = ActionSequenceExecutor(
        executeAction = { action, params, context ->
            actionDispatcher.get().execute(action, params, context)
        },
        hasAction = { action -> actionDispatcher.get().hasAction(action) }
    )

    @Provides
    fun provideChatAgent(agentLoop: AgentLoop): ChatAgent = agentLoop
}
