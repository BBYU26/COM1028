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
    public List<Movie> getAllMovies(int limit) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        // SQL query with a placeholder for the limit.
        String sqlQuery = "SELECT id, title, year FROM movies LIMIT ?";

        // Using try-with-resources for PreparedStatement and ResultSet.
        try (PreparedStatement ps = connection.prepareStatement(sqlQuery)) {
            ps.setInt(1, limit); // Set the limit parameter.

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    movies.add(new Movie(rs.getInt("id"), rs.getString("title"), rs.getInt("year")));
                }
            }
        } // PreparedStatement and ResultSet are automatically closed.
        return movies;
    }

    /**
     * Returns the movie with the specified id.
     *
     * @param id the id of the movie
     * @return the movie with the specified id
     * @throws SQLException if a database error occurs
     */
    public Movie getMovieById(int id) throws SQLException { // Updated for automatic resource management.
        String sqlQuery = "SELECT id, title, year FROM movies WHERE id = ?";
        Movie movie = null;

        try (PreparedStatement ps = connection.prepareStatement(sqlQuery)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    movie = new Movie(rs.getInt("id"), rs.getString("title"), rs.getInt("year"));
                }
            }
        }
        return movie;
    }

    public List<Person> getStarsByMovieId(int movieId) throws SQLException { // Gets a list of people who acted in a specific movie.
        List<Person> stars = new ArrayList<>();
        String sqlQuery = "SELECT p.id, p.name, p.birth " + "FROM people p " + "JOIN stars s ON p.id = s.person_id " + "WHERE s.movie_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sqlQuery)) {
            ps.setInt(1, movieId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stars.add(new Person(rs.getInt("id"), rs.getString("name"), rs.getInt("birth")));
                }
            }
        }
        return stars;
    }
}
