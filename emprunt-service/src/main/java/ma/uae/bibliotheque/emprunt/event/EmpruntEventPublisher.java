package ma.uae.bibliotheque.emprunt.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EmpruntEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EmpruntEventPublisher.class);
    public static final String TOPIC = "bibliotheque.emprunts.v1";

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    public EmpruntEventPublisher(KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(EmpruntEvent event) {
        try {
            // cle Kafka = id du livre : les mouvements de stock d'un meme livre restent ordonnes
            kafka.send(TOPIC, event.livreId().toString(), json.writeValueAsString(event))
                    .whenComplete((result, error) -> {
                        if (error == null) log.info("Kafka : {} emprunt={}", event.type(), event.empruntId());
                        else log.error("Publication Kafka echouee", error);
                    });
        } catch (JsonProcessingException ex) {
            log.error("Serialisation de l'evenement impossible", ex);
        }
    }
}