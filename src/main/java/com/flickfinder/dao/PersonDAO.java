package com.flickfinder.dao;

import com.flickfinder.model.Person;
import com.flickfinder.model.Movie;
import com.flickfinder.util.Database;

import java.util.List;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;

public class PersonDAO {
    private final Connection connection; // Used to store the database connection.

    public PersonDAO() { // Constructs the PersonDAO object and gets the database connection.
        Database database = Database.getInstance();
        connection = database.getConnection();
    }

    public List<Person> getAllPeople() throws SQLException { // Gets a list of all the people in the database, limited to 50.
        List<Person> people = new ArrayList<>();
        String sqlQuery = "SELECT id, name, birth FROM people LIMIT 50";

        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sqlQuery);) {
            while (rs.next()) { // Iterates through the query results.
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int birth = rs.getInt("birth");

                Person person = new Person(id, name, birth); // Creates a new person object and adds it to the list.
                people.add(person);
            }
        } // The statement and rs are automatically closed here due to using a try-with-resources block.
        return people;
    }

    public Person getPersonById(int personId) throws SQLException { // Gets a specific person by their ID.
        String specificSQLQuery = "SELECT id, name, birth FROM people WHERE id = ?";
        Person person = null;

        try (PreparedStatement ps = connection.prepareStatement(specificSQLQuery);) {
            ps.setInt(1, personId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) { // Checks if a result has been returned.
                    // Retrieves the column data by column name.
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    int birth = rs.getInt("birth");

                    person = new Person(id, name, birth); // Creates a new person object.
                }
            }
        } // rs and ps are automatically closed due to using a try-with-resources block.
        return person;
    }

    public List<Movie> getMoviesByStarId(int personId) throws SQLException { // Retrieves a list of movies that a specific person acted in.
        List<Movie> movies = new ArrayList<>();

        // SQL query to select movies for a given person_id from the star table, joins movie table with star table.
        String sqlQuery = "SELECT m.id, m.title, m.year " + "FROM movies m " + "JOIN stars s ON m.id = s.movie_id " + "WHERE s.person_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sqlQuery)) {
            ps.setInt(1, personId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int movieId = rs.getInt("id");
                    String title = rs.getString("title");
                    int year = rs.getInt("year");

                    // Create a new Movie object and add it to the list.
                    movies.add(new Movie(movieId, title, year));
                }
            }
        } // PreparedStatement and ResultSet are automatically closed here.
        return movies;
    }
}
