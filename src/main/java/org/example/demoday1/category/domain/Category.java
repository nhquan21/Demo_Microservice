package org.example.demoday1.category.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.demoday1.product.domain.Product;
import org.hibernate.annotations.UuidGenerator;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Table(name = "categories")
@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    @NotBlank(message = "Tên danh mục không được rỗng")
    private String name;

    @Column(name = "logo", nullable = false)
    @NotBlank(message = "Logo danh mục không được rỗng")
    private String logo;

    @Column(name = "status", nullable = false)
    private Boolean status;

    @UuidGenerator
    @Column(name = "public_id", nullable = false,updatable = false)
    private UUID publicId;

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Product> products = new HashSet<>();
}
