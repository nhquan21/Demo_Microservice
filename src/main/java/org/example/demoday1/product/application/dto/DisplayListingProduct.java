package org.example.demoday1.product.application.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.example.demoday1.category.domain.Category;
import org.example.demoday1.product.domain.SizeType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record DisplayListingProduct (
        String name,
        BigDecimal price,
        Integer quantity,
        String productType,
        Integer warranty,
        Integer power,
        SizeType size,
        String image,
        String material,
        Category category,
        UUID publicId,
        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime createdDate
){
}
