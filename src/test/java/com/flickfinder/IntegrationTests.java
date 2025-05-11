package com.flickfinder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.empty;

import io.restassured.http.ContentType;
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
    String baseURL;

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
    void retrieveAllMovies_NoLimit() { // Tests GET /movies endpoint for retrieving all movies.
        given().when().get(baseURL + "/movies") // No limit parameter.
                .then().assertThat().statusCode(200) // Assuming a successful response returns HTTP 200.
                // Seeder adds 5 movies, controller defaults to 50, so 5 should be returned.
                .body("", hasSize(5))
                .body("id", hasItems(1, 2, 3, 4, 5))
                .body("title", hasItems("The Shawshank Redemption", "The Godfather", "The Godfather: Part II", "The Dark Knight", "12 Angry Men"))
                .body("year", hasItems(1994, 1972, 1974, 2008, 1957));
    }

    @Test
    void retrieveMovies_WithSpecificLimit() { // Tests GET /movies endpoint with a specific limit.
        given().queryParam("limit", 2).when().get(baseURL + "/movies").then().assertThat().statusCode(200)
                .body("", hasSize(2));
    }

    @Test
    void retrieveMovies_WithLimitZero() { // Tests GET /movies endpoint with a limit of 0.
        given().queryParam("limit", 0).when().get(baseURL + "/movies").then().assertThat().statusCode(200)
                .body("", hasSize(5));
    }

    @Test
    void retrieveMovies_WithLimitExceedingData() { // Tests GET /movies endpoint with a limit exceeding the available data.
        given().queryParam("limit", 10).when().get(baseURL + "/movies").then().assertThat().statusCode(200)
                .body("", hasSize(5)); // Should return all 5 available from seeder.
    }

    @Test
    void retrieveMovies_WithInvalidLimitFormatString() { // Tests GET /movies endpoint with an invalid limit format.
        given().queryParam("limit", "abc").when().get(baseURL + "/movies").then().assertThat()
                .statusCode(200) // The Controller defaults to 50 when the limit is invalid.
                .body("", hasSize(5));
    }

    @Test
    void retrieveMovies_WithInvalidLimitNegative() { // Tests GET /movies endpoint with a negative limit.
        given().queryParam("limit", -5).when().get(baseURL + "/movies").then().assertThat()
                .statusCode(200) // The Controller defaults to 50 when the limit is invalid.
                .body("", hasSize(5));
    }

    @Test
    void retrieveSingleMovieById() {
        given().when().get(baseURL + "/movies/1").then().assertThat()
                .statusCode(200) // The successful response should return HTTP 200.
                .body("id", equalTo(1))
                .body("title", equalTo("The Shawshank Redemption"))
                .body("year", equalTo(1994));
    }

    @Test
    void retrieveAllPeople_NoLimit() { // Tests GET /people endpoint for retrieving all people.
        given().when().get(baseURL + "/people") // No limit parameter.
                .then().assertThat().statusCode(200) // Successful response returns HTTP 200.
                .body("", notNullValue()) // The root of the JSON response should not be null.
                .body("size()", equalTo(5)) // Expect 5 people based on Seeder data.
                .body("find { it.id == 1 }.name", equalTo("Tim Robbins"))
                .body("find { it.id == 1 }.birth", equalTo(1958))
                .body("find { it.id == 2 }.name", equalTo("Morgan Freeman"))
                .body("find { it.id == 2 }.birth", equalTo(1937));
    }

    @Test
    void retrievePeople_WithSpecificLimit() { // Tests GET /people endpoint with a specific limit.
        given().queryParam("limit", 3).when().get(baseURL + "/people").then().assertThat().statusCode(200).body("", hasSize(3));
    }

    @Test
    void retrievePeople_WithLimitZero() { // Tests GET /people endpoint with a limit of 0.
        given().queryParam("limit", 0).when().get(baseURL + "/people").then().assertThat().statusCode(200).body("", hasSize(5));
    }

    @Test
    void retrievePeople_WithLimitExceedingData() { // Tests GET /people endpoint with a limit exceeding the available data.
        given().queryParam("limit", 10).when().get(baseURL + "/people").then().assertThat().statusCode(200)
                .body("", hasSize(5)); // Should return all 5 available from seeder
    }

    @Test
    void retrievePeople_WithInvalidLimitFormatString() { // Tests GET /people endpoint with an invalid limit format.
        given().queryParam("limit", "xyz").when().get(baseURL + "/people").then().assertThat()
                .statusCode(200) // The Controller defaults to 50 when the limit is invalid.
                .body("", hasSize(5));
    }

    @Test
    void retrievePeople_WithInvalidLimitNegative() { // Tests GET /people endpoint with a negative limit.
        given().queryParam("limit", -1).when().get(baseURL + "/people").then().assertThat()
                .statusCode(200) // The Controller defaults to 50 when the limit is invalid.
                .body("", hasSize(5));
    }

    @Test
    void retrieveSinglePersonById_Found() { // Tests GET /people/{id} for an existing person.
        given().when()
                .get(baseURL + "/people/1") // ID 1 is Tim Robbins in Seeder.
                .then().assertThat()
                .statusCode(200) // Successful response returns HTTP 200.
                .body("id", equalTo(1))
                .body("name", equalTo("Tim Robbins"))
                .body("birth", equalTo(1958));
    }

    @Test
    void retrieveSinglePersonById_NotFound() { // Tests GET /people/{id} for a non-existent person.
        given().when()
                .get(baseURL + "/people/999") // ID does not exist.
                .then().assertThat()
                .statusCode(404); // Expect an error response with HTTP 404 - Not Found.
    }

    @Test
    void retrieveSinglePersonById_InvalidFormat() { // Tests GET /people/{id} for an invalid ID format.
        given().when()
                .get(baseURL + "/people/abc") // Invalid ID format.
                .then().assertThat()
                .statusCode(400); // Expect an error response with HTTP 400 - Bad Request.
    }

    @Test
    void retrieveStarsForMovieWithMultipleStars() { // Tests GET /movies/{id}/stars for a movie with multiple stars.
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
    void retrieveStarsForMovieWithOneStar() { // Tests GET /movies/{id}/stars for a movie with a single star.
        given().when().get(baseURL + "/movies/5/stars") // Movie ID 5.
                .then().assertThat().statusCode(200)
                .body("", notNullValue())
                .body("size()", equalTo(1)) // Expect 1 star.
                .body("find { it.id == 5 }.name", equalTo("Henry Fonda"))
                .body("find { it.id == 5 }.birth", equalTo(1905));
    }

    @Test
    void retrieveStarsForNonExistentMovie() { // Tests GET /movies/{id}/stars for a non-existent movie ID.
        given().when().get(baseURL + "/movies/999/stars") // Non-existent movie ID.
                .then().assertThat().statusCode(200)
                .body("", empty()); // Expect an empty JSON array [].
    }

    @Test
    void retrieveStarsForInvalidMovieIdFormat() { // Tests GET /movies/{id}/stars with an invalid movie ID format.
        given().when().get(baseURL + "/movies/abc/stars") // Invalid movie ID.
                .then().assertThat().statusCode(400);
    }

    @Test
    void retrieveMoviesForPeopleWithMultipleRoles() { // Tests GET /people/{id}/movies for a person who starred in multiple movies.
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
    void retrieveMoviesForPeopleWithOneRole() {  // Tests GET /people/{id}/movies for a person who starred in one movie.
        given().when().get(baseURL + "/people/1/movies") // Person ID 1 is Tim Robbins.
                .then().assertThat().statusCode(200)
                .body("", notNullValue())
                .body("size()", equalTo(1)) // Expect 1 movie.
                .body("find { it.id == 1 }.title", equalTo("The Shawshank Redemption"))
                .body("find { it.id == 1 }.year", equalTo(1994));
    }

    @Test
    void retrieveMoviesForPeopleWithNoRoles() { // Tests GET /people/{id}/movies for a person who has not starred in any movies.
        given().when().get(baseURL + "/people/3/movies") // Person ID 3 is Christopher Nolan.
                .then().assertThat().statusCode(200)
                .body("", empty()); // Expect an empty array.
    }

    @Test
    void retrieveMoviesForNonExistentPeople() { // Tests GET /people/{id}/movies for a non-existent person ID.
        given().when().get(baseURL + "/people/999/movies") // Non-existent person ID.
                .then().assertThat().statusCode(200)
                .body("", empty()); // Expect an empty array.
    }

    @Test
    void retrieveMoviesForInvalidPeopleIdFormat() { // Tests GET /people/{id}/movies with an invalid person ID format.
        given().when().get(baseURL + "/people/xyz/movies") // Invalid person ID.
                .then().assertThat().statusCode(400);
    }

    @Test
    void retrieveMoviesByRatingForYear_DefaultParams() {
        given().when().get(baseURL + "/movies/ratings/1994")
                .then().assertThat().statusCode(200)
                .body("", notNullValue())
                .body("size()", equalTo(1))
                .body("[0].id", equalTo(1))
                .body("[0].title", equalTo("The Shawshank Redemption"))
                .body("[0].year", equalTo(1994))
                .body("[0].rating", equalTo(9.3f))
                .body("[0].votes", equalTo(2200000));
    }

    @Test
    void retrieveMoviesByRatingForYear_WithLimit() {
        given().queryParam("limit", 1).when().get(baseURL + "/movies/ratings/1972")
                .then().assertThat().statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].id", equalTo(2));
    }

    @Test
    void retrieveMoviesByRatingForYear_WithVotesFilter() {
        given().queryParam("votes", 400000).when().get(baseURL + "/movies/ratings/1957")
                .then().assertThat().statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].id", equalTo(5));

        given()
                .queryParam("votes", 600000).when().get(baseURL + "/movies/ratings/1957")
                .then().assertThat().statusCode(200)
                .body("size()", equalTo(0));
    }

    @Test
    void retrieveMoviesByRatingForYear_WithLimitAndVotes() {
        given().queryParam("limit", 1).queryParam("votes", 1000).when().get(baseURL + "/movies/ratings/2008")
                .then().assertThat().statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].id", equalTo(4));
    }

    @Test
    void retrieveMoviesByRatingForYear_NoMatchingMovies() {
        given().when().get(baseURL + "/movies/ratings/1800")
                .then().assertThat().statusCode(200)
                .body("size()", equalTo(0));
    }

    @Test
    void retrieveMoviesByRatingForYear_InvalidYearPath() {
        given().when().get(baseURL + "/movies/ratings/abc")
                .then().assertThat().statusCode(400).contentType(ContentType.TEXT)
                .body(equalTo("Invalid year format. Year must be an integer."));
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
