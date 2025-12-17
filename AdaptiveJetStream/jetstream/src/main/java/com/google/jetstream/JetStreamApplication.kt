/*
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.jetstream

import android.app.Application
import com.google.jetstream.data.repositories.MovieCastDataSource
import com.google.jetstream.data.repositories.MovieCastDataSourceImpl
import com.google.jetstream.data.repositories.MovieCategoryDataSource
import com.google.jetstream.data.repositories.MovieCategoryDataSourceImpl
import com.google.jetstream.data.repositories.MovieDataSource
import com.google.jetstream.data.repositories.MovieDataSourceImpl
import com.google.jetstream.data.repositories.MovieRepository
import com.google.jetstream.data.repositories.MovieRepositoryImpl
import com.google.jetstream.data.repositories.TvDataSource
import com.google.jetstream.data.repositories.TvDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent

@HiltAndroidApp
class JetStreamApplication : Application()

@InstallIn(SingletonComponent::class)
@Module
abstract class MovieRepositoryModule {

    @Binds
    abstract fun bindMovieRepository(
        movieRepositoryImpl: MovieRepositoryImpl
    ): MovieRepository
}

@InstallIn(SingletonComponent::class)
@Module
abstract class DataSourceModule {
    @Binds
    abstract fun bindMovieDataSource(
        movieDataSourceImpl: MovieDataSourceImpl
    ): MovieDataSource

    @Binds
    abstract fun bindTvDataSource(
        tvDataSourceImpl: TvDataSourceImpl
    ): TvDataSource

    @Binds
    abstract fun bindMovieCastDataSource(
        movieCastDataSourceImpl: MovieCastDataSourceImpl
    ): MovieCastDataSource

    @Binds
    abstract fun bindMovieCategoryDataSource(
        movieCategoryDataSourceImpl: MovieCategoryDataSourceImpl
    ): MovieCategoryDataSource
}
