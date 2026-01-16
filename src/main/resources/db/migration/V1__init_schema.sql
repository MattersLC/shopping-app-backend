CREATE TABLE shopping_lists (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

CREATE TABLE list_members (
    list_id UUID NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (list_id, user_id),
    FOREIGN KEY (list_id) REFERENCES shopping_lists(id)
);

CREATE TABLE list_items (
    id UUID PRIMARY KEY,
    list_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    quantity VARCHAR(100),
    notes TEXT,
    status VARCHAR(50) NOT NULL,
    preferred_store_label VARCHAR(255),
    preferred_store_key VARCHAR(255),
    preferred_buyer_user_id VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(255) NOT NULL,
    updated_at TIMESTAMP,
    updated_by VARCHAR(255),
    bought_at TIMESTAMP,
    bought_by VARCHAR(255),
    FOREIGN KEY (list_id) REFERENCES shopping_lists(id)
);
