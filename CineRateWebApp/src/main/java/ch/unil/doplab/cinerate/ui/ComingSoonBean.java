package ch.unil.doplab.cinerate.ui;

import ch.unil.doplab.cinerate.CineRateService;
import ch.unil.doplab.cinerate.domain.Movie;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import java.util.List;
import java.util.Comparator;

@Named
@RequestScoped
public class ComingSoonBean {
    @Inject
    CineRateService theService;
    private List<Movie> movies = List.of();
    private boolean loaded;

    @PostConstruct
    public void init() {
        try {
            movies = selectUpcoming(theService.getAllMovies());
            loaded = true;
        } catch (WebApplicationException | ProcessingException e) {
            loaded = false;
        }
    }

    static List<Movie> selectUpcoming(List<Movie> movies) {
        return movies.stream().filter(Movie::isUpcoming)
                .sorted(Comparator.comparing(Movie::getReleaseDate,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparingInt(Movie::getReleaseYear).thenComparing(Movie::getTitle))
                .toList();
    }

    public List<Movie> getMovies() { return movies; }
    public boolean isLoaded() { return loaded; }
}
