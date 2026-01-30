package org.example.demoday1.booking.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.demoday1.booking.application.dto.AuthEventMessage;
import org.example.demoday1.order.application.dto.BillOrderEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class BookingConsumer {
    private final BookingReplyProducer  bookingReplyProducer;
    private final AccountSearchFullCSVWriter  accountSearchFullCSVWriter;
    private final ExportOrderXLSX exportOrderXLSX;
    private final ObjectMapper mapper;



    @KafkaListener(topics = "auth-event-topic",groupId = "booking-service")
    public void receiveAuthEventMessage(String jsonMessage) {
        try {
            AuthEventMessage authEventMessage = new ObjectMapper().readValue(jsonMessage, AuthEventMessage.class);
            System.out.println("Booking đã nhận được username: " + authEventMessage.getUsername());
            System.out.println("Message: " + authEventMessage.getMessage());
            bookingReplyProducer.sendReply(authEventMessage);
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    @KafkaListener(topics = "account-search-topic", groupId = "booking-service")
    public void receiveAccountSearchEventMessage(String jsonMessage) {
        try {
            BillOrderEvent event = mapper.readValue(jsonMessage, BillOrderEvent.class);
            System.out.println("Received search event for user: " + event.getCustomerId());
            exportOrderXLSX.export(event);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
