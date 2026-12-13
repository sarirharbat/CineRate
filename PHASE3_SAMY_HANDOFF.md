# Samy: Phase 3 presentation fixes

## Changes to shared sections

- Elias: `Home.xhtml` shows vote counts and explains that scores include generated demo reviews. Homepage posters now use their original 2:3 portrait shape through scoped rules in `catalogue.css`.
- Klisman: `HomeBean` now actually excludes movies with fewer than three votes from the top-rated list. Previously the code sorted them lower but could still include them. Ties still use vote count and then title.
- Klisman: `MovieDisplay` uses "Unrated" instead of "New" for films without CineRate reviews. The shared `MovieCard.xhtml` now shows the vote count and a score tooltip. Catalogue copy explains the score source.
- Samy / Elias: My Reviews retains PrimeFaces `p:dataTable` and `p:rating`. Its appearance matches the site, the ten stars stay in one row, the numeric /10 value is clear, actions are spaced and deletion asks for confirmation.
- Momo: no service-client or authentication changes in this patch.

## Local Docker startup fix already made on Samy's Mac

`docker-compose.yml`: add `hostname: cinerate-server` under `payara:`. This resolved the observed startup `UnknownHostException`. That existing local edit is deliberately not part of this patch.

## Validation

- Domain: 58 tests passed.
- Web application: 8 tests passed, including ranking eligibility and tie-breaking checks.
- All edited XHTML files parsed as XML; `git diff --check` passed.
- Built the WebApp WAR. Browser layout and actions still need checking on the running Mac deployment; no live Mac browser inspection was performed here.

## After deployment

1. Home: full portrait posters and visible vote counts.
2. Catalogue/watchlist/detail cards: no-vote films say "Unrated".
3. My Reviews: numeric rating, ten stars in one row, edit link works, delete can be cancelled.
4. Keep the current MySQL volume. This patch does not alter the database or generated scores.

## Coming Soon and review filters (second patch)

- Samy: My Reviews now searches movie titles and comments, combines that search with a minimum /10 rating, shows the filtered count, and paginates at 10/20/50 rows. Changing or clearing a filter returns the table to page one.
- Klisman / Elias: public Coming Soon page and homepage preview, navigation links, portrait cards, dated release information and countdowns. MovieDetail keeps the usual synopsis, cast/director and watchlist flow. Upcoming films show the release date instead of a community score. Shrek 5 uses the existing title fallback because no poster is bundled for it.
- Elias: four nullable movie columns hold release_date, release_region, release_source and release_checked_on. Run tools/migrate-release-dates.sql on an existing database before deploying the new service. The migration does not delete or replace any rows. Existing year-only movies retain their previous availability.
- Elias / Momo: ReleaseHighlightsImporter runs after populateIfEmpty, adding missing titles and their cast/directors once. Existing titles receive release metadata only; IDs, ratings, reviews and watchlists remain unchanged. The selection is bundled and verified, with no external API call required on startup.
- Samy / Elias: Review.post and Review.edit reject unreleased films before changing data. ApplicationState also rejects marking an unreleased film as watched. Web forms hide these actions; saving to a watchlist remains available. Availability changes at midnight Europe/Zurich on the stored release date.
- No original seed counts or generated scores were changed. Four missing titles are added to a catalogue that does not already contain them: Dune: Part Three, Avengers: Doomsday, Shrek 5 and Clayface. Only the future titles appear in Coming Soon; Clayface is a normal searchable released film.

### Verified release selection

Dates are CH Romande, checked 12 December 2026. This is a small curated selection, not live cinema listings. Dates can change; refresh release-highlights.json when needed.

| Title | Release | Primary source |
| --- | --- | --- |
| Dune: Part Three | 16 December 2026 | https://www.pathe.ch/en/films/dune-part-three-40054 and https://www.dunemovie.com/ |
| Avengers: Doomsday | 16 December 2026 | https://www.pathe.ch/en/films/avengers-doomsday-42287 and https://movies.disney.com/avengers-doomsday |
| Shrek 5 | 30 June 2027 | https://fr.universalpictures.ch/release and Universal Switzerland's official teaser https://www.youtube.com/watch?v=9pyoJx9CvaE |
| Clayface | 21 October 2026 | https://www.pathe.ch/en/films/clayface-40536 and https://www.dc.com/movies/clayface-2026 |

