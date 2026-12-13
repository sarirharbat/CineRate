package ch.unil.doplab.cinerate.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class MovieReleaseTest {
    @Test
    void exactDateOpensOnReleaseDayAndYearOnlyEntriesRemainCompatible() {
        var day = LocalDate.of(2026, 12, 16);
        var movie = new Movie("Future", 2026);
        movie.setReleaseDate(day);
        assertFalse(movie.isReleasedOn(day.minusDays(1)));
        assertTrue(movie.isReleasedOn(day));
        assertTrue(movie.isReleasedOn(day.plusDays(1)));
        var legacy = new Movie("Year only", 2026);
        assertTrue(legacy.isReleasedOn(day));
        legacy.setReleaseYear(2027);
        assertFalse(legacy.isReleasedOn(day));
    }

    @Test
    void prematureReviewCannotMutateCountsOrListsButWatchlistSavingWorks() {
        var movie = new Movie(UUID.randomUUID(), "Future", 2100);
        movie.setReleaseDate(LocalDate.now(ZoneId.of("Europe/Zurich")).plusDays(1));
        var user = new User(UUID.randomUUID(), "Sam", "Test", "s@example.com", "sam", "password");
        var review = new Review(UUID.randomUUID(), Rating.EIGHT, "Too early");
        assertThrows(IllegalStateException.class, () -> review.post(user, movie));
        assertFalse(review.isPosted());
        assertEquals(0, movie.getRatingCount());
        assertTrue(user.getReviews().isEmpty());
        assertTrue(movie.getReviews().isEmpty());
        user.addToWatchlist(movie.getUUID());
        assertTrue(user.isInWatchlist(movie.getUUID()));
        movie.setReleaseDate(LocalDate.now(ZoneId.of("Europe/Zurich")));
        review.post(user, movie);
        assertEquals(1, movie.getRatingCount());
        movie.setReleaseDate(LocalDate.now(ZoneId.of("Europe/Zurich")).plusDays(1));
        assertThrows(IllegalStateException.class, () -> review.edit(user, movie, Rating.ONE, "Too early"));
        assertEquals(8, review.getRating());
        assertEquals(8.0, movie.getRatingAverage());
    }
}
