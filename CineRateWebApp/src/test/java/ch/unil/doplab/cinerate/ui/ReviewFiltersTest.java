package ch.unil.doplab.cinerate.ui;

import ch.unil.doplab.cinerate.domain.Rating;
import ch.unil.doplab.cinerate.domain.Review;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class ReviewFiltersTest {
    @Test
    void combinesCaseInsensitiveTitleOrCommentWithMinimumScoreAndNewestFirst() {
        var older = review("Dune", "Great visuals", 9, 1);
        var newer = review("Arrival", "Like DUNE", 8, 2);
        var low = review("Dune: Part Two", null, 5, 3);
        var bean = new ReviewBean();
        bean.getReviews().addAll(List.of(low, older, newer));
        bean.setReviewSearch("  DuNe  ");
        bean.setMinimumRating(8);
        assertEquals(List.of(newer, older), bean.getFilteredReviews());
        bean.setReviewSearch("missing");
        assertTrue(bean.getFilteredReviews().isEmpty());
        bean.clearFilters();
        assertEquals(List.of(low, newer, older), bean.getFilteredReviews());
        assertEquals(3, bean.getReviews().size());
    }

    @Test
    void changingFiltersResetsPageAndHandlesMissingCommentsAndDates() {
        var bean = new ReviewBean();
        var undated = review("Dune", null, 6, 1);
        undated.setDate(null);
        bean.getReviews().addAll(List.of(undated, review("Arrival", "Space", 8, 2)));
        bean.setFirst(20);
        bean.setMinimumRating(5);
        assertEquals(0, bean.getFirst());
        bean.setReviewSearch("space");
        assertEquals(1, bean.getFilteredReviews().size());
        bean.clearFilters();
        assertEquals(undated, bean.getFilteredReviews().get(1));
    }

    private Review review(String title, String comment, int score, int day) {
        var r = new Review(Rating.fromValue(score), comment);
        r.setUUID(UUID.randomUUID());
        r.setMovieTitle(title);
        r.setDate(LocalDateTime.of(2026, 12, day, 12, 0));
        return r;
    }
}
