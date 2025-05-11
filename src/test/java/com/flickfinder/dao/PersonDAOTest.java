package com.flickfinder.dao;

import com.flickfinder.model.Movie;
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

    @Test
    void testGetMoviesByStarId_MultipleMovies() { // Tests getMoviesByStarId for a person who starred in multiple movies.
        try {
            int personIdWithMultipleMovies = 4;
            List<Movie> movies = personDAO.getMoviesByStarId(personIdWithMultipleMovies);

            assertNotNull(movies, "List of movies should not be null.");
            assertEquals(2, movies.size(), "Person ID 4 should have starred in 2 movies.");

            // Verify details of the movies.
            boolean foundMovie2 = movies.stream().anyMatch(m -> m.getId() == 2 && m.getTitle().equals("The Godfather") && m.getYear() == 1972);
            boolean foundMovie3 = movies.stream().anyMatch(m -> m.getId() == 3 && m.getTitle().equals("The Godfather: Part II") && m.getYear() == 1974);

            assertTrue(foundMovie2, "Movie ID 2 (The Godfather) should be in the list for Al Pacino.");
            assertTrue(foundMovie3, "Movie ID 3 (The Godfather: Part II) should be in the list for Al Pacino.");
        } catch (SQLException e) {
            fail("SQLException was thrown during testGetMoviesByStarId_MultipleMovies: " + e.getMessage());
        }
    }

    @Test
    void testGetMoviesByStarId_OneMovie() { // Tests getMoviesByStarId for a person who starred in one movie.
        try {
            int personIdWithOneMovie = 1;
            List<Movie> movies = personDAO.getMoviesByStarId(personIdWithOneMovie);

            assertNotNull(movies, "List of movies should not be null.");
            assertEquals(1, movies.size(), "Person ID 1 should have starred in 1 movie.");

            Movie movie = movies.get(0);
            assertEquals(1, movie.getId(), "Movie ID should be 1.");
            assertEquals("The Shawshank Redemption", movie.getTitle());
            assertEquals(1994, movie.getYear());
        } catch (SQLException e) {
            fail("SQLException was thrown during testGetMoviesByStarId_OneMovie: " + e.getMessage());
        }
    }

    @Test
    void testGetMoviesByStarId_PersonWithNoMoviesAsStar() { // Tests getMoviesByStarId for a person who has not starred in any movies.
        try {
            int personIdNotAStar = 3;
            List<Movie> movies = personDAO.getMoviesByStarId(personIdNotAStar);

            assertNotNull(movies, "List of movies should not be null, even if empty.");
            assertTrue(movies.isEmpty(), "List of movies should be empty for a person not listed as a star in any movie.");
        } catch (SQLException e) {
            fail("SQLException was thrown during testGetMoviesByStarId_PersonWithNoMoviesAsStar: " + e.getMessage());
        }
    }

    @Test
    void testGetMoviesByStarId_NonExistentPerson() { // Tests getMoviesByStarId for a non-existent person ID.
        try {
            int nonExistentPersonId = 999;
            List<Movie> movies = personDAO.getMoviesByStarId(nonExistentPersonId);

            assertNotNull(movies, "List of movies should not be null, even for a non-existent person.");
            assertTrue(movies.isEmpty(), "List of movies should be empty for a non-existent person ID.");
        } catch (SQLException e) {
            fail("SQLException was thrown during testGetMoviesByStarId_NonExistentPerson: " + e.getMessage());
        }
    }
}
