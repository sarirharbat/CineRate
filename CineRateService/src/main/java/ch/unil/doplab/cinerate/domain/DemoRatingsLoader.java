package ch.unil.doplab.cinerate.domain;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import jakarta.json.bind.JsonbBuilder;
import java.util.UUID;

/** Seeds synthetic demo votes and upgrades only untouched, deterministic demo comments. */
@ApplicationScoped
public class DemoRatingsLoader {
    @PersistenceContext(unitName = "CineRatePU")
    EntityManager em;

    private record Pick(String title, int year, int total) {}
    // Desired synthetic sum over 40 integer votes; these are demo choices, not IMDb scores.
    private static final List<Pick> PICKS = List.of(
        new Pick("The Shawshank Redemption", 1994, 384),
        new Pick("The Godfather", 1972, 380),
        new Pick("The Dark Knight", 2008, 376),
        new Pick("The Godfather Part II", 1974, 372),
        new Pick("The Lord of the Rings: The Return of the King", 2003, 368),
        new Pick("Inception", 2010, 364),
        new Pick("Dune: Part Two", 2024, 356),
        new Pick("Dune", 2021, 348),
        new Pick("Clayface", 2026, 320),
        new Pick("Obsession", 2026, 328));

    private static final Map<String, List<String>> COMMENTS = readComments();
    private static Map<String, List<String>> readComments() {
        try (var input = DemoRatingsLoader.class.getResourceAsStream("/demo-review-comments.json");
             var json = JsonbBuilder.create()) {
            if (input == null) throw new IllegalStateException("Missing demo comments");
            var type = new java.util.HashMap<String, List<String>>() {}.getClass().getGenericSuperclass();
            return json.fromJson(input, type);
        } catch (Exception e) {
            throw new IllegalStateException("Could not read demo comments", e);
        }
    }
    private static String oldComment(Movie movie, int index) {
        return "[Generated demo] " + movie.getTitle() + ": sample vote " + (index + 1)
            + " for testing CineRate rankings and persistence. This is synthetic review data.";
    }
    private static String comment(Movie movie, int index) {
        return "[Demo] " + COMMENTS.get(movie.getTitle()).get(index);
    }

    @Transactional
    public void load() {
        for (Pick pick : PICKS) {
            var matches = em.createQuery("SELECT m FROM Movie m WHERE m.title = :title AND m.releaseYear = :year", Movie.class)
                    .setParameter("title", pick.title()).setParameter("year", pick.year()).getResultList();
            if (matches.isEmpty()) continue;
            Movie movie = matches.get(0);
            if (movie.isUpcoming()) continue;
            for (int i = 0; i < 40; i++) {
                // Exact IDs originate in DataGenerator's TMDB seed path. Never use real accounts.
                User user = em.find(User.class, seedId("cinerate-user-" + i));
                if (user == null || !isSeedAccount(user, i)) continue;
                var id = seedId("cinerate-demo-ratings-v1-" + movie.getUUID() + "-" + user.getUUID());
                Review existing = em.find(Review.class, id);
                if (existing != null) {
                    if (oldComment(movie, i).equals(existing.getComment())
                            && user.hasReviewed(movie.getUUID())
                            && user.getReview(movie.getUUID()) == existing) {
                        existing.setComment(comment(movie, i));
                    }
                    continue;
                }
                if (user.hasReviewed(movie.getUUID())) continue;
                int rating = pick.total() / 40 + (i < pick.total() % 40 ? 1 : 0);
                var review = new Review(id, Rating.fromValue(rating),
                        comment(movie, i));
                review.post(user, movie);
                em.persist(review);
            }
        }
    }

    static boolean isSeedAccount(User user, int index) {
        return seedId("cinerate-user-" + index).equals(user.getUUID())
                && user.getEmail() != null && user.getEmail().endsWith("@mail.cinerate.ch");
    }
    static UUID seedId(String text) {
        return UUID.nameUUIDFromBytes(text.getBytes(StandardCharsets.UTF_8));
    }
}
