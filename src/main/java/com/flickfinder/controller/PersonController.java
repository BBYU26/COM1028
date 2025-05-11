package com.flickfinder.controller;

import com.flickfinder.dao.PersonDAO;
import com.flickfinder.model.Person;
import com.flickfinder.model.Movie;
import io.javalin.http.Context;

import java.sql.SQLException;
import java.util.List;

public class PersonController {
    /*    200 - OK: The request succeeded.
     *    400 - Bad Request: The server cannot or will not process due to client error.
     *    404 - Not Found: Server cannot reach the requested resource.
     *    500 - Internal Server Error: Server has a error which it does not know how to handle.
     */

    private final PersonDAO personDAO;

    public PersonController(PersonDAO personDAO) { // Constructs a PersonController object and initializes the personDAO.
        this.personDAO = personDAO;
    }

    public void getAllPeople(Context ctx) {
        try {
            List<Person> people = personDAO.getAllPeople();

            if (people == null) { // Checks for if the list is null.
                ctx.status(500);
                ctx.result("Issue with retrieving people data.");
                return;
            }
            ctx.json(people); // Send the list of people as a JSON response.
            ctx.status(200);
        } catch (SQLException e) {
            e.printStackTrace(); // Can later be improved with SLF4J logging.
            ctx.status(500).result("Database error while fetching people.");
        }
    }

    public void getPersonById(Context ctx) {
        try {
            String idAsInt = ctx.pathParam("id");
            int id;
            try {
                id = Integer.parseInt(idAsInt);
            } catch (NumberFormatException e) {
                ctx.status(400).result("Invalid person ID format.");
                return;
            }

            Person person = personDAO.getPersonById(id);

            if (person == null) {
                ctx.status(404).result("Person with id " + id + " not found.");
            } else {
                ctx.json(person);
                ctx.status(200);
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Can later be improved with SLF4J logging.
            ctx.status(500).result("Database error while fetching person with id " + ctx.pathParam("id"));
        }
    }

    public void getMoviesStarringPerson(Context ctx) { // Handle the HTTP GET request to retrieve all movies a specific person has starred in.
        try {
            String personIdParam = ctx.pathParam("id"); // "id" is the placeholder in /people/{id}/movies.
            int personId;
            try {
                personId = Integer.parseInt(personIdParam);
            } catch (NumberFormatException e) {
                ctx.status(400).result("Invalid person ID format for movie lookup."); // HTTP 400 Bad Request.
                return;
            }

            List<Movie> movies = personDAO.getMoviesByStarId(personId);

            // An empty list should be returned if no movies are found or the person's ID does not exist in the star table.
            ctx.json(movies);
            ctx.status(200);
        } catch (SQLException e) {
            e.printStackTrace();
            ctx.status(500).result("Database error occurred while fetching movies for person ID: " + ctx.pathParam("id") + "."); // HTTP 500 Internal Server Error.
        }
    }
}
