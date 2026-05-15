package com.shigure.mywatchlist.core.database

import androidx.room.Room
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class MovieDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var dao: MovieDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        dao = database.movieDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `upsert and get saved movie`() = runTest {
        val movie = savedMovie(id = "movie-1", title = "First Movie")

        dao.upsertSavedMovie(movie)

        assertEquals(movie, dao.getSavedMovieById("movie-1"))
    }

    @Test
    fun `create update and delete movie list`() = runTest {
        dao.upsertMovieList(MovieListEntity(id = "list-1", name = "Favorites"))

        assertEquals("Favorites", dao.getMovieListById("list-1")?.name)

        dao.updateMovieList(MovieListEntity(id = "list-1", name = "Watch Later"))

        assertEquals("Watch Later", dao.getMovieListById("list-1")?.name)

        dao.deleteMovieListById("list-1")

        assertNull(dao.getMovieListById("list-1"))
    }

    @Test
    fun `observe movie list counts`() = runTest {
        dao.upsertMovieList(MovieListEntity(id = "favorites", name = "Favorites"))
        dao.upsertMovieList(MovieListEntity(id = "empty", name = "Empty"))
        dao.addSavedMovieToList(
            savedMovie(id = "movie-1"),
            MovieListCrossRef(movieId = "movie-1", listId = "favorites", addedAt = 1L)
        )
        dao.addSavedMovieToList(
            savedMovie(id = "movie-2"),
            MovieListCrossRef(movieId = "movie-2", listId = "favorites", addedAt = 2L)
        )

        val countsByListId = dao.observeMovieListCounts()
            .first()
            .associate { it.listId to it.movieCount }

        assertEquals(2, countsByListId["favorites"])
        assertEquals(null, countsByListId["empty"])
    }

    @Test
    fun `add and remove movie membership`() = runTest {
        dao.upsertMovieList(MovieListEntity(id = "favorites", name = "Favorites"))
        dao.addSavedMovieToList(
            savedMovie(id = "movie-1"),
            MovieListCrossRef(movieId = "movie-1", listId = "favorites", addedAt = 1L)
        )

        assertEquals(
            listOf("movie-1"),
            dao.observeSavedMoviesInList("favorites").first().map { it.id }
        )

        dao.deleteMovieFromList(movieId = "movie-1", listId = "favorites")

        assertEquals(
            emptyList<SavedMovieEntity>(),
            dao.observeSavedMoviesInList("favorites").first()
        )
    }

    @Test
    fun `query movie memberships by movie id`() = runTest {
        dao.upsertMovieList(MovieListEntity(id = "favorites", name = "Favorites"))
        dao.upsertMovieList(MovieListEntity(id = "later", name = "Watch Later"))
        dao.addSavedMovieToList(
            savedMovie(id = "movie-1"),
            MovieListCrossRef(movieId = "movie-1", listId = "favorites", addedAt = 1L)
        )
        dao.addSavedMovieToList(
            savedMovie(id = "movie-1"),
            MovieListCrossRef(movieId = "movie-1", listId = "later", addedAt = 2L)
        )

        assertEquals(
            setOf("favorites", "later"),
            dao.getMovieListIdsForMovie("movie-1").toSet()
        )
        assertEquals(
            setOf("favorites", "later"),
            dao.observeMovieListIdsForMovie("movie-1").first().toSet()
        )
    }

    @Test
    fun `deleting list removes memberships and keeps saved movie`() = runTest {
        dao.upsertMovieList(MovieListEntity(id = "favorites", name = "Favorites"))
        dao.addSavedMovieToList(
            savedMovie(id = "movie-1"),
            MovieListCrossRef(movieId = "movie-1", listId = "favorites", addedAt = 1L)
        )

        dao.deleteMovieListById("favorites")

        assertEquals(savedMovie(id = "movie-1"), dao.getSavedMovieById("movie-1"))
        assertEquals(emptyList<String>(), dao.getMovieListIdsForMovie("movie-1"))
        assertEquals(
            emptyList<SavedMovieEntity>(),
            dao.observeSavedMoviesInList("favorites").first()
        )
    }

    private fun savedMovie(id: String, title: String = "Movie $id") = SavedMovieEntity(
        id = id,
        title = title,
        backdrop = "backdrop-$id",
        poster = "poster-$id",
        genres = listOf("Action", "Drama"),
        imdbRating = 8.0,
        overview = "Overview $id",
        releasedOn = "2024-01-01",
        director = "Director $id",
        cast = listOf("Actor $id"),
        classification = "PG",
        length = "120 min",
        cachedAt = 123L
    )
}
