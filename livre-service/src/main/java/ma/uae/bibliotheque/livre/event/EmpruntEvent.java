package ma.uae.bibliotheque.livre.event;

import java.time.Instant;

public record EmpruntEvent(String type, Long empruntId, Long livreId, Instant occurredAt) { }