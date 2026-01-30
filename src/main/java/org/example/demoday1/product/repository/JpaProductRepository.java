package org.example.demoday1.product.repository;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.example.demoday1.account.domain.Account;
import org.example.demoday1.product.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaProductRepository extends JpaRepository<Product,Long>, JpaSpecificationExecutor<Product> {
    Optional<Product> findByName(String name);
    @Query("SELECT p FROM Product p JOIN FETCH p.category where p.publicId = :publicId")
    Optional<Product> findByPublicId(UUID publicId);
    void deleteByPublicId(UUID publicId);

    @Query("SELECT p FROM Product p WHERE p.category.publicId = :publicId")
    List<Product> findByCategory_PublicId(UUID publicId);

    List<Product> findByPriceBetween(BigDecimal min, BigDecimal max);
}
