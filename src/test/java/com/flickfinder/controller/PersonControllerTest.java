package com.flickfinder.controller;

import static org.mockito.Mockito.*;

import com.flickfinder.dao.PersonDAO;
import com.flickfinder.model.Person;
import io.javalin.http.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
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
    }

    @Test
    void testGetAllPeople() throws SQLException {
        List<Person> peopleList = new ArrayList<>();
        peopleList.add(new Person(1, "Test One", 1958));
        peopleList.add(new Person(2, "Test Two", 1937));

        when(mockPersonDAO.getAllPeople()).thenReturn(peopleList);
        personController.getAllPeople(mockCtx); // Calls the controller method.

        verify(mockPersonDAO, times(1)).getAllPeople(); // Verifies that personDAO.getAllPeople() was called only once.
        verify(mockCtx, times(1).json(peopleList)); // Verifies that ctx.json() was called in the peopleList.
        verify(mockCtx, times(1).status(200)); // Verify that ctx.status(200) was called.
    }

    @Test
    void testGetAllPeople_SQLException() throws SQLException {
        when(mockPersonDAO.getAllPeople()).thenThrow(new SQLException("Database connection failed."));
        personController.getAllPeople(mockCtx); // Calls the controller method.

        verify(mockPersonDAO, times(1)).getAllPeople(); // Verify that personDAO.getAllPeople() was called.
        verify(mockCtx, times(1).status(500)); // Verify that ctx.status(500) was called.
        verify(mockCtx, times(1).result("Issue with retrieving people data.")); // Verify that ctx.result() was called with expected error message.
        verify(mockCtx, never()).json(any()); // Verify that ctx.json() was not called in case of a error.
    }

    @Test
    void testGetAllPeople_DAOReturnsNull() throws SQLException {
        when(mockPersonDAO.getAllPeople()).thenReturn(null);
        personController.getAllPeople(mockCtx); // Calls the controller method.

        verify(mockPersonDAO, times(1)).getAllPeople(); // Verify that personDAO.getAllPeople() was called.
        verify(mockCtx, times(1).status(500)); // Verify that ctx.status(500) was called.
        verify(mockCtx, times(1).result("Issue with retrieving people data.")); // Verify that ctx.result() was called.
        verify(mockCtx, never()).json(any()); // Verify that ctx.json() was not called.
    }

    @Test
    void testGetPersonById() throws SQLException {
        int personId = 1;
        Person person = new Person(personId, "Test Person", 1970);

        when(mockCtx.pathParam("id")).thenReturn(String.valueOf(personId));
        when(mockPersonDAO.getPersonById(personId)).thenReturn(person);
        when(mockCtx.json(any(Person.class))).thenReturn(mockCtx);

        personController.getPersonById(mockCtx);

        verify(mockCtx, times(1).getPersonById(personId));
        verify(mockCtx, times(1).json(dummyPerson));
        verify(mockCtx, times(1).status(200));
    }

    @Test
    void testGetPersonById_NotFoudn() throws SQLException {

    }
}
