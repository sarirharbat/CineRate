package ch.unil.doplab.cinerate.domain;

import jakarta.persistence.Persistence;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class DemoRatingsLoaderTest {
    @Test
    void seedIsIdempotentAndPreservesManualReviewsAndFutureFilms() {
        try (var factory = Persistence.createEntityManagerFactory("CineRateReleaseTest")) {
            var em = factory.createEntityManager();
            var loader = new DemoRatingsLoader();
            loader.em = em;
            var movie = new Movie(UUID.randomUUID(), "Inception", 2010);
            var upcoming = new Movie(UUID.randomUUID(), "Dune", 2021);
            upcoming.setReleaseDate(java.time.LocalDate.now().plusYears(10));
            var seed0 = user(DemoRatingsLoader.seedId("cinerate-user-0"), "seed0");
            var seed1 = user(DemoRatingsLoader.seedId("cinerate-user-1"), "seed1");
            var real = user(UUID.randomUUID(), "samy");
            var manual = new Review(UUID.randomUUID(), Rating.FIVE, "Nul");
            var realReview = new Review(UUID.randomUUID(), Rating.SEVEN, "My own review");
            em.getTransaction().begin();
            em.persist(movie); em.persist(upcoming);
            em.persist(seed0); em.persist(seed1); em.persist(real);
            manual.post(seed0, movie); em.persist(manual);
            realReview.post(real, movie); em.persist(realReview);
            loader.load();
            Review generated = movie.getReview(seed1.getUUID());
            String natural = generated.getComment();
            generated.setComment("[Generated demo] Inception: sample vote 2 for testing CineRate rankings and persistence. This is synthetic review data.");
            var date = generated.getDate();
            int score = generated.getRating();
            loader.load();
            assertEquals(natural, generated.getComment());
            assertEquals(score, generated.getRating());
            assertEquals(date, generated.getDate());
            generated.setComment("Edited by its owner");
            loader.load();
            assertEquals("Edited by its owner", generated.getComment());
            generated.setComment(natural);
            loader.load();
            em.getTransaction().commit();
            em.close();
            factory.getCache().evictAll();
            em = factory.createEntityManager();
            var restored = em.find(Movie.class, movie.getUUID());
            assertEquals(3, restored.getRatingCount());
            assertEquals(22.0 / 3, restored.getRatingAverage(), 0.00001);
            assertEquals("Nul", em.find(Review.class, manual.getUUID()).getComment());
            assertEquals(5, em.find(Review.class, manual.getUUID()).getRating());
            assertEquals("My own review", em.find(Review.class, realReview.getUUID()).getComment());
            assertTrue(restored.getReview(seed1.getUUID()).getComment().startsWith("[Demo]"));
            assertEquals(0, em.find(Movie.class, upcoming.getUUID()).getRatingCount());
            assertFalse(DemoRatingsLoader.isSeedAccount(real, 0));
            em.close();
        }
    }
    private User user(UUID id, String name) {
        return new User(id, name, "Test", name + "@mail.cinerate.ch", name, "password");
    }
}
