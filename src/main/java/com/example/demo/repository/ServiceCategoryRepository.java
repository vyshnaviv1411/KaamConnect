
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.ServiceCategory;

@Repository
public interface ServiceCategoryRepository
        extends JpaRepository<ServiceCategory, Long> {

    @Query("SELECT s FROM ServiceCategory s WHERE UPPER(s.categoryName) = UPPER(:categoryName)")
	Optional<ServiceCategory> findByCategoryNameIgnoreCase(
            String categoryName);

    boolean existsByCategoryNameIgnoreCase(String categoryName);

    List<ServiceCategory> findAllByOrderByCategoryNameAsc();

    List<ServiceCategory> findByActiveTrueOrderByCategoryNameAsc();

    List<ServiceCategory> findByActiveFalseOrderByCategoryNameAsc();
}
