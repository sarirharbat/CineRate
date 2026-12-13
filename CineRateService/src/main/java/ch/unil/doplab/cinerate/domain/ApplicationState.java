package ch.unil.doplab.cinerate.domain;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;
import java.util.regex.Pattern;

// Phase 3 (Elias Mounerat) : les données ne sont plus dans des Map en mémoire,
// elles sont dans la base MySQL. On lit et on écrit avec l'EntityManager (JPA).
// Chaque méthode qui modifie la base a @Transactional : tout est enregistré d'un coup,
// ou rien du tout si une erreur arrive (rollback).
@ApplicationScoped
public class ApplicationState {

    private static final Logger log = Logger.getLogger(ApplicationState.class.getName());

    // Klisman Kodra
    public static final UUID inceptionID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    public static final UUID shutterIslandID = UUID.fromString("10000000-0000-0000-0000-000000000002");
    public static final UUID nightmareID = UUID.fromString("10000000-0000-0000-0000-000000000003");
    public static final UUID dicaprioID = UUID.fromString("20000000-0000-0000-0000-000000000001");
    public static final UUID gordonLevittID = UUID.fromString("20000000-0000-0000-0000-000000000002");
    public static final UUID ruffaloID = UUID.fromString("20000000-0000-0000-0000-000000000003");
    public static final UUID englundID = UUID.fromString("20000000-0000-0000-0000-000000000004");
    public static final UUID langenkampID = UUID.fromString("20000000-0000-0000-0000-000000000005");
    public static final UUID nolanID = UUID.fromString("30000000-0000-0000-0000-000000000001");
    public static final UUID scorseseID = UUID.fromString("30000000-0000-0000-0000-000000000002");
    public static final UUID cravenID = UUID.fromString("30000000-0000-0000-0000-000000000003");

    private static final Pattern uuidPattern =
            Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

    // Elias Mounerat : le lien avec la base (unité de persistance "CineRatePU" dans persistence.xml)
    @PersistenceContext(unitName = "CineRatePU")
    private EntityManager em;

    // ---------------------------------------------------------------------------------
    // Démarrage et remise à zéro (Elias Mounerat)
    // ---------------------------------------------------------------------------------

    // Appelée une fois au démarrage (voir StartupLoader) : remplit la base seulement si elle est vide
    @Transactional
    public void populateIfEmpty() {
        long count = em.createQuery("SELECT COUNT(m) FROM Movie m", Long.class).getSingleResult();
        if (count > 0) {
            log.info("CineRate database already contains " + count + " movies, nothing to generate");
            return;
        }
        populateApplicationState();
    }

    // Utilisée par /api/service/reset : vide toutes les tables puis remet les données de départ
    @Transactional
    public void reset() {
        // On vide d'abord les tables "enfants" puis les tables principales (sinon MySQL refuse)
        String[] tables = {"reviews", "movie_genres", "movie_cast", "movie_keywords",
                "user_watchlist", "user_watched", "Actor_MOVIES", "Director_MOVIES",
                "movies", "users", "actors", "directors"};
        for (String table : tables) {
            em.createNativeQuery("DELETE FROM " + table).executeUpdate();
        }
        em.getEntityManagerFactory().getCache().evictAll();
        em.clear();
        populateApplicationState();
    }

    // ---------------------------------------------------------------------------------
    // Users (Mouhamed Sarira)
    // ---------------------------------------------------------------------------------

    @Transactional
    public User addUser(User user) {
        return addUser(UUID.randomUUID(), user);
    }

