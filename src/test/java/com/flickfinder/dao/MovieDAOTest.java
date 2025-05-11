package com.flickfinder.dao;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.flickfinder.model.Movie;
import com.flickfinder.model.MovieRating;
import com.flickfinder.model.Person;
import com.flickfinder.util.Database;
import com.flickfinder.util.Seeder;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test for the Movie Data Access Object.
 * This uses an in-memory database for testing purposes.
 */

class MovieDAOTest {
    private MovieDAO movieDAO;
    private static final int DEFAULT_TEST_LIMIT = 50;

    /**
     * Seeder
     */
    Seeder seeder;

    /**
     * Sets up the database connection and creates the tables.
     * We are using an in-memory database for testing purposes.
     * This gets passed to the Database class to get a connection to the database.
     * As it's a singleton class, the entire application will use the same
     * connection.
     */
    @BeforeEach
    void setUp() {
        var url = "jdbc:sqlite::memory:";
        seeder = new Seeder(url);
        Database.getInstance(seeder.getConnection());
        movieDAO = new MovieDAO();

    }

    /**
     * Tests the getAllMovies method.
     * We expect to get a list of all movies in the database.
     * We have seeded the database with 5 movies, so we expect to get 5 movies back.
     * At this point, we avoid checking the actual content of the list.
     */
    @Test
    void testGetAllMovies_DefaultLimit() { // Tests the getAllMovies method with a limit that should retrieve all seeded movies.
        try {
            // Call getAllMovies with a limit that is greater than or equal to the number of seeded movies.
            List<Movie> movies = movieDAO.getAllMovies(DEFAULT_TEST_LIMIT);
            assertNotNull(movies, "The list of movies should not be null.");
            assertEquals(5, movies.size(), "Should return 5 movies as per seeder data when limit is sufficient.");
        } catch (SQLException e) {
            fail("SQLException thrown: " + e.getMessage());
        }
    }

    @Test
    void testGetAllMovies_WithSpecificLimit() { // Tests the getAllMovies method with a specific limit smaller than the total.
        try {
            int specificLimit = 3;
            List<Movie> movies = movieDAO.getAllMovies(specificLimit);
            assertNotNull(movies, "The list of movies should not be null.");
            assertEquals(specificLimit, movies.size(), "Should return " + specificLimit + " movies when limit is " + specificLimit + ".");
        } catch (SQLException e) {
            fail("SQLException thrown: " + e.getMessage());
        }
    }

    @Test
    void testGetAllMovies_WithLimitZero() { // Tests the getAllMovies method with a limit of 0.
        try {
            int zeroLimit = 0;
            List<Movie> movies = movieDAO.getAllMovies(zeroLimit);
            assertNotNull(movies, "The list of movies should not be null.");
            assertEquals(0, movies.size(), "Should return 0 movies when limit is 0.");
        } catch (SQLException e) {
            fail("SQLException thrown: " + e.getMessage());
        }
    }

    /**
     * Tests the getMovieById method.
     * We expect to get the movie with the specified id.
     */
    @Test
    void testGetMovieById() {
        Movie movie;
        try {
            movie = movieDAO.getMovieById(1);
            assertNotNull(movie);
            assertEquals("The Shawshank Redemption", movie.getTitle());
            assertEquals(1994, movie.getYear());
        } catch (SQLException e) {
            fail("SQLException thrown");
            e.printStackTrace();
        }
    }

    /**
     * Tests the getMovieById method with an invalid id. Null should be returned.
     */
    @Test
    void testGetMovieById_InvalidId() {
        try {
            Movie movie = movieDAO.getMovieById(999); // Non-existent ID.
            assertNull(movie);
        } catch (SQLException e) {
            fail("SQLException thrown");
        }
    }

