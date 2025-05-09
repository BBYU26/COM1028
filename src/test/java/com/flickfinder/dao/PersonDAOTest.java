package com.flickfinder.dao;

import com.flickfinder.model.Person;
import com.flickfinder.util.Database;

import java.util.List;

import com.flickfinder.util.Seeder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
    void testGetAllPeople() throws SQLException {
        List<Person> people = personDAO.getAllPeople();
        assertEquals(5, people.size());
    }

    @Test
    void testGetPersonById() throws SQLException {
        Person person1 = personDAO.getPersonById(1);
        assertEquals(1, person1.getId());
        assertEquals("Tim Robbins", person1.getName());
        assertEquals(1958, person1.getBirth());

        Person person2 = personDAO.getPersonById(2);
        assertEquals(2, person2.getId());
        assertEquals("Morgan Freeman", person2.getName());
        assertEquals(1937, person2.getBirth());
    }

    @Test
    void testGetPersonById_InvalidId() throws SQLException {
        Person person = personDAO.getPersonById(1000);
        assertEquals(null, person);
    }
}
