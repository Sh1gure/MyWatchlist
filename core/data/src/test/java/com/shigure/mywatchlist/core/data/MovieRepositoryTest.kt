package com.shigure.mywatchlist.core.data

import com.shigure.mywatchlist.core.data.local.RoomMovieListRepository
import com.shigure.mywatchlist.core.data.local.toEntity
import com.shigure.mywatchlist.core.data.remote.NetworkMovieRepository
import com.shigure.mywatchlist.core.database.MovieListCrossRef
import com.shigure.mywatchlist.core.database.MovieListEntity
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieListId
import com.shigure.mywatchlist.core.network.MovieApiService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovieRepositoryTest {

    @Test
    fun `home fetch does not persist movies`() = runTest {
        val dao = FakeMovieDao()
        val api = FakeMovieApi()
        val repository = networkRepository(api, dao)

        val emissions = repository.observeMovies().toList()

        assertEquals(DataState.Loading, emissions[0])
        val result = emissions[1] as DataState.Success
        assertEquals(listOf(MovieId("1")), result.data.map { it.id })
        assertEquals(null, dao.getSavedMovieById("1"))
        assertEquals(1, api.getMovieGenresCalls)
        assertEquals(1, api.getPopularMoviesCalls)
    }

    @Test
    fun `home loads genres once for repeated requests`() = runTest {
        val api = FakeMovieApi()
        val repository = networkRepository(api, FakeMovieDao())

        repository.observeMovies().toList()
        repository.observeMovies().toList()

        assertEquals(1, api.getMovieGenresCalls)
        assertEquals(2, api.getPopularMoviesCalls)
    }

    @Test
    fun `repeated search reuses populated genre cache`() = runTest {
        val api = FakeMovieApi()
        val repository = networkRepository(api, FakeMovieDao())

        repository.searchMovies("Movie").toList()
        repository.searchMovies("Movie 2").toList()

        assertEquals(1, api.getMovieGenresCalls)
        assertEquals(2, api.searchMoviesCalls)
    }

    @Test
    fun `search reuses genre cache populated by home`() = runTest {
        val api = FakeMovieApi()
        val repository = networkRepository(api, FakeMovieDao())

        repository.observeMovies().toList()
        repository.searchMovies("Movie").toList()

        assertEquals(1, api.getMovieGenresCalls)
        assertEquals(1, api.getPopularMoviesCalls)
        assertEquals(1, api.searchMoviesCalls)
    }

    @Test
    fun `search failure does not return cached search results`() = runTest {
        val dao = FakeMovieDao()
        dao.addSavedMovieToList(movie().toEntity(), MovieListCrossRef("1", "watchlist", 1L))
        val repository = networkRepository(FailingMovieApi(), dao)

        val emissions = repository.searchMovies("Movie").toList()

        assertEquals(DataState.Loading, emissions[0])
        assertTrue(emissions[1] is DataState.Error)
    }

    @Test
    fun `blank search returns empty result without calling network`() = runTest {
        val dao = FakeMovieDao()
        val api = FakeMovieApi()
        val repository = networkRepository(api, dao)

        val emissions = repository.searchMovies("   ").toList()

        assertEquals(listOf(DataState.Success(emptyList<Movie>())), emissions)
        assertEquals(0, api.getMovieGenresCalls)
        assertEquals(0, api.searchMoviesCalls)
        assertEquals(0, api.getPopularMoviesCalls)
    }

    @Test
    fun `blank search avoids network after genres are cached`() = runTest {
        val api = FakeMovieApi()
        val repository = networkRepository(api, FakeMovieDao())

        repository.observeMovies().toList()
        val emissions = repository.searchMovies("   ").toList()

        assertEquals(listOf(DataState.Success(emptyList<Movie>())), emissions)
        assertEquals(1, api.getMovieGenresCalls)
        assertEquals(0, api.searchMoviesCalls)
        assertEquals(1, api.getPopularMoviesCalls)
    }

    @Test
    fun `home connection failure emits not connected`() = runTest {
        val repository = networkRepository(ConnectionFailingMovieApi(), FakeMovieDao())

        val emissions = repository.observeMovies().toList()

        assertEquals(listOf(DataState.Loading, DataState.NotConnected), emissions)
    }

    @Test
    fun `saved movie detail does not replace network detail when network succeeds`() = runTest {
        val dao = FakeMovieDao()
        dao.addSavedMovieToList(movie(id = "1").toEntity(), MovieListCrossRef("1", "watchlist", 1L))
        val api = FakeMovieApi(detailMovie = testMovieDetailDto(id = 1, title = "Fresh Movie"))
        val repository = networkRepository(
            api,
            dao
        )

        val result = repository.observeMovie(MovieId("1"))
            .first { it is DataState.Success } as DataState.Success

        assertFalse(result.isOffline)
        assertEquals("Fresh Movie", result.data.title)
        assertEquals(1, api.getMovieDetailCalls)
        assertEquals("credits", api.lastDetailAppendToResponse)
        assertEquals(0, api.getPopularMoviesCalls)
        assertEquals(0, api.getMovieGenresCalls)
    }

    @Test
    fun `movie detail fetch uses detail endpoint and does not call popular endpoint`() = runTest {
        val api = FakeMovieApi(detailMovie = testMovieDetailDto(id = 42))
        val repository = networkRepository(api, FakeMovieDao())

        val result = repository.observeMovie(MovieId("42"))
            .first { it is DataState.Success } as DataState.Success

        assertEquals(MovieId("42"), result.data.id)
        assertEquals(1, api.getMovieDetailCalls)
        assertEquals("credits", api.lastDetailAppendToResponse)
        assertEquals(0, api.getPopularMoviesCalls)
        assertEquals(0, api.searchMoviesCalls)
        assertEquals(0, api.getMovieGenresCalls)
    }

    @Test
    fun `saved movie detail is available when network fails`() = runTest {
        val dao = FakeMovieDao()
        dao.addSavedMovieToList(movie().toEntity(), MovieListCrossRef("1", "watchlist", 1L))
        val repository = networkRepository(FailingMovieApi(), dao)

        val result = repository.observeMovie(
            MovieId("1")
        ).first { it is DataState.Success } as DataState.Success

        assertTrue(result.isOffline)
        assertEquals("Movie 1", result.data.title)
    }

    @Test
    fun `movie can belong to multiple lists`() = runTest {
        val dao = FakeMovieDao()
        val repository = listRepository(dao)
        val movie = movie()
        val firstListId = MovieListId("first")
        val secondListId = MovieListId("second")

        repository.addMovieToList(movie, firstListId)
        repository.addMovieToList(movie, secondListId)

        val ids = repository.observeListIdsForMovie(movie.id).first()
        assertTrue(firstListId in ids)
        assertTrue(secondListId in ids)
        assertNotNull(dao.getSavedMovieById(movie.id.value))
    }

    @Test
    fun `observing a list returns its movies and movie count`() = runTest {
        val dao = FakeMovieDao()
        val repository = listRepository(dao)
        val listId = MovieListId("favorites")
        val movie = movie(id = "1")
        dao.upsertMovieList(MovieListEntity(listId.value, "Favorites"))

        repository.addMovieToList(movie, listId)

        val result = repository.observeList(listId)
            .first { it is DataState.Success } as DataState.Success

        assertEquals("Favorites", result.data.list.name)
        assertEquals(1, result.data.list.movieCount)
        assertEquals(listOf(movie.id), result.data.movies.map { it.id })
    }

    @Test
    fun `observing lists returns movie counts`() = runTest {
        val dao = FakeMovieDao()
        val repository = listRepository(dao)
        val favoritesId = MovieListId("favorites")
        val emptyId = MovieListId("empty")
        dao.upsertMovieList(MovieListEntity(favoritesId.value, "Favorites"))
        dao.upsertMovieList(MovieListEntity(emptyId.value, "Empty"))

        repository.addMovieToList(movie(id = "1"), favoritesId)
        repository.addMovieToList(movie(id = "2"), favoritesId)

        val result = repository.observeLists()
            .first { it is DataState.Success } as DataState.Success

        val countsByName = result.data.associate { it.name to it.movieCount }
        assertEquals(2, countsByName["Favorites"])
        assertEquals(0, countsByName["Empty"])
    }

    @Test
    fun `creating and renaming lists trims names and ignores blank names`() = runTest {
        val dao = FakeMovieDao()
        val repository = listRepository(dao)

        repository.createMovieList("  Favorites  ")
        repository.createMovieList("   ")

        val createdList = repository.observeLists()
            .first { it is DataState.Success } as DataState.Success
        assertEquals(listOf("Favorites"), createdList.data.map { it.name })

        val listId = createdList.data.single().id
        repository.renameMovieList(listId, "   ")
        repository.renameMovieList(listId, "  Watch later  ")

        val renamedList = repository.observeLists()
            .first { it is DataState.Success } as DataState.Success
        assertEquals(listOf("Watch later"), renamedList.data.map { it.name })
    }

    @Test
    fun `deleting a list keeps saved movie detail`() = runTest {
        val dao = FakeMovieDao()
        val repository = listRepository(dao)
        val movie = movie()
        dao.upsertMovieList(MovieListEntity("custom", "Custom"))

        val customListId = MovieListId("custom")
        repository.addMovieToList(movie, customListId)
        repository.deleteMovieList(customListId)

        assertNotNull(dao.getSavedMovieById(movie.id.value))
        assertFalse("custom" in dao.getMovieListIdsForMovie(movie.id.value))
    }

    private fun movie(id: String = "1") = Movie(
        id = MovieId(id),
        title = "Movie $id",
        backdrop = "backdrop",
        poster = "poster",
        genres = listOf("Action"),
        imdbRating = 8.0,
        overview = "Overview",
        releasedOn = "2024-01-01",
        director = "Director",
        cast = listOf("Actor"),
        classification = "PG",
        length = "120 min"
    )

    private fun TestScope.networkRepository(api: MovieApiService, dao: FakeMovieDao) =
        NetworkMovieRepository(
            apiService = api,
            movieDao = dao,
            ioDispatcher = UnconfinedTestDispatcher(testScheduler)
        )

    private fun TestScope.listRepository(dao: FakeMovieDao) = RoomMovieListRepository(
        movieDao = dao,
        ioDispatcher = UnconfinedTestDispatcher(testScheduler)
    )
}
