package org.example.demoday1.user.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.demoday1.user.application.dto.AuthEventMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class BookingProducerService {
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    public BookingProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendAuthEventMessage(AuthEventMessage message) {
        try {
            String json = new ObjectMapper().writeValueAsString(message);
            kafkaTemplate.send("auth-event-topic", json);
            System.out.println("Auth event message sent to topic: " + json);
        }catch (Exception e) {
            e.printStackTrace();
        }

    }
}
