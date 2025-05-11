package com.flickfinder.controller;

import com.flickfinder.dao.PersonDAO;
import com.flickfinder.model.Person;
import com.flickfinder.model.Movie;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import java.sql.SQLException;
import java.util.List;

public class PersonController {
    /*    200 - OK: The request succeeded.
     *    400 - Bad Request: The server cannot or will not process due to client error.
     *    404 - Not Found: Server cannot reach the requested resource.
     *    500 - Internal Server Error: Server has a error which it does not know how to handle.
     */

    private final PersonDAO personDAO;
    private static final int DEFAULT_LIMIT = 50;

    public PersonController(PersonDAO personDAO) { // Constructs a PersonController object and initializes the personDAO.
        this.personDAO = personDAO;
    }

    public void getAllPeople(Context ctx) { // Handles the HTTP GET request to retrieve all people, supporting a 'limit' query parameter.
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
                limit = DEFAULT_LIMIT; // Not a number, use default.
            }
        } else {
            limit = DEFAULT_LIMIT; // No limit parameter, use default.
        }

        try {
            List<Person> people = personDAO.getAllPeople(limit); // Call DAO with the determined limit.

            if (people == null) {
                ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Issue with retrieving people data.");
                return;
            }
            ctx.json(people);
            ctx.status(HttpStatus.OK);
        } catch (SQLException e) {
            e.printStackTrace();
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Database error while fetching people.");
        }
    }

    public void getPersonById(Context ctx) {
        try {
            String idParam = ctx.pathParam("id");
            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Invalid person ID format.");
                return;
            }

            Person person = personDAO.getPersonById(id);

            if (person == null) {
                ctx.status(HttpStatus.NOT_FOUND).result("Person with id " + id + " not found.");
            } else {
                ctx.json(person);
                ctx.status(HttpStatus.OK);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Database error while fetching person with id " + ctx.pathParam("id"));
        }
    }

    public void getMoviesStarringPerson(Context ctx) { // Handles the HTTP GET request to retrieve all movies a specific person has starred in.
        try {
            String personIdParam = ctx.pathParam("id");
            int personId;
            try {
                personId = Integer.parseInt(personIdParam);
            } catch (NumberFormatException e) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Invalid person ID format for movie lookup.");
                return;
            }

            List<Movie> movies = personDAO.getMoviesByStarId(personId);

            ctx.json(movies);
            ctx.status(HttpStatus.OK);
        } catch (SQLException e) {
            e.printStackTrace();
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Database error occurred while fetching movies for person ID: " + ctx.pathParam("id") + ".");
        }
    }
}
