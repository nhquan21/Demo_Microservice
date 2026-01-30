package org.example.demoday1.product.application.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

public record DisplayCardProduct (
        String name,
        Integer quantity,
        Integer warranty,
        Integer power,
        String image,
        String size,
        String material,
        BigDecimal price,
        UUID publicId,
        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime createdDate
){
}
