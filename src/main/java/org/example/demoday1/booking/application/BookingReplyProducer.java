package org.example.demoday1.booking.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.demoday1.booking.application.dto.AuthEventMessage;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class BookingReplyProducer {
    KafkaTemplate<String, String> kafkaTemplate;
    public BookingReplyProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendReply(AuthEventMessage message) {
        try {
            message.setMessage("Booking Reply");
            String json = new ObjectMapper().writeValueAsString(message);
            kafkaTemplate.send("booking-reply-topic", json);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
