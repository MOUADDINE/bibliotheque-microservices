package ma.uae.bibliotheque.livre.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ma.uae.bibliotheque.livre.service.LivreService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EmpruntEventConsumer {

    private final LivreService livreService;
    private final ObjectMapper json;

    public EmpruntEventConsumer(LivreService livreService, ObjectMapper json) {
        this.livreService = livreService;
        this.json = json;
    }

    @KafkaListener(topics = "bibliotheque.emprunts.v1", groupId = "livre-emprunt-listener")
    public void consume(String message) throws JsonProcessingException {
        EmpruntEvent event = json.readValue(message, EmpruntEvent.class);
        livreService.ajusterStock(event.type(), event.livreId());
    }
}