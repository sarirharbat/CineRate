package ch.unil.doplab.cinerate.ui;

import jakarta.inject.Named;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Map;
import java.util.HashMap;
import java.util.Locale;
import java.text.Normalizer;

/** Saved editorial metadata, independent from user-generated review totals. */
@Named
@ApplicationScoped
public class CuratedFeatures {
    private static final Map<String, Map<String, String>> PEOPLE = new HashMap<>(Map.of(
        "leonardo dicaprio", person("Leonardo DiCaprio", "leo",
            "Leonardo DiCaprio is an American actor whose films range from Titanic and Inception to collaborations with Martin Scorsese. His performances include The Wolf of Wall Street and Killers of the Flower Moon. He won the leading actor Oscar for The Revenant.",
            "https://en.wikipedia.org/wiki/Leonardo_DiCaprio"),
        "morgan freeman", person("Morgan Freeman", "freeman",
            "Morgan Freeman is an American actor known for his distinctive voice and roles in The Shawshank Redemption, Se7en and the Dark Knight trilogy. His career spans stage, television and film, including an Academy Award-winning supporting performance in Million Dollar Baby.",
            "https://en.wikipedia.org/wiki/Morgan_Freeman"),
        "christian bale", person("Christian Bale", "bale",
            "Christian Bale is a British actor known for physically demanding character roles. He played Bruce Wayne in Christopher Nolan’s Dark Knight trilogy, starred in American Psycho and won a supporting actor Oscar for The Fighter.",
            "https://en.wikipedia.org/wiki/Christian_Bale"),
        "timothee chalamet", person("Timothée Chalamet", "chalamet",
            "Timothée Chalamet is an American and French actor. His films include Call Me by Your Name, Lady Bird and Wonka. He plays Paul Atreides in Denis Villeneuve’s Dune films and portrayed Bob Dylan in A Complete Unknown.",
            "https://en.wikipedia.org/wiki/Timoth%C3%A9e_Chalamet")));

    static {
        PEOPLE.put("christopher nolan", person("Christopher Nolan", "nolan", "Christopher Nolan is a director, screenwriter and producer known for intricate stories and large-scale filmmaking. His work includes Memento, the Dark Knight trilogy, Inception, Interstellar and Oppenheimer.", "https://www.festival-cannes.com/en/p/christopher-nolan/", "Director"));
        PEOPLE.put("denis villeneuve", person("Denis Villeneuve", "villeneuve", "Denis Villeneuve is a Canadian filmmaker who began his career in Quebec cinema. His films include Incendies, Prisoners, Arrival and Blade Runner 2049. He also directs the Dune adaptations, bringing Frank Herbert’s science-fiction world to the screen.", "https://en.wikipedia.org/wiki/Denis_Villeneuve", "Director"));
        PEOPLE.put("frank darabont", person("Frank Darabont", "darabont", "Frank Darabont is a director and screenwriter whose work includes several adaptations of Stephen King stories. He directed The Shawshank Redemption, The Green Mile and The Mist, and developed the television adaptation of The Walking Dead.", "https://entertainment.ie/person/frank-darabont/", "Director"));
        PEOPLE.put("francis ford coppola", person("Francis Ford Coppola", "coppola", "Francis Ford Coppola is an American director, writer and producer. His films include the Godfather trilogy, The Conversation and Apocalypse Now. He co-founded American Zoetrope and has supported generations of independent filmmakers.", "https://www.afi.com/laa/francis-ford-coppola/", "Director"));
        PEOPLE.put("zendaya", person("Zendaya", "zendaya", "Zendaya is an American actor and singer. Her screen work includes Euphoria, the Spider-Man films and Challengers. In Denis Villeneuve’s Dune films, she plays Chani, a Fremen warrior whose story is closely linked to Paul Atreides.", "https://www.biography.com/actors/zendaya", "Actor"));
        PEOPLE.put("florence pugh", person("Florence Pugh", "pugh", "Florence Pugh is a British actor whose films include Lady Macbeth, Midsommar and Little Women. She also plays Yelena Belova in Marvel films and Princess Irulan in Denis Villeneuve’s Dune adaptations.", "https://en.wikipedia.org/wiki/Florence_Pugh", "Actor"));
        PEOPLE.put("robert pattinson", person("Robert Pattinson", "pattinson", "Robert Pattinson is an English actor whose films range from the Twilight series to Good Time and The Lighthouse. He also stars in Tenet and plays Bruce Wayne in The Batman.", "https://en.wikipedia.org/wiki/Robert_Pattinson", "Actor"));
        PEOPLE.put("jason momoa", person("Jason Momoa", "momoa", "Jason Momoa is an American actor and producer. He is known for playing Khal Drogo in Game of Thrones and Arthur Curry in Aquaman. In the Dune films, he plays Duncan Idaho, a skilled fighter loyal to House Atreides.", "https://en.wikipedia.org/wiki/Jason_Momoa", "Actor"));
        PEOPLE.put("heath ledger", person("Heath Ledger", "ledger", "Heath Ledger was an Australian actor whose films include 10 Things I Hate About You, A Knight’s Tale and Brokeback Mountain. His portrayal of the Joker in The Dark Knight earned him a posthumous Academy Award.", "https://en.wikipedia.org/wiki/Heath_Ledger", "Actor"));
        PEOPLE.put("al pacino", person("Al Pacino", "pacino", "Al Pacino is an American actor known for his work on stage and screen. His films include The Godfather, Serpico, Scarface and Heat. His performance in Scent of a Woman earned him the Academy Award for leading actor.", "https://en.wikipedia.org/wiki/Al_Pacino", "Actor"));
        PEOPLE.put("tim robbins", person("Tim Robbins", "robbins", "Tim Robbins is an American actor and filmmaker. He plays Andy Dufresne in The Shawshank Redemption and directed Dead Man Walking. His supporting performance in Mystic River earned him an Academy Award.", "https://en.wikipedia.org/wiki/Tim_Robbins", "Actor"));
        PEOPLE.put("marlon brando", person("Marlon Brando", "brando", "Marlon Brando was an American actor whose performances influenced generations of screen actors. His films include A Streetcar Named Desire, On the Waterfront and The Godfather, in which he plays Vito Corleone.", "https://www.biography.com/people/marlon-brando-9224306", "Actor"));
    }

    private static Map<String, String> person(String name, String file, String bio, String source) {
        return person(name, file, bio, source, "Actor");
    }
    private static Map<String, String> person(String name, String file, String bio, String source, String role) {
        return Map.of("role", role, "name", name, "photo", "/resources/images/people/" + file + (file.equals("freeman") ? ".png" : ".jpg"), "bio", bio, "source", source);
    }
    public Map<String, String> profile(String name) {
        if (name == null) return Map.of();
        String key = Normalizer.normalize(name.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        return PEOPLE.getOrDefault(key, Map.of());
    }
}
