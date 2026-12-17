CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE storefronts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE storefront_memberships (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    storefront_id BIGINT NOT NULL,
    role VARCHAR(30) NOT NULL,
    UNIQUE (user_id, storefront_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (storefront_id) REFERENCES storefronts(id)
);

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    storefront_id BIGINT NOT NULL,
    slug VARCHAR(120) NOT NULL,
    name VARCHAR(255) NOT NULL,
    active_revision_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (storefront_id, slug),
    FOREIGN KEY (storefront_id) REFERENCES storefronts(id)
);

CREATE TABLE drafts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL UNIQUE,
    content_json CLOB NOT NULL,
    schema_version INT NOT NULL DEFAULT 1,
    version BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (updated_by) REFERENCES users(id)
);

CREATE TABLE revisions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    revision_number INT NOT NULL,
    content_json CLOB NOT NULL,
    schema_version INT NOT NULL DEFAULT 1,
    status VARCHAR(30) NOT NULL,
    author_id BIGINT NOT NULL,
    submitted_at TIMESTAMP NULL,
    reviewed_by BIGINT NULL,
    reviewed_at TIMESTAMP NULL,
    review_comment VARCHAR(1000) NULL,
    published_at TIMESTAMP NULL,
    published_by BIGINT NULL,
    UNIQUE (product_id, revision_number),
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (author_id) REFERENCES users(id)
);

CREATE TABLE publication_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    revision_id BIGINT NOT NULL,
    actor_id BIGINT NOT NULL,
    action VARCHAR(40) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (revision_id) REFERENCES revisions(id),
    FOREIGN KEY (actor_id) REFERENCES users(id)
);
