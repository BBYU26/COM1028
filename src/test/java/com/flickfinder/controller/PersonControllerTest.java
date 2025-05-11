package com.flickfinder.controller;

import static org.mockito.Mockito.*;

import com.flickfinder.dao.PersonDAO;
import com.flickfinder.model.Movie;
import com.flickfinder.model.Person;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.sql.SQLException;


class PersonControllerTest {
    private PersonDAO mockPersonDAO;
    private Context mockCtx;
    private PersonController personController;
    private static final int DEFAULT_LIMIT = 50;

    @BeforeEach
    void setUp() {
        mockPersonDAO = mock(PersonDAO.class); // Creates a mock object of PersonDAO.
        mockCtx = mock(Context.class); // Creates a mock object of Context.

        personController = new PersonController(mockPersonDAO); // Starts a new controller with the mock DAO.

        when(mockCtx.status(any(HttpStatus.class))).thenReturn(mockCtx);
        when(mockCtx.status(anyInt())).thenReturn(mockCtx);
        when(mockCtx.json(any())).thenReturn(mockCtx);
        when(mockCtx.result(anyString())).thenReturn(mockCtx);
    }

    @Test
    void testGetAllPeople_DefaultLimit() throws SQLException {
        List<Person> peopleList = new ArrayList<>(); // Create a new list to store Person objects.
        peopleList.add(new Person(1, "Test One", 1958));
        when(mockCtx.queryParam("limit")).thenReturn(null); // Simulate that no 'limit' parameter is provided.
        when(mockPersonDAO.getAllPeople(DEFAULT_LIMIT)).thenReturn(peopleList);

        personController.getAllPeople(mockCtx); // Call the controller method being tested.

        // Verify that personDAO.getAllPeople() was called exactly once with the DEFAULT_LIMIT.
        verify(mockPersonDAO, times(1)).getAllPeople(DEFAULT_LIMIT);
        // Verify that ctx.json() was called exactly once with the test peopleList.
        verify(mockCtx, times(1)).json(peopleList);
        // Verify that ctx.status() was called exactly once with HTTP 200 OK.
        verify(mockCtx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetAllPeople_WithValidLimit() throws SQLException {
        List<Person> peopleList = new ArrayList<>();
        peopleList.add(new Person(1, "Test One", 1958));
        int specificLimit = 10;
        when(mockCtx.queryParam("limit")).thenReturn(String.valueOf(specificLimit));
        when(mockPersonDAO.getAllPeople(specificLimit)).thenReturn(peopleList);

        personController.getAllPeople(mockCtx);

        verify(mockPersonDAO, times(1)).getAllPeople(specificLimit);
        verify(mockCtx, times(1)).json(peopleList);
        verify(mockCtx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetAllPeople_WithInvalidLimit_NotANumber() throws SQLException {
        List<Person> peopleList = new ArrayList<>(); // DAO will be called with the default limit.
        when(mockCtx.queryParam("limit")).thenReturn("xyz");
        when(mockPersonDAO.getAllPeople(DEFAULT_LIMIT)).thenReturn(peopleList);

        personController.getAllPeople(mockCtx);

        verify(mockPersonDAO, times(1)).getAllPeople(DEFAULT_LIMIT);
        verify(mockCtx, times(1)).json(peopleList);
        verify(mockCtx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetAllPeople_WithInvalidLimit_Zero() throws SQLException {
        List<Person> peopleList = new ArrayList<>(); // DAO will be called with the default limit.
        when(mockCtx.queryParam("limit")).thenReturn("0");
        when(mockPersonDAO.getAllPeople(DEFAULT_LIMIT)).thenReturn(peopleList);

        personController.getAllPeople(mockCtx);

        verify(mockPersonDAO, times(1)).getAllPeople(DEFAULT_LIMIT);
        verify(mockCtx, times(1)).json(peopleList);
        verify(mockCtx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetAllPeople_WithInvalidLimit_Negative() throws SQLException {
        List<Person> peopleList = new ArrayList<>(); // DAO will be called with the default limit.
        when(mockCtx.queryParam("limit")).thenReturn("-5"); // Negative limit.
        when(mockPersonDAO.getAllPeople(DEFAULT_LIMIT)).thenReturn(peopleList);

        personController.getAllPeople(mockCtx);

        verify(mockPersonDAO, times(1)).getAllPeople(DEFAULT_LIMIT);
        verify(mockCtx, times(1)).json(peopleList);
        verify(mockCtx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetAllPeople_SQLException() throws SQLException {
        when(mockCtx.queryParam("limit")).thenReturn(null); // Test with a default limit path.
        when(mockPersonDAO.getAllPeople(DEFAULT_LIMIT)).thenThrow(new SQLException("Database connection failed."));

        personController.getAllPeople(mockCtx);

        verify(mockPersonDAO, times(1)).getAllPeople(DEFAULT_LIMIT);
        verify(mockCtx, times(1)).status(HttpStatus.INTERNAL_SERVER_ERROR);
        verify(mockCtx, times(1)).result("Database error while fetching people.");
        verify(mockCtx, never()).json(any());
    }

    @Test
    void testGetAllPeople_DAOReturnsNull() throws SQLException {
        when(mockCtx.queryParam("limit")).thenReturn(null); // Test with a default limit path.
        when(mockPersonDAO.getAllPeople(DEFAULT_LIMIT)).thenReturn(null);

        personController.getAllPeople(mockCtx);

        verify(mockPersonDAO, times(1)).getAllPeople(DEFAULT_LIMIT);
        verify(mockCtx, times(1)).status(HttpStatus.INTERNAL_SERVER_ERROR);
        verify(mockCtx, times(1)).result("Issue with retrieving people data.");
        verify(mockCtx, never()).json(any());
    }

    @Test
    void testGetPersonById_Found() throws SQLException {
        int personId = 1;
        Person testPerson = new Person(personId, "Test Person", 1970);

        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getPersonById(personId)).thenReturn(testPerson);

        personController.getPersonById(mockCtx);

        verify(mockPersonDAO, times(1)).getPersonById(personId);
        verify(mockCtx, times(1)).json(testPerson);
        verify(mockCtx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetPersonById_NotFound() throws SQLException {
        int personId = 99;
        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getPersonById(personId)).thenReturn(null);

        personController.getPersonById(mockCtx);

        verify(mockPersonDAO, times(1)).getPersonById(personId);
        verify(mockCtx, times(1)).status(HttpStatus.NOT_FOUND);
        verify(mockCtx, times(1)).result("Person with id " + personId + " not found.");
        verify(mockCtx, never()).json(any());
    }

    @Test
    void testGetPersonById_SQLException() throws SQLException {
        int personId = 1;
        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getPersonById(personId)).thenThrow(new SQLException("Database connection failed."));

        personController.getPersonById(mockCtx);

        verify(mockPersonDAO, times(1)).getPersonById(personId);
        verify(mockCtx, times(1)).status(HttpStatus.INTERNAL_SERVER_ERROR);
        verify(mockCtx, times(1)).result("Database error while fetching person with id " + String.valueOf(personId));
        verify(mockCtx, never()).json(any());
    }

    @Test
    void testGetPersonById_InvalidIdFormat() throws SQLException {
        String invalidIdParameter = "xyz";
        when(mockCtx.pathParam("id")).thenReturn(invalidIdParameter);

        personController.getPersonById(mockCtx);

        verify(mockCtx, times(1)).status(HttpStatus.BAD_REQUEST);
        verify(mockCtx, times(1)).result("Invalid person ID format.");
        verify(mockPersonDAO, never()).getPersonById(anyInt());
        verify(mockCtx, never()).json(any());
    }

    @Test
    void testGetMoviesStarringPerson_MoviesFound() throws SQLException {
        int personId = 1;
        List<Movie> testMovies = new ArrayList<>();
        testMovies.add(new Movie(10, "Movie One", 2020));
        testMovies.add(new Movie(11, "Movie Two", 2021));

        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getMoviesByStarId(personId)).thenReturn(testMovies);

        personController.getMoviesStarringPerson(mockCtx);

        verify(mockPersonDAO, times(1)).getMoviesByStarId(personId);
        verify(mockCtx, times(1)).json(testMovies);
        verify(mockCtx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetMoviesStarringPerson_NoMoviesFound() throws SQLException {
        int personId = 2;
        List<Movie> emptyMovieList = Collections.emptyList();

        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getMoviesByStarId(personId)).thenReturn(emptyMovieList);

        personController.getMoviesStarringPerson(mockCtx);

        verify(mockPersonDAO, times(1)).getMoviesByStarId(personId);
        verify(mockCtx, times(1)).json(emptyMovieList);
        verify(mockCtx, times(1)).status(HttpStatus.OK);
    }

    @Test
    void testGetMoviesStarringPerson_SQLException() throws SQLException {
        int personId = 3;
        String expectedErrorMessage = "Database error occurred while fetching movies for person ID: " + personId + ".";

        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getMoviesByStarId(personId)).thenThrow(new SQLException("Test DB Error for movies by star"));

        personController.getMoviesStarringPerson(mockCtx);

        verify(mockPersonDAO, times(1)).getMoviesByStarId(personId);
        verify(mockCtx, times(1)).status(HttpStatus.INTERNAL_SERVER_ERROR);
        verify(mockCtx, times(1)).result(expectedErrorMessage);
        verify(mockCtx, never()).json(any());
    }

    @Test
    void testGetMoviesStarringPerson_InvalidPersonIdFormat() throws SQLException {
        String invalidPersonId = "xyz";
        String expectedErrorMessage = "Invalid person ID format for movie lookup.";

        when(mockCtx.pathParam("id")).thenReturn(invalidPersonId);

        personController.getMoviesStarringPerson(mockCtx);

        verify(mockCtx, times(1)).status(HttpStatus.BAD_REQUEST);
        verify(mockCtx, times(1)).result(expectedErrorMessage);
        verify(mockPersonDAO, never()).getMoviesByStarId(anyInt());
        verify(mockCtx, never()).json(any());
    }
}
