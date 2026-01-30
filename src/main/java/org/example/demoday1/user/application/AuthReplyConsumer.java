package org.example.demoday1.user.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.demoday1.user.application.dto.AuthEventMessage;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class AuthReplyConsumer {

    @KafkaListener(topics = "booking-reply-topic",groupId = "auth-service")
    public void receiveReply(String message){
        try {
            AuthEventMessage  authEventMessage = new ObjectMapper().readValue(message, AuthEventMessage.class);
            System.out.println("Received reply from topic: " + authEventMessage.getMessage());
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
