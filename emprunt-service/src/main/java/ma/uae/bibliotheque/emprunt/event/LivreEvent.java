package ma.uae.bibliotheque.emprunt.event;

import java.time.Instant;

public record LivreEvent(String type, Long id, String isbn, String titre,
                         String auteur, int stockDisponible, Instant occurredAt) { }