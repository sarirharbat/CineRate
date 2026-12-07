package ch.unil.doplab.cinerate.domain;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import jakarta.persistence.EntityManager;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;

// Elias Mounerat
// Phase 3 : remplit la base avec beaucoup de données.
// - Les films sont de VRAIS films, lus dans le fichier tmdb-movies.json (téléchargé une seule fois
//   depuis TMDB avec tools/tmdb_download.py). Avec eux arrivent leurs réalisateurs et leurs acteurs.
//   Si ce fichier n'existe pas, on invente 1200 films (titres tous différents).
// - 1200 utilisateurs (noms d'utilisateur et emails tous différents)
// - 3000 critiques (jamais deux critiques du même utilisateur sur le même film)
// - 40 réalisateurs et 200 acteurs pour remplir les films
// On utilise toujours la même "graine" (SEED) et des ids calculés (newId) :
// chaque génération produit exactement les mêmes données, avec les mêmes ids.
public class DataGenerator {

    private static final Logger log = Logger.getLogger(DataGenerator.class.getName());

    public static final int MOVIES = 1200;
    public static final int USERS = 1200;
    public static final int REVIEWS = 3000;
    public static final int DIRECTORS = 40;
    public static final int ACTORS = 200;
    // Mot de passe de tous les utilisateurs générés (ex. : emma.muller1 / password123)
    public static final String GENERATED_PASSWORD = "password123";
    // Le fichier des vrais films, dans CineRateService/src/main/resources
    public static final String TMDB_FILE = "/tmdb-movies.json";
    private static final int MAX_CAST = 5;
    private static final int MAX_KEYWORDS = 6;
    private static final long SEED = 42;

    private static final String[] FIRST_NAMES = {
            "Emma", "Liam", "Olivia", "Noah", "Ava", "Lucas", "Mia", "Leo", "Sofia", "Hugo",
            "Chloe", "Louis", "Lea", "Gabriel", "Alice", "Jules", "Lina", "Adam", "Rose", "Arthur",
            "Anna", "Nathan", "Julia", "Ethan", "Sarah", "Tom", "Ines", "Paul", "Eva", "Victor",
            "Laura", "Samuel", "Clara", "Max", "Nina", "Felix", "Zoe", "Oscar", "Lena", "Theo",
            "Maya", "Elias", "Ella", "David", "Lucie", "Simon", "Jade", "Marco", "Elena", "Yanis",
            "Amir", "Sara", "Luca", "Noemie", "Ivan", "Alba", "Omar", "Iris", "Diego", "Nora"};

    private static final String[] LAST_NAMES = {
            "Muller", "Martin", "Bernard", "Dubois", "Rossi", "Weber", "Schmid", "Meyer", "Keller", "Favre",
            "Bonvin", "Girard", "Moreau", "Laurent", "Simon", "Michel", "Garcia", "Lopez", "Silva", "Costa",
            "Ferrari", "Bianchi", "Fischer", "Wagner", "Becker", "Hoffmann", "Brunner", "Baumann", "Frei", "Huber",
            "Roux", "Fontaine", "Chevalier", "Robin", "Morel", "Fournier", "Gauthier", "Perrin", "Blanc", "Guerin",
            "Rey", "Vidal", "Marchand", "Dumont", "Leroy", "Lambert", "Bonnet", "Mercier", "Dupuis", "Caron",
            "Novak", "Kowalski", "Jensen", "Larsen", "Murphy", "Kelly", "Santos", "Pereira", "Romero", "Nunez"};

    private static final String[] NATIONALITIES = {
            "American", "British", "French", "Swiss", "Italian", "Spanish", "German", "Canadian",
            "Japanese", "Korean", "Mexican", "Brazilian", "Australian", "Irish", "Swedish"};

    private static final String[] ADJECTIVES = {
            "Silent", "Broken", "Hidden", "Last", "Lost", "Golden", "Dark", "Frozen", "Burning", "Secret",
            "Endless", "Forgotten", "Wild", "Midnight", "Crimson", "Hollow", "Distant", "Shattered", "Electric", "Quiet",
            "Fallen", "Restless", "Velvet", "Iron", "Paper", "Glass", "Scarlet", "Eternal", "Lonely", "Savage"};

