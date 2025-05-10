package com.flickfinder.dao;

import com.flickfinder.model.Person;
import com.flickfinder.util.Database;

import java.util.List;

import com.flickfinder.util.Seeder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class PersonDAOTest {
    private PersonDAO personDAO;
    Seeder seeder;

    @BeforeEach
    void setUp() {
        String url = "jdbc:sqlite::memory:";
        seeder = new Seeder(url);
        Database.getInstance(seeder.getConnection());
        personDAO = new PersonDAO();
    }

    @AfterEach
    void tearDown() {
        seeder.closeConnection();
    }

    @Test
    void testGetAllPeople() throws SQLException { // Tests the getAllPeople method.
        List<Person> people = personDAO.getAllPeople();
        assertNotNull(people, "People list should not be null.");
        assertEquals(5, people.size(), "There should be 5 people in the list.");
    }

    @Test
    void testGetPersonById() throws SQLException { // Tests the getPersonById for existing people method.
        Person person1 = personDAO.getPersonById(1);
        assertNotNull(person1, "Person 1 exists and should not be null.");
        assertEquals(1, person1.getId(), "Person 1 should have the id, 1.");
        assertEquals("Tim Robbins", person1.getName(), "Person 1 should have the name, Tim Robbins.");
        assertEquals(1958, person1.getBirth(), "Person 1 should have the birth year, 1958.");

        Person person2 = personDAO.getPersonById(2);
        assertNotNull(person2, "Person 2 exists and should not be null.");
        assertEquals(2, person2.getId(), "Person 2 should have the id, 2.");
        assertEquals("Morgan Freeman", person2.getName(), "Person 2 should have the name, Morgan Freeman.");
        assertEquals(1937, person2.getBirth(), "Person 2 should have the birth year, 1937.");
    }

    @Test
    void testGetPersonById_InvalidId() throws SQLException {
        Person person = personDAO.getPersonById(1000); // Checks for a personId which does not exist.
        assertNull(person, "Person with Id 1000 should be null.");
    }
}
