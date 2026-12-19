package com.wiseduck.squadbuilder.core.datastore.impl.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.wiseduck.squadbuilder.core.datastore.api.datasource.RecentFormationDataSource
import com.wiseduck.squadbuilder.core.datastore.api.datasource.RecentShareDataSource
import com.wiseduck.squadbuilder.core.datastore.api.datasource.TokenDataSource
import com.wiseduck.squadbuilder.core.datastore.api.datasource.UserDataSource
import com.wiseduck.squadbuilder.core.datastore.impl.datasource.RecentFormationDataSourceImpl
import com.wiseduck.squadbuilder.core.datastore.impl.datasource.RecentShareDataSourceImpl
import com.wiseduck.squadbuilder.core.datastore.impl.datasource.TokenDataSourceImpl
import com.wiseduck.squadbuilder.core.datastore.impl.datasource.UserDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    private val Context.tokenDataStore by preferencesDataStore(name = "TOKEN_DATASTORE")
    private val Context.userDataStore by preferencesDataStore(name = "USER_DATASTORE")
    private val Context.recentFormationDataStore by preferencesDataStore(name = "RECENT_FORMATION_DATASTORE")
    private val Context.recentShareDataStore by preferencesDataStore(name = "RECENT_SHARE_DATASTORE")

    @TokenDataStore
    @Provides
    @Singleton
    fun provideTokenDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.tokenDataStore

    @UserDataStore
    @Provides
    @Singleton
    fun provideUserDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.userDataStore

    @RecentFormationDataStore
    @Provides
    @Singleton
    fun provideRecentFormationDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.recentFormationDataStore

    @RecentShareDataStore
    @Provides
    @Singleton
    fun provideRecentShareDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.recentShareDataStore
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BindDataStoreModule {
    @Binds
    @Singleton
    abstract fun bindTokenDataSource(tokenDataSourceImpl: TokenDataSourceImpl): TokenDataSource

    @Binds
    @Singleton
    abstract fun bindUserDataSource(userDataSourceImpl: UserDataSourceImpl): UserDataSource

    @Binds
    @Singleton
    abstract fun bindRecentFormationDataSource(
        recentFormationDataSourceImpl: RecentFormationDataSourceImpl,
    ): RecentFormationDataSource

    @Binds
    @Singleton
    abstract fun bindRecentShareDataSource(
        recentShareDataSourceImpl: RecentShareDataSourceImpl,
    ): RecentShareDataSource
}