    private static final String[] NOUNS = {
            "Harbor", "Kingdom", "River", "Dream", "Echo", "Horizon", "Garden", "Shadow", "Promise", "Storm",
            "Mirror", "Journey", "Island", "Signal", "Empire", "Letter", "Winter", "Summer", "Witness", "Frontier",
            "Station", "Orchard", "Labyrinth", "Lighthouse", "Desert", "Voyage", "Code", "Heart", "Machine", "Crown"};

    private static final String[] PLACES = {
            "Geneva", "Lisbon", "Tokyo", "Marrakesh", "Berlin", "Havana", "Montreal", "Naples", "Oslo", "Cairo",
            "Lausanne", "Prague", "Seoul", "Dublin", "Lima", "Zurich", "Venice", "Istanbul", "Sydney", "Chicago"};

    private static final String[] KEYWORDS = {
            "dream", "heist", "revenge", "friendship", "family", "love", "betrayal", "space", "time travel", "survival",
            "investigation", "war", "road trip", "music", "sport", "coming of age", "island", "robot", "magic", "detective",
            "monster", "prison", "politics", "school", "mountain", "ocean", "city", "small town", "escape", "memory"};

    private static final String[] SYNOPSIS_START = {
            "A young detective", "Two old friends", "A retired soldier", "A brilliant scientist", "A small-town teacher",
            "A famous musician", "A group of students", "A lonely astronaut", "A stubborn journalist", "A runaway teenager"};

    private static final String[] SYNOPSIS_END = {
            "must uncover a secret that could change everything.",
            "set out on a journey they will never forget.",
            "is forced to face the past to save the future.",
            "discovers that nothing is what it seems.",
            "fight against time to protect the people they love.",
            "gets caught in a dangerous game with no rules.",
            "tries to rebuild a life after a terrible loss.",
            "finds an unexpected friend in the strangest place."};

    // Une critique = une phrase d'ouverture (selon la note) + un détail + une conclusion.
    // Avec le titre du film, chaque commentaire est différent (voir commentFor).
    private static final String[] GOOD_COMMENTS = {
            "Loved it, the story kept me hooked until the end.",
            "Beautiful images and a great soundtrack.",
            "One of the best movies I have seen this year.",
            "The actors are amazing, especially the main character.",
            "Smart, moving and very well directed.",
            "A real surprise, much better than I expected.",
            "I had a great time from start to finish.",
            "What a ride, I did not see the twist coming."};

    private static final String[] AVERAGE_COMMENTS = {
            "Not bad, but a bit too long.",
            "Good idea, but the ending is weak.",
            "Nice to watch once, nothing more.",
            "Some great scenes, some boring ones.",
            "The first half is better than the second.",
            "Entertaining, even if it is a bit predictable.",
            "Solid, but it could have been so much more.",
            "I liked it, but I will probably forget it soon."};

    private static final String[] BAD_COMMENTS = {
            "I was bored most of the time.",
            "The story makes no sense.",
            "Disappointing, I expected much more.",
            "Bad acting and a messy script.",
            "Not my kind of movie at all.",
            "Too slow, I almost fell asleep.",
            "The trailer was better than the movie.",
            "I really wanted to like it, but no."};

    private static final String[] COMMENT_DETAILS = {
            "The music fits every scene.",
            "The dialogues sound very natural.",
            "The camera work is really creative.",
            "Some characters deserved more screen time.",
            "The pace changes a lot in the middle.",
            "The costumes and the sets look great.",
            "The villain is the most interesting character.",
            "The humour works better than I thought.",
            "The special effects have aged a little.",
            "The last twenty minutes are intense.",
            "The opening scene sets the mood perfectly.",
            "The editing is sometimes a bit rushed."};

    private static final String[] COMMENT_ENDINGS = {
            "I would recommend %s to my friends.",
            "Watched %s with my family last weekend.",
            "%s is worth it for the main actor alone.",
            "I will remember %s for a while.",
            "Saw %s at the cinema, the big screen helps.",
            "%s is perfect for a rainy evening.",
            "My partner liked %s more than I did.",
            "I might give %s another chance one day."};

    private final EntityManager em;
    private final Random random = new Random(SEED);
    private int counter = 0;
    private final Set<String> usedComments = new HashSet<>();

