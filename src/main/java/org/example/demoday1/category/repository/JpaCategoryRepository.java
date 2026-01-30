package org.example.demoday1.category.repository;

import org.example.demoday1.category.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaCategoryRepository extends JpaRepository<Category,Long> {

    Optional<Category> findByName(String name);

    Optional<Category> findByPublicId(UUID publicId);

    void deleteByPublicId(UUID publicId);
}
