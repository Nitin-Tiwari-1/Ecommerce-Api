CREATE TABLE categories (
                            id         BIGSERIAL PRIMARY KEY,
                            name       VARCHAR(100) NOT NULL,
                            slug       VARCHAR(255) NOT NULL UNIQUE,
                            parent_id  BIGINT REFERENCES categories (id),
                            created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
                            updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_categories_parent ON categories (parent_id);

CREATE TABLE products (
                          id             BIGSERIAL PRIMARY KEY,
                          category_id    BIGINT         NOT NULL REFERENCES categories (id),
                          name           VARCHAR(200)   NOT NULL,
                          slug           VARCHAR(255)   NOT NULL UNIQUE,    -- UNIQUE creates the slug index
                          description    TEXT,
                          price          NUMERIC(12, 2) NOT NULL CHECK (price >= 0),
                          sku            VARCHAR(64)    NOT NULL UNIQUE,
                          stock_quantity INTEGER        NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
                          active         BOOLEAN        NOT NULL DEFAULT TRUE,
                          created_at     TIMESTAMPTZ    NOT NULL DEFAULT now(),
                          updated_at     TIMESTAMPTZ    NOT NULL DEFAULT now()
);
CREATE INDEX idx_products_category ON products (category_id);
CREATE INDEX idx_products_active_price ON products (active, price);
CREATE INDEX idx_products_created ON products (created_at);

CREATE TABLE product_images (
                                id         BIGSERIAL PRIMARY KEY,
                                product_id BIGINT      NOT NULL REFERENCES products (id) ON DELETE CASCADE,
                                url        VARCHAR(500) NOT NULL,
                                sort_order INTEGER     NOT NULL DEFAULT 0,
                                created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                                updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_product_images_product ON product_images (product_id);