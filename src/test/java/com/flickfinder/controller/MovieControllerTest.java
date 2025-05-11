package com.flickfinder.controller;

import static org.mockito.Mockito.*;

import java.sql.SQLException;

import com.flickfinder.model.Movie;
import com.flickfinder.model.Person;
import com.flickfinder.dao.MovieDAO;
import io.javalin.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import io.javalin.http.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Test for the Movie Controller.
 */

class MovieControllerTest {
    private Context ctx;
    private MovieDAO movieDAO;
    private MovieController movieController;
    private static final int DEFAULT_LIMIT = 50;

    @BeforeEach
    void setUp() {
        movieDAO = mock(MovieDAO.class);
        ctx = mock(Context.class);

        // Create an instance of the MovieController class and pass the mock object.
        movieController = new MovieController(movieDAO);

        when(ctx.status(anyInt())).thenReturn(ctx);
        when(ctx.json(any())).thenReturn(ctx);
        when(ctx.result(anyString())).thenReturn(ctx);
    }

    /**
     * Tests the getAllMovies method.
     * We expect to get a list of all movies in the database.
     */
    @Test
    void testGetAllMovies_DefaultLimit() throws SQLException {
        List<Movie> dummyMovies = new ArrayList<>();
        dummyMovies.add(new Movie(1, "Movie One", 2000));

        when(ctx.queryParam("limit")).thenReturn(null); // Simulate no limit parameter.
        // Expect DAO to be called with the controller's default limit.
        when(movieDAO.getAllMovies(DEFAULT_LIMIT)).thenReturn(dummyMovies);

        movieController.getAllMovies(ctx);

        verify(movieDAO, times(1)).getAllMovies(DEFAULT_LIMIT);
        verify(ctx, times(1)).json(dummyMovies);
        verify(ctx, times(1)).status(HttpStatus.OK.getCode());
    }

    @Test
    void testGetAllMovies_WithValidLimit() throws SQLException {
        List<Movie> testMovies = new ArrayList<>();
        testMovies.add(new Movie(1, "Movie One", 2000));
        int specificLimit = 10;

        when(ctx.queryParam("limit")).thenReturn(String.valueOf(specificLimit));
        when(movieDAO.getAllMovies(specificLimit)).thenReturn(testMovies);

        movieController.getAllMovies(ctx);

        verify(movieDAO, times(1)).getAllMovies(specificLimit);
        verify(ctx, times(1)).json(testMovies);
        verify(ctx, times(1)).status(HttpStatus.OK.getCode());
    }

    @Test
    void testGetAllMovies_WithInvalidLimit_NotANumber() throws SQLException {
        List<Movie> testMovies = new ArrayList<>(); // DAO will be called with the default limit.

        when(ctx.queryParam("limit")).thenReturn("xyz"); // Invalid limit.
        when(movieDAO.getAllMovies(DEFAULT_LIMIT)).thenReturn(testMovies);

        movieController.getAllMovies(ctx);

        verify(movieDAO, times(1)).getAllMovies(DEFAULT_LIMIT);
        verify(ctx, times(1)).json(testMovies);
        verify(ctx, times(1)).status(HttpStatus.OK.getCode());
    }

    @Test
    void testGetAllMovies_WithInvalidLimit_Zero() throws SQLException {
        List<Movie> testMovies = new ArrayList<>(); // DAO will be called with the default limit.

        when(ctx.queryParam("limit")).thenReturn("0"); // Invalid limit (non-positive).
        when(movieDAO.getAllMovies(DEFAULT_LIMIT)).thenReturn(testMovies);

        movieController.getAllMovies(ctx);

        verify(movieDAO, times(1)).getAllMovies(DEFAULT_LIMIT);
        verify(ctx, times(1)).json(testMovies);
        verify(ctx, times(1)).status(HttpStatus.OK.getCode());
    }

    @Test
    void testGetAllMovies_SQLException() throws SQLException {
        when(ctx.queryParam("limit")).thenReturn(null); // Test with a default limit path.
        when(movieDAO.getAllMovies(DEFAULT_LIMIT)).thenThrow(new SQLException("DB error"));

        movieController.getAllMovies(ctx);

        verify(movieDAO, times(1)).getAllMovies(DEFAULT_LIMIT);
        verify(ctx, times(1)).status(HttpStatus.INTERNAL_SERVER_ERROR.getCode());
        verify(ctx, times(1)).result("Database error occurred while fetching movies.");
        verify(ctx, never()).json(any());
    }

