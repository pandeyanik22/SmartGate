CREATE TABLE users (
    id       BIGINT NOT NULL AUTO_INCREMENT,
    name     VARCHAR(255),
    phone    VARCHAR(255),
    flat_no  VARCHAR(255),
    role     ENUM ('ADMIN', 'GUARD', 'RESIDENT'),
    password VARCHAR(255),
    active   BIT(1),
    PRIMARY KEY (id),
    CONSTRAINT uk_users_phone UNIQUE (phone)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE visitor_requests (
    id             BIGINT NOT NULL AUTO_INCREMENT,
    visitor_name   VARCHAR(255),
    vehicle_number VARCHAR(255),
    flat_no        VARCHAR(255),
    status         ENUM ('PENDING', 'APPROVED', 'REJECTED', 'EXPIRED', 'CHECKED_IN', 'CHECKED_OUT'),
    created_at     DATETIME(6),
    expires_at     DATETIME(6),
    responded_at   DATETIME(6),
    visitor_type   ENUM ('PRE_APPROVED', 'UNEXPECTED'),
    qr_token       VARCHAR(10),
    entered        BIT(1),
    entered_at     DATETIME(6),
    purpose        VARCHAR(200),
    version        BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_visitor_requests_qr_token UNIQUE (qr_token)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE notifications (
    id         BIGINT NOT NULL AUTO_INCREMENT,
    phone      VARCHAR(255),
    title      VARCHAR(255),
    message    VARCHAR(1000),
    type       ENUM ('VISITOR_REQUEST', 'VISITOR_APPROVED', 'VISITOR_REJECTED', 'VISITOR_ENTERED',
        'PRE_APPROVED_CREATED', 'SYSTEM'),
    is_read    BIT(1),
    created_at DATETIME(6),
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE blacklisted_tokens (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    token      VARCHAR(512) NOT NULL,
    expires_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_token (token)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;
