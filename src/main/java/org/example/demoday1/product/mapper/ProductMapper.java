package org.example.demoday1.product.mapper;

import org.example.demoday1.product.application.dto.CreatedProductDTO;
import org.example.demoday1.product.application.dto.DisplayCardProduct;
import org.example.demoday1.product.application.dto.DisplayListingProduct;
import org.example.demoday1.product.domain.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    CreatedProductDTO ProductToCreatedProductDTO(Product product);
    @Mapping(target = "createdDate", source = "createdDate", qualifiedByName = "instantToLocalDateTime")
    List<DisplayCardProduct> ProductsToDisplayCardProduct(List<Product> products);
    @Mapping(target = "createdDate", source = "createdDate", qualifiedByName = "instantToLocalDateTime")
    DisplayListingProduct ProductToDisplayListingProduct(Product product);
    @Mapping(target = "createdDate", source = "createdDate", qualifiedByName = "instantToLocalDateTime")

    List<DisplayCardProduct> ListProductToListDisplayCardProduct(List<Product> products);
    @Mapping(target = "createdDate", source = "createdDate", qualifiedByName = "instantToLocalDateTime")
    DisplayCardProduct ProductToDisplayCardProduct(Product product);

    @Named("instantToLocalDateTime")
    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) return null;
        return LocalDateTime.ofInstant(instant, ZoneId.of("Asia/Ho_Chi_Minh"));
    }
}
