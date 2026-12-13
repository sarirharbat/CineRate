package ch.unil.doplab.cinerate.domain;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

// Elias Mounerat
// Phase 3 : au démarrage du service, on remplit la base si elle est vide.
// (On ne peut pas le faire dans un @PostConstruct, car @Transactional n'y fonctionne pas.)
@ApplicationScoped
public class StartupLoader {

    @Inject
    private ApplicationState state;

    @Inject
    private ReleaseHighlightsImporter releases;

    @Inject
    private DemoRatingsLoader demoRatings;

    public void onStart(@Observes @Initialized(ApplicationScoped.class) Object event) {
        state.populateIfEmpty();
        releases.synchronize();
        demoRatings.load();
    }
}
