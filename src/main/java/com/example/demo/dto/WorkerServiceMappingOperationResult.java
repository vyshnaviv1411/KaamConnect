
package com.example.demo.dto;

public class WorkerServiceMappingOperationResult {

    private final WorkerServiceMappingResponse mapping;
    private final boolean created;

    public WorkerServiceMappingOperationResult(
            WorkerServiceMappingResponse mapping,
            boolean created) {
        this.mapping = mapping;
        this.created = created;
    }

    public WorkerServiceMappingResponse getMapping() {
        return mapping;
    }

    public boolean isCreated() {
        return created;
    }
}
