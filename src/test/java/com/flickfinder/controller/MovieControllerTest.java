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

        when(ctx.status(any(HttpStatus.class))).thenReturn(ctx);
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
        List<Movie> testMovies = new ArrayList<>();
        testMovies.add(new Movie(1, "Movie One", 2000));

        when(ctx.queryParam("limit")).thenReturn(null);
        when(movieDAO.getAllMovies(DEFAULT_LIMIT)).thenReturn(testMovies);

        movieController.getAllMovies(ctx);

        verify(movieDAO, times(1)).getAllMovies(DEFAULT_LIMIT);
        verify(ctx, times(1)).json(testMovies);
        verify(ctx, times(1)).status(HttpStatus.OK);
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
        verify(ctx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetAllMovies_WithInvalidLimit_NotANumber() throws SQLException {
        List<Movie> testMovies = new ArrayList<>();
        when(ctx.queryParam("limit")).thenReturn("xyz");
        when(movieDAO.getAllMovies(DEFAULT_LIMIT)).thenReturn(testMovies);

        movieController.getAllMovies(ctx);

        verify(movieDAO, times(1)).getAllMovies(DEFAULT_LIMIT);
        verify(ctx, times(1)).json(testMovies);
        verify(ctx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetAllMovies_WithInvalidLimit_Zero() throws SQLException {
        List<Movie> testMovies = new ArrayList<>();
        when(ctx.queryParam("limit")).thenReturn("0");
        when(movieDAO.getAllMovies(DEFAULT_LIMIT)).thenReturn(testMovies);

        movieController.getAllMovies(ctx);

        verify(movieDAO, times(1)).getAllMovies(DEFAULT_LIMIT);
        verify(ctx, times(1)).json(testMovies);
        verify(ctx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetAllMovies_WithInvalidLimit_Negative() throws SQLException {
        List<Movie> testMovies = new ArrayList<>();
        when(ctx.queryParam("limit")).thenReturn("-5");
        when(movieDAO.getAllMovies(DEFAULT_LIMIT)).thenReturn(testMovies);

        movieController.getAllMovies(ctx);

        verify(movieDAO, times(1)).getAllMovies(DEFAULT_LIMIT);
        verify(ctx, times(1)).json(testMovies);
        verify(ctx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetAllMovies_SQLException() throws SQLException {
        when(ctx.queryParam("limit")).thenReturn(null);
        when(movieDAO.getAllMovies(DEFAULT_LIMIT)).thenThrow(new SQLException("DB error"));

        movieController.getAllMovies(ctx);

        verify(movieDAO, times(1)).getAllMovies(DEFAULT_LIMIT);
        verify(ctx, times(1)).status(HttpStatus.INTERNAL_SERVER_ERROR);
        verify(ctx, times(1)).result("Database error occurred while fetching movies.");
        verify(ctx, never()).json(any());
    }

    /**
     * Tests the getMovieById method.
     * We expect to get the movie with the specified id.
     */

    @Test
    void testGetMovieById_Found() throws SQLException {
        int movieId = 1;
        Movie testMovie = new Movie(movieId, "Test Movie", 2001);
        when(ctx.pathParam("id")).thenReturn(String.valueOf(movieId));
        when(movieDAO.getMovieById(movieId)).thenReturn(testMovie);

        movieController.getMovieById(ctx);

        verify(movieDAO).getMovieById(movieId);
        verify(ctx).json(testMovie);
        verify(ctx).status(HttpStatus.OK);
    }

    @Test
    void testGetMovieById_NotFound() throws SQLException {
        int movieId = 99; // Use an invalid ID.
        when(ctx.pathParam("id")).thenReturn(String.valueOf(movieId));
        when(movieDAO.getMovieById(movieId)).thenReturn(null);

        movieController.getMovieById(ctx);

        verify(movieDAO, times(1)).getMovieById(movieId);
        verify(ctx, times(1)).status(HttpStatus.NOT_FOUND);
        verify(ctx, times(1)).result("Movie with ID: " + movieId + " not found.");
        verify(ctx, never()).json(any());
    }

    @Test
    void testGetMovieById_InvalidIdFormat() throws SQLException {
        String invalidId = "xyz";
        when(ctx.pathParam("id")).thenReturn(invalidId);

        movieController.getMovieById(ctx);

        verify(movieDAO, never()).getMovieById(anyInt()); // Ensure the DAO method is not called.
        verify(ctx, times(1)).status(HttpStatus.BAD_REQUEST);
        verify(ctx, times(1)).result("Invalid movie ID format.");
        verify(ctx, never()).json(any());
    }

    @Test
    void testGetMovieById_SQLException() throws SQLException {
        int movieId = 1;
        when(ctx.pathParam("id")).thenReturn(String.valueOf(movieId));
        when(movieDAO.getMovieById(movieId)).thenThrow(new SQLException("DB error for getMovieById"));

        movieController.getMovieById(ctx);

        verify(movieDAO, times(1)).getMovieById(movieId);
        verify(ctx, times(1)).status(HttpStatus.INTERNAL_SERVER_ERROR);
        verify(ctx, times(1)).result("Database error occurred while fetching movie with ID: " + movieId + ".");
        verify(ctx, never()).json(any());
    }

    @Test
    void testGetPeopleByMovieId_StarsFound() throws SQLException { // Tests getPeopleByMovieId when stars are found for a movie.
        int movieId = 1;
        List<Person> testStars = new ArrayList<>();
        testStars.add(new Person(101, "Star One", 1980));
        when(ctx.pathParam("id")).thenReturn(String.valueOf(movieId));
        when(movieDAO.getStarsByMovieId(movieId)).thenReturn(testStars);

        movieController.getPeopleByMovieId(ctx);

        verify(movieDAO, times(1)).getStarsByMovieId(movieId);
        verify(ctx, times(1)).json(testStars);
        verify(ctx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetPeopleByMovieId_NoStars() throws SQLException { // Tests getPeopleByMovieId when a movie has no stars.
        int movieId = 2;
        List<Person> emptyList = Collections.emptyList();
        when(ctx.pathParam("id")).thenReturn(String.valueOf(movieId));
        when(movieDAO.getStarsByMovieId(movieId)).thenReturn(emptyList);

        movieController.getPeopleByMovieId(ctx);

        verify(movieDAO, times(1)).getStarsByMovieId(movieId);
        verify(ctx, times(1)).json(emptyList);
        verify(ctx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetPeopleByMovieId_SQLException() throws SQLException { // Tests getPeopleByMovieId when the DAO throws an SQLException.
        int movieId = 3;
        String expectedErrorMessage = "Database error occurred while fetching stars for movie ID: " + movieId + ".";
        when(ctx.pathParam("id")).thenReturn(String.valueOf(movieId));
        when(movieDAO.getStarsByMovieId(movieId)).thenThrow(new SQLException("Test DB Error."));

        movieController.getPeopleByMovieId(ctx);

        verify(movieDAO, times(1)).getStarsByMovieId(movieId);
        verify(ctx, times(1)).status(HttpStatus.INTERNAL_SERVER_ERROR);
        verify(ctx, times(1)).result(expectedErrorMessage);
        verify(ctx, never()).json(any());
    }

    @Test
    void testGetPeopleByMovieId_InvalidMovieIdFormat() throws SQLException { // Tests getPeopleByMovieId when the movie ID in the path is invalid.
        String invalidMovieId = "xyz";
        String expectedErrorMessage = "Invalid movie ID format for stars lookup.";
        when(ctx.pathParam("id")).thenReturn(invalidMovieId);

        movieController.getPeopleByMovieId(ctx);

        verify(ctx, times(1)).status(HttpStatus.BAD_REQUEST);
        verify(ctx, times(1)).result(expectedErrorMessage);
        verify(movieDAO, never()).getStarsByMovieId(anyInt());
        verify(ctx, never()).json(any());
    }
}
