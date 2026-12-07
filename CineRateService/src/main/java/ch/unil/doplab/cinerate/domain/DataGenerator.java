package ch.unil.doplab.cinerate.domain;

import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;

// Elias Mounerat
// Phase 3 : remplit la base avec beaucoup de données "réalistes" mais inventées.
// - 1200 films (titres tous différents)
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

    private static final String[] GOOD_COMMENTS = {
            "Loved it, the story kept me hooked until the end.",
            "Beautiful images and a great soundtrack.",
            "One of the best movies I have seen this year.",
            "The actors are amazing, especially the main character.",
            "Smart, moving and very well directed.",
            "I would happily watch it again."};

    private static final String[] AVERAGE_COMMENTS = {
            "Not bad, but a bit too long.",
            "Good idea, but the ending is weak.",
            "Nice to watch once, nothing more.",
            "Some great scenes, some boring ones.",
            "The first half is better than the second."};

    private static final String[] BAD_COMMENTS = {
            "I was bored most of the time.",
            "The story makes no sense.",
            "Disappointing, I expected much more.",
            "Bad acting and a messy script.",
            "Not my kind of movie at all."};

    private final EntityManager em;
    private final Random random = new Random(SEED);
    private int counter = 0;

    public DataGenerator(EntityManager em) {
        this.em = em;
    }

    public void generate() {
        var directors = generateDirectors();
        var actors = generateActors();
        var movies = generateMovies(directors, actors);
        var users = generateUsers(movies);
        generateReviews(users, movies);
        log.info("Generated " + movies.size() + " movies, " + users.size() + " users, " + REVIEWS + " reviews");
    }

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
            var review = new Review(newId("review"), Rating.fromValue(value), commentFor(value));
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

    private String commentFor(int rating) {
        if (rating >= 8) {
            return pick(GOOD_COMMENTS);
        }
        if (rating >= 5) {
            return pick(AVERAGE_COMMENTS);
        }
        return pick(BAD_COMMENTS);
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
