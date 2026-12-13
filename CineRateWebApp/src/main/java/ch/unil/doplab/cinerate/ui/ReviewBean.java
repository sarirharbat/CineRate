package ch.unil.doplab.cinerate.ui;

import ch.unil.doplab.cinerate.CineRateService;
import ch.unil.doplab.cinerate.domain.Rating;
import ch.unil.doplab.cinerate.domain.Review;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.Locale;

// Samy Hajhouj
@Named
@ViewScoped
public class ReviewBean implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private CineRateService theService;

    @Inject
    private UserBean userBean;

    private List<Review> reviews = new ArrayList<>();
    private String reviewSearch = "";
    private int minimumRating;
    private int first;
    private String movieId;
    private Integer rating = 5;
    private String comment = "";
    private boolean editing;
    private boolean reviewsLoaded;

    @PostConstruct
    public void init() {
        if (!isLoggedIn()) {
            return;
        }

        try {
            reviews = theService.getReviews(userBean.getUUID().toString());
            reviewsLoaded = true;

            movieId = FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getRequestParameterMap()
                    .get("id");

            for (Review review : reviews) {
                if (review.getMovieID() != null
                        && review.getMovieID().toString().equals(movieId)) {
                    rating = review.getRating();
                    comment = review.getComment();
                    editing = true;
                    break;
                }
            }
        } catch (Exception e) {
            showError("Your reviews could not be loaded. Please refresh.");
        }
    }

    public String saveReview() {
        if (!isReady()) {
            showError("Please log in and reopen the movie page.");
            return null;
        }

        if (rating == null || rating < 1 || rating > 10) {
            showError("Choose a rating between 1 and 10.");
            return null;
        }

        String text = comment == null ? "" : comment.trim();
        if (text.length() > 1000) {
            showError("Your comment must not exceed 1000 characters.");
            return null;
        }

        try {
            String userId = userBean.getUUID().toString();
            Review review = new Review(Rating.fromValue(rating), text);

            if (editing) {
                if (!theService.setReview(userId, movieId, review)) {
                    showError("Your review could not be updated.");
                    return null;
                }
            } else {
                theService.addReview(userId, movieId, review);
            }

            successAfterRedirect(editing
                    ? "Your review was updated."
                    : "Your review was submitted.");

            return "MovieDetail?faces-redirect=true&id=" + movieId;
        } catch (Exception e) {
            showError(e.getMessage() == null
                    ? "Your review could not be saved."
                    : e.getMessage());
            return null;
        }
    }

    public String deleteReview(Review review) {
        if (!isLoggedIn() || review == null
                || review.getMovieID() == null
                || !userBean.getUUID().equals(review.getUserID())) {
            showError("You can only delete your own reviews.");
            return null;
        }

        try {
            boolean deleted = theService.deleteReview(
                    userBean.getUUID().toString(),
                    review.getMovieID().toString());

            if (!deleted) {
                showError("Your review could not be deleted.");
                return null;
            }

            successAfterRedirect("Your review was deleted.");
            return "MyReviews?faces-redirect=true";
        } catch (Exception e) {
            showError("Your review could not be deleted. Please try again.");
            return null;
        }
    }

    private void showError(String text) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, text, null));
    }

    private void successAfterRedirect(String text) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.getExternalContext().getFlash().setKeepMessages(true);
        context.addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, text, null));
    }

    public boolean isLoggedIn() {
        return userBean.getUUID() != null;
    }

    public boolean isReady() {
        return isLoggedIn() && reviewsLoaded
                && movieId != null && !movieId.isBlank();
    }

    public List<Review> getReviews() {
        return reviews;
    }

    // Filter the current user's already loaded reviews; never fetch other users' reviews.
    public List<Review> getFilteredReviews() {
        String query = reviewSearch == null ? "" : reviewSearch.trim().toLowerCase(Locale.ROOT);
        return reviews.stream()
                .filter(r -> r.getRating() >= minimumRating)
                .filter(r -> query.isEmpty()
                        || contains(r.getMovieTitle(), query) || contains(r.getComment(), query))
                .sorted(Comparator.comparing(Review::getDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private static boolean contains(String text, String query) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(query);
    }

    public String getReviewSearch() { return reviewSearch; }
    public void setReviewSearch(String value) { reviewSearch = value; first = 0; }
    public int getMinimumRating() { return minimumRating; }
    public void setMinimumRating(int value) { minimumRating = value; first = 0; }
    public int getFirst() { return first; }
    public void setFirst(int value) { first = value; }
    public void clearFilters() { reviewSearch = ""; minimumRating = 0; first = 0; }

    public void resetPage() {
        first = 0;
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null && context.getViewRoot() != null) {
            var component = context.getViewRoot().findComponent("myReviewsForm:reviewsTable");
            if (component instanceof org.primefaces.component.datatable.DataTable table) table.setFirst(0);
        }
    }

    public List<Integer> getRatingOptions() {
        return List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
    }

    public boolean isEditing() {
        return editing;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}