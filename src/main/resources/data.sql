INSERT IGNORE INTO app_user (id, username, password, email) VALUES
(1, 'user1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'user1@example.com');

INSERT IGNORE INTO product (id, name, price) VALUES
(1, 'Laptop Dell XPS 15', 35000000),
(2, 'iPhone 15 Pro Max', 30000000),
(3, 'Samsung Galaxy S24', 22000000),
(4, 'AirPods Pro 2', 6000000);

INSERT IGNORE INTO purchase_order (id, order_date, status, user_id) VALUES
(1, '2024-06-01', 'COMPLETED', 1),
(2, '2024-06-10', 'COMPLETED', 1),
(3, '2024-06-15', 'PENDING', 1),
(4, '2024-06-20', 'CANCELED', 1);

INSERT IGNORE INTO order_item (id, order_id, product_id, quantity, unit_price) VALUES
(1, 1, 1, 1, 35000000),
(2, 1, 4, 2, 6000000),
(3, 2, 2, 1, 30000000),
(4, 3, 3, 1, 22000000),
(5, 4, 4, 1, 6000000);
