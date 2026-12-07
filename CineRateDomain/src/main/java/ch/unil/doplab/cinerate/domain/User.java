package ch.unil.doplab.cinerate.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.*;

// Elias Mounerat
// Phase 3 : un utilisateur = une ligne de la table "users"
@Entity
@Table(name = "users")
public class User {

    @Id
    @Convert(converter = UUIDConverter.class)
    @Column(name = "uuid", length = 36)
    private UUID uuid;
    @Column(name = "first_name")
    private String firstName;
    @Column(name = "last_name")
    private String lastName;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(length = 100)
    private String password;
    private String email;
    private String role;
    @Column(name = "registration_date")
    private LocalDate registrationDate;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_watchlist", joinColumns = @JoinColumn(name = "user_uuid"))
    @Convert(converter = UUIDConverter.class)
    @Column(name = "movie_uuid", length = 36)
    private Set<UUID> watchlist;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_watched", joinColumns = @JoinColumn(name = "user_uuid"))
    @Convert(converter = UUIDConverter.class)
    @Column(name = "movie_uuid", length = 36)
    private Set<UUID> watchedMovies;

    // Les critiques écrites par l'utilisateur : c'est la table "reviews" qui garde le lien (colonne user_uuid)
    @OneToMany(mappedBy = "user", fetch = FetchType.EAGER)
    private List<Review> reviews;

    public User() {
        this(null, null, null, null, null);
    }

    public User(String firstName, String lastName, String email, String username, String password) {
        this(null, firstName, lastName, email, username, password);
    }

    public User(UUID uuid, String firstName, String lastName, String email, String username, String password) {
        this(uuid, firstName, lastName, email, username, password, Utils.memberRole);
    }

    public User(UUID uuid, String firstName, String lastName, String email, String username, String password, String role) {
        this.uuid = uuid;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.username = username;
        this.password = password;
        this.role = role;
        this.registrationDate = LocalDate.now();
        this.watchlist = new HashSet<>();
        this.watchedMovies = new HashSet<>();
        this.reviews = new ArrayList<>();
    }

    public void replaceWith(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }
        this.firstName = user.firstName;
        this.lastName = user.lastName;
        this.email = user.email;
        this.username = user.username;
        if (user.password != null) {
            this.password = user.password;
        }
        this.watchlist = new HashSet<>(user.watchlist);
        this.watchedMovies = new HashSet<>(user.watchedMovies);
    }

    public void mergeWith(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }
        if (user.firstName != null) {
            this.firstName = user.firstName;
        }
        if (user.lastName != null) {
            this.lastName = user.lastName;
        }
        if (user.email != null) {
            this.email = user.email;
        }
        if (user.username != null) {
            this.username = user.username;
        }
        if (user.password != null) {
            this.password = user.password;
        }
        if (!user.watchlist.isEmpty()) {
            this.watchlist.addAll(user.watchlist);
        }
        if (!user.watchedMovies.isEmpty()) {
            this.watchedMovies.addAll(user.watchedMovies);
        }
    }

    public UUID getUUID() {
        return uuid;
    }

    public void setUUID(UUID uuid) {
        this.uuid = uuid;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFullName() {
        return this.firstName + " " + this.lastName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean checkPassword(String plainPassword) {
        return Utils.checkPassword(plainPassword, password);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isAdmin() {
        return Utils.adminRole.equals(role);
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public List<UUID> getWatchlist() {
        return new ArrayList<>(watchlist);
    }

    public void setWatchlist(List<UUID> watchlist) {
        this.watchlist = new HashSet<>(watchlist);
    }

    public List<UUID> getWatchedMovies() {
        return new ArrayList<>(watchedMovies);
    }

    public void setWatchedMovies(List<UUID> watchedMovies) {
        this.watchedMovies = new HashSet<>(watchedMovies);
    }

    public void addToWatchlist(UUID movieID) {
        if (watchlist.contains(movieID)) {
            throw new IllegalStateException("Movie " + movieID + " is already in the watchlist of " + username);
        }
        watchlist.add(movieID);
    }

    public void removeFromWatchlist(UUID movieID) {
        if (!watchlist.contains(movieID)) {
            throw new IllegalStateException("Movie " + movieID + " is not in the watchlist of " + username);
        }
        watchlist.remove(movieID);
    }

    public void markAsWatched(UUID movieID) {
        if (!watchlist.contains(movieID)) {
            throw new IllegalStateException("Movie " + movieID + " is not in the watchlist of " + username);
        }
        watchlist.remove(movieID);
        watchedMovies.add(movieID);
    }

    public void markAsUnwatched(UUID movieID) {
        watchedMovies.remove(movieID);
    }

    public boolean isInWatchlist(UUID movieID) {
        return watchlist.contains(movieID);
    }

    public boolean hasWatched(UUID movieID) {
        return watchedMovies.contains(movieID);
    }

    public Review getReview(UUID movieID) {
        for (Review review : reviews) {
            if (Objects.equals(review.getMovieID(), movieID)) {
                return review;
            }
        }
        return null;
    }

    public boolean hasReviewed(UUID movieID) {
        return getReview(movieID) != null;
    }

    public boolean putReview(Review review) {
        if (hasReviewed(review.getMovieID())) {
            return false;
        }
        return reviews.add(review);
    }

    public boolean removeReview(Review review) {
        return reviews.removeIf(r -> Objects.equals(r.getMovieID(), review.getMovieID()));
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
        return "id=" + this.uuid + ", firstName='" + this.firstName + "', lastName='" + this.lastName + "'" +
                ", username='" + this.username + "', email='" + this.email + "', role='" + this.role + "'" +
                ", registrationDate=" + this.registrationDate + ", watchlist=" + this.watchlist +
                ", watchedMovies=" + this.watchedMovies + ", reviews=" + this.reviews.size();
    }

    public String toString() {
        return this.getClass().getSimpleName() + "{" + this.describe() + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return Objects.equals(uuid, user.uuid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid);
    }
}

