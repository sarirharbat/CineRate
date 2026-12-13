package ch.unil.doplab.cinerate.domain;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

/** Small, verified release selection. Idempotent: never reset the existing demo database. */
@ApplicationScoped
public class ReleaseHighlightsImporter {
    @PersistenceContext(unitName = "CineRatePU")
    EntityManager em;

    @Transactional
    public void synchronize() {
        try (var input = getClass().getResourceAsStream("/release-highlights.json")) {
            if (input == null) throw new IllegalStateException("Release highlights file is missing");
            try (var reader = Json.createReader(input)) {
                for (var value : reader.readObject().getJsonArray("movies")) {
                    importMovie(value.asJsonObject());
                }
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Could not read release highlights", e);
        }
    }

    void importMovie(JsonObject data) {
        String title = data.getString("title");
        var existing = em.createQuery("SELECT m FROM Movie m WHERE LOWER(m.title) = :title", Movie.class)
                .setParameter("title", title.toLowerCase(Locale.ROOT)).getResultList();
        Movie movie;
        if (existing.isEmpty()) {
            movie = new Movie(id("release-movie-", title), title,
                    LocalDate.parse(data.getString("releaseDate")).getYear(),
                    data.getString("synopsis"), data.getInt("duration", 0),
                    data.getString("posterUrl", null));
            for (var genre : data.getJsonArray("genres").getValuesAs(JsonString.class)) {
                movie.addGenre(Genre.fromLabel(genre.getString()));
            }
            String directorName = data.getString("director");
            var director = person(Director.class, directorName);
            if (director == null) {
                var name = splitName(directorName);
                director = new Director(id("release-director-", directorName), name[0], name[1], null, null);
                em.persist(director);
            }
            movie.setDirector(director);
            for (var nameValue : data.getJsonArray("cast").getValuesAs(JsonString.class)) {
                String actorName = nameValue.getString();
                var actor = person(Actor.class, actorName);
                if (actor == null) {
                    var name = splitName(actorName);
                    actor = new Actor(id("release-actor-", actorName), name[0], name[1], null, null);
                    em.persist(actor);
                }
                movie.addActor(actor);
            }
            for (var keyword : data.getJsonArray("keywords").getValuesAs(JsonString.class)) {
                movie.addKeyword(keyword.getString());
            }
            em.persist(movie);
        } else {
            movie = existing.get(0);
        }
        // Existing ratings, reviews, IDs and lists are preserved, including on every restart.
        movie.setReleaseDate(LocalDate.parse(data.getString("releaseDate")));
        movie.setReleaseRegion(data.getString("region"));
        movie.setReleaseSource(data.getString("source"));
        movie.setReleaseCheckedOn(LocalDate.parse(data.getString("checkedOn")));
    }

    private <T extends Person> T person(Class<T> type, String name) {
        var found = em.createQuery("SELECT p FROM " + type.getSimpleName()
                        + " p WHERE LOWER(TRIM(CONCAT(CONCAT(p.firstName, ' '), p.lastName))) = :name", type)
                .setParameter("name", name.toLowerCase(Locale.ROOT)).getResultList();
        return found.isEmpty() ? null : found.get(0);
    }

    private static UUID id(String prefix, String name) {
        return UUID.nameUUIDFromBytes((prefix + name.toLowerCase(Locale.ROOT)).getBytes(StandardCharsets.UTF_8));
    }

    private static String[] splitName(String name) {
        int space = name.lastIndexOf(' ');
        return space < 0 ? new String[]{name, ""} : new String[]{name.substring(0, space), name.substring(space + 1)};
    }
}
