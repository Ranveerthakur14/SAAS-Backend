CREATE TABLE gym_plans (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           business_id BIGINT NOT NULL,
                           name VARCHAR(80) NOT NULL,
                           duration_months INT NOT NULL,
                           price DECIMAL(10,2) NOT NULL,
                           description VARCHAR(255) NULL,
                           active BOOLEAN NOT NULL DEFAULT TRUE,
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           CONSTRAINT fk_gym_plan_business FOREIGN KEY (business_id) REFERENCES businesses(id),
                           CONSTRAINT uq_gym_plan_name UNIQUE (business_id, name)
);

CREATE TABLE gym_members (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             business_id BIGINT NOT NULL,
                             full_name VARCHAR(100) NOT NULL,
                             phone VARCHAR(15) NOT NULL,
                             email VARCHAR(150) NULL,
                             gender VARCHAR(10) NULL,
                             plan_id BIGINT NOT NULL,
                             join_date DATE NOT NULL,
                             end_date DATE NOT NULL,
                             active BOOLEAN NOT NULL DEFAULT TRUE,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             CONSTRAINT fk_gym_member_business FOREIGN KEY (business_id) REFERENCES businesses(id),
                             CONSTRAINT fk_gym_member_plan FOREIGN KEY (plan_id) REFERENCES gym_plans(id),
                             CONSTRAINT uq_gym_member_phone UNIQUE (business_id, phone)
);

CREATE INDEX idx_gym_member_business_end ON gym_members(business_id, end_date);