Poster files are unmodified promotional artwork, copied locally for reliable demo loading. Dune/Clayface artwork is from the linked Pathé pages; Avengers artwork is from the linked Disney page. Copyright belongs to the studios. Shrek's synopsis identifies confirmed returning characters/voice cast and says that further plot details are not announced; no invented plot is included.

### Second patch validation

- Domain: 60 tests passed, including release-day boundary and premature review rejection without mutations.
- Service: 13 passed, 31 pre-existing tests skipped. A new EclipseLink/H2 integration test imports twice, closes/reopens the persistence context and verifies saved release metadata/cast, an existing review and a watchlist entry. JSON-B round-trip of LocalDate metadata also passes. H2 is a test dependency only; production remains MySQL.
- WebApp: 11 tests passed, including combined review filters, missing comments/dates, pagination offset reset and upcoming selection/countdown.
- All three Maven builds passed. Edited XHTML parses as XML; git diff --check passed.
- No live browser inspection or Docker/MySQL execution was performed on Samy's Mac. The install script makes a MySQL backup, runs the nullable-column migration and deploys both rebuilt WARs. The running site still needs the manual checks below.

### Manual checks after the second deployment

1. Log in again after the server restart. Confirm the existing Nul review and all saved films remain.
2. My Reviews: search by title/comment, combine with minimum rating, clear filters; with >10 reviews check paging and changing a filter while on page two.
3. Open Coming Soon while logged out. Open Dune: Part Three: date, story and cast are present; no rating form or watched button appears.
4. Log in, save Dune to the watchlist, reload and check it is still there. Remove/save still works; marking as watched is unavailable until release.
5. Search Clayface in Catalogue and open it. It is released and can be reviewed normally.
6. Restart Payara without deleting volumes; verify the same review and saved Dune remain, and movie count does not grow on every restart.
7. Review git status, keep the local hostname fix, and commit/push the changes before the assignment deadline. Do not commit .idea or database backups.

## Editorial picks and actor portraits (third patch)

WebApp only: four saved homepage picks replace the random-looking homepage ranking presentation. The underlying HomeBean.getTopRated ranking and all community review values remain unchanged. Five IMDb score snapshots are separate labels on selected cards/details, keyed by exact title and year, with source links and a check date. No live API dependency, fabricated votes, database reset or schema migration.

Four actor profiles (DiCaprio, Freeman, Bale, Chalamet) have local portraits and short sourced introductions. Clicking the existing cast link still searches the catalogue, now showing the selected profile above the results. Other people keep their initials. Profiles refresh with search/filter Ajax results. Credits are linked in the page and saved at resources/curated-credits.txt.

This is a limited selection, not full actor coverage or all-movie external ratings. Clayface/Obsession community ratings are deliberately unchanged. Test the home cards, Dune/Inception score labels, and a Chalamet actor link after deployment.

## Correction: CineRate demo ratings, no external score labels

The fourth patch supersedes the IMDb presentation above. The homepage again ranks actual CineRate averages (minimum three votes). All IMDb badges and snapshot values are removed; actor portraits and bios stay.

DemoRatingsLoader adds up to 40 synthetic reviews per selected released film using exact generated user IDs plus generated email verification. Every new comment explicitly says [Generated demo]. It never edits or deletes an existing review, including a review manually written from a generated account. Review.post computes persisted averages/counts normally. Deterministic IDs and existing-review checks prevent duplicates on startup. Future films are skipped. Original 3000+ reviews, all real accounts and watchlists are preserved. A full database backup precedes deployment in the installer.

These seed choices are illustrative demo ratings, not claims about real-world audience opinion. Scores can differ from seed targets because existing votes still count.

## People portrait extension
16 saved profiles (12 actors and 4 directors), covering featured films and the Dune cast. Director cards now show portraits; clicking a covered person shows a biography and available catalogue films. Other credits retain initials. WebApp only: no API key, database or ratings changes.
