package ch.unil.doplab.cinerate.ui;

import ch.unil.doplab.cinerate.domain.Movie;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class ComingSoonTest {
    @Test
    void selectionExcludesReleasedFilmsAndSortsNearestDateFirst() {
        var today = LocalDate.now(ZoneId.of("Europe/Zurich"));
        var released = movie("Released", today);
        var near = movie("Near", today.plusDays(1));
        var far = movie("Far", today.plusDays(10));
        assertEquals(List.of(near, far), ComingSoonBean.selectUpcoming(List.of(far, released, near)));
        var display = new MovieDisplay();
        assertEquals("Tomorrow", display.releaseCountdownOn(near, today));
        assertEquals("In 10 days", display.releaseCountdownOn(far, today));
        assertEquals("Released", display.releaseCountdownOn(released, today));
    }
    private Movie movie(String title, LocalDate day) {
        var m = new Movie(title, day.getYear());
        m.setUUID(UUID.randomUUID());
        m.setReleaseDate(day);
        return m;
    }
}
