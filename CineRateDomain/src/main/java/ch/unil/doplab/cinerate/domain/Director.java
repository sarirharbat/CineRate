package ch.unil.doplab.cinerate.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.UUID;

// Elias Mounerat
@Entity
@Table(name = "directors")
public class Director extends Person {

    public Director() {
        super();
    }

    public Director(String firstName, String lastName) {
        this(null, firstName, lastName, null, null);
    }

    public Director(String firstName, String lastName, LocalDate birthDate, String nationality) {
        this(null, firstName, lastName, birthDate, nationality);
    }

    public Director(UUID uuid, String firstName, String lastName, LocalDate birthDate, String nationality) {
        super(uuid, firstName, lastName, birthDate, nationality);
    }

    public boolean hasDirected(UUID movieID) {
        return hasMovie(movieID);
    }
}

