package com.sonicai.app.di

import android.content.Context
import com.sonicai.app.data.preferences.UserPreferences
import com.sonicai.app.data.repository.BluetoothRepository
import com.sonicai.app.data.repository.EqualizerRepository
import com.sonicai.app.data.repository.MediaRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * AppModule provides all application-scoped dependencies via Hilt.
 * Since BluetoothRepository, MediaRepository etc. are annotated with
 * @Singleton and @Inject constructor, Hilt resolves them automatically.
 *
 * This module is here for any dependencies requiring factory methods.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Explicit provision of UserPreferences in case it's needed without
     * constructor injection (e.g., in non-Hilt components).
     */
    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences {
        return UserPreferences(context)
    }

    @Provides
    @Singleton
    fun provideEqualizerRepository(@ApplicationContext context: Context): EqualizerRepository {
        return EqualizerRepository(context)
    }

    @Provides
    @Singleton
    fun provideBluetoothRepository(
        @ApplicationContext context: Context,
        userPreferences: UserPreferences
    ): BluetoothRepository {
        return BluetoothRepository(context, userPreferences)
    }

    @Provides
    @Singleton
    fun provideMediaRepository(@ApplicationContext context: Context): MediaRepository {
        return MediaRepository(context)
    }
}
