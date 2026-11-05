
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.ServiceSpecialisation;

@Repository
public interface ServiceSpecialisationRepository
        extends JpaRepository<ServiceSpecialisation, Long> {

    List<ServiceSpecialisation>
    findByCategory_CategoryIdOrderBySpecialisationNameAsc(
            Long categoryId
    );

    List<ServiceSpecialisation>
    findByCategory_CategoryIdAndActiveTrueOrderBySpecialisationNameAsc(
            Long categoryId
    );

    List<ServiceSpecialisation> findByCategory_CategoryId(
            Long categoryId
    );

    Optional<ServiceSpecialisation>
    findByCategory_CategoryIdAndSpecialisationNameIgnoreCase(
            Long categoryId,
            String specialisationName
    );

    boolean existsByCategory_CategoryIdAndSpecialisationNameIgnoreCase(
            Long categoryId,
            String specialisationName
    );

    boolean existsByCategory_CategoryId(Long categoryId);
}
