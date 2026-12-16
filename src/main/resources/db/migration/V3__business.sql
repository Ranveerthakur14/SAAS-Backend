CREATE TABLE businesses (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            owner_id BIGINT NOT NULL,
                            name VARCHAR(150) NOT NULL,
                            type VARCHAR(30) NOT NULL,
                            status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                            phone VARCHAR(15) NULL,
                            city VARCHAR(80) NULL,
                            address VARCHAR(255) NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT fk_business_owner FOREIGN KEY (owner_id) REFERENCES users(id),
                            CONSTRAINT fk_business_type FOREIGN KEY (type) REFERENCES categories(code),
                            CONSTRAINT uq_business_owner UNIQUE (owner_id)
);

CREATE INDEX idx_business_status ON businesses(status);
CREATE INDEX idx_business_type ON businesses(type);