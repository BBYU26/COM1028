package com.flickfinder.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.flickfinder.model.Movie;
import com.flickfinder.model.Person;
import com.flickfinder.util.Database;

/**
 * The Data Access Object for the Movie table.
 * <p>
 * This class is responsible for getting data from the Movies table in the
 * database.
 */
public class MovieDAO {

    /**
     * The connection to the database.
     */
    private final Connection connection;

    /**
     * Constructs an SQLiteMovieDAO object and gets the database connection.
     */
    public MovieDAO() {
        Database database = Database.getInstance();
        connection = database.getConnection();
    }

    /**
     * Returns a list of all movies in the database.
     *
     * @return a list of all movies in the database
     * @throws SQLException if a database error occurs
     */

    public List<Movie> getAllMovies() throws SQLException {
        List<Movie> movies = new ArrayList<>();
        Statement statement = connection.createStatement();

        // I've set the limit to 10 for development purposes - you should do the same.
        ResultSet rs = statement.executeQuery("select * from movies LIMIT 50");

        while (rs.next()) {
            movies.add(new Movie(rs.getInt("id"), rs.getString("title"), rs.getInt("year")));
        }

        return movies;
    }

    /**
     * Returns the movie with the specified id.
     *
     * @param id the id of the movie
     * @return the movie with the specified id
     * @throws SQLException if a database error occurs
     */
    public Movie getMovieById(int id) throws SQLException {
        String statement = "select * from movies where id = ?";
        PreparedStatement ps = connection.prepareStatement(statement);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return new Movie(rs.getInt("id"), rs.getString("title"), rs.getInt("year"));
        }

        return null; // Returns null if the id does not return a movie.
    }

    public List<Person> getStarsByMovieId(int movieId) throws SQLException {
        List<Person> stars = new ArrayList<>();

        // SQL query to select the stars for a given movie_id.
        String sqlQuery = "SELECT p.id, p.name, p.birth " + "FROM people p " + "JOIN stars s ON p.id = s.person_id " + "WHERE s.movie_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sqlQuery)) {
            ps.setInt(1, movieId); // Set the movieId parameter in the query.

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int personId = rs.getInt("id");
                    String name = rs.getString("name");
                    int birthYear = rs.getInt("birth");

                    // Create a new Person object and add it to the list.
                    stars.add(new Person(personId, name, birthYear));
                }
            }
        } // PreparedStatement and ResultSet are automatically closed here.

        return stars; // Return the list of stars (can be empty).
    }
}
