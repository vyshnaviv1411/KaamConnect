
package com.example.demo.dto;

public class WorkerServiceAreaOperationResult {

    private final WorkerServiceAreaResponse serviceArea;
    private final boolean created;

    public WorkerServiceAreaOperationResult(
            WorkerServiceAreaResponse serviceArea,
            boolean created) {
        this.serviceArea = serviceArea;
        this.created = created;
    }

    public WorkerServiceAreaResponse getServiceArea() {
        return serviceArea;
    }

    public boolean isCreated() {
        return created;
    }
}
