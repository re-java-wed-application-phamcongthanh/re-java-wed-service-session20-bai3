-- Seed Users (Password for all accounts is '123456')
-- BCrypt hash of '123456': $2a$10$g3Vhpn4dJ3fN819T.sMfeOl3YgXb9vVwW3gZ.0d346Yq0s2Xwz9yO
INSERT IGNORE INTO users (id, username, password, email) VALUES 
(1, 'user1', '$2a$10$g3Vhpn4dJ3fN819T.sMfeOl3YgXb9vVwW3gZ.0d346Yq0s2Xwz9yO', 'user1@example.com'),
(2, 'user2', '$2a$10$g3Vhpn4dJ3fN819T.sMfeOl3YgXb9vVwW3gZ.0d346Yq0s2Xwz9yO', 'user2@example.com');

-- Seed Products
INSERT IGNORE INTO products (id, name, price) VALUES 
(1, 'Laptop', 1000.0),
(2, 'Mouse', 50.0),
(3, 'Keyboard', 120.0),
(4, 'Monitor', 300.0);

-- Seed Purchase Orders for user1 (id: 1)
-- Statuses: PENDING, COMPLETED, CANCELED
INSERT IGNORE INTO purchase_orders (id, order_date, status, user_id) VALUES 
(1, '2026-06-20T10:00:00', 'COMPLETED', 1),
(2, '2026-06-21T14:30:00', 'COMPLETED', 1),
(3, '2026-06-22T09:15:00', 'PENDING', 1),
(4, '2026-06-23T16:45:00', 'CANCELED', 1);

-- Seed Order Items
-- Order 1: 1x Laptop (1000.0) + 2x Mouse (50.0) = 1100.0
INSERT IGNORE INTO order_items (id, order_id, product_id, quantity, unit_price) VALUES 
(1, 1, 1, 1, 1000.0),
(2, 1, 2, 2, 50.0);

-- Order 2: 1x Keyboard (120.0) + 1x Mouse (50.0) = 170.0
INSERT IGNORE INTO order_items (id, order_id, product_id, quantity, unit_price) VALUES 
(3, 2, 3, 1, 120.0),
(4, 2, 2, 1, 50.0);

-- Order 3: 1x Monitor (300.0) (Pending, should not count)
INSERT IGNORE INTO order_items (id, order_id, product_id, quantity, unit_price) VALUES 
(5, 3, 4, 1, 300.0);

-- Order 4: 5x Mouse (45.0) (Canceled, should not count)
INSERT IGNORE INTO order_items (id, order_id, product_id, quantity, unit_price) VALUES 
(6, 4, 2, 5, 45.0);
