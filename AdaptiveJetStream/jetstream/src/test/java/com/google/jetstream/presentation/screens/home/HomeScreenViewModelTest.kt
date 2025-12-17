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

package com.google.jetstream.presentation.screens.home

import app.cash.turbine.test
import com.google.jetstream.data.entities.Movie
import com.google.jetstream.data.entities.MovieCategoryDetails
import com.google.jetstream.data.entities.MovieCategoryList
import com.google.jetstream.data.entities.MovieDetails
import com.google.jetstream.data.entities.MovieList
import com.google.jetstream.data.repositories.MovieRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeScreenViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val fakeMovieRepository = object : MovieRepository {
        private val featuredMovies = MutableStateFlow<MovieList>(emptyList())
        private val trendingMovies = MutableStateFlow<MovieList>(emptyList())
        private val top10Movies = MutableStateFlow<MovieList>(emptyList())
        private val nowPlayingMovies = MutableStateFlow<MovieList>(emptyList())

        override fun getFeaturedMovies(): Flow<MovieList> = featuredMovies
        override fun getTrendingMovies(): Flow<MovieList> = trendingMovies
        override fun getTop10Movies(): Flow<MovieList> = top10Movies
        override fun getNowPlayingMovies(): Flow<MovieList> = nowPlayingMovies
        override fun getMovieCategories(): Flow<MovieCategoryList> = flowOf(emptyList())
        override suspend fun getMovieCategoryDetails(categoryId: String): MovieCategoryDetails =
            MovieCategoryDetails(id = "", name = "", movies = emptyList())
        override suspend fun getMovieDetails(movieId: String): MovieDetails =
            MovieDetails(
                id = "",
                name = "",
                description = "",
                posterUri = "",
                subtitleUri = "",
                sources = emptyMap(),
                reviewsAndRatings = emptyList(),
                castAndCrew = emptyList(),
                similarMovies = emptyList(),
                pgRating = "",
                releaseDate = "",
                categories = emptyList(),
                duration = "",
                director = "",
                screenplay = "",
                music = "",
                status = "",
                originalLanguage = "",
                budget = "",
                revenue = ""
            )
        override suspend fun searchMovies(query: String): MovieList = emptyList()
        override fun getMoviesWithLongThumbnail(): Flow<MovieList> = flowOf(emptyList())
        override fun getMovies(): Flow<MovieList> = flowOf(emptyList())
        override fun getPopularFilmsThisWeek(): Flow<MovieList> = flowOf(emptyList())
        override fun getTVShows(): Flow<MovieList> = flowOf(emptyList())
        override fun getBingeWatchDramas(): Flow<MovieList> = flowOf(emptyList())
        override fun getFavouriteMovies(): Flow<MovieList> = flowOf(emptyList())

        fun sendFeaturedMovies(movies: MovieList) {
            featuredMovies.value = movies
        }
    }

    @Test
    fun uiState_whenInitialized_thenIsLoading() = runTest {
        val viewModel = HomeScreeViewModel(fakeMovieRepository)
        assertEquals(HomeScreenUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun uiState_whenDataLoaded_thenIsReady() = runTest {
        val viewModel = HomeScreeViewModel(fakeMovieRepository)
        viewModel.uiState.test {
            assertEquals(HomeScreenUiState.Loading, awaitItem())
            fakeMovieRepository.sendFeaturedMovies(
                listOf(
                    Movie(
                        id = "1",
                        name = "Featured Movie",
                        description = "",
                        posterUri = "",
                        subtitleUri = "",
                        sources = emptyMap()
                    )
                )
            )
            val uiState = awaitItem()
            assert(uiState is HomeScreenUiState.Ready)
            val readyState = uiState as HomeScreenUiState.Ready
            assertEquals(1, readyState.featuredMovieList.size)
            assertEquals("Featured Movie", readyState.featuredMovieList[0].name)
        }
    }
}
