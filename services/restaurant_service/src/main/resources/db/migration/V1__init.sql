CREATE TABLE branches (
    branch_id BIGSERIAL PRIMARY KEY,
    branch_name VARCHAR(120) NOT NULL,
    code VARCHAR(30) NOT NULL UNIQUE,
    city VARCHAR(80) NOT NULL,
    address VARCHAR(255) NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    open_time TIME NOT NULL,
    close_time TIME NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    delivery_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    dine_in_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    occupancy_level VARCHAR(20) NOT NULL DEFAULT 'LOW',
    max_delivery_radius_km DOUBLE PRECISION NOT NULL DEFAULT 10.0,
    CONSTRAINT chk_branches_occupancy_level CHECK (occupancy_level IN ('LOW', 'MEDIUM', 'HIGH'))
);

CREATE INDEX idx_branches_city ON branches(city);
CREATE INDEX idx_branches_active ON branches(active);

CREATE TABLE menu_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255),
    display_order INT NOT NULL DEFAULT 0
);

CREATE TABLE food_items (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT NOT NULL REFERENCES menu_categories(id),
    sku VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    image_url VARCHAR(300),
    base_price NUMERIC(12,2) NOT NULL,
    vegetarian BOOLEAN NOT NULL DEFAULT FALSE,
    spicy BOOLEAN NOT NULL DEFAULT FALSE,
    prep_time_minutes INT NOT NULL DEFAULT 20,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE branch_menu_items (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT NOT NULL REFERENCES branches(branch_id),
    food_item_id BIGINT NOT NULL REFERENCES food_items(id),
    branch_price NUMERIC(12,2) NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_branch_food_item UNIQUE (branch_id, food_item_id)
);
