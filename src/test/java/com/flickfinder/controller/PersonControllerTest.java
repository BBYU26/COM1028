package com.flickfinder.controller;

import static org.mockito.Mockito.*;

import com.flickfinder.dao.PersonDAO;
import com.flickfinder.model.Movie;
import com.flickfinder.model.Person;
import io.javalin.http.Context;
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

    @BeforeEach
    void setUp() {
        mockPersonDAO = mock(PersonDAO.class); // Creates a mock object of PersonDAO.
        mockCtx = mock(Context.class); // Creates a mock object of Context.

        personController = new PersonController(mockPersonDAO); // Starts a new controller with the mock DAO.

        when(mockCtx.status(anyInt())).thenReturn(mockCtx);
        when(mockCtx.json(any())).thenReturn(mockCtx);
        when(mockCtx.result(anyString())).thenReturn(mockCtx);
    }

    @Test
    void testGetAllPeople() throws SQLException {
        List<Person> peopleList = new ArrayList<>();
        peopleList.add(new Person(1, "Test One", 1958));
        peopleList.add(new Person(2, "Test Two", 1937));

        when(mockPersonDAO.getAllPeople()).thenReturn(peopleList);
        personController.getAllPeople(mockCtx); // Calls the controller method.

        verify(mockPersonDAO, times(1)).getAllPeople(); // Verifies that personDAO.getAllPeople() was called only once.
        verify(mockCtx, times(1)).json(peopleList); // Verifies that ctx.json() was called in the peopleList.
        verify(mockCtx, times(1)).status(200); // Verify that ctx.status(200) was called.
    }

    @Test
    void testGetAllPeople_SQLException() throws SQLException {
        when(mockPersonDAO.getAllPeople()).thenThrow(new SQLException("Database connection failed."));
        when(mockCtx.status(500)).thenReturn(mockCtx);
        when(mockCtx.result(anyString())).thenReturn(mockCtx);
        personController.getAllPeople(mockCtx); // Calls the controller method.

        verify(mockPersonDAO, times(1)).getAllPeople(); // Verify that personDAO.getAllPeople() was called.
        verify(mockCtx, times(1)).status(500); // Verify that ctx.status(500) was called.
        verify(mockCtx, times(1)).result("Database error while fetching people."); // Verify that ctx.result() was called with expected error message.
        verify(mockCtx, never()).json(any()); // Verify that ctx.json() was not called in case of an error.
    }

    @Test
    void testGetAllPeople_DAOReturnsNull() throws SQLException {
        when(mockPersonDAO.getAllPeople()).thenReturn(null);
        when(mockCtx.status(500)).thenReturn(mockCtx);
        personController.getAllPeople(mockCtx); // Calls the controller method.

        verify(mockPersonDAO, times(1)).getAllPeople(); // Verify that personDAO.getAllPeople() was called.
        verify(mockCtx, times(1)).status(500); // Verify that ctx.status(500) was called.
        verify(mockCtx, times(1)).result("Issue with retrieving people data."); // Verify that ctx.result() was called.
        verify(mockCtx, never()).json(any()); // Verify that ctx.json() was not called.
    }

    @Test
    void testGetPersonById() throws SQLException {
        int personId = 1;
        Person testPerson = new Person(personId, "Test Person", 1970);

        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getPersonById(personId)).thenReturn(testPerson);
        when(mockCtx.json(any(Person.class))).thenReturn(mockCtx);

        personController.getPersonById(mockCtx);

        verify(mockPersonDAO, times(1)).getPersonById(personId);
        verify(mockCtx, times(1)).json(testPerson);
        verify(mockCtx, times(1)).status(200);
    }

    @Test
    void testGetPersonById_NotFound() throws SQLException {
        int personId = 99; // An id which does not exist.
        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getPersonById(personId)).thenReturn(null);
        when(mockCtx.status(404)).thenReturn(mockCtx);
        when(mockCtx.result(anyString())).thenReturn(mockCtx);

        personController.getPersonById(mockCtx);

        verify(mockPersonDAO, times(1)).getPersonById(personId);
        verify(mockCtx, times(1)).status(404);
        verify(mockCtx, times(1)).result("Person with id " + personId + " not found.");
        verify(mockCtx, never()).json(any());
    }

    @Test
    void testGetPersonById_SQLException() throws SQLException {
        int personId = 1;
        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getPersonById(personId)).thenThrow(new SQLException("Database connection failed."));
        when(mockCtx.result(anyString())).thenReturn(mockCtx);
        when(mockCtx.status(500)).thenReturn(mockCtx);

        personController.getPersonById(mockCtx);

        verify(mockPersonDAO, times(1)).getPersonById(personId);
        verify(mockCtx, times(1)).status(500);
        verify(mockCtx, times(1)).result("Database error while fetching person with id " + personId);
        verify(mockCtx, never()).json(any());
    }

    @Test
    void testGetPersonById_InvalidIdFormat() throws SQLException {
        String invalidIdParameter = "abc";
        when(mockCtx.pathParam("id")).thenReturn(invalidIdParameter);
        when(mockCtx.result(anyString())).thenReturn(mockCtx);
        when(mockCtx.status(400)).thenReturn(mockCtx);

        personController.getPersonById(mockCtx);

        verify(mockCtx, times(1)).status(400);
        verify(mockCtx, times(1)).result("Invalid person ID format.");
        verify(mockPersonDAO, never()).getPersonById(anyInt());
        verify(mockCtx, never()).json(any());
    }

    @Test
    void testGetMoviesStarringPerson() throws SQLException { // Tests getMoviesStarringPerson when movies are found for a person.
        int personId = 1;
        List<Movie> testMovies = new ArrayList<>();
        testMovies.add(new Movie(10, "Test One", 2020));
        testMovies.add(new Movie(11, "Test Two", 2021));

        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getMoviesByStarId(personId)).thenReturn(testMovies);

        personController.getMoviesStarringPerson(mockCtx);

        verify(mockPersonDAO, times(1)).getMoviesByStarId(personId);
        verify(mockCtx, times(1)).json(testMovies);
        verify(mockCtx, times(1)).status(200);
    }

    @Test
    void testGetMoviesStarringPerson_NoMoviesFound() throws SQLException { // Tests getMoviesStarringPerson when a person has starred in no movies, an empty list is returned.
        int personId = 2;
        List<Movie> emptyMovieList = Collections.emptyList();

        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getMoviesByStarId(personId)).thenReturn(emptyMovieList);

        personController.getMoviesStarringPerson(mockCtx);

        verify(mockPersonDAO, times(1)).getMoviesByStarId(personId);
        verify(mockCtx, times(1)).json(emptyMovieList);
        verify(mockCtx, times(1)).status(200);
    }

    @Test
    void testGetMoviesStarringPerson_SQLException() throws SQLException { // Tests getMoviesStarringPerson when the DAO throws an SQLException.
        int personId = 3;
        // This message should match the PersonController's getMoviesStarringPerson SQLException message.
        String expectedErrorMessage = "Database error occurred while fetching movies for person ID: " + personId + ".";

        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getMoviesByStarId(personId)).thenThrow(new SQLException("Test DB Error for movies by star"));

        personController.getMoviesStarringPerson(mockCtx);

        verify(mockPersonDAO, times(1)).getMoviesByStarId(personId);
        verify(mockCtx, times(1)).status(500);
        verify(mockCtx, times(1)).result(expectedErrorMessage);
        verify(mockCtx, never()).json(any());
    }

    @Test
    void testGetMoviesStarringPerson_InvalidPersonIdFormat() throws SQLException { // Tests getMoviesStarringPerson when the person ID in the path is invalid.
        String invalidPersonId = "xyz";
        // This message should match the PersonController's getMoviesStarringPerson NumberFormatException message.
        String expectedErrorMessage = "Invalid person ID format for movie lookup.";

        when(mockCtx.pathParam("id")).thenReturn(invalidPersonId);

        personController.getMoviesStarringPerson(mockCtx);

        verify(mockCtx, times(1)).status(400);
        verify(mockCtx, times(1)).result(expectedErrorMessage);
        verify(mockPersonDAO, never()).getMoviesByStarId(anyInt());
        verify(mockCtx, never()).json(any());
    }
}
