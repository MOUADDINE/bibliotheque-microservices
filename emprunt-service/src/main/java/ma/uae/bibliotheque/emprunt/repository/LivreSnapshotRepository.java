package ma.uae.bibliotheque.emprunt.repository;

import ma.uae.bibliotheque.emprunt.entity.LivreSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LivreSnapshotRepository extends JpaRepository<LivreSnapshot, Long> { }