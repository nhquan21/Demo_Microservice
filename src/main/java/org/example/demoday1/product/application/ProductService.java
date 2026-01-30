package org.example.demoday1.product.application;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.example.demoday1.account.application.dto.DisplayCardAccount;
import org.example.demoday1.account.domain.Account;
import org.example.demoday1.account.domain.CustomerSpecification;
import org.example.demoday1.category.domain.Category;
import org.example.demoday1.category.repository.JpaCategoryRepository;
import org.example.demoday1.product.application.dto.*;
import org.example.demoday1.product.domain.Product;
import org.example.demoday1.product.domain.ProductSpecification;
import org.example.demoday1.product.domain.SizeType;
import org.example.demoday1.product.mapper.ProductMapper;
import org.example.demoday1.product.repository.JpaProductRepository;
import org.example.demoday1.sharedkernel.service.AwsS3Service;
import org.example.demoday1.sharedkernel.service.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ProductService {

    private final JpaProductRepository jpaProductRepository;
    private final JpaCategoryRepository jpaCategoryRepository;
    private final ProductMapper productMapper;
    private final AwsS3Service awsS3Service;


    @Transactional(readOnly = true)
    public Response<List<DisplayCardProduct>> getAll() {
        List<Product> products = jpaProductRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<DisplayCardProduct> list = productMapper.ProductsToDisplayCardProduct(products);
        return Response.success(list);
    }


    public Response<DisplayListingProduct> getById(UUID publicId) {
        return jpaProductRepository.findByPublicId(publicId)
                .map(productMapper::ProductToDisplayListingProduct)
                .map(Response::success)
                .orElseGet(() -> Response.notFound("Product không tồn tại: " + publicId));
    }

    public Response<List<DisplayCardProduct>> getByCategoryPublicId(UUID publicId) {
        List<Product> products = jpaProductRepository.findByCategory_PublicId(publicId);

        if (products.isEmpty()) {
            return Response.notFound("Product không tồn tại: " + publicId);
        }

        return Response.success(
                productMapper.ListProductToListDisplayCardProduct(products)
        );
    }

    public Page<DisplayCardProduct> searchProduct(
            String keyword,
            UUID categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortField,
            String sortDir
    ) {

        Sort.Direction direction = Sort.Direction.fromString(sortDir);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        Specification<Product> spec = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                predicates.add(
                        cb.like(cb.lower(root.get("name")),
                                "%" + keyword.toLowerCase() + "%")
                );
            }

            if (categoryId != null) {
                predicates.add(
                        cb.equal(root.get("category").get("publicId"), categoryId)
                );
            }

            if (minPrice != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(root.get("price"), minPrice)
                );
            }

            if (maxPrice != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(root.get("price"), maxPrice)
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return jpaProductRepository.findAll(spec, pageable)
                .map(productMapper::ProductToDisplayCardProduct);
    }



    @Transactional
    public Response<CreatedProductDTO> save( String name,
                                             BigDecimal price,
                                             Integer quantity,
                                             String productType,
                                             Integer warranty,
                                             Integer power,
                                             MultipartFile photo,
                                             SizeType size,
                                             String material,
                                             UUID categoryId
                                             ) {
        try {

            boolean exists = jpaProductRepository.findAll()
                    .stream()
                    .anyMatch(product -> product.getName().equalsIgnoreCase(name));

            if (exists) {
                return Response.badRequest("Tên đã tồn tại: " + name);
            }


            if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
                return Response.badRequest("Price phải > 0");
            }

            if (quantity == null || quantity < 0) {
                return Response.badRequest("Quantity không được âm");
            }
            if (photo == null || photo.isEmpty()) {
                throw new IllegalArgumentException("Photo is required.");
            }
            String image = awsS3Service.saveImageToS3(photo);
            Optional<Category> categoryOpt = jpaCategoryRepository.findByPublicId(categoryId);
            if (categoryOpt.isEmpty())
                return Response.badRequest("Category không tồn tại: " + categoryId);

            Product product = Product.builder()
                    .name(name)
                    .price(price)
                    .quantity(quantity)
                    .category(categoryOpt.get())
                    .productType(productType)
                    .warranty(warranty)
                    .image(image)
                    .power(power)
                    .size(size)
                    .material(material)
                    .build();

            jpaProductRepository.save(product);
            return Response.created(productMapper.ProductToCreatedProductDTO(product));
        }catch (Exception ex){
            return Response.badRequest(ex.getMessage());
        }
    }

    @Transactional
    public Response<DisplayListingProduct> update(
            UUID publicId,
            String name,
            BigDecimal price,
            Integer quantity,
            String productType,
            Integer warranty,
            Integer power,
            MultipartFile photo,
            String oldImage,          // 👈 THÊM
            SizeType size,
            String material,
            UUID categoryId) {

        try {
            Optional<Product> existingOpt = jpaProductRepository.findByPublicId(publicId);
            if (existingOpt.isEmpty())
                return Response.notFound("Product không tồn tại: " + publicId);

            Product existing = existingOpt.get();

            Optional<Product> checkName = jpaProductRepository.findByName(name);
            if (checkName.isPresent() && !checkName.get().getPublicId().equals(publicId))
                return Response.badRequest("Tên đã tồn tại: " + name);

            if (price == null) return Response.badRequest("Price không được rỗng");
            if (quantity == null) return Response.badRequest("Quantity không được rỗng");

            // 🔥 LOGIC ẢNH CHUẨN
            String imageUrl;

            if (photo != null && !photo.isEmpty()) {
                // Có ảnh mới → upload
                imageUrl = awsS3Service.saveImageToS3(photo);

                // (OPTIONAL) Xóa ảnh cũ khỏi S3 để tránh rác
                awsS3Service.deleteImage(existing.getImage());

            } else if (oldImage != null && !oldImage.isBlank()) {
                // Không đổi ảnh → giữ ảnh cũ
                imageUrl = oldImage;
            } else {
                // Trường hợp hiếm: không có ảnh cũ lẫn mới
                return Response.badRequest("Product phải có ảnh.");
            }

            Optional<Category> categoryOpt = jpaCategoryRepository.findByPublicId(categoryId);
            if (categoryOpt.isEmpty())
                return Response.badRequest("Category không tồn tại: " + categoryId);

            existing.setName(name);
            existing.setPrice(price);
            existing.setQuantity(quantity);
            existing.setCategory(categoryOpt.get());
            existing.setProductType(productType);
            existing.setWarranty(warranty);
            existing.setPower(power);
            existing.setSize(size);
            existing.setMaterial(material);
            existing.setImage(imageUrl);   // 👈 dùng imageUrl

            Product saved = jpaProductRepository.save(existing);
            return Response.success(productMapper.ProductToDisplayListingProduct(saved));

        } catch (Exception ex) {
            return Response.badRequest(ex.getMessage());
        }
    }


    @Transactional
    public Response<Void> delete(UUID publicId) {
        try {
            Optional<Product> productOpt = jpaProductRepository.findByPublicId(publicId);
            if (productOpt.isEmpty())
                return Response.notFound("Product không tồn tại: " + publicId);
            System.out.println(productOpt.get());
            jpaProductRepository.deleteByPublicId(productOpt.get().getPublicId());
            return Response.success(null);
        }catch (Exception ex){
            return Response.badRequest(ex.getMessage());
        }
    }
}
