package ch.unil.doplab.cinerate.ui;

import ch.unil.doplab.cinerate.domain.Movie;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CuratedFeaturesTest {
    @Test
    void namesMatchAccentsWhitespaceAndCaseButUnknownPeopleKeepInitials() {
        var curated = new CuratedFeatures();
        assertEquals("Timothée Chalamet", curated.profile("  TIMOTHEE CHALAMET ").get("name"));
        assertEquals(curated.profile("Timothée Chalamet"), curated.profile("Timothee Chalamet"));
        assertTrue(curated.profile(null).isEmpty());
        assertTrue(curated.profile("Unknown actor").isEmpty());
    }
    @Test
    void directorProfilesUseTheirRoleAndNormalizeNames() {
        var curated = new CuratedFeatures();
        assertEquals("Director", curated.profile("  DENIS   VILLENEUVE ").get("role"));
        assertEquals("Actor", curated.profile("Zendaya").get("role"));
        assertTrue(curated.profile("Christopher Nolan").get("bio").contains("Inception"));
    }
    @Test
    void eachSelectedPortraitExistsInTheWebApp() {
        var curated = new CuratedFeatures();
        for (var name : new String[]{"Morgan Freeman", "Leonardo DiCaprio", "Christian Bale", "Timothée Chalamet", "Christopher Nolan", "Denis Villeneuve", "Frank Darabont", "Francis Ford Coppola", "Zendaya", "Florence Pugh", "Robert Pattinson", "Jason Momoa", "Heath Ledger", "Al Pacino", "Tim Robbins", "Marlon Brando"}) {
            String image = curated.profile(name).get("photo");
            assertTrue(java.nio.file.Files.isRegularFile(java.nio.file.Path.of("src/main/webapp" + image)));
        }
    }
}
