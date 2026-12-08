package ma.uae.bibliotheque.livre.service;

import ma.uae.bibliotheque.livre.dto.RequestLivreDto;
import ma.uae.bibliotheque.livre.dto.ResponseLivreDto;
import ma.uae.bibliotheque.livre.entity.Livre;
import ma.uae.bibliotheque.livre.event.LivreEvent;
import ma.uae.bibliotheque.livre.mapper.LivreMapper;
import ma.uae.bibliotheque.livre.repository.LivreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class LivreService {

    private static final Logger log = LoggerFactory.getLogger(LivreService.class);

    private final LivreRepository repository;
    private final LivreMapper mapper;
    private final ApplicationEventPublisher events;

    public LivreService(LivreRepository repository, LivreMapper mapper,
                        ApplicationEventPublisher events) {
        this.repository = repository;
        this.mapper = mapper;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<ResponseLivreDto> all() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ResponseLivreDto byId(Long id) {
        return mapper.toDto(find(id));
    }

    @Transactional
    public ResponseLivreDto create(RequestLivreDto dto) {
        if (repository.existsByIsbn(dto.isbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ISBN deja utilise");
        }
        Livre livre = repository.save(mapper.toEntity(dto));
        events.publishEvent(event("LIVRE_CREATED", livre));
        return mapper.toDto(livre);
    }

    @Transactional
    public ResponseLivreDto update(Long id, RequestLivreDto dto) {
        Livre livre = find(id);
        if (repository.existsByIsbnAndIdNot(dto.isbn(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ISBN deja utilise");
        }
        mapper.updateEntity(livre, dto);
        repository.save(livre);
        events.publishEvent(event("LIVRE_UPDATED", livre));
        return mapper.toDto(livre);
    }

    @Transactional
    public void delete(Long id) {
        Livre livre = find(id);
        repository.delete(livre);
        events.publishEvent(event("LIVRE_DELETED", livre));
    }

    // Appele par le consommateur Kafka quand un emprunt est cree ou rendu
    @Transactional
    public void ajusterStock(String type, Long livreId) {
        Livre livre = repository.findById(livreId).orElse(null);
        if (livre == null) {
            log.warn("Evenement {} ignore : livre {} introuvable", type, livreId);
            return;
        }
        switch (type) {
            case "EMPRUNT_CREATED" -> {
                if (livre.getStockDisponible() > 0) {
                    livre.setStockDisponible(livre.getStockDisponible() - 1);
                } else {
                    log.warn("Stock deja a 0 pour le livre {}", livreId);
                }
            }
            case "EMPRUNT_RETURNED" -> {
                if (livre.getStockDisponible() < livre.getStockTotal()) {
                    livre.setStockDisponible(livre.getStockDisponible() + 1);
                }
            }
            default -> {
                log.warn("Type d'evenement inconnu : {}", type);
                return;
            }
        }
        repository.save(livre);
        events.publishEvent(event("LIVRE_UPDATED", livre));
        log.info("Stock mis a jour : livre {} -> {} disponible(s)", livreId, livre.getStockDisponible());
    }

    private Livre find(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre absent"));
    }

    private LivreEvent event(String type, Livre l) {
        return new LivreEvent(type, l.getId(), l.getIsbn(), l.getTitre(),
                l.getAuteur(), l.getStockDisponible(), Instant.now());
    }
}