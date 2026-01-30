package org.example.demoday1.category.mapper;

import org.example.demoday1.category.application.dto.CategoryRequest;
import org.example.demoday1.category.application.dto.CategoryResponse;
import org.example.demoday1.category.domain.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    @Mapping(target = "name",source = "name")
    @Mapping(target = "publicId",source = "publicId")
    CategoryResponse categoryToCategoryResponse(Category category);
    Category categoryRequestToCategory(CategoryRequest categoryRequest);
}
