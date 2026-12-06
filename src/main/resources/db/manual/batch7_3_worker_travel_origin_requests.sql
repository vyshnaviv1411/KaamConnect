CREATE TABLE worker_travel_origin_change_requests (
    request_id BIGINT NOT NULL AUTO_INCREMENT,
    worker_profile_id BIGINT NOT NULL,
    proof_document_id BIGINT NOT NULL,
    address_line VARCHAR(255) NOT NULL,
    landmark VARCHAR(150),
    locality VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    explanation VARCHAR(1000),
    status VARCHAR(20) NOT NULL,
    rejection_reason VARCHAR(1000),
    previous_address_line VARCHAR(255),
    previous_landmark VARCHAR(150),
    previous_locality VARCHAR(100),
    previous_city VARCHAR(100),
    previous_state VARCHAR(100),
    previous_pincode VARCHAR(10),
    previous_latitude DOUBLE,
    previous_longitude DOUBLE,
    decided_by_user_id BIGINT,
    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    decided_at DATETIME,
    PRIMARY KEY (request_id),
    UNIQUE KEY uk_origin_request_proof_document (proof_document_id),
    KEY idx_origin_request_worker_status (worker_profile_id, status),
    KEY idx_origin_request_status_submitted (status, submitted_at),
    CONSTRAINT fk_origin_request_worker
        FOREIGN KEY (worker_profile_id)
        REFERENCES worker_profiles (worker_profile_id),
    CONSTRAINT fk_origin_request_proof
        FOREIGN KEY (proof_document_id)
        REFERENCES worker_documents (document_id),
    CONSTRAINT fk_origin_request_admin
        FOREIGN KEY (decided_by_user_id)
        REFERENCES users (user_id)
) ENGINE=InnoDB;
