package com.example.demo.service;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.MaterialBillDownloadResponse;
import com.example.demo.dto.MaterialBillResponse;

public interface MaterialBillService {

    MaterialBillResponse uploadMaterialBill(
            Long userId,
            Long jobId,
            MultipartFile file);

    List<MaterialBillResponse> getWorkerMaterialBills(
            Long userId,
            Long jobId);

    List<MaterialBillResponse> getCustomerMaterialBills(
            Long userId,
            Long jobId);

    MaterialBillDownloadResponse downloadWorkerMaterialBill(
            Long userId,
            Long materialBillId);

    MaterialBillDownloadResponse downloadCustomerMaterialBill(
            Long userId,
            Long materialBillId);
}