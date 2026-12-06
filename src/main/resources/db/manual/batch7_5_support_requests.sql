CREATE TABLE support_requests (
    support_request_id BIGINT NOT NULL AUTO_INCREMENT,
    requester_user_id BIGINT NOT NULL,
    category VARCHAR(40) NOT NULL,
    subject VARCHAR(150) NOT NULL,
    description VARCHAR(3000) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    admin_response VARCHAR(3000) NULL,
    responded_by_admin_id BIGINT NULL,
    responded_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (support_request_id),
    CONSTRAINT fk_support_requester
        FOREIGN KEY (requester_user_id) REFERENCES users (user_id),
    CONSTRAINT fk_support_responder
        FOREIGN KEY (responded_by_admin_id) REFERENCES users (user_id),
    INDEX idx_support_request_status (status),
    INDEX idx_support_request_created (created_at)
);
