package com.flickfinder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.collection.IsEmptyCollection.empty;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import com.flickfinder.util.Database;
import com.flickfinder.util.Seeder;

import io.javalin.Javalin;

/**
 * These are our integration tests.
 * We are testing the application as a whole, including the database.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS) // Added to allow non-static @BeforeAll and @AfterAll methods.
        // This makes the Javalin app start once before all tests in this class and stops once after all tests are done to make the test suite run faster.
class IntegrationTests {

    /**
     * The Javalin app.*
     */
    Javalin app;

    /**
     * The seeder object.
     */
    Seeder seeder;

    /**
     * The port number. Try and use a different port number from your main
     * application.
     */
    int port = 6000;

    /**
     * The base URL for our test application.
     */
    String baseURL = "http://localhost:" + port;

    /**
     * Bootstraps the application before each test.
     */
    @BeforeAll
    void setUp() {
        baseURL = "http://localhost:" + port;
        var url = "jdbc:sqlite::memory:";
        seeder = new Seeder(url);
        Database.getInstance(seeder.getConnection());
        app = AppConfig.startServer(port);
    }

    /**
     * Test that the application retrieves a list of all movies.
     * Notice how we are checking the actual content of the list.
     * At this higher level, we are not concerned with the implementation details.
     */

    @Test
    void retrieves_a_list_of_all_movies() {
        given().when().get(baseURL + "/movies").then().assertThat().statusCode(200) // Assuming a successful response returns HTTP 200.
                .body("id", hasItems(1, 2, 3, 4, 5))
                .body("title", hasItems("The Shawshank Redemption", "The Godfather", "The Godfather: Part II", "The Dark Knight", "12 Angry Men"))
                .body("year", hasItems(1994, 1972, 1974, 2008, 1957));
    }

    @Test
    void retrieves_a_single_movie_by_id() {
        given().when().get(baseURL + "/movies/1").then().assertThat().statusCode(200) // Assuming a successful response returns HTTP 200.
                .body("id", equalTo(1))
                .body("title", equalTo("The Shawshank Redemption"))
                .body("year", equalTo(1994));
    }

    @Test
    void retrieves_a_list_of_all_people() { // Tests GET /people endpoint for retrieving all people.
        given().when().get(baseURL + "/people").then().assertThat().statusCode(200) // Assuming a successful response returns HTTP 200.
                .body("", notNullValue()) // Expect the root of the JSON response to be not null
                .body("size()", equalTo(5)) // Expect 5 people based on Seeder data
                // Check for specific people by their properties. Adjust if Seeder data changes.
                .body("find { it.id == 1 }.name", equalTo("Tim Robbins"))
                .body("find { it.id == 1 }.birth", equalTo(1958))
                .body("find { it.id == 2 }.name", equalTo("Morgan Freeman"))
                .body("find { it.id == 2 }.birth", equalTo(1937));
    }

    @Test
    void retrieves_a_single_person_by_id_found() { //Tests GET /people/{id} for an existing person.
        given().when().get(baseURL + "/people/1") // ID 1 is Tim Robbins in Seeder.
                .then().assertThat().statusCode(200) // Assuming a successful response returns HTTP 200.
                .body("id", equalTo(1))
                .body("name", equalTo("Tim Robbins"))
                .body("birth", equalTo(1958));
    }

    @Test
    void retrieves_a_single_person_by_id_not_found() { // Tests GET /people/{id} for a non-existent person.
        given().when().get(baseURL + "/people/999") // ID that does not exist.
                .then().assertThat().statusCode(404); // Expect an error response with HTTP 404 - Not Found.
    }

    @Test
    void retrieves_a_single_person_by_id_invalid_format() { // Tests GET /people/{id} for an invalid ID format.
        given().when().get(baseURL + "/people/abc") // Invalid ID format.
                .then().assertThat().statusCode(400); // Expect an error response with HTTP 400 - Bad Request.
    }

    @Test
    void retrieves_stars_for_movie_with_multiple_stars() { // Tests GET /movies/{id}/stars for a movie with multiple stars.
        given().when().get(baseURL + "/movies/1/stars") // Movie ID 1.
                .then().assertThat().statusCode(200).body("", notNullValue()).body("size()", equalTo(2)) // Expect 2 stars.
                // Check for Tim Robbins (ID 1).
                .body("find { it.id == 1 }.name", equalTo("Tim Robbins"))
                .body("find { it.id == 1 }.birth", equalTo(1958))
                // Check for Morgan Freeman (ID 2).
                .body("find { it.id == 2 }.name", equalTo("Morgan Freeman"))
                .body("find { it.id == 2 }.birth", equalTo(1937));
    }

    @Test
    void retrieves_stars_for_movie_with_one_star() { // Tests GET /movies/{id}/stars for a movie with a single star.
        given().when().get(baseURL + "/movies/5/stars") // Movie ID 5.
                .then().assertThat().statusCode(200)
                .body("", notNullValue())
                .body("size()", equalTo(1)) // Expect 1 star.
                .body("find { it.id == 5 }.name", equalTo("Henry Fonda"))
                .body("find { it.id == 5 }.birth", equalTo(1905));
    }

    @Test
    void retrieves_stars_for_non_existent_movie() { // Tests GET /movies/{id}/stars for a non-existent movie ID.
        given().when().get(baseURL + "/movies/999/stars") // Non-existent movie ID.
                .then().assertThat().statusCode(200)
                .body("", empty()); // Expect an empty JSON array [].
    }

    @Test
    void retrieves_stars_for_invalid_movie_id_format() { // Tests GET /movies/{id}/stars with an invalid movie ID format.
        given().when().get(baseURL + "/movies/abc/stars") // Invalid movie ID.
                .then().assertThat().statusCode(400);
    }

    @Test
    void retrieves_movies_for_person_with_multiple_roles() { // Tests GET /people/{id}/movies for a person who starred in multiple movies.
        given().when().get(baseURL + "/people/4/movies") // Person ID 4 is Al Pacino.
                .then().assertThat().statusCode(200)
                .body("", notNullValue())
                .body("size()", equalTo(2)) // Expect 2 movies.
                // Check for Movie 2 ("The Godfather").
                .body("find { it.id == 2 }.title", equalTo("The Godfather"))
                .body("find { it.id == 2 }.year", equalTo(1972))
                // Check for Movie 3 ("The Godfather: Part II").
                .body("find { it.id == 3 }.title", equalTo("The Godfather: Part II"))
                .body("find { it.id == 3 }.year", equalTo(1974));
    }

    @Test
    void retrieves_movies_for_person_with_one_role() {  // Tests GET /people/{id}/movies for a person who starred in one movie.
        given().when().get(baseURL + "/people/1/movies") // Person ID 1 is Tim Robbins.
                .then().assertThat().statusCode(200)
                .body("", notNullValue())
                .body("size()", equalTo(1)) // Expect 1 movie.
                .body("find { it.id == 1 }.title", equalTo("The Shawshank Redemption"))
                .body("find { it.id == 1 }.year", equalTo(1994));
    }

    @Test
    void retrieves_movies_for_person_with_no_starring_roles() { // Tests GET /people/{id}/movies for a person who has not starred in any movies.
        given().when().get(baseURL + "/people/3/movies") // Person ID 3 is Christopher Nolan.
                .then().assertThat().statusCode(200)
                .body("", empty()); // Expect an empty array.
    }

    @Test
    void retrieves_movies_for_non_existent_person() { // Tests GET /people/{id}/movies for a non-existent person ID.
        given().when().get(baseURL + "/people/999/movies") // Non-existent person ID.
                .then().assertThat().statusCode(200)
                .body("", empty()); // Expect an empty array.
    }

    @Test
    void retrieves_movies_for_invalid_person_id_format() { // Tests GET /people/{id}/movies with an invalid person ID format.
        given().when().get(baseURL + "/people/xyz/movies") // Invalid person ID.
                .then().assertThat().statusCode(400);
    }

    /**
     * Tears down the application after each test.
     * We want to make sure that each test runs in isolation.
     */
    @AfterAll
    void tearDown() {
        if (seeder != null) {
            seeder.closeConnection();
        }
        if (app != null) {
            app.stop();
        }
    }
}
