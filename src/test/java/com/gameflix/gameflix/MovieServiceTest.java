package com.gameflix.gameflix;

import com.gameflix.gameflix.model.Movie;
import com.gameflix.gameflix.service.MovieService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class MovieServiceTest {

    @Autowired
    private MovieService movieService;

    @BeforeEach
    void setUp() {
        movieService.saveMovie(new Movie("Inception", "Sci-Fi"));
    }

    // 1. Starter test: Verify getAllMovies returns a non-empty list
    @Test
    void getAllMovies_ShouldReturnList() {
        var movies = movieService.getAllMovies();
        Assertions.assertFalse(movies.isEmpty());
    }

    // 2. Additional test: Verify saving a new movie persists it with an ID
    @Test
    void saveMovie_ShouldPersistAndReturnSavedMovie() {
        Movie newMovie = new Movie("The Dark Knight", "Action");

        Movie savedMovie = movieService.saveMovie(newMovie);

        Assertions.assertNotNull(savedMovie);
        Assertions.assertNotNull(savedMovie.getId());
        Assertions.assertEquals("The Dark Knight", savedMovie.getTitle());
    }

    // 3. Additional test: Verify filtering movies by genre returns matching movies
    @Test
    void getMoviesByGenre_ShouldReturnMatchingMovies() {
        movieService.saveMovie(new Movie("Interstellar", "Sci-Fi"));

        var sciFiMovies = movieService.getMoviesByGenre("sci-fi");

        Assertions.assertTrue(sciFiMovies.size() >= 2);
        Assertions.assertTrue(sciFiMovies.stream().allMatch(m -> m.getGenre().equalsIgnoreCase("Sci-Fi")));
    }
}
