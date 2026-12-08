package ma.uae.bibliotheque.emprunt.dto;

import java.time.LocalDate;

public record ResponseEmpruntDto(Long id, String emprunteur, LocalDate dateEmprunt,
                                 LocalDate dateRetourPrevue, LocalDate dateRetourEffective,
                                 String statut, LivreDto livre) { }