package ma.uae.bibliotheque.emprunt.controller;

import ma.uae.bibliotheque.emprunt.dto.LivreDto;
import ma.uae.bibliotheque.emprunt.repository.LivreSnapshotRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalogue")
public class CatalogueController {

    private final LivreSnapshotRepository repository;

    public CatalogueController(LivreSnapshotRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<LivreDto> catalogue() {
        return repository.findAll().stream()
                .map(l -> new LivreDto(l.getId(), l.getIsbn(), l.getTitre(),
                        l.getAuteur(), l.getStockDisponible(), l.isActive()))
                .toList();
    }
}