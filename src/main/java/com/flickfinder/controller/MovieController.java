package com.flickfinder.controller;

import java.sql.SQLException;
import java.util.List;

import io.javalin.http.Context;

import com.flickfinder.dao.MovieDAO;
import com.flickfinder.model.Movie;
import com.flickfinder.model.Person;

/**
 * The controller for the movie endpoints.
 * <p>
 * The controller acts as an intermediary between the HTTP routes and the DAO.
 * <p>
 * As you can see each method in the controller class is responsible for
 * handling a specific HTTP request.
 * <p>
 * Methods a Javalin Context object as a parameter and uses it to send a
 * response back to the client.
 * We also handle business logic in the controller, such as validating input and
 * handling errors.
 * <p>
 * Notice that the methods don't return anything. Instead, they use the Javalin
 * Context object to send a response back to the client.
 */

public class MovieController {

    /**
     * The movie data access object.
     */

    private final MovieDAO movieDAO;

    /**
     * Constructs a MovieController object and initializes the movieDAO.
     */
    public MovieController(MovieDAO movieDAO) {
        this.movieDAO = movieDAO;
    }

    /**
     * Returns a list of all movies in the database.
     *
     * @param ctx the Javalin context
     */
    public void getAllMovies(Context ctx) {
        try {
            ctx.json(movieDAO.getAllMovies());
        } catch (SQLException e) {
            ctx.status(500);
            ctx.result("Database error");
            e.printStackTrace();
        }
    }

    /**
     * Returns the movie with the specified id.
     *
     * @param ctx the Javalin context
     */
    public void getMovieById(Context ctx) {

        int id = Integer.parseInt(ctx.pathParam("id"));
        try {
            Movie movie = movieDAO.getMovieById(id);
            if (movie == null) {
                ctx.status(404);
                ctx.result("Movie not found");
                return;
            }
            ctx.json(movieDAO.getMovieById(id));
        } catch (SQLException e) {
            ctx.status(500);
            ctx.result("Database error");
            e.printStackTrace();
        }
    }

    public void getPeopleByMovieId(Context ctx) {
        try {
            String movieIdParam = ctx.pathParam("id"); // "id" is the placeholder in /movies/{id}/stars.
            int movieId;

            try {
                movieId = Integer.parseInt(movieIdParam);
            } catch (NumberFormatException e) {
                ctx.status(400).result("Invalid movie ID format for stars lookup.");
                return;
            }

            List<Person> stars = movieDAO.getStarsByMovieId(movieId); // If no stars are found, it returns an empty list.

            ctx.json(stars);
            ctx.status(200);
        } catch (SQLException e) {
            e.printStackTrace();
            ctx.status(500).result("Database error occurred while fetching stars for movie ID: " + ctx.pathParam("id") + ".");
        }
    }
}
