package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.QuotationChargeItem;

@Repository
public interface QuotationChargeItemRepository
        extends JpaRepository<QuotationChargeItem, Long> {

    List<QuotationChargeItem> findByQuotation_QuotationIdOrderByChargeItemIdAsc(
            Long quotationId);

    void deleteByQuotation_QuotationId(Long quotationId);
}