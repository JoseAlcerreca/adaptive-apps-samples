/*
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache "License", Version 2.0 (the "License");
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

import com.google.jetstream.data.entities.Movie
import com.google.jetstream.data.entities.MovieCast
import com.google.jetstream.data.entities.MovieCategory
import com.google.jetstream.data.entities.MovieList
import com.google.jetstream.data.entities.ThumbnailType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class MovieRepositoryImplTest {

    private val fakeMovieDataSource = object : MovieDataSource {
        override suspend fun getMovieList(thumbnailType: ThumbnailType): MovieList {
            return listOf(
                Movie(
                    id = "1",
                    name = "Movie 1",
                    description = "",
                    posterUri = "",
                    subtitleUri = "",
                    sources = emptyMap()
                )
            )
        }

        override suspend fun getFeaturedMovieList(): MovieList {
            return listOf(
                Movie(
                    id = "2",
                    name = "Featured Movie",
                    description = "",
                    posterUri = "",
                    subtitleUri = "",
                    sources = emptyMap()
                )
            )
        }

        override suspend fun getTrendingMovieList(): MovieList {
            return emptyList()
        }

        override suspend fun getTop10MovieList(): MovieList {
            return emptyList()
        }

        override suspend fun getNowPlayingMovieList(): MovieList {
            return emptyList()
        }

        override suspend fun getPopularFilmThisWeek(): MovieList {
            return emptyList()
        }

        override suspend fun getFavoriteMovieList(): MovieList {
            return emptyList()
        }
    }

    private val fakeTvDataSource = object : TvDataSource {
        override suspend fun getTvShowList(): MovieList {
            return emptyList()
        }

        override suspend fun getBingeWatchDramaList(): MovieList {
            return emptyList()
        }
    }

    private val fakeMovieCastDataSource = object : MovieCastDataSource {
        override suspend fun getMovieCastList(): List<MovieCast> {
            return emptyList()
        }
    }

    private val fakeMovieCategoryDataSource = object : MovieCategoryDataSource {
        override suspend fun getMovieCategoryList(): List<MovieCategory> {
            return emptyList()
        }
    }

    private val movieRepository = MovieRepositoryImpl(
        movieDataSource = fakeMovieDataSource,
        tvDataSource = fakeTvDataSource,
        movieCastDataSource = fakeMovieCastDataSource,
        movieCategoryDataSource = fakeMovieCategoryDataSource
    )

    @Test
    fun getFeaturedMovies_returnsFeaturedMovies() = runTest {
        val featuredMovies = movieRepository.getFeaturedMovies().first()
        assertEquals(1, featuredMovies.size)
        assertEquals("2", featuredMovies[0].id)
        assertEquals("Featured Movie", featuredMovies[0].name)
    }
}
