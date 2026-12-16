CREATE TABLE categories (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            code VARCHAR(30) NOT NULL,
                            name VARCHAR(60) NOT NULL,
                            active BOOLEAN NOT NULL DEFAULT TRUE,
                            CONSTRAINT uq_categories_code UNIQUE (code)
);

INSERT INTO categories (code, name) VALUES
                                        ('GYM', 'Gym'),
                                        ('SALON', 'Salon'),
                                        ('CAFE', 'Cafe'),
                                        ('COACHING', 'Coaching'),
                                        ('RETAIL', 'Retail');