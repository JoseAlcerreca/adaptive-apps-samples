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

package com.google.jetstream.data.repositories

import com.google.jetstream.data.entities.MovieList
import com.google.jetstream.data.entities.ThumbnailType
import com.google.jetstream.data.entities.toMovie
import com.google.jetstream.data.util.AssetsReader
import com.google.jetstream.data.util.StringConstants
import javax.inject.Inject

interface MovieDataSource {
    suspend fun getMovieList(thumbnailType: ThumbnailType = ThumbnailType.Standard): MovieList
    suspend fun getFeaturedMovieList(): MovieList
    suspend fun getTrendingMovieList(): MovieList
    suspend fun getTop10MovieList(): MovieList
    suspend fun getNowPlayingMovieList(): MovieList
    suspend fun getPopularFilmThisWeek(): MovieList
    suspend fun getFavoriteMovieList(): MovieList
}

class MovieDataSourceImpl @Inject constructor(
    assetsReader: AssetsReader
) : MovieDataSource {

    private val top250MovieDataReader = CachedDataReader {
        readMovieData(assetsReader, StringConstants.Assets.Top250Movies)
    }

    private val mostPopularMovieDataReader = MovieDataReader {
        readMovieData(assetsReader, StringConstants.Assets.MostPopularMovies).map {
            it.toMovie()
        }
    }

    private val movieDataReader = MovieDataReader {
        top250MovieDataReader.read().map {
            it.toMovie()
        }
    }

    private var movieWithLongThumbnailDataReader: MovieDataReader = CachedDataReader {
        top250MovieDataReader.read().map {
            it.toMovie(ThumbnailType.Long)
        }
    }

    private val nowPlayingMovieDataReader: MovieDataReader = MovieDataReader {
        readMovieData(assetsReader, StringConstants.Assets.InTheaters).subList(0, 10).map {
            it.toMovie()
        }
    }

    override suspend fun getMovieList(thumbnailType: ThumbnailType) =
        when (thumbnailType) {
            ThumbnailType.Standard -> movieDataReader.read()
            ThumbnailType.Long -> movieWithLongThumbnailDataReader.read()
        }

    override suspend fun getFeaturedMovieList() =
        movieWithLongThumbnailDataReader.read().filterIndexed { index, _ ->
            listOf(1, 3, 5, 7, 9).contains(index)
        }

    override suspend fun getTrendingMovieList() =
        mostPopularMovieDataReader.read().subList(0, 10)

    override suspend fun getTop10MovieList() =
        movieWithLongThumbnailDataReader.read().subList(20, 30)

    override suspend fun getNowPlayingMovieList() =
        nowPlayingMovieDataReader.read()

    override suspend fun getPopularFilmThisWeek() =
        mostPopularMovieDataReader.read().subList(11, 20)

    override suspend fun getFavoriteMovieList() =
        movieDataReader.read().subList(0, 28)
}
