package org.example.demoday1.product.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.demoday1.category.domain.Category;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Table(name = "products")
@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên sản phẩm không được rỗng")
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull(message = "Giá sản phẩm không được rỗng")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá phải lớn hơn 0")
    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @NotNull(message = "Số lượng không được rỗng")
    @Min(value = 0, message = "Số lượng không thể âm")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "product_type")
    private String productType;

    @Min(value = 0, message = "Bảo hành không thể âm")
    @Column(name = "warranty")
    private Integer warranty;

    @Column(name = "image")
    private String image;

    @Min(value = 0, message = "Công suất không thể âm")
    @Column(name = "power")
    private Integer power;

    @Enumerated(EnumType.STRING)
    @Column(name = "size")
    private SizeType size;

    @Column(name = "material")
    private String material;

    @UuidGenerator
    @Column(name = "public_id", nullable = false, updatable = false)
    private UUID publicId;

    @NotNull(message = "Category không được rỗng")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", referencedColumnName = "id")
    private Category category;

    @CreatedDate
    @Column(name = "created_date",updatable = false, nullable = false)
    private Instant createdDate;

    @LastModifiedDate
    @Column(name = "last_modified_date")
    private Instant lastModifiedDate;

    @PrePersist
    public void prePersist() {
        Instant now = Instant.now();
        if (createdDate == null) createdDate = now;
        if (lastModifiedDate == null) lastModifiedDate = now;
    }

    @PreUpdate
    public void preUpdate() {
        lastModifiedDate = Instant.now();
    }
}
