package ch.unil.doplab.cinerate.ui;

import ch.unil.doplab.cinerate.CineRateService;
import ch.unil.doplab.cinerate.domain.Movie;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HomeBeanTest {
    @Test
    void topRatedExcludesFilmsWithoutEnoughVotes() {
        var unrated = movie("Unrated", 0, 0);
        var oneVote = movie("One perfect vote", 10, 1);
        var qualified = movie("Three votes", 8, 3);
        var bean = home(List.of(unrated, oneVote, qualified));

        assertEquals(List.of(qualified), bean.getTopRated());
        assertTrue(home(List.of(unrated, oneVote)).getTopRated().isEmpty());
    }

    @Test
    void topRatedBreaksTiesByVoteCountAndLimitsResults() {
        var a = movie("A", 9, 3);
        var b = movie("B", 9, 8);
        var c = movie("C", 8, 20);
        var d = movie("D", 7, 3);
        var e = movie("E", 6, 3);

        assertEquals(List.of(b, a, c, d), home(List.of(e, d, c, b, a)).getTopRated());
    }

    private HomeBean home(List<Movie> movies) {
        var bean = new HomeBean();
        bean.theService = new CineRateService() {
            @Override
            public List<Movie> getAllMovies() {
                return movies;
            }
        };
        bean.init();
        return bean;
    }

    private Movie movie(String title, double average, long count) {
        var movie = new Movie(title, 2020);
        movie.setRatingAverage(average);
        movie.setRatingCount(count);
        return movie;
    }
}
