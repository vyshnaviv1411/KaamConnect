package com.example.demo.dto;


import java.util.List;

public class AdminWorkerPageResponse {

    private List<AdminWorkerResponse> workers;
    private int currentPage;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean lastPage;

    public AdminWorkerPageResponse(
            List<AdminWorkerResponse> workers,
            int currentPage,
            int pageSize,
            long totalElements,
            int totalPages,
            boolean lastPage) {

        this.workers = workers;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.lastPage = lastPage;
    }

    public List<AdminWorkerResponse> getWorkers() {
        return workers;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isLastPage() {
        return lastPage;
    }
}