package org.example.demoday1.product.application.dto;

import org.example.demoday1.product.domain.SizeType;

import java.math.BigDecimal;
import java.util.UUID;

public record SaveProductDTO(
        String name,
        BigDecimal price,
        Integer quantity,
        String productType,
        Integer warranty,
        Integer power,
        String image,
        SizeType size,
        String material,
        UUID categoryId
) {
}
