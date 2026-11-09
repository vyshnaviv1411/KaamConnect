
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.CategoryInspectionFeeConfiguration;

@Repository
public interface CategoryInspectionFeeConfigurationRepository
        extends JpaRepository<CategoryInspectionFeeConfiguration, Long> {

    Optional<CategoryInspectionFeeConfiguration>
    findByCategory_CategoryId(Long categoryId);

    List<CategoryInspectionFeeConfiguration>
    findByActiveTrue();

    boolean existsByCategory_CategoryId(Long categoryId);
}
