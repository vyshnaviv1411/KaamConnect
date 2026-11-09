package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.MaterialBill;

@Repository
public interface MaterialBillRepository
        extends JpaRepository<MaterialBill, Long> {

    List<MaterialBill> findByJob_JobIdOrderByUploadedAtDesc(
            Long jobId);

    Optional<MaterialBill> findByMaterialBillIdAndJob_JobId(
            Long materialBillId,
            Long jobId);
}