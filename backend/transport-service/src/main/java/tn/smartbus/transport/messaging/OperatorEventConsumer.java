package tn.smartbus.transport.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OperatorEventConsumer {

    private static final Logger log =
        LoggerFactory.getLogger(OperatorEventConsumer.class);

    @KafkaListener(topics = "operator-created")
    public void receive(String message) {
        log.info("Operator event received: {}", message);
    }
}