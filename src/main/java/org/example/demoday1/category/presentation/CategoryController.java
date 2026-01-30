package org.example.demoday1.category.presentation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.demoday1.category.application.CategoryService;
import org.example.demoday1.category.application.dto.CategoryResponse;
import org.example.demoday1.category.domain.Category;
import org.example.demoday1.sharedkernel.service.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<Response<List<CategoryResponse>>> getAllCategories() {
        return mapToResponseEntity(categoryService.getAll());
    }

    @GetMapping("/findById")
    public ResponseEntity<Response<CategoryResponse>> getCategoryById(@RequestParam UUID publicId){
        return mapToResponseEntity(categoryService.getCategoryById(publicId));
    }

    @PostMapping("/created")
    public ResponseEntity<Response<CategoryResponse>> createCategory(
            @RequestParam String name,
            @RequestParam Boolean status,
            @RequestParam MultipartFile photo
    ) {
        return mapToResponseEntity(categoryService.addCategory(name, status, photo));
    }

    @PutMapping("/updated")
    public ResponseEntity<Response<CategoryResponse>> updateCategory(@Valid @RequestBody Category category, @RequestParam UUID publicId){
        return mapToResponseEntity(categoryService.updateCategory(category,publicId));
    }
    @DeleteMapping("/deleted")
    public ResponseEntity<Response<Void>> deleteCategory(@RequestParam UUID publicId){
        return mapToResponseEntity(categoryService.deleteCategory(publicId));
    }
    private <T> ResponseEntity<Response<T>> mapToResponseEntity(Response<T> response) {
        return ResponseEntity.status(response.getCode()).body(response);
    }
}