    @Test
    void testGetStarsByMovieId_MovieWithStars() {
        try {
            int movieIdWithStars = 1;
            List<Person> stars = movieDAO.getStarsByMovieId(movieIdWithStars);

            assertNotNull(stars);
            assertEquals(2, stars.size(), "Movie ID 1 should have 2 stars.");

            // Check details of the first star (Tim Robbins, ID 1).
            Person star1 = stars.stream().filter(p -> p.getId() == 1).findFirst().orElse(null);
            assertNotNull(star1, "Star with ID 1 (Tim Robbins) should be in the list.");
            assertEquals("Tim Robbins", star1.getName());
            assertEquals(1958, star1.getBirth());

            // Check the details of the second star (Morgan Freeman, ID 2).
            Person star2 = stars.stream().filter(p -> p.getId() == 2).findFirst().orElse(null);
            assertNotNull(star2, "Star with ID 2 (Morgan Freeman) should be in the list.");
            assertEquals("Morgan Freeman", star2.getName());
            assertEquals(1937, star2.getBirth());
        } catch (SQLException e) {
            fail("SQLException thrown.");
        }
    }

    @Test
    void testGetStarsByMovieId_MovieWithOneStar() {
        try {
            int movieIdWithOneStar = 5;
            List<Person> stars = movieDAO.getStarsByMovieId(movieIdWithOneStar);

            assertNotNull(stars, "List of stars should not be null.");
            assertEquals(1, stars.size(), "Movie ID 5 should have 1 star based on seeder data.");

            Person star = stars.get(0);
            assertEquals(5, star.getId(), "Star ID should be 5 (Henry Fonda).");
            assertEquals("Henry Fonda", star.getName());
            assertEquals(1905, star.getBirth());
        } catch (SQLException e) {
            fail("SQLException thrown.");
        }
    }

    @Test
    void testGetStarsByMovieId_MovieWithNoStarsOrNonExistentMovie() {
        try {
            int nonExistentMovieId = 999;
            List<Person> stars = movieDAO.getStarsByMovieId(nonExistentMovieId);

            assertNotNull(stars, "List of stars should not be null, even for a non-existent movie.");
            assertTrue(stars.isEmpty(), "List of stars should be empty for a non-existent movie ID.");
        } catch (SQLException e) {
            fail("SQLException thrown.");
        }
    }

    @Test
    void testGetMoviesByYearOrderedByRating_FoundAndOrdered() throws SQLException {
        List<MovieRating> result = movieDAO.getMoviesByYearOrderedByRating(1994, 1000, 5);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals("The Shawshank Redemption", result.get(0).getTitle());
        assertEquals(9.3, result.get(0).getRating(), 0.001);
        assertEquals(2200000, result.get(0).getVotes());
    }

    @Test
    void testGetMoviesByYearOrderedByRating_LimitWorks() throws SQLException {
        List<MovieRating> result = movieDAO.getMoviesByYearOrderedByRating(1972, 0, 1);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(2, result.get(0).getId()); // Should be The Godfather.
    }

    @Test
    void testGetMoviesByYearOrderedByRating_VotesFilterWorks() throws SQLException {
        List<MovieRating> result = movieDAO.getMoviesByYearOrderedByRating(1994, 2000000, 5);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getId()); // Shawshank should be there.

        List<MovieRating> noResult = movieDAO.getMoviesByYearOrderedByRating(1994, 2300000, 5);
        assertNotNull(noResult);
        assertTrue(noResult.isEmpty());
    }

    @Test
    void testGetMoviesByYearOrderedByRating_YearFilterWorks() throws SQLException {
        List<MovieRating> result1957 = movieDAO.getMoviesByYearOrderedByRating(1957, 0, 5);
        assertNotNull(result1957);
        assertEquals(1, result1957.size());
        assertEquals(5, result1957.get(0).getId()); // 12 Angry Men.

        List<MovieRating> result2008 = movieDAO.getMoviesByYearOrderedByRating(2008, 0, 5);
        assertNotNull(result2008);
        assertEquals(1, result2008.size());
        assertEquals(4, result2008.get(0).getId()); // The Dark Knight.
    }

    @Test
    void testGetMoviesByYearOrderedByRating_NoResultsForYear() throws SQLException {
        List<MovieRating> result = movieDAO.getMoviesByYearOrderedByRating(2000, 0, 5); // No movies from the year 2000 in seeder.
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetMoviesByYearOrderedByRating_OrderingCheck() throws SQLException {
        List<MovieRating> result = movieDAO.getMoviesByYearOrderedByRating(1994, 1000, 1);
        assertEquals(1, result.size());
    }

    @AfterEach
    void tearDown() {
        seeder.closeConnection();
    }
}
