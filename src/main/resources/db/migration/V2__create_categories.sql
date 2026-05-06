CREATE TABLE categories (
                            id          BIGSERIAL PRIMARY KEY,
                            name        VARCHAR(100) NOT NULL UNIQUE,
                            description VARCHAR(500),
                            slug        VARCHAR(120) UNIQUE,
                            created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
                            updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

INSERT INTO categories (name, slug, description) VALUES
                                                     ('Electronics',  'electronics',  'Phones, laptops, gadgets'),
                                                     ('Clothing',     'clothing',     'Apparel for all seasons'),
                                                     ('Home & Garden','home-garden',  'Furniture and outdoor'),
                                                     ('Books',        'books',        'Fiction, non-fiction and more'),
                                                     ('Sports',       'sports',       'Gear and equipment');