    public DataGenerator(EntityManager em) {
        this.em = em;
    }

    public void generate() {
        List<Movie> movies;
        try (InputStream input = DataGenerator.class.getResourceAsStream(TMDB_FILE)) {
            if (input != null) {
                movies = importTmdbMovies(input);
            } else {
                log.info(TMDB_FILE + " not found: generating invented movies");
                movies = generateMovies(generateDirectors(), generateActors());
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Could not read " + TMDB_FILE, e);
        }
        var users = generateUsers(movies);
        generateReviews(users, movies);
        log.info("Generated " + movies.size() + " movies, " + users.size() + " users, " + REVIEWS + " reviews");
    }

    // ---------------------------------------------------------------------------------
    // Vrais films (TMDB)
    // ---------------------------------------------------------------------------------

    private List<Movie> importTmdbMovies(InputStream input) {
        JsonObject root;
        try (var reader = Json.createReader(input)) {
            root = reader.readObject();
        }
        // Les films, acteurs et réalisateurs de départ (Inception, DiCaprio, Nolan...) existent déjà :
        // on les réutilise au lieu de créer des doublons
        var titles = new HashMap<String, Movie>();
        for (Movie movie : em.createQuery("SELECT m FROM Movie m", Movie.class).getResultList()) {
            titles.put(movie.getTitle().toLowerCase(Locale.ROOT), movie);
        }
        var directors = new HashMap<String, Director>();
        for (Director director : em.createQuery("SELECT d FROM Director d", Director.class).getResultList()) {
            directors.put(director.getFullName().toLowerCase(Locale.ROOT), director);
        }
        var actors = new HashMap<String, Actor>();
        for (Actor actor : em.createQuery("SELECT a FROM Actor a", Actor.class).getResultList()) {
            actors.put(actor.getFullName().toLowerCase(Locale.ROOT), actor);
        }

        var movies = new ArrayList<Movie>();
        for (JsonValue value : root.getJsonArray("movies")) {
            var data = value.asJsonObject();
            var title = data.getString("title", "").trim();
            int year = data.getInt("year", 0);
            if (title.isEmpty() || year <= 0) {
                continue;
            }
            var poster = data.getString("posterUrl", null);
            var existing = titles.get(title.toLowerCase(Locale.ROOT));
            if (existing != null) {
                // Film de départ ou titre déjà vu : on garde un seul film (titres uniques), avec son affiche
                if (existing.getPosterUrl() == null && poster != null) {
                    existing.setPosterUrl(poster);
                }
                continue;
            }
            var movie = new Movie(UUID.nameUUIDFromBytes(("tmdb-movie-" + data.getInt("tmdbId")).getBytes()),
                    title, year, blankToNull(data.getString("overview", null)), data.getInt("runtime", 0), poster);
            for (String label : strings(data, "genres")) {
                try {
                    movie.addGenre(Genre.fromLabel(label));
                } catch (IllegalArgumentException e) {
                    // genre TMDB inconnu chez nous : on l'ignore
                }
            }
            var keywords = strings(data, "keywords");
            for (int i = 0; i < Math.min(MAX_KEYWORDS, keywords.size()); i++) {
                movie.addKeyword(keywords.get(i));
            }
            var directorName = blankToNull(data.getString("director", null));
            if (directorName != null) {
                var key = directorName.toLowerCase(Locale.ROOT);
                var director = directors.get(key);
                if (director == null) {
                    var name = splitName(directorName);
                    director = new Director(UUID.nameUUIDFromBytes(("tmdb-director-" + key).getBytes()),
                            name[0], name[1], null, null);
                    em.persist(director);
                    directors.put(key, director);
                }
                movie.setDirector(director);
            }
            var cast = strings(data, "cast");
            for (int i = 0; i < Math.min(MAX_CAST, cast.size()); i++) {
                var key = cast.get(i).trim().toLowerCase(Locale.ROOT);
                if (key.isEmpty()) {
                    continue;
                }
                var actor = actors.get(key);
                if (actor == null) {
                    var name = splitName(cast.get(i).trim());
                    actor = new Actor(UUID.nameUUIDFromBytes(("tmdb-actor-" + key).getBytes()),
                            name[0], name[1], null, null);
                    em.persist(actor);
                    actors.put(key, actor);
                }
                if (!movie.hasActor(actor.getUUID())) {
                    movie.addActor(actor);
                }
            }
            em.persist(movie);
            titles.put(title.toLowerCase(Locale.ROOT), movie);
            movies.add(movie);
        }
        log.info("Imported " + movies.size() + " real movies from TMDB, " + directors.size() + " directors, "
                + actors.size() + " actors");
        return movies;
    }

    private static List<String> strings(JsonObject data, String name) {
        var result = new ArrayList<String>();
        if (data.containsKey(name) && data.get(name).getValueType() == JsonValue.ValueType.ARRAY) {
            for (JsonValue value : data.getJsonArray(name)) {
                if (value instanceof JsonString text) {
                    result.add(text.getString());
                }
            }
        }
        return result;
    }

    // "Christopher Nolan" -> prénom "Christopher", nom "Nolan"
    private static String[] splitName(String fullName) {
        int space = fullName.lastIndexOf(' ');
        if (space < 0) {
            return new String[]{fullName, ""};
        }
        return new String[]{fullName.substring(0, space), fullName.substring(space + 1)};
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    // ---------------------------------------------------------------------------------
    // Données inventées (si tmdb-movies.json est absent)
    // ---------------------------------------------------------------------------------

    private List<Director> generateDirectors() {
        var directors = new ArrayList<Director>();
        for (String[] name : uniqueNames(DIRECTORS)) {
            var director = new Director(newId("director"), name[0], name[1], birthDate(), pick(NATIONALITIES));
            em.persist(director);
            directors.add(director);
        }
        return directors;
    }

    private List<Actor> generateActors() {
        var actors = new ArrayList<Actor>();
        for (String[] name : uniqueNames(ACTORS)) {
            var actor = new Actor(newId("actor"), name[0], name[1], birthDate(), pick(NATIONALITIES));
            em.persist(actor);
            actors.add(actor);
        }
        return actors;
    }

    private List<Movie> generateMovies(List<Director> directors, List<Actor> actors) {
        var titles = new HashSet<String>();
        // Les 3 films de départ existent déjà : on évite leurs titres
        titles.add("inception");
        titles.add("shutter island");
        titles.add("a nightmare on elm street");

        var movies = new ArrayList<Movie>();
        while (movies.size() < MOVIES) {
            var title = randomTitle();
            if (!titles.add(title.toLowerCase(Locale.ROOT))) {
                continue; // titre déjà utilisé : on en tire un autre
            }
            var movie = new Movie(newId("movie"), title, 1960 + random.nextInt(66),
                    pick(SYNOPSIS_START) + " " + pick(SYNOPSIS_END), 80 + random.nextInt(101));

            var genres = Genre.values();
            int genreCount = 1 + random.nextInt(3);
            for (int i = 0; i < genreCount; i++) {
                movie.addGenre(genres[random.nextInt(genres.length)]);
            }
            int keywordCount = 1 + random.nextInt(3);
            for (int i = 0; i < keywordCount; i++) {
                movie.addKeyword(pick(KEYWORDS));
            }
            movie.setDirector(directors.get(random.nextInt(directors.size())));
            int castSize = 2 + random.nextInt(3);
            while (movie.getCast().size() < castSize) {
                var actor = actors.get(random.nextInt(actors.size()));
                if (!movie.hasActor(actor.getUUID())) {
                    movie.addActor(actor);
                }
            }
            em.persist(movie);
            movies.add(movie);
        }
        return movies;
    }

    private String randomTitle() {
        return switch (random.nextInt(6)) {
            case 0 -> "The " + pick(ADJECTIVES) + " " + pick(NOUNS);
            case 1 -> pick(ADJECTIVES) + " " + pick(NOUNS);
            case 2 -> "The " + pick(NOUNS) + " of " + pick(PLACES);
            case 3 -> pick(NOUNS) + " in " + pick(PLACES);
            case 4 -> "Return to the " + pick(ADJECTIVES) + " " + pick(NOUNS);
            default -> pick(NOUNS) + " " + (2 + random.nextInt(4)) + ": " + pick(ADJECTIVES) + " " + pick(NOUNS);
        };
    }

    private List<User> generateUsers(List<Movie> movies) {
        // Le hachage BCrypt est lent : on le calcule une seule fois et on le réutilise
        var hashedPassword = Utils.hashPassword(GENERATED_PASSWORD);
        var users = new ArrayList<User>();
        var usernames = new HashSet<>(List.of("alice", "bob", "admin"));
        while (users.size() < USERS) {
            var firstName = pick(FIRST_NAMES);
            var lastName = pick(LAST_NAMES);
            var base = (firstName + "." + lastName).toLowerCase(Locale.ROOT);
            var username = base;
            int n = 1;
            while (usernames.contains(username)) {
                username = base + n++;
            }
            usernames.add(username);

            var user = new User(newId("user"), firstName, lastName, username + "@mail.cinerate.ch",
                    username, hashedPassword, Utils.memberRole);
            user.setRegistrationDate(LocalDate.now().minusDays(random.nextInt(3 * 365)));
            // Quelques films dans la watchlist et quelques films déjà vus
            int toWatch = random.nextInt(4);
            for (int i = 0; i < toWatch; i++) {
                var movieId = movies.get(random.nextInt(movies.size())).getUUID();
                if (!user.isInWatchlist(movieId) && !user.hasWatched(movieId)) {
                    user.addToWatchlist(movieId);
                }
            }
            int watched = random.nextInt(4);
            for (int i = 0; i < watched; i++) {
                var movieId = movies.get(random.nextInt(movies.size())).getUUID();
                if (!user.isInWatchlist(movieId)) {
                    user.addToWatchlist(movieId);
                    user.markAsWatched(movieId);
                }
            }
            em.persist(user);
            users.add(user);
        }
        return users;
    }

    private void generateReviews(List<User> users, List<Movie> movies) {
        int created = 0;
        while (created < REVIEWS) {
            var user = users.get(random.nextInt(users.size()));
            var movie = movies.get(random.nextInt(movies.size()));
            if (user.hasReviewed(movie.getUUID())) {
                continue; // une seule critique par utilisateur et par film
            }
            int value = randomRating();
            var review = new Review(newId("review"), Rating.fromValue(value), commentFor(value, movie.getTitle()));
            review.post(user, movie); // met aussi à jour la moyenne du film
            review.setDate(LocalDateTime.now().minusDays(random.nextInt(700)).minusMinutes(random.nextInt(1440)));
            em.persist(review);
            created++;
        }
    }

    // Plus de bonnes notes que de mauvaises, comme sur un vrai site
    private int randomRating() {
        int value = (int) Math.round(6.5 + random.nextGaussian() * 2);
        return Math.max(Movie.minRating, Math.min(Movie.maxRating, value));
    }

    // Ouverture (selon la note) + détail + conclusion avec le titre : on recommence si le texte existe déjà
    private String commentFor(int rating, String title) {
        String[] openings = rating >= 8 ? GOOD_COMMENTS : rating >= 5 ? AVERAGE_COMMENTS : BAD_COMMENTS;
        String comment;
        int tries = 0;
        do {
            comment = pick(openings) + " " + pick(COMMENT_DETAILS) + " " + String.format(pick(COMMENT_ENDINGS), title);
            tries++;
        } while (!usedComments.add(comment) && tries < 50);
        return comment;
    }

    private List<String[]> uniqueNames(int count) {
        var seen = new HashSet<String>();
        var names = new ArrayList<String[]>();
        while (names.size() < count) {
            var first = pick(FIRST_NAMES);
            var last = pick(LAST_NAMES);
            if (seen.add(first + " " + last)) {
                names.add(new String[]{first, last});
            }
        }
        return names;
    }

    private LocalDate birthDate() {
        return LocalDate.of(1940 + random.nextInt(60), 1 + random.nextInt(12), 1 + random.nextInt(28));
    }

    // Un id toujours identique d'une génération à l'autre (ex. "movie-17" donne toujours le même UUID)
    private UUID newId(String kind) {
        return UUID.nameUUIDFromBytes(("cinerate-" + kind + "-" + counter++).getBytes());
    }

    private String pick(String[] values) {
        return values[random.nextInt(values.length)];
    }
}
