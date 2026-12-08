package ma.uae.bibliotheque.livre.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record RequestLivreDto(@NotBlank String titre,
                              @NotBlank String auteur,
                              @NotBlank String isbn,
                              @Min(0) int stockTotal) { }