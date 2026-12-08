package ma.uae.bibliotheque.emprunt.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ma.uae.bibliotheque.emprunt.entity.LivreSnapshot;
import ma.uae.bibliotheque.emprunt.repository.LivreSnapshotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class LivreEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(LivreEventConsumer.class);

    private final LivreSnapshotRepository repository;
    private final ObjectMapper json;

    public LivreEventConsumer(LivreSnapshotRepository repository, ObjectMapper json) {
        this.repository = repository;
        this.json = json;
    }

    @KafkaListener(topics = "bibliotheque.livres.v1", groupId = "emprunt-livre-projection")
    @Transactional
    public void consume(String message) throws JsonProcessingException {
        LivreEvent event = json.readValue(message, LivreEvent.class);
        if (event.id() == null) {
            throw new IllegalArgumentException("Identifiant de livre absent");
        }
        switch (event.type()) {
            case "LIVRE_CREATED", "LIVRE_UPDATED" -> {
                LivreSnapshot snapshot = repository.findById(event.id())
                        .orElseGet(LivreSnapshot::new);
                snapshot.setId(event.id());
                snapshot.setIsbn(event.isbn());
                snapshot.setTitre(event.titre());
                snapshot.setAuteur(event.auteur());
                snapshot.setStockDisponible(event.stockDisponible());
                snapshot.setActive(true);
                repository.save(snapshot);
            }
            case "LIVRE_DELETED" -> repository.findById(event.id()).ifPresent(l -> {
                l.setActive(false);      // on garde la trace pour l'historique des emprunts
                l.setStockDisponible(0);
                repository.save(l);
            });
            default -> throw new IllegalArgumentException(
                    "Evenement inconnu : " + event.type());
        }
        log.info("Projection livre actualisee : {} / {}", event.type(), event.id());
    }
}