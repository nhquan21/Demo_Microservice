package org.example.demoday1.product.presentation;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.demoday1.account.application.dto.DisplayCardAccount;
import org.example.demoday1.product.application.ProductService;
import org.example.demoday1.product.application.dto.CreatedProductDTO;
import org.example.demoday1.product.application.dto.DisplayCardProduct;
import org.example.demoday1.product.application.dto.DisplayListingProduct;
import org.example.demoday1.product.application.dto.SaveProductDTO;
import org.example.demoday1.product.domain.SizeType;
import org.example.demoday1.sharedkernel.service.Response;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor

@RequestMapping("api/products")
public class ProductController {

    private final ProductService productService;
    private static final String DEFAULT_PAGE_NUMBER = "0";
    private static final String DEFAULT_PAGE_SIZE = "10";
    private static final String DEFAULT_SORT_FIELD = "id";
    private static final String DEFAULT_SORT_DIRECTION = "asc";

    @GetMapping
    public ResponseEntity<Response<List<DisplayCardProduct>>> getAll() {
        return mapToResponseEntity(productService.getAll());
    }

    @PostMapping("created")
    public ResponseEntity<Response<CreatedProductDTO>> create(@RequestParam String name,
                                                              @RequestParam BigDecimal price,
                                                              @RequestParam Integer quantity,
                                                              @RequestParam String productType,
                                                              @RequestParam Integer warranty,
                                                              @RequestParam Integer power,
                                                              @RequestParam MultipartFile photo,
                                                              @RequestParam SizeType size,
                                                              @RequestParam String material,
                                                              @RequestParam UUID categoryId) {
        return mapToResponseEntity(productService.save(name,price,quantity,productType,warranty,power,photo,size,material,categoryId));
    }

    @PutMapping(value = "/updated")
    public Response<DisplayListingProduct> updateProduct(
            @RequestParam UUID publicId,
            @RequestParam String name,
            @RequestParam BigDecimal price,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String productType,
            @RequestParam(required = false) Integer warranty,
            @RequestParam(required = false) Integer power,
            @RequestParam(required = false) MultipartFile photo,
            @RequestParam(required = false) String oldImage,
            @RequestParam(required = false) SizeType size,
            @RequestParam(required = false) String material,
            @RequestParam UUID categoryId
    ) {
        return productService.update(publicId, name, price, quantity, productType,
                warranty, power, photo, oldImage, size, material, categoryId);
    }

    @DeleteMapping("deleted")
    public ResponseEntity<Response<Void>> delete(@RequestParam UUID publicId) {
        return mapToResponseEntity(productService.delete(publicId));
    }

    @GetMapping("findByPublicId")
    public ResponseEntity<Response<DisplayListingProduct>> getByPublicId(@RequestParam UUID publicId) {
        return mapToResponseEntity(productService.getById(publicId));
    }
    @GetMapping("findByCategoryPublicId")
    public ResponseEntity<Response<List<DisplayCardProduct>>> getByCategoryProductId(@RequestParam UUID publicId) {
        return mapToResponseEntity(productService.getByCategoryPublicId(publicId));
    }
    @GetMapping("/search")
    public Response<Page<DisplayCardProduct>> searchProduct(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "price") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {

        Page<DisplayCardProduct> pageResult = productService.searchProduct(
                keyword, categoryId, minPrice, maxPrice, page, size, sortField, sortDir
        );

        return Response.success(pageResult);
    }

    private <T> ResponseEntity<Response<T>> mapToResponseEntity(Response<T> response) {
        return ResponseEntity.status(response.getCode()).body(response);
    }
}