    /**
     * Test that the controller returns a 500 status code when a database error
     * occurs
     *
     * @throws SQLException
     */
    @Test
    void testThrows500ExceptionWhenGetAllDatabaseError() throws SQLException {
        when(movieDAO.getAllMovies()).thenThrow(new SQLException());
        movieController.getAllMovies(ctx);
        verify(ctx).status(500);
    }

    /**
     * Tests the getMovieById method.
     * We expect to get the movie with the specified id.
     */

    @Test
    void testGetMovieById() {
        when(ctx.pathParam("id")).thenReturn("1");
        movieController.getMovieById(ctx);
        try {
            verify(movieDAO).getMovieById(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Test a 500 status code is returned when a database error occurs.
     *
     * @throws SQLException
     */

    @Test
    void testThrows500ExceptionWhenGetByIdDatabaseError() throws SQLException {
        when(ctx.pathParam("id")).thenReturn("1");
        when(movieDAO.getMovieById(1)).thenThrow(new SQLException());
        movieController.getMovieById(ctx);
        verify(ctx).status(500);
    }

    /**
     * Test that the controller returns a 404 status code when a movie is not found
     * or
     * database error.
     *
     * @throws SQLException
     */
    @Test
    void testThrows404ExceptionWhenNoMovieFound() throws SQLException {
        when(ctx.pathParam("id")).thenReturn("1");
        when(movieDAO.getMovieById(1)).thenReturn(null);
        movieController.getMovieById(ctx);
        verify(ctx).status(404);
    }

    @Test
    void testGetPeopleByMovieId() throws SQLException { // Tests getPeopleByMovieId when stars are found for a movie.
        int movieId = 1;
        List<Person> testStars = new ArrayList<>();
        testStars.add(new Person(101, "Star One", 1980));
        testStars.add(new Person(102, "Star Two", 1990));

        when(ctx.pathParam("id")).thenReturn(String.valueOf(movieId));
        when(movieDAO.getStarsByMovieId(movieId)).thenReturn(testStars);

        movieController.getPeopleByMovieId(ctx);

        verify(movieDAO, times(1)).getStarsByMovieId(movieId);
        verify(ctx, times(1)).json(testStars);
        verify(ctx, times(1)).status(200);
    }

    @Test
    void testGetPeopleByMovieId_NoStars() throws SQLException { // Tests getPeopleByMovieId when a movie has no stars.
        int movieId = 2;
        List<Person> emptyList = Collections.emptyList(); // An empty list should be returned.

        when(ctx.pathParam("id")).thenReturn(String.valueOf(movieId));
        when(movieDAO.getStarsByMovieId(movieId)).thenReturn(emptyList);

        movieController.getPeopleByMovieId(ctx);

        verify(movieDAO, times(1)).getStarsByMovieId(movieId);
        verify(ctx, times(1)).json(emptyList);
        verify(ctx, times(1)).status(200);
    }

    @Test
    void testGetPeopleByMovieId_SQLException() throws SQLException { // Tests getPeopleByMovieId when the DAO throws an SQLException.
        int movieId = 3;
        String expectedErrorMessage = "Database error occurred while fetching stars for movie ID: " + movieId + ".";

        when(ctx.pathParam("id")).thenReturn(String.valueOf(movieId));
        when(movieDAO.getStarsByMovieId(movieId)).thenThrow(new SQLException("Test DB Error."));

        movieController.getPeopleByMovieId(ctx);

        verify(movieDAO, times(1)).getStarsByMovieId(movieId);
        verify(ctx, times(1)).status(500);
        verify(ctx, times(1)).result(expectedErrorMessage);
        verify(ctx, never()).json(any());
    }

    @Test
    void testGetPeopleByMovieId_InvalidMovieIdFormat() throws SQLException { // Tests getPeopleByMovieId when the movie ID in the path is invalid.
        String invalidMovieId = "abc";
        String expectedErrorMessage = "Invalid movie ID format for stars lookup.";

        when(ctx.pathParam("id")).thenReturn(invalidMovieId);

        movieController.getPeopleByMovieId(ctx);

        verify(ctx, times(1)).status(400);
        verify(ctx, times(1)).result(expectedErrorMessage);
        verify(movieDAO, never()).getStarsByMovieId(anyInt());
        verify(ctx, never()).json(any());
    }
}
