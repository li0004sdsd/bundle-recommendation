MERGE INTO categories (id, name, description) KEY(id) VALUES (1, '电子产品', '手机、电脑等电子设备'), (2, '服装', '男装、女装、童装'), (3, '食品', '零食、饮料、生鲜'), (4, '家居', '家具、装饰、厨具'), (5, '图书', '教材、文学、科技');

MERGE INTO products (id, name, description, price, stock, category_id, image_url, active) KEY(id) VALUES
(1, '苹果iPhone 15', '最新款iPhone', 6999.00, 100, 1, '/images/iphone15.jpg', true),
(2, '苹果AirPods Pro', '主动降噪耳机', 1899.00, 200, 1, '/images/airpods.jpg', true),
(3, 'iPhone保护壳', '透明硬壳保护套', 99.00, 500, 1, '/images/case.jpg', true),
(4, '钢化玻璃膜', '9H高清钢化膜', 49.00, 1000, 1, '/images/glass.jpg', true),
(5, '男士休闲T恤', '纯棉舒适T恤', 199.00, 300, 2, '/images/tshirt.jpg', true),
(6, '男士休闲裤', '宽松百搭休闲裤', 299.00, 200, 2, '/images/pants.jpg', true),
(7, '运动袜5双装', '棉质运动袜', 59.00, 800, 2, '/images/socks.jpg', true),
(8, '混合坚果500g', '每日坚果健康零食', 89.00, 400, 3, '/images/nuts.jpg', true),
(9, '无糖绿茶饮料', '健康低卡绿茶', 29.00, 600, 3, '/images/tea.jpg', true),
(10, '北鼻营养奶粉', '高钙儿童奶粉', 258.00, 150, 3, '/images/milk.jpg', true),
(11, '竹制砧板', '天然竹质切菜板', 79.00, 300, 4, '/images/board.jpg', true),
(12, '不锈钢炒锅', '32cm不粘炒锅', 189.00, 200, 4, '/images/wok.jpg', true),
(13, '《算法导论》', '计算机科学经典教材', 128.00, 100, 5, '/images/algo.jpg', true),
(14, '《Python编程》', '从入门到实践', 89.00, 150, 5, '/images/python.jpg', true),
(15, '无线充电器', '15W快充无线充电', 149.00, 300, 1, '/images/charger.jpg', true);

MERGE INTO bundles (id, name, description, discount_rate, bundle_type, active, view_count, cart_count, purchase_count, total_revenue) KEY(id) VALUES
(1, '苹果全家桶', 'iPhone+AirPods+保护壳超值套装', 0.15, 'MANUAL', true, 1200, 350, 180, 1584000.00),
(2, '手机保护套装', 'iPhone保护壳+钢化膜组合', 0.10, 'MANUAL', true, 800, 220, 145, 20000.00),
(3, '男士穿搭套装', 'T恤+休闲裤+运动袜搭配', 0.12, 'MANUAL', true, 650, 180, 95, 50000.00),
(4, '健康零食套装', '坚果+绿茶组合', 0.08, 'AUTO', true, 450, 130, 88, 10000.00),
(5, '厨房好帮手', '砧板+炒锅厨房必备', 0.10, 'AUTO', true, 380, 95, 62, 17000.00);

MERGE INTO bundle_products (id, bundle_id, product_id, quantity) KEY(id) VALUES
(1, 1, 1, 1), (2, 1, 2, 1), (3, 1, 3, 1),
(4, 2, 3, 1), (5, 2, 4, 2),
(6, 3, 5, 2), (7, 3, 6, 1), (8, 3, 7, 1),
(9, 4, 8, 1), (10, 4, 9, 2),
(11, 5, 11, 1), (12, 5, 12, 1);

MERGE INTO orders (id, order_no, user_id, total_amount, status, created_at) KEY(id) VALUES
(1, 'ORD20240101001', 1, 8997.00, 'COMPLETED', DATEADD('DAY', -30, NOW())),
(2, 'ORD20240101002', 1, 1948.00, 'COMPLETED', DATEADD('DAY', -29, NOW())),
(3, 'ORD20240102001', 1, 148.00, 'COMPLETED', DATEADD('DAY', -28, NOW())),
(4, 'ORD20240103001', 1, 557.00, 'COMPLETED', DATEADD('DAY', -27, NOW())),
(5, 'ORD20240104001', 1, 118.00, 'COMPLETED', DATEADD('DAY', -26, NOW()));

MERGE INTO order_items (id, order_id, product_id, quantity, price) KEY(id) VALUES
(1, 1, 1, 1, 6999.00), (2, 1, 2, 1, 1899.00), (3, 1, 3, 1, 99.00),
(4, 2, 2, 1, 1899.00), (5, 2, 4, 1, 49.00),
(6, 3, 3, 1, 99.00), (7, 3, 4, 1, 49.00),
(8, 4, 5, 1, 199.00), (9, 4, 6, 1, 299.00), (10, 4, 7, 1, 59.00),
(11, 5, 8, 1, 89.00), (12, 5, 9, 1, 29.00);
