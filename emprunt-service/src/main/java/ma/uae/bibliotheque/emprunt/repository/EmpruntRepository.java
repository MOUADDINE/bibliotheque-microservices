package ma.uae.bibliotheque.emprunt.repository;

import ma.uae.bibliotheque.emprunt.entity.Emprunt;
import ma.uae.bibliotheque.emprunt.entity.StatutEmprunt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {
    List<Emprunt> findByEmprunteur(String emprunteur);
    boolean existsByLivreIdAndEmprunteurAndStatut(Long livreId, String emprunteur,
                                                  StatutEmprunt statut);
}