CREATE TABLE plans (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(80) NOT NULL,
                       monthly_price DECIMAL(10,2) NOT NULL,
                       member_limit INT NOT NULL,
                       active BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       CONSTRAINT uq_plans_name UNIQUE (name)
);

INSERT INTO plans (name, monthly_price, member_limit) VALUES
                                                          ('Starter', 499.00, 50),
                                                          ('Growth', 999.00, 200),
                                                          ('Pro', 1999.00, 1000);

CREATE TABLE subscriptions (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               business_id BIGINT NOT NULL,
                               plan_id BIGINT NOT NULL,
                               status VARCHAR(20) NOT NULL,
                               start_date DATE NOT NULL,
                               end_date DATE NOT NULL,
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT fk_sub_business FOREIGN KEY (business_id) REFERENCES businesses(id),
                               CONSTRAINT fk_sub_plan FOREIGN KEY (plan_id) REFERENCES plans(id),
                               CONSTRAINT uq_sub_business UNIQUE (business_id)
);

CREATE INDEX idx_sub_status ON subscriptions(status);