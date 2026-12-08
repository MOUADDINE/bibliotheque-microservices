package ma.uae.bibliotheque.livre.mapper;

import ma.uae.bibliotheque.livre.dto.RequestLivreDto;
import ma.uae.bibliotheque.livre.dto.ResponseLivreDto;
import ma.uae.bibliotheque.livre.entity.Livre;
import org.springframework.stereotype.Component;

@Component
public class LivreMapper {

    public Livre toEntity(RequestLivreDto dto) {
        Livre livre = new Livre();
        livre.setTitre(dto.titre());
        livre.setAuteur(dto.auteur());
        livre.setIsbn(dto.isbn());
        livre.setStockTotal(dto.stockTotal());
        livre.setStockDisponible(dto.stockTotal()); // au depart, tout est disponible
        return livre;
    }

    public void updateEntity(Livre livre, RequestLivreDto dto) {
        int emprunte = livre.getStockTotal() - livre.getStockDisponible();
        livre.setTitre(dto.titre());
        livre.setAuteur(dto.auteur());
        livre.setIsbn(dto.isbn());
        livre.setStockTotal(dto.stockTotal());
        // on conserve le nombre d'exemplaires deja empruntes
        livre.setStockDisponible(Math.max(0, dto.stockTotal() - emprunte));
    }

    public ResponseLivreDto toDto(Livre livre) {
        return new ResponseLivreDto(livre.getId(), livre.getTitre(), livre.getAuteur(),
                livre.getIsbn(), livre.getStockTotal(), livre.getStockDisponible());
    }
}