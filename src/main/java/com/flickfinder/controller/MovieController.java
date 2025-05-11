package com.flickfinder.controller;

import java.sql.SQLException;
import java.util.List;

import io.javalin.http.Context;

import com.flickfinder.dao.MovieDAO;
import com.flickfinder.model.Movie;
import com.flickfinder.model.Person;
import com.flickfinder.model.MovieRating;
import io.javalin.http.HttpStatus;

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
    private final MovieDAO movieDAO;
    private static final int DEFAULT_LIMIT = 50;
    private static final int DEFAULT_VOTES_THRESHOLD = 1000;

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
    public void getAllMovies(Context ctx) { // Returns a list of all movies in the database, supporting a 'limit' parameter.
        int limit;
        String limitParam = ctx.queryParam("limit"); // Get the 'limit' parameter.

        if (limitParam != null) {
            try {
                int parsedLimit = Integer.parseInt(limitParam);
                if (parsedLimit > 0) {
                    limit = parsedLimit; // Use valid positive limit.
                } else {
                    limit = DEFAULT_LIMIT; // Non-positive limit, use default.
                }
            } catch (NumberFormatException e) {
                limit = DEFAULT_LIMIT; // Not a number, use the default.
            }
        } else {
            limit = DEFAULT_LIMIT; // No limit parameter, use default.
        }

        try {
            List<Movie> movies = movieDAO.getAllMovies(limit); // Call DAO with the determined limit.
            ctx.json(movies);
            ctx.status(HttpStatus.OK); // HTTP 200 - OK.
        } catch (SQLException e) {
            e.printStackTrace();
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Database error occurred while fetching movies."); // HTTP 500.
        }
    }

    /**
     * Returns the movie with the specified id.
     *
     * @param ctx the Javalin context
     */
    public void getMovieById(Context ctx) {
        try {
            String idParam = ctx.pathParam("id");
            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Invalid movie ID format."); // HTTP 400.
                return;
            }

            Movie movie = movieDAO.getMovieById(id);
            if (movie == null) {
                ctx.status(HttpStatus.NOT_FOUND).result("Movie with ID: " + id + " not found."); // HTTP 404.
            } else {
                ctx.json(movie);
                ctx.status(HttpStatus.OK); // HTTP 200.
            }
        } catch (SQLException e) {
            e.printStackTrace();
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Database error occurred while fetching movie with ID: " + ctx.pathParam("id") + "."); // HTTP 500.
        }
    }

    public void getPeopleByMovieId(Context ctx) { // Handles the HTTP GET request to retrieve all stars for a specific movie.
        try {
            String movieIdParam = ctx.pathParam("id");
            int movieId;
            try {
                movieId = Integer.parseInt(movieIdParam);
            } catch (NumberFormatException e) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Invalid movie ID format for stars lookup."); // HTTP 400.
                return;
            }

            List<Person> stars = movieDAO.getStarsByMovieId(movieId);

            ctx.json(stars);
            ctx.status(HttpStatus.OK); // HTTP 200 - OK.

        } catch (SQLException e) {
            e.printStackTrace();
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Database error occurred while fetching stars for movie ID: " + ctx.pathParam("id") + "."); // HTTP 500.
        }
    }

    public void getMoviesByRatingForYear(Context ctx) {
        int year;
        int limit;
        int votesThreshold; // The value that the actual vote count must be greater than.

        // To parse in the year.
        try {
            String yearParam = ctx.pathParam("year");
            year = Integer.parseInt(yearParam);
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Invalid year format. Year must be an integer.");
            return;
        }

        // To parse in the limit.
        String limitParam = ctx.queryParam("limit");
        if (limitParam != null) {
            try {
                int parsedLimit = Integer.parseInt(limitParam);
                if (parsedLimit > 0) {
                    limit = parsedLimit;
                } else {
                    ctx.status(HttpStatus.BAD_REQUEST).result("Limit parameter must be a positive integer.");
                    return;
                }
            } catch (NumberFormatException e) {
                limit = DEFAULT_LIMIT; // If not a number, use the default.
            }
        } else {
            limit = DEFAULT_LIMIT; // No limit parameter, use the default.
        }

        limit = DEFAULT_LIMIT; // Start with the default.
        if (limitParam != null) {
            try {
                int parsedLimit = Integer.parseInt(limitParam);
                if (parsedLimit > 0) {
                    limit = parsedLimit;
                }
            } catch (NumberFormatException e) {
                // If it is not a number, then the limit remains default.
            }
        }

        // To parse in the votes.
        String votesParam = ctx.queryParam("votes");
        votesThreshold = DEFAULT_VOTES_THRESHOLD; // Default threshold, movies need more than 1000 votes.
        if (votesParam != null) {
            try {
                int parsedVotes = Integer.parseInt(votesParam);
                if (parsedVotes >= 0) {
                    votesThreshold = parsedVotes;
                } else {
                    // If the vote parameter is negative, then it is invalid.
                }
            } catch (NumberFormatException e) {
                // If it is not a number, then the votesThreshold remains default.
            }
        }

        // Call the DAO Method.
        try {
            List<MovieRating> moviesWithRatings = movieDAO.getMoviesByYearOrderedByRating(year, votesThreshold, limit);

            if (moviesWithRatings == null) {
                // DAO returns an empty list if no records match.
                ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("An unexpected error occurred while retrieving movie ratings.");
            } else {
                ctx.json(moviesWithRatings);
                ctx.status(HttpStatus.OK);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Database error while fetching movies by rating for year " + year);
        }
    }
}
