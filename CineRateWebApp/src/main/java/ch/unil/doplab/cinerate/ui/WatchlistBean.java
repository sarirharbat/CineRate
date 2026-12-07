package ch.unil.doplab.cinerate.ui;

import ch.unil.doplab.cinerate.CineRateService;
import ch.unil.doplab.cinerate.domain.Movie;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.annotation.PostConstruct;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Named
@ViewScoped
public class WatchlistBean implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private CineRateService theService;

    @Inject
    private UserBean userBean;

    private List<Movie> watchlist = new ArrayList<>();
    private List<Movie> watchedMovies = new ArrayList<>();
    private String message;
    private String watchlistSearch = "";
    private List<Movie> availableMovies = new ArrayList<>();
    private String selectedMovieId;

    @PostConstruct
    public void load() {
        watchlist = new ArrayList<>();
        watchedMovies = new ArrayList<>();

        if (userBean.getUUID() == null) {
            message = "Please log in first.";
            return;
        }

        try {
            String userId = userBean.getUUID().toString();

            for (UUID id : theService.getWatchlist(userId)) {
                watchlist.add(theService.getMovie(id.toString()));
            }

            for (UUID id : theService.getWatchedMovies(userId)) {
                watchedMovies.add(theService.getMovie(id.toString()));
            }
        } catch (Exception e) {
            message = "Could not load your movies. Please try again.";
        }
    }

    public void add(Movie movie) {
        change(movie, "add");
    }

    public void remove(Movie movie) {
        change(movie, "remove");
    }

    public void markWatched(Movie movie) {
        change(movie, "watched");
    }

    public void markUnwatched(Movie movie) {
        change(movie, "unwatched");
    }

    // Elias Mounerat : un film déjà vu revient dans la watchlist
    // (le service l'enlève alors des films vus)
    public void backToWatchlist(Movie movie) {
        change(movie, "add");
    }

    private void change(Movie movie, String action) {
        if (userBean.getUUID() == null) {
            message = "Please log in first.";
            return;
        }

        try {
            String userId = userBean.getUUID().toString();
            String movieId = movie.getUUID().toString();

            boolean success = switch (action) {
                case "add" -> theService.addToWatchlist(userId, movie);
                case "remove" ->
                        theService.removeFromWatchlist(userId, movieId);
                case "watched" ->
                        theService.markAsWatched(userId, movie);
                case "unwatched" ->
                        theService.markAsUnwatched(userId, movieId);
                default -> false;
            };

            message = success
                    ? "Your movie lists have been updated."
                    : "Could not update the movie. Please refresh and try again.";

            load();
        } catch (Exception e) {
            message = "Could not update your movies. Please try again.";
        }
    }

    public List<Movie> getWatchlist() {
        return watchlist;
    }

    public List<Movie> getWatchedMovies() {
        return watchedMovies;
    }

    public String getMessage() {
        return message;
    }
    public List<Movie> getAvailableMovies() {
        return availableMovies;
    }

    public String getSelectedMovieId() {
        return selectedMovieId;
    }

    public void setSelectedMovieId(String selectedMovieId) {
        this.selectedMovieId = selectedMovieId;
    }

    public void addSelectedMovie() {
        for (Movie movie : availableMovies) {
            if (movie.getUUID().toString().equals(selectedMovieId)) {
                add(movie);
                return;
            }
        }
        message = "Please choose a movie.";
    }
    public String getWatchlistSearch() {
        return watchlistSearch;
    }

    public void setWatchlistSearch(String watchlistSearch) {
        this.watchlistSearch = watchlistSearch;
    }

    public List<Movie> getFilteredWatchlist() {
        if (watchlistSearch == null || watchlistSearch.isBlank()) {
            return watchlist;
        }

        String query = watchlistSearch.trim()
                .toLowerCase(java.util.Locale.ROOT);

        return watchlist.stream()
                .filter(movie -> movie.getTitle()
                        .toLowerCase(java.util.Locale.ROOT)
                        .contains(query))
                .toList();
    }}