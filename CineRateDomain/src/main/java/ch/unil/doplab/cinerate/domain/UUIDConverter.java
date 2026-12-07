package ch.unil.doplab.cinerate.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.UUID;

// Elias Mounerat
// Phase 3 : range chaque UUID comme un texte lisible dans MySQL
// (ex. "10000000-0000-0000-0000-000000000001") au lieu d'une suite d'octets illisible.
@Converter(autoApply = true)
public class UUIDConverter implements AttributeConverter<UUID, String> {

    @Override
    public String convertToDatabaseColumn(UUID uuid) {
        return uuid == null ? null : uuid.toString();
    }

    @Override
    public UUID convertToEntityAttribute(String text) {
        return text == null ? null : UUID.fromString(text);
    }
}
