package ma.uae.bibliotheque.livre.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class LivreEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LivreEventPublisher.class);
    public static final String TOPIC = "bibliotheque.livres.v1";

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    public LivreEventPublisher(KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(LivreEvent event) {
        try {
            // la cle Kafka = id du livre : l'ordre des evenements d'un meme livre est conserve
            kafka.send(TOPIC, event.id().toString(), json.writeValueAsString(event))
                    .whenComplete((result, error) -> {
                        if (error == null) log.info("Kafka : {} id={}", event.type(), event.id());
                        else log.error("Publication Kafka echouee", error);
                    });
        } catch (JsonProcessingException ex) {
            log.error("Serialisation de l'evenement impossible", ex);
        }
    }
}