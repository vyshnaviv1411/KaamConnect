package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.QuotationMaterialBill;

@Repository
public interface QuotationMaterialBillRepository
        extends JpaRepository<QuotationMaterialBill, Long> {

    List<QuotationMaterialBill> findByQuotation_QuotationIdOrderByUploadedAtAsc(
            Long quotationId);

    Optional<QuotationMaterialBill> findByBillIdAndQuotation_QuotationId(
            Long billId, Long quotationId);

    boolean existsByBillIdAndQuotation_QuotationId(
            Long billId, Long quotationId);
}