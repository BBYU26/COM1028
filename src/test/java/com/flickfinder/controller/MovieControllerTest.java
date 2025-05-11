package com.flickfinder.controller;

import static org.mockito.Mockito.*;

import java.sql.SQLException;

import com.flickfinder.model.Person;
import com.flickfinder.dao.MovieDAO;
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

    /**
     * The context object, later we will mock it.
     */
    private Context ctx;

    /**
     * The movie data access object.
     */
    private MovieDAO movieDAO;

    /**
     * The movie controller.
     */

    private MovieController movieController;

    @BeforeEach
    void setUp() {
        // We create a mock of the MovieDAO class.
        movieDAO = mock(MovieDAO.class);
        // We create a mock of the Context class.
        ctx = mock(Context.class);

        // We create an instance of the MovieController class and pass the mock object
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
    void testGetAllMovies() {
        movieController.getAllMovies(ctx);
        try {
            verify(movieDAO).getAllMovies();
        } catch (SQLException e) {
            e.printStackTrace();
        }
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
