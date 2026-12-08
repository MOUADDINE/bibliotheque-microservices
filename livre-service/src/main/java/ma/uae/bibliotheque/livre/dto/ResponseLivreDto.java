package ma.uae.bibliotheque.livre.dto;

public record ResponseLivreDto(Long id, String titre, String auteur,
                               String isbn, int stockTotal, int stockDisponible) { }