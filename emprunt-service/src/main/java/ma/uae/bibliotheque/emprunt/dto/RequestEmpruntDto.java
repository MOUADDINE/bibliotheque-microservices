package ma.uae.bibliotheque.emprunt.dto;

import jakarta.validation.constraints.NotNull;

public record RequestEmpruntDto(@NotNull Long livreId) { }