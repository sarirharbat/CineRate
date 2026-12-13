package ch.unil.doplab.cinerate.domain;

import jakarta.persistence.*;
import jakarta.json.bind.annotation.JsonbTransient;
import java.time.LocalDate;
import java.time.ZoneId;

import java.util.*;

// Elias Mounerat
// Phase 3 : un film = une ligne de la table "movies".
// Les listes (genres, acteurs, mots-clés) vont dans des petites tables liées au film.
@Entity
@Table(name = "movies")
public class Movie {

    public static final int minRating = Rating.ONE.getValue();
    public static final int maxRating = Rating.TEN.getValue();
    public static final int noRating = Rating.NO_RATING.getValue();

    @Id
    @Convert(converter = UUIDConverter.class)
    @Column(name = "uuid", length = 36)
    private UUID uuid;
    private String title;
    @Column(name = "release_year")
    private int releaseYear;
    @Column(name = "release_date")
    private LocalDate releaseDate;
    @Column(name = "release_region", length = 80)
    private String releaseRegion;
    @Column(name = "release_source", length = 500)
    private String releaseSource;
    @Column(name = "release_checked_on")
    private LocalDate releaseCheckedOn;
    @Column(length = 2000)
    private String synopsis;
    private int duration;
    @Column(name = "poster_url", length = 500)
    private String posterUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "movie_genres", joinColumns = @JoinColumn(name = "movie_uuid"))
    @Enumerated(EnumType.STRING)
    @Column(name = "genre")
    private Set<Genre> genres;

    @Convert(converter = UUIDConverter.class)
    @Column(name = "director_uuid", length = 36)
    private UUID directorID;
    @Column(name = "director_name")
    private String directorName;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "movie_cast", joinColumns = @JoinColumn(name = "movie_uuid"))
    @OrderColumn(name = "position")
    @Convert(converter = UUIDConverter.class)
    @Column(name = "actor_uuid", length = 36)
    private List<UUID> cast;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "movie_keywords", joinColumns = @JoinColumn(name = "movie_uuid"))
    @Column(name = "keyword")
    private Set<String> keywords;

    @Column(name = "rating_average")
    private double ratingAverage;
    @Column(name = "rating_count")
    private long ratingCount;

    // Les critiques du film : c'est la table "reviews" qui garde le lien (colonne movie_uuid)
    @OneToMany(mappedBy = "movie", fetch = FetchType.EAGER)
    private List<Review> reviews;

    public Movie() {
        this(null, null, 0, null, 0, null);
    }

    public Movie(String title, int releaseYear) {
        this(null, title, releaseYear, null, 0, null);
    }

    public Movie(String title, int releaseYear, String synopsis, int duration) {
        this(null, title, releaseYear, synopsis, duration, null);
    }

    public Movie(UUID uuid, String title, int releaseYear) {
        this(uuid, title, releaseYear, null, 0, null);
    }

    public Movie(UUID uuid, String title, int releaseYear, String synopsis, int duration) {
        this(uuid, title, releaseYear, synopsis, duration, null);
    }

    public Movie(UUID uuid, String title, int releaseYear, String synopsis, int duration, String posterUrl) {
        this.uuid = uuid;
        this.title = title;
        this.releaseYear = releaseYear;
        this.synopsis = synopsis;
        this.duration = duration;
        this.posterUrl = posterUrl;
        this.genres = new HashSet<>();
        this.directorID = null;
        this.directorName = null;
        this.cast = new ArrayList<>();
        this.keywords = new TreeSet<>();
        this.ratingAverage = noRating;
        this.ratingCount = 0;
        this.reviews = new ArrayList<>();
    }

    public void replaceWith(Movie movie) {
        if (movie == null) {
            throw new IllegalArgumentException("Movie must not be null");
        }
        this.title = movie.title;
        this.releaseYear = movie.releaseYear;
        this.releaseDate = movie.releaseDate;
        this.releaseRegion = movie.releaseRegion;
        this.releaseSource = movie.releaseSource;
        this.releaseCheckedOn = movie.releaseCheckedOn;
        this.synopsis = movie.synopsis;
        this.duration = movie.duration;
        this.posterUrl = movie.posterUrl;
        this.genres = new HashSet<>(movie.genres);
        this.directorID = movie.directorID;
        this.directorName = movie.directorName;
        this.cast = new ArrayList<>(movie.cast);
        this.keywords = new TreeSet<>(movie.keywords);
    }

    public void mergeWith(Movie movie) {
        if (movie == null) {
            throw new IllegalArgumentException("Movie must not be null");
        }
        if (movie.title != null) {
            this.title = movie.title;
        }
        if (movie.releaseYear != 0) {
            this.releaseYear = movie.releaseYear;
        this.releaseDate = movie.releaseDate;
        this.releaseRegion = movie.releaseRegion;
        this.releaseSource = movie.releaseSource;
        this.releaseCheckedOn = movie.releaseCheckedOn;
        }
        if (movie.releaseDate != null) this.releaseDate = movie.releaseDate;
        if (movie.releaseRegion != null) this.releaseRegion = movie.releaseRegion;
        if (movie.releaseSource != null) this.releaseSource = movie.releaseSource;
        if (movie.releaseCheckedOn != null) this.releaseCheckedOn = movie.releaseCheckedOn;
        if (movie.synopsis != null) {
            this.synopsis = movie.synopsis;
        }
        if (movie.duration != 0) {
            this.duration = movie.duration;
        }
        if (movie.posterUrl != null) {
            this.posterUrl = movie.posterUrl;
        }
        if (!movie.genres.isEmpty()) {
            this.genres.addAll(movie.genres);
        }
        if (movie.directorID != null) {
            this.directorID = movie.directorID;
        }
        if (movie.directorName != null) {
            this.directorName = movie.directorName;
        }
        if (!movie.cast.isEmpty()) {
            this.cast = new ArrayList<>(movie.cast);
        }
        if (!movie.keywords.isEmpty()) {
            this.keywords.addAll(movie.keywords);
        }
    }

    public UUID getUUID() {
        return uuid;
    }

    public void setUUID(UUID uuid) {
        this.uuid = uuid;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate value) { releaseDate = value; }
    public String getReleaseRegion() { return releaseRegion; }
    public void setReleaseRegion(String value) { releaseRegion = value; }
    public String getReleaseSource() { return releaseSource; }
    public void setReleaseSource(String value) { releaseSource = value; }
    public LocalDate getReleaseCheckedOn() { return releaseCheckedOn; }
    public void setReleaseCheckedOn(LocalDate value) { releaseCheckedOn = value; }

    public boolean isReleasedOn(LocalDate today) {
        // Existing catalogue entries have a year only. Keep those entries usable.
        return releaseDate != null ? !today.isBefore(releaseDate) : releaseYear <= today.getYear();
    }

    @JsonbTransient
    public boolean isUpcoming() {
        return !isReleasedOn(LocalDate.now(ZoneId.of("Europe/Zurich")));
    }

    public void requireReleased() {
        if (isUpcoming()) {
            throw new IllegalStateException("Reviews and watched status open on the release date.");
        }
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public List<Genre> getGenres() {
        return new ArrayList<>(genres);
    }

    public void setGenres(List<Genre> genres) {
        this.genres = new HashSet<>(genres);
    }

    public void addGenre(Genre genre) {
        genres.add(genre);
    }

    public void removeGenre(Genre genre) {
        genres.remove(genre);
    }

    public boolean hasGenre(Genre genre) {
        return genres.contains(genre);
    }

    public UUID getDirectorID() {
        return directorID;
    }

    public void setDirectorID(UUID directorID) {
        this.directorID = directorID;
    }

    public String getDirectorName() {
        return directorName;
    }

    public void setDirectorName(String directorName) {
        this.directorName = directorName;
    }

    public void setDirector(Director director) {
        setDirector(director, null);
    }

    public void setDirector(Director newDirector, Director oldDirector) {
        if (oldDirector != null) {
            if (!isDirectedBy(oldDirector.getUUID())) {
                throw new IllegalStateException(oldDirector.getFullName() + " is not the director of " + title);
            }
            oldDirector.removeMovie(this.uuid);
        }
        this.directorID = newDirector.getUUID();
        this.directorName = newDirector.getFullName();
        newDirector.addMovie(this.uuid);
    }

    public void removeDirector(Director director) {
        if (!isDirectedBy(director.getUUID())) {
            throw new IllegalStateException(director.getFullName() + " is not the director of " + title);
        }
        this.directorID = null;
        this.directorName = null;
        director.removeMovie(this.uuid);
    }

    public boolean isDirectedBy(UUID directorID) {
        return Objects.equals(this.directorID, directorID);
    }

    public List<UUID> getCast() {
        return new ArrayList<>(cast);
    }

    public void setCast(List<UUID> cast) {
        this.cast = new ArrayList<>(cast);
    }

    public void addActor(Actor actor) {
        if (cast.contains(actor.getUUID())) {
            throw new IllegalStateException(actor.getFullName() + " is already in the cast of " + title);
        }
        cast.add(actor.getUUID());
        actor.addMovie(this.uuid);
    }

    public void removeActor(Actor actor) {
        if (!cast.contains(actor.getUUID())) {
            throw new IllegalStateException(actor.getFullName() + " is not in the cast of " + title);
        }
        cast.remove(actor.getUUID());
        actor.removeMovie(this.uuid);
    }

    public boolean hasActor(UUID actorID) {
        return cast.contains(actorID);
    }

    public List<String> getKeywords() {
        // TreeSet : les mots-clés restent triés, même après lecture dans la base
        return new ArrayList<>(new TreeSet<>(keywords));
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = new TreeSet<>();
        for (String keyword : keywords) {
            addKeyword(keyword);
        }
    }

    public void addKeyword(String keyword) {
        keywords.add(keyword.toLowerCase());
    }

    public void removeKeyword(String keyword) {
        keywords.remove(keyword.toLowerCase());
    }

    public boolean hasKeyword(String keyword) {
        return keywords.contains(keyword.toLowerCase());
    }

    public double getRatingAverage() {
        return ratingAverage;
    }

    public void setRatingAverage(double ratingAverage) {
        this.ratingAverage = ratingAverage;
    }

    public long getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(long ratingCount) {
        this.ratingCount = ratingCount;
    }

    public String getFormattedRating() {
        return Utils.formatMovieRating(ratingAverage);
    }

    public void rate(int rating) {
        if (rating < minRating || rating > maxRating) {
            throw new IllegalArgumentException("Rating must be between " + minRating + " and " + maxRating);
        }
        ratingAverage = (ratingAverage * ratingCount + rating) / ++ratingCount;
    }

    public void unrate(int rating) {
        if (rating < minRating || rating > maxRating) {
            throw new IllegalArgumentException("Rating must be between " + minRating + " and " + maxRating);
        }
        if (ratingCount > 1) {
            ratingAverage = (ratingAverage * ratingCount - rating) / --ratingCount;
        } else {
            ratingAverage = noRating;
            ratingCount = 0;
        }
    }

    public Review getReview(UUID userID) {
        for (Review review : reviews) {
            if (Objects.equals(review.getUserID(), userID)) {
                return review;
            }
        }
        return null;
    }

    public boolean hasReviewFrom(UUID userID) {
        return getReview(userID) != null;
    }

    public boolean putReview(Review review) {
        if (hasReviewFrom(review.getUserID())) {
            return false;
        }
        return reviews.add(review);
    }

    public boolean removeReview(Review review) {
        return reviews.removeIf(r -> Objects.equals(r.getUserID(), review.getUserID()));
    }

    public List<Review> getReviews() {
        return new ArrayList<>(reviews);
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = new ArrayList<>();
        for (Review review : reviews) {
            putReview(review);
        }
    }

    public String describe() {
        return "id=" + uuid + ", title='" + title + "', releaseYear=" + releaseYear +
                ", duration=" + duration + " min, genres=" + genres + ", director='" + directorName + "'" +
                ", cast=" + cast + ", keywords=" + keywords + ", rating=" + (ratingCount > 0 ? ratingAverage : "none") +
                " (" + ratingCount + " reviews)";
    }

    @Override
    public String toString() {
        return "Movie{" + describe() + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Movie movie)) return false;
        return Objects.equals(uuid, movie.uuid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid);
    }
}

