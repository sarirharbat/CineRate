package ch.unil.doplab.cinerate.domain;

import jakarta.persistence.Persistence;
import jakarta.json.bind.JsonbBuilder;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class ReleasePersistenceTest {
    @Test
    void repeatedImportsAndNewPersistenceContextPreserveExistingDataAndWatchlists() throws Exception {
        try (var factory = Persistence.createEntityManagerFactory("CineRateReleaseTest")) {
            var em = factory.createEntityManager();
            var importer = new ReleaseHighlightsImporter();
            importer.em = em;
            var user = new User(UUID.randomUUID(), "Demo", "User", "demo@example.com", "demo", "password");
            var old = new Movie(UUID.randomUUID(), "Existing film", 2001);
            var review = new Review(UUID.randomUUID(), Rating.FIVE, "Nul");
            em.getTransaction().begin();
            em.persist(user);
            em.persist(old);
            review.post(user, old);
            em.persist(review);
            importer.synchronize();
            em.getTransaction().commit();
            var upcoming = em.createQuery("SELECT m FROM Movie m WHERE m.title = 'Dune: Part Three'", Movie.class).getSingleResult();
            em.getTransaction().begin();
            user.addToWatchlist(upcoming.getUUID());
            importer.synchronize();
            em.getTransaction().commit();
            em.close();
            factory.getCache().evictAll();
            em = factory.createEntityManager();
            assertEquals(5L, em.createQuery("SELECT COUNT(m) FROM Movie m", Long.class).getSingleResult());
            assertEquals(1L, em.createQuery("SELECT COUNT(r) FROM Review r", Long.class).getSingleResult());
            assertEquals("Nul", em.find(Review.class, review.getUUID()).getComment());
            assertEquals(5, em.find(Review.class, review.getUUID()).getRating());
            assertTrue(em.find(User.class, user.getUUID()).isInWatchlist(upcoming.getUUID()));
            var restored = em.find(Movie.class, upcoming.getUUID());
            assertEquals(LocalDate.of(2026, 12, 16), restored.getReleaseDate());
            assertEquals(0, restored.getRatingCount());
            assertEquals(5, restored.getCast().size());
            assertEquals("Denis Villeneuve", restored.getDirectorName());
            // The service and web app must exchange the new LocalDate fields correctly.
            try (var jsonb = JsonbBuilder.create()) {
                var copy = jsonb.fromJson(jsonb.toJson(restored), Movie.class);
                assertEquals(restored.getReleaseDate(), copy.getReleaseDate());
                assertEquals(restored.getReleaseSource(), copy.getReleaseSource());
            }
            em.close();
        }
    }
}
