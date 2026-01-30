package org.example.demoday1.booking.application;

import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.example.demoday1.account.domain.Account;
import org.example.demoday1.account.repository.JpaCustomerRepository;
import org.example.demoday1.order.domain.Order;
import org.example.demoday1.order.persentation.JpaOrderRepository;
import org.example.demoday1.orderItem.application.OrderItemService;
import org.example.demoday1.orderItem.application.dto.OrderItemRequest;
import org.example.demoday1.sharedkernel.service.Response;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class AccountSearchFullCSVWriter {

    private final JpaOrderRepository jpaOrderRepository;
    private final JpaCustomerRepository jpaCustomerRepository;
    private final OrderItemService orderItemService;

    public void importCSV(MultipartFile file){
        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {

            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .build();

            Iterable<CSVRecord> records = format.parse(reader);


            for (CSVRecord record : records) {

                Long accountId = Long.parseLong(record.get("customerId"));
                Account account = jpaCustomerRepository.findById(accountId)
                        .orElseThrow(() -> new RuntimeException("Account không tồn tại: " + accountId));

                Order order = new Order();
                order.setAccount(account);
                order.setTotalAmount(new BigDecimal(record.get("totalAmount")));
                order.setTransactionDate(LocalDateTime.parse(record.get("transactionDate"), DateTimeFormatter.ISO_DATE_TIME));

                Order savedOrder = jpaOrderRepository.save(order);

                // Tạo OrderItem
                UUID productId = UUID.fromString(record.get("productId"));
                int quantity = Integer.parseInt(record.get("quantity"));
                BigDecimal price = new BigDecimal(record.get("price"));

                orderItemService.createOrderItem(
                        new OrderItemRequest(
                                savedOrder.getPublicId(),
                                productId,
                                quantity,
                                price
                        )
                );
            }
            Response.success("Import thành công toàn bộ Order + OrderItem");
        } catch (Exception e) {
            Response.badRequest(e.getMessage());
        }
    }

}
