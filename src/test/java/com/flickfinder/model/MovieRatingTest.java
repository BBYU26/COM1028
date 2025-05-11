package com.flickfinder.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MovieRatingTest {
    @Test
    void testMovieRatingCreationAndGetters() {
        MovieRating movieRating = new MovieRating(1, "Test Movie", 2020, 8.5, 1500);

        assertEquals(1, movieRating.getId());
        assertEquals("Test Movie", movieRating.getTitle());
        assertEquals(2020, movieRating.getYear());
        assertEquals(8.5, movieRating.getRating(), 0.001);
        assertEquals(1500, movieRating.getVotes());
    }

    @Test
    void testMovieRatingSetters() {
        MovieRating movieRating = new MovieRating(1, "Initial Title", 2000, 7.0, 1000);

        movieRating.setRating(9.0);
        movieRating.setVotes(2500);

        assertEquals(9.0, movieRating.getRating(), 0.001);
        assertEquals(2500, movieRating.getVotes());
    }
}
