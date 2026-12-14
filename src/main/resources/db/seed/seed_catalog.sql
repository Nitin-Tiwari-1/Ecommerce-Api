INSERT INTO categories (name, slug) VALUES
                                        ('Electronics', 'electronics'), ('Fashion', 'fashion'), ('Home & Kitchen', 'home-kitchen')
    ON CONFLICT DO NOTHING;

INSERT INTO categories (name, slug, parent_id)
SELECT v.name, v.slug, p.id
FROM (VALUES ('Mobiles','mobiles','electronics'),
             ('Laptops','laptops','electronics'),
             ('Men Clothing','men-clothing','fashion')) AS v(name, slug, parent_slug)
         JOIN categories p ON p.slug = v.parent_slug
    ON CONFLICT DO NOTHING;

-- 10,000 sample products spread over all categories (about 1 in 20 is inactive)
WITH cats AS (SELECT array_agg(id ORDER BY id) AS ids FROM categories)
INSERT INTO products (category_id, name, slug, description, price, sku, stock_quantity, active)
SELECT cats.ids[1 + (g % array_length(cats.ids, 1))],
       'Sample Product ' || g,
       'sample-product-' || g,
       'Description for sample product number ' || g,
       round((random() * 9990 + 10)::numeric, 2),
       'SKU-' || lpad(g::text, 6, '0'),
       (random() * 100)::int,
    (g % 20 <> 0)
FROM generate_series(1, 10000) AS g, cats
    ON CONFLICT DO NOTHING;