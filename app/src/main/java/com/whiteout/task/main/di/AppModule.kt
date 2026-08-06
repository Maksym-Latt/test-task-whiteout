package com.whiteout.task.main.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.whiteout.task.webview.domain.repository.RedirectResolver
import com.whiteout.task.webview.data.RedirectResolverImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindModule {

    @Binds
    abstract fun bindRedirectResolver(impl: RedirectResolverImpl): RedirectResolver
}
