package ma.uae.bibliotheque.emprunt.dto;

public record LivreDto(Long id, String isbn, String titre, String auteur,
                       int stockDisponible, boolean active) { }