    @Transactional
    public User addUser(UUID uuid, User user) {
        var username = user.getUsername();
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("User must have a username");
        }
        if (findUserByUsername(username) != null) {
            throw new IllegalArgumentException("A user named '" + username + "' already exists");
        }
        checkNames(user);
        checkEmail(user.getEmail());
        if (user.getPassword() == null) {
            throw new IllegalArgumentException("User must have a password of at least 6 characters");
        }
        checkPassword(user.getPassword());
        user.setPassword(Utils.hashPassword(user.getPassword()));
        user.setUUID(uuid);
        user.setRole(Utils.memberRole);
        user.setRegistrationDate(LocalDate.now());
        em.persist(user);
        return user;
    }

    @Transactional
    public boolean setUser(UUID uuid, User user) {
        var theUser = getUser(uuid);
        if (theUser == null) {
            return false;
        }
        var username = user.getUsername();
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("User must have a username");
        }
        var other = findUserByUsername(username);
        if (other != null && !other.getUUID().equals(uuid)) {
            throw new IllegalArgumentException("A user named '" + username + "' already exists");
        }
        checkNames(user);
        checkEmail(user.getEmail());
        if (user.getPassword() != null) {
            checkPassword(user.getPassword());
            user.setPassword(Utils.hashPassword(user.getPassword()));
        }
        user.setWatchlist(theUser.getWatchlist());
        user.setWatchedMovies(theUser.getWatchedMovies());
        theUser.replaceWith(user);
        // Les critiques gardent une copie du nom d'utilisateur : on la met à jour
        for (Review review : theUser.getReviews()) {
            review.setUsername(theUser.getUsername());
        }
        return true;
    }

    @Transactional
    public boolean removeUser(UUID uuid) {
        var user = getUser(uuid);
        if (user == null) {
            return false;
        }
        // Samy Hajhouj : on enlève d'abord les critiques de l'utilisateur (et leur note dans le film)
        for (Review review : user.getReviews()) {
            Movie movie = getMovie(review.getMovieID());
            if (movie != null) {
                review.delete(user, movie);
            }
            em.remove(review);
        }
        em.remove(user);
        return true;
    }

    public User getUser(UUID uuid) {
        return uuid == null ? null : em.find(User.class, uuid);
    }

    public Map<UUID, User> getAllUsers() {
        var users = new TreeMap<UUID, User>();
        for (User user : em.createQuery("SELECT u FROM User u", User.class).getResultList()) {
            users.put(user.getUUID(), user);
        }
        return users;
    }

    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        var user = findUserByUsername(username);
        if (user == null || !user.checkPassword(password)) {
            return null;
        }
        return user;
    }

    // Le nom d'utilisateur ne tient pas compte des majuscules (comme avant avec CASE_INSENSITIVE_ORDER)
    private User findUserByUsername(String username) {
        var result = em.createQuery("SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:name)", User.class)
                .setParameter("name", username)
                .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    private void checkNames(User user) {
        if (user.getFirstName() == null || user.getFirstName().isBlank()) {
            throw new IllegalArgumentException("User must have a first name");
        }
        if (user.getLastName() == null || user.getLastName().isBlank()) {
            throw new IllegalArgumentException("User must have a last name");
        }
    }

    private void checkEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("User must have an email with an @");
        }
    }

    private void checkPassword(String password) {
        if (password.length() < 6) {
            throw new IllegalArgumentException("User must have a password of at least 6 characters");
        }
    }

    // ---------------------------------------------------------------------------------
    // Reviews (Samy Hajhouj) : avant, ReviewResource modifiait les objets directement.
    // Maintenant tout passe par ici, dans une transaction, pour que la base soit mise à jour.
    // ---------------------------------------------------------------------------------

    @Transactional
    public Review postReview(UUID userId, UUID movieId, Rating rating, String comment) {
        var user = requireUser(userId);
        var movie = requireMovie(movieId);
        var review = new Review(UUID.randomUUID(), rating, comment);
        review.post(user, movie);
        em.persist(review);
        return review;
    }

    @Transactional
    public Review editReview(UUID userId, UUID movieId, Rating rating, String comment) {
        var user = requireUser(userId);
        var movie = requireMovie(movieId);
        var review = user.getReview(movieId);
        if (review == null) {
            throw new IllegalStateException("This user has no review for this movie");
        }
        review.edit(user, movie, rating, comment);
        return review;
    }

    @Transactional
    public boolean deleteReview(UUID userId, UUID movieId) {
        var user = requireUser(userId);
        var movie = requireMovie(movieId);
        var review = user.getReview(movieId);
        if (review == null) {
            return false;
        }
        review.delete(user, movie);
        em.remove(review);
        return true;
    }

    // ---------------------------------------------------------------------------------
    // Watchlist (Samy Hajhouj)
    // ---------------------------------------------------------------------------------

    @Transactional
    public void addToWatchlist(UUID userId, UUID movieId) {
        requireMovie(movieId);
        var user = requireUser(userId);
        // Un film déjà vu qui revient dans la watchlist n'est plus dans les films vus
        user.markAsUnwatched(movieId);
        user.addToWatchlist(movieId);
    }

    @Transactional
    public void removeFromWatchlist(UUID userId, UUID movieId) {
        requireUser(userId).removeFromWatchlist(movieId);
    }

    @Transactional
    public void markAsWatched(UUID userId, UUID movieId) {
        requireMovie(movieId).requireReleased();
        var user = requireUser(userId);
        if (user.hasWatched(movieId)) {
            return; // déjà dans les films vus
        }
        // Depuis la page d'un film, on peut marquer "vu" un film qui n'est pas dans la watchlist
        if (!user.isInWatchlist(movieId)) {
            user.addToWatchlist(movieId);
        }
        user.markAsWatched(movieId);
    }

    @Transactional
    public void markAsUnwatched(UUID userId, UUID movieId) {
        requireUser(userId).markAsUnwatched(movieId);
    }

    private User requireUser(UUID userId) {
        var user = getUser(userId);
        if (user == null) {
            throw new IllegalArgumentException("No user with ID " + userId);
        }
        return user;
    }

    private Movie requireMovie(UUID movieId) {
        var movie = getMovie(movieId);
        if (movie == null) {
            throw new IllegalArgumentException("No movie with ID " + movieId);
        }
        return movie;
    }

    // ---------------------------------------------------------------------------------
    // Movies, actors, directors (Klisman Kodra)
    // ---------------------------------------------------------------------------------

    public Movie getMovie(UUID movieId) {
        return movieId == null ? null : em.find(Movie.class, movieId);
    }

    public Map<UUID, Movie> getAllMovies() {
        var movies = new TreeMap<UUID, Movie>();
        for (Movie movie : em.createQuery("SELECT m FROM Movie m", Movie.class).getResultList()) {
            movies.put(movie.getUUID(), movie);
        }
        return movies;
    }

    public Actor getActor(UUID actorId) {
        return actorId == null ? null : em.find(Actor.class, actorId);
    }

    public Director getDirector(UUID directorId) {
        return directorId == null ? null : em.find(Director.class, directorId);
    }

    public Map<UUID, Actor> getAllActors() {
        var actors = new TreeMap<UUID, Actor>();
        for (Actor actor : em.createQuery("SELECT a FROM Actor a", Actor.class).getResultList()) {
            actors.put(actor.getUUID(), actor);
        }
        return actors;
    }

    public Map<UUID, Director> getAllDirectors() {
        var directors = new TreeMap<UUID, Director>();
        for (Director director : em.createQuery("SELECT d FROM Director d", Director.class).getResultList()) {
            directors.put(director.getUUID(), director);
        }
        return directors;
    }

    @Transactional
    public Movie addMovie(MovieData data) {
        return addMovie(UUID.randomUUID(), data);
    }

    @Transactional
    public Movie addMovie(UUID movieId, MovieData data) {
        var input = checkMovieData(data);
        if (getMovie(movieId) != null) {
            throw new IllegalArgumentException("A movie with id '" + movieId + "' already exists");
        }
        var movie = new Movie();
        movie.setUUID(movieId);
        applyFields(movie, input);
        updateDirector(movie, input.director());
        updateCast(movie, input.cast());
        em.persist(movie);
        return movie;
    }

    @Transactional
    public Movie setMovie(UUID movieId, MovieData data) {
        var movie = getMovie(movieId);
        if (movie == null) {
            return null;
        }
        var input = checkMovieData(data);
        applyFields(movie, input);
        updateDirector(movie, input.director());
        updateCast(movie, input.cast());
        // Les critiques gardent une copie du titre : on la met à jour
        for (Review review : movie.getReviews()) {
            review.setMovieTitle(movie.getTitle());
        }
        return movie;
    }

    @Transactional
    public boolean removeMovie(UUID movieId) {
        var movie = getMovie(movieId);
        if (movie == null) {
            return false;
        }
        cleanUpMovieReferences(movie);
        for (UUID actorID : movie.getCast()) {
            var actor = getActor(actorID);
            if (actor != null) {
                movie.removeActor(actor);
            }
        }
        var director = getDirector(movie.getDirectorID());
        if (director != null) {
            movie.removeDirector(director);
        }
        em.remove(movie);
        return true;
    }

    void cleanUpMovieReferences(Movie movie) {
        var movieId = movie.getUUID();
        for (Review review : movie.getReviews()) {
            var author = getUser(review.getUserID());
            if (author != null && author.hasReviewed(movieId)) {
                review.delete(author, movie);
            } else {
                movie.removeReview(review);
            }
            em.remove(review);
        }
        // Seulement les utilisateurs qui ont ce film dans leur watchlist ou dans leurs films vus
        // (requête SQL directe sur les petites tables user_watchlist et user_watched)
        List<?> userIds = em.createNativeQuery("SELECT user_uuid FROM user_watchlist WHERE movie_uuid = ?1 "
                        + "UNION SELECT user_uuid FROM user_watched WHERE movie_uuid = ?1")
                .setParameter(1, movieId.toString())
                .getResultList();
        for (Object userId : userIds) {
            var user = getUser(UUID.fromString(userId.toString()));
            if (user.isInWatchlist(movieId)) {
                user.removeFromWatchlist(movieId);
            }
            user.markAsUnwatched(movieId);
        }
    }

    private record MovieInput(String title, int releaseYear, int duration, String synopsis, String posterUrl,
                              List<Genre> genres, Director director, List<Actor> cast, List<String> keywords) {
    }

    private MovieInput checkMovieData(MovieData data) {
        if (data == null) {
            throw new IllegalArgumentException("Movie data must not be empty");
        }
        var title = data.getTitle() == null ? "" : data.getTitle().trim();
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Movie must have a title");
        }
        if (data.getReleaseYear() == null || data.getReleaseYear() <= 0) {
            throw new IllegalArgumentException("Movie must have a positive release year");
        }
        if (data.getDuration() != null && data.getDuration() <= 0) {
            throw new IllegalArgumentException("The duration of a movie must be positive");
        }
        var genres = new ArrayList<Genre>();
        for (String value : listOrEmpty(data.getGenres())) {
            var genre = parseGenre(value);
            if (!genres.contains(genre)) {
                genres.add(genre);
            }
        }
        Director director = null;
        if (!isBlank(data.getDirectorID())) {
            var directorId = parseUUID(data.getDirectorID(), "director");
            director = getDirector(directorId);
            if (director == null) {
                throw new IllegalArgumentException("Unknown director: " + directorId);
            }
        }
        var cast = new ArrayList<Actor>();
        for (String value : listOrEmpty(data.getCast())) {
            if (isBlank(value)) {
                throw new IllegalArgumentException("The cast must not contain an empty actor id");
            }
            var actorId = parseUUID(value, "actor");
            var actor = getActor(actorId);
            if (actor == null) {
                throw new IllegalArgumentException("Unknown actor: " + actorId);
            }
            if (cast.contains(actor)) {
                throw new IllegalArgumentException(actor.getFullName() + " appears twice in the cast");
            }
            cast.add(actor);
        }
        var keywords = new ArrayList<String>();
        for (String value : listOrEmpty(data.getKeywords())) {
            if (isBlank(value)) {
                throw new IllegalArgumentException("Keywords must not be empty");
            }
            keywords.add(value.trim());
        }
        var duration = data.getDuration() == null ? 0 : data.getDuration();
        return new MovieInput(title, data.getReleaseYear(), duration, blankToNull(data.getSynopsis()),
                blankToNull(data.getPosterUrl()), genres, director, cast, keywords);
    }

    private void applyFields(Movie movie, MovieInput input) {
        movie.setTitle(input.title());
        movie.setReleaseYear(input.releaseYear());
        movie.setDuration(input.duration());
        movie.setSynopsis(input.synopsis());
        movie.setPosterUrl(input.posterUrl());
        movie.setGenres(input.genres());
        movie.setKeywords(input.keywords());
    }

    private void updateDirector(Movie movie, Director newDirector) {
        var oldDirector = getDirector(movie.getDirectorID());
        if (newDirector == null) {
            if (oldDirector != null) {
                movie.removeDirector(oldDirector);
            } else {
                movie.setDirectorID(null);
                movie.setDirectorName(null);
            }
        } else if (!movie.isDirectedBy(newDirector.getUUID())) {
            movie.setDirector(newDirector, oldDirector);
        } else {
            movie.setDirectorName(newDirector.getFullName());
        }
    }

    private void updateCast(Movie movie, List<Actor> newCast) {
        var newIds = new ArrayList<UUID>();
        for (Actor actor : newCast) {
            newIds.add(actor.getUUID());
        }
        for (UUID actorId : movie.getCast()) {
            if (!newIds.contains(actorId)) {
                var actor = getActor(actorId);
                if (actor != null) {
                    movie.removeActor(actor);
                } else {
                    var cast = movie.getCast();
                    cast.remove(actorId);
                    movie.setCast(cast);
                }
            }
        }
        for (Actor actor : newCast) {
            if (!movie.hasActor(actor.getUUID())) {
                movie.addActor(actor);
            }
        }
    }

    public List<Movie> searchMovies(String title, String actor, String director, String genre, String keyword) {
        var titleCriterion = clean(title) == null ? null : clean(title).toLowerCase(Locale.ROOT);
        var actorCriterion = clean(actor);
        var directorCriterion = clean(director);
        var genreCriterion = clean(genre) == null ? null : parseGenre(genre);
        var keywordCriterion = clean(keyword);

        var actorIds = actorCriterion == null ? null : findPeople(getAllActors(), actorCriterion);
        var directorIds = directorCriterion == null ? null : findPeople(getAllDirectors(), directorCriterion);

        var result = new ArrayList<Movie>();
        for (Movie movie : getAllMovies().values()) {
            if (titleCriterion != null
                    && !movie.getTitle().toLowerCase(Locale.ROOT).contains(titleCriterion)) {
                continue;
            }
            if (actorIds != null && actorIds.stream().noneMatch(movie::hasActor)) {
                continue;
            }
            if (directorIds != null && directorIds.stream().noneMatch(movie::isDirectedBy)) {
                continue;
            }
            if (genreCriterion != null && !movie.hasGenre(genreCriterion)) {
                continue;
            }
            if (keywordCriterion != null && !movie.hasKeyword(keywordCriterion)) {
                continue;
            }
            result.add(movie);
        }
        return result;
    }

    private <P extends Person> Set<UUID> findPeople(Map<UUID, P> people, String fullName) {
        var wanted = normalizeName(fullName);
        var ids = new HashSet<UUID>();
        for (P person : people.values()) {
            if (normalizeName(person.getFullName()).equalsIgnoreCase(wanted)) {
                ids.add(person.getUUID());
            }
        }
        return ids;
    }

    private static String normalizeName(String name) {
        return name.trim().replaceAll("\\s+", " ");
    }

    public static Genre parseGenre(String value) {
        if (isBlank(value)) {
            throw new IllegalArgumentException("Genres must not be empty");
        }
        var text = value.trim();
        try {
            return Genre.fromLabel(text);
        } catch (IllegalArgumentException e) {
            for (Genre genre : Genre.values()) {
                if (genre.name().equalsIgnoreCase(text)) {
                    return genre;
                }
            }
            throw new IllegalArgumentException("Unknown genre: '" + text + "'. Accepted values: " + acceptedGenres());
        }
    }

    public static String acceptedGenres() {
        var labels = new ArrayList<String>();
        for (Genre genre : Genre.values()) {
            labels.add(genre.getLabel());
        }
        return String.join(", ", labels);
    }

    public static UUID parseUUID(String value, String what) {
        if (value == null || !uuidPattern.matcher(value.trim()).matches()) {
            throw new IllegalArgumentException("Invalid " + what + " id: '" + value + "'");
        }
        return UUID.fromString(value.trim());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String clean(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private static String blankToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private static List<String> listOrEmpty(List<String> values) {
        return values == null ? List.of() : values;
    }

    // ---------------------------------------------------------------------------------
    // Données de départ
    // ---------------------------------------------------------------------------------

    // Mouhamed Sarira
    private void populateApplicationState() {
        long start = System.currentTimeMillis();
        addUser(UUID.fromString("1ead1a6d-7d30-4e2d-96ad-37f620949a9b"), new User("Alice", "Martin", "alice@cinerate.ch", "alice", "alice123"));
        addUser(UUID.fromString("f6a10b0a-c25f-4b6e-81b4-227a28fdda4e"), new User("Bob", "Dupont", "bob@cinerate.ch", "bob", "bob12345"));
        var admin = addUser(UUID.fromString("834bd15a-f9d6-4650-a5bf-e9bc69c89ccf"), new User("Admin", "CineRate", "admin@cinerate.ch", "admin", "admin123"));
        admin.setRole(Utils.adminRole);

        populateCatalogue();

        // Elias Mounerat : phase 3, on ajoute plus de 1000 films, utilisateurs et critiques
        new DataGenerator(em).generate();
        log.info("CineRate database populated in " + (System.currentTimeMillis() - start) + " ms");
    }

    // Klisman Kodra
    private void populateCatalogue() {
        addDirector(new Director(nolanID, "Christopher", "Nolan", null, "British"));
        addDirector(new Director(scorseseID, "Martin", "Scorsese", null, "American"));
        addDirector(new Director(cravenID, "Wes", "Craven", null, "American"));

        addActor(new Actor(dicaprioID, "Leonardo", "DiCaprio", null, "American"));
        addActor(new Actor(gordonLevittID, "Joseph", "Gordon-Levitt", null, "American"));
        addActor(new Actor(ruffaloID, "Mark", "Ruffalo", null, "American"));
        addActor(new Actor(englundID, "Robert", "Englund", null, "American"));
        addActor(new Actor(langenkampID, "Heather", "Langenkamp", null, "American"));

        addMovie(inceptionID, movieData("Inception", 2010, 148,
                "A thief who steals secrets from people's dreams is asked to plant an idea instead.",
                nolanID, List.of(dicaprioID, gordonLevittID),
                List.of("Science Fiction", "Action"), List.of("dream", "heist")));
        addMovie(shutterIslandID, movieData("Shutter Island", 2010, 138,
                "A U.S. Marshal investigates the disappearance of a patient from an island asylum.",
                scorseseID, List.of(dicaprioID, ruffaloID),
                List.of("Thriller", "Mystery"), List.of("investigation", "asylum")));
        addMovie(nightmareID, movieData("A Nightmare on Elm Street", 1984, 91,
                "Teenagers are hunted in their dreams by a killer who can hurt them in real life.",
                cravenID, List.of(englundID, langenkampID),
                List.of("Horror"), List.of("dream", "slasher")));
    }

    void addActor(Actor actor) {
        em.persist(actor);
    }

    void addDirector(Director director) {
        em.persist(director);
    }

    private static MovieData movieData(String title, int year, int duration, String synopsis, UUID director,
                                       List<UUID> cast, List<String> genres, List<String> keywords) {
        var data = new MovieData(title, year);
        data.setDuration(duration);
        data.setSynopsis(synopsis);
        data.setDirectorID(director.toString());
        var castIds = new ArrayList<String>();
        for (UUID id : cast) {
            castIds.add(id.toString());
        }
        data.setCast(castIds);
        data.setGenres(genres);
        data.setKeywords(keywords);
        return data;
    }
}
