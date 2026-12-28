package com.wiseduck.squadbuilder.di

import com.wiseduck.squadbuilder.BuildConfig
import com.wiseduck.squadbuilder.core.common.di.AdmobBannerId
import com.wiseduck.squadbuilder.core.common.di.GoogleWebClientId
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    @AdmobBannerId
    fun provideAdmobBannerId(): String {
        return BuildConfig.ADMOB_BANNER_ID
    }

    @Provides
    @Singleton
    @GoogleWebClientId
    fun provideGoogleWebClientId(): String {
        return BuildConfig.GOOGLE_WEB_CLIENT_ID
    }
}
