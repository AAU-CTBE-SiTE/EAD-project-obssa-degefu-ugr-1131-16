-- Ferfer Tera Restaurant: a casual Addis Ababa chain built around firfir,
-- fasting plates, tibs, and a western list taken from neighborhood menus.
-- Prices follow everyday Addis restaurants, not hotel or grill-house prices.

INSERT INTO branches (
    branch_name, code, city, address, latitude, longitude,
    open_time, close_time, active, delivery_enabled, dine_in_enabled,
    occupancy_level, max_delivery_radius_km
) VALUES
('Ferfer Tera Bole', 'FT-BOLE', 'Addis Ababa', 'Bole Road, next to Medhanialem Church', 8.9942, 38.7865, '08:00:00', '22:30:00', TRUE, TRUE, TRUE, 'HIGH', 8.0),
('Ferfer Tera Kazanchis', 'FT-KAZ', 'Addis Ababa', 'Kazanchis, in front of UNECA back gate', 9.0178, 38.7679, '08:00:00', '22:00:00', TRUE, TRUE, TRUE, 'MEDIUM', 7.0),
('Ferfer Tera Piassa', 'FT-PIA', 'Addis Ababa', 'Piassa, Churchill Avenue near Taitu Hotel', 9.0348, 38.7516, '07:30:00', '21:30:00', TRUE, TRUE, TRUE, 'LOW', 6.0),
('Ferfer Tera CMC', 'FT-CMC', 'Addis Ababa', 'CMC Road, near Michael Church', 9.0214, 38.8348, '08:00:00', '22:00:00', TRUE, TRUE, TRUE, 'MEDIUM', 9.0),
('Ferfer Tera Sarbet', 'FT-SAR', 'Addis Ababa', 'Sarbet, Africa Avenue near Pushkin Square', 8.9916, 38.7342, '08:00:00', '22:00:00', TRUE, TRUE, FALSE, 'LOW', 7.5),
('Ferfer Tera Bethel', 'FT-BET', 'Addis Ababa', 'Bethel, near Bethel Hospital', 9.0084, 38.6938, '08:00:00', '22:00:00', TRUE, TRUE, TRUE, 'MEDIUM', 7.0),
('Ferfer Tera Gerji', 'FT-GER', 'Addis Ababa', 'Gerji, Mebrat Hail, near Roba Dabo', 8.9968, 38.8094, '08:00:00', '22:00:00', FALSE, FALSE, FALSE, 'LOW', 7.0);

INSERT INTO menu_categories (name, description, display_order) VALUES
('Firfir and Breakfast', 'Morning firfir, chechebsa, ful, fetira, pancakes, and egg plates', 1),
('Meat Dishes', 'Wot, tibs, kitfo, and other meat plates served with injera', 2),
('Fasting Dishes', 'Yetsom plates with no meat or dairy, including shiro, beyaynetu, and pasta', 3),
('Western Dishes', 'Pizza, burgers, shawarma, sandwiches, salads, pasta, and fries', 4),
('Drinks', 'Buna, tea, juice, soft drinks, and water', 5);

INSERT INTO food_items (
    category_id, sku, name, description, image_url, base_price,
    vegetarian, spicy, prep_time_minutes, active
)
SELECT c.id, v.sku, v.name, v.description, NULL, v.base_price, v.vegetarian, v.spicy, v.prep_time_minutes, TRUE
FROM menu_categories c
JOIN (
    VALUES
    ('Firfir and Breakfast', 'FT-FIRF-01', 'Ye Beg Firfir', 'Torn injera mixed with lamb sauce, berbere, and niter kibbeh', 280.00, FALSE, TRUE, 15),
    ('Firfir and Breakfast', 'FT-FIRF-02', 'Ye Tsom Firfir', 'Fasting firfir made with injera, berbere, and oil, with no meat or dairy', 250.00, TRUE, TRUE, 12),
    ('Firfir and Breakfast', 'FT-FIRF-03', 'Tibs Firfir', 'Injera firfir mixed with leftover tibs, onion, and chili', 330.00, FALSE, TRUE, 15),
    ('Firfir and Breakfast', 'FT-FIRF-04', 'Quanta Firfir', 'Dried beef firfir cooked with onion, chili, and spiced butter', 350.00, FALSE, TRUE, 18),
    ('Firfir and Breakfast', 'FT-FIRF-05', 'Telba Firfir', 'Injera firfir with flaxseed sauce, common on fasting days', 300.00, TRUE, FALSE, 12),
    ('Firfir and Breakfast', 'FT-FIRF-06', 'Dirkosh Firfir', 'Dried injera firfir cooked with berbere sauce', 300.00, FALSE, TRUE, 15),
    ('Firfir and Breakfast', 'FT-CHEK-07', 'Chechebsa', 'Torn flatbread tossed in niter kibbeh and berbere', 280.00, FALSE, TRUE, 15),
    ('Firfir and Breakfast', 'FT-CHEK-08', 'Special Chechebsa', 'Chechebsa served with yogurt and a side of honey', 350.00, FALSE, TRUE, 18),
    ('Firfir and Breakfast', 'FT-FUL-09', 'Ful', 'Fava beans with onion, tomato, chili, and oil', 250.00, TRUE, TRUE, 12),
    ('Firfir and Breakfast', 'FT-FUL-10', 'Ful with Avocado', 'Ful topped with sliced avocado', 300.00, TRUE, TRUE, 12),
    ('Firfir and Breakfast', 'FT-FET-11', 'Fetira', 'Layered pan bread served with honey or sugar', 280.00, TRUE, FALSE, 15),
    ('Firfir and Breakfast', 'FT-FET-12', 'Special Fetira', 'Fetira served with egg and honey', 325.00, FALSE, FALSE, 16),
    ('Firfir and Breakfast', 'FT-ENKU-13', 'Enkulal Firfir', 'Scrambled eggs with onion, tomato, and chili', 250.00, FALSE, TRUE, 10),
    ('Firfir and Breakfast', 'FT-OME-14', 'Omelet', 'Plain omelet served with bread', 300.00, FALSE, FALSE, 10),
    ('Firfir and Breakfast', 'FT-OME-15', 'Special Omelet', 'Omelet with onion, tomato, chili, and cheese', 350.00, FALSE, TRUE, 12),
    ('Firfir and Breakfast', 'FT-PAN-16', 'Pancake', 'Plain pancakes served with honey or syrup', 280.00, TRUE, FALSE, 12),
    ('Firfir and Breakfast', 'FT-PAN-17', 'Special Pancakes', 'Pancakes served with fruit and honey', 360.00, TRUE, FALSE, 14),

    ('Meat Dishes', 'FT-DORO-18', 'Doro Wot', 'Chicken stew in berbere and niter kibbeh, served with egg and injera', 650.00, FALSE, TRUE, 35),
    ('Meat Dishes', 'FT-TIBS-19', 'Key Tibs', 'Pan-fried beef with onion, rosemary, and awaze', 400.00, FALSE, TRUE, 22),
    ('Meat Dishes', 'FT-TIBS-20', 'Special Tibs', 'A larger tibs plate with tomato, onion, and green chili', 500.00, FALSE, TRUE, 25),
    ('Meat Dishes', 'FT-TIBS-21', 'Derek Tibs', 'Dry-fried beef tibs with onion, rosemary, and chili', 420.00, FALSE, TRUE, 22),
    ('Meat Dishes', 'FT-SHEK-22', 'Shekla Tibs', 'Beef tibs served sizzling in a clay pan', 480.00, FALSE, TRUE, 25),
    ('Meat Dishes', 'FT-KITF-23', 'Kitfo', 'Minced beef with mitmita and niter kibbeh, served with ayib and gomen', 550.00, FALSE, TRUE, 18),
    ('Meat Dishes', 'FT-KITF-24', 'Special Kitfo', 'A larger kitfo plate with ayib, gomen, and injera', 650.00, FALSE, TRUE, 20),
    ('Meat Dishes', 'FT-GORE-25', 'Gored Gored', 'Cubed raw beef tossed in mitmita and niter kibbeh', 500.00, FALSE, TRUE, 15),
    ('Meat Dishes', 'FT-DULE-26', 'Dulet', 'Minced tripe, liver, and beef cooked with onion and mitmita', 400.00, FALSE, TRUE, 22),
    ('Meat Dishes', 'FT-MINC-27', 'Minchet Abish', 'Minced beef cooked with onion, chili, and a light sauce', 380.00, FALSE, TRUE, 20),
    ('Meat Dishes', 'FT-GOBE-28', 'Gomen Besiga', 'Collard greens cooked with beef, onion, and mild spices', 450.00, FALSE, FALSE, 25),

    ('Fasting Dishes', 'FT-BEYA-29', 'Normal Beyaynetu', 'Fasting platter with shiro, misir, gomen, and beetroot on injera', 350.00, TRUE, FALSE, 18),
    ('Fasting Dishes', 'FT-BEYA-30', 'Special Beyaynetu', 'A fuller fasting platter with extra vegetable sides', 400.00, TRUE, FALSE, 20),
    ('Fasting Dishes', 'FT-SHIR-31', 'Shiro', 'Chickpea shiro served with injera', 300.00, TRUE, TRUE, 15),
    ('Fasting Dishes', 'FT-SHIR-32', 'Special Shiro', 'Shiro with a richer sauce and extra injera', 350.00, TRUE, TRUE, 16),
    ('Fasting Dishes', 'FT-SHIR-33', 'Tegamino Shiro', 'Shiro served bubbling in a clay pot', 350.00, TRUE, TRUE, 18),
    ('Fasting Dishes', 'FT-SHIR-34', 'Bozena Shiro', 'Shiro cooked with small pieces of beef', 380.00, FALSE, TRUE, 18),
    ('Fasting Dishes', 'FT-MISR-35', 'Misir Wot', 'Red lentil stew cooked with berbere, onion, and garlic', 320.00, TRUE, TRUE, 18),
    ('Fasting Dishes', 'FT-KIK-36', 'Kik Alicha', 'Yellow split peas simmered with turmeric and mild spices', 300.00, TRUE, FALSE, 18),
    ('Fasting Dishes', 'FT-GOMN-37', 'Gomen', 'Collard greens cooked with garlic and mild spices', 250.00, TRUE, FALSE, 15),
    ('Fasting Dishes', 'FT-SUF-38', 'Suf Fitfit', 'Injera mixed with safflower seed sauce', 300.00, TRUE, FALSE, 12),
    ('Fasting Dishes', 'FT-TIMA-39', 'Timatim Lebleb', 'Fresh tomato and onion salad with chili and oil', 280.00, TRUE, TRUE, 8),
    ('Fasting Dishes', 'FT-ASA-40', 'Asa Gulash', 'Fish stew with onion, tomato, and mild spices', 450.00, FALSE, FALSE, 22),
    ('Fasting Dishes', 'FT-FASO-41', 'Fasolia', 'Green beans and carrots cooked with onion and mild spices', 280.00, TRUE, FALSE, 15),

    ('Western Dishes', 'FT-PAST-42', 'Pasta Be Sugo', 'Pasta in tomato sauce, a common fasting option', 300.00, TRUE, FALSE, 15),
    ('Western Dishes', 'FT-PAST-43', 'Pasta Be Atikilt', 'Pasta with mixed vegetables', 350.00, TRUE, FALSE, 16),
    ('Western Dishes', 'FT-PAST-44', 'Pasta Be Meat', 'Pasta served with minced beef sauce', 380.00, FALSE, FALSE, 18),
    ('Western Dishes', 'FT-BURG-45', 'Special Burger', 'Beef burger with cheese, salad, and sauce', 450.00, FALSE, FALSE, 18),
    ('Western Dishes', 'FT-BURG-46', 'Beef Burger', 'Beef patty burger with salad and sauce', 400.00, FALSE, FALSE, 16),
    ('Western Dishes', 'FT-BURG-47', 'Cheese Burger', 'Beef burger with cheese', 430.00, FALSE, FALSE, 16),
    ('Western Dishes', 'FT-BURG-48', 'Egg Burger', 'Burger served with a fried egg', 400.00, FALSE, FALSE, 16),
    ('Western Dishes', 'FT-BURG-49', 'Fasting Burger', 'Vegetable patty burger with no meat or dairy', 350.00, TRUE, FALSE, 16),
    ('Western Dishes', 'FT-SHAW-50', 'Chicken Shawarma', 'Chicken shawarma wrap with salad and sauce', 450.00, FALSE, FALSE, 15),
    ('Western Dishes', 'FT-SHAW-51', 'Special Shawarma', 'A larger shawarma with extra meat and salad', 470.00, FALSE, FALSE, 16),
    ('Western Dishes', 'FT-SHAW-52', 'Vegetable Shawarma', 'Vegetable shawarma wrap with salad and sauce', 360.00, TRUE, FALSE, 14),
    ('Western Dishes', 'FT-PIZZ-53', 'Special Pizza', 'House pizza with beef, vegetables, and cheese', 500.00, FALSE, FALSE, 25),
    ('Western Dishes', 'FT-PIZZ-54', 'Margarita Pizza', 'Pizza with tomato sauce and cheese', 420.00, TRUE, FALSE, 22),
    ('Western Dishes', 'FT-PIZZ-55', 'Vegetable Pizza', 'Pizza topped with mixed vegetables', 380.00, TRUE, FALSE, 22),
    ('Western Dishes', 'FT-PIZZ-56', 'Chicken Pizza', 'Pizza topped with chicken and cheese', 480.00, FALSE, FALSE, 24),
    ('Western Dishes', 'FT-PIZZ-57', 'Beef Pizza', 'Pizza topped with beef and cheese', 430.00, FALSE, FALSE, 24),
    ('Western Dishes', 'FT-SAND-58', 'Club Sandwich', 'Triple-layer sandwich with chicken, egg, and salad', 450.00, FALSE, FALSE, 14),
    ('Western Dishes', 'FT-SAND-59', 'Chicken Sandwich', 'Chicken sandwich with salad and sauce', 480.00, FALSE, FALSE, 14),
    ('Western Dishes', 'FT-SAND-60', 'Vegetable Sandwich', 'Vegetable sandwich with salad and sauce', 330.00, TRUE, FALSE, 12),
    ('Western Dishes', 'FT-SAND-61', 'Egg Sandwich', 'Egg sandwich with salad', 300.00, FALSE, FALSE, 10),
    ('Western Dishes', 'FT-SALA-62', 'Normal Salad', 'Fresh garden salad with tomato, cucumber, and lettuce', 320.00, TRUE, FALSE, 8),
    ('Western Dishes', 'FT-SALA-63', 'Chicken Salad', 'Garden salad topped with chicken', 400.00, FALSE, FALSE, 12),
    ('Western Dishes', 'FT-SALA-64', 'Tuna Salad', 'Garden salad topped with tuna', 420.00, FALSE, FALSE, 12),
    ('Western Dishes', 'FT-FRIE-65', 'French Fries', 'Fried potato chips served with sauce', 280.00, TRUE, FALSE, 12),

    ('Drinks', 'FT-BUNA-66', 'Buna', 'Ethiopian coffee served in a small cup', 30.00, TRUE, FALSE, 8),
    ('Drinks', 'FT-MAC-67', 'Macchiato', 'Short espresso with foamed milk', 40.00, TRUE, FALSE, 5),
    ('Drinks', 'FT-SHA-68', 'Shai', 'Black tea, plain or with spice', 25.00, TRUE, FALSE, 5),
    ('Drinks', 'FT-SPRI-69', 'Spris', 'Layered avocado, mango, and papaya juice', 70.00, TRUE, FALSE, 6),
    ('Drinks', 'FT-WAT-70', 'Water 1L', 'Bottled water', 25.00, TRUE, FALSE, 1),
    ('Drinks', 'FT-SODA-71', 'Soft Drink', 'Coca-Cola, Fanta, or Sprite', 50.00, TRUE, FALSE, 1),
    ('Drinks', 'FT-TEJ-72', 'Tej', 'Honey wine served in a berele', 160.00, TRUE, FALSE, 3)
) AS v(category_name, sku, name, description, base_price, vegetarian, spicy, prep_time_minutes)
    ON c.name = v.category_name;

INSERT INTO branch_menu_items (branch_id, food_item_id, branch_price, available)
SELECT b.branch_id, f.id, f.base_price, TRUE
FROM branches b
CROSS JOIN food_items f
WHERE b.active = TRUE
  AND f.active = TRUE;

-- Bole is the busiest branch and prices sit a little higher.
UPDATE branch_menu_items bmi
SET branch_price = ROUND(f.base_price * 1.08, 2)
FROM branches b, food_items f
WHERE bmi.branch_id = b.branch_id
  AND bmi.food_item_id = f.id
  AND b.code = 'FT-BOLE';

-- Piassa is cheaper, and it does not serve kitfo or gored gored.
UPDATE branch_menu_items bmi
SET branch_price = ROUND(f.base_price * 0.95, 2)
FROM branches b, food_items f
WHERE bmi.branch_id = b.branch_id
  AND bmi.food_item_id = f.id
  AND b.code = 'FT-PIA';

UPDATE branch_menu_items bmi
SET available = FALSE
FROM branches b, food_items f
WHERE bmi.branch_id = b.branch_id
  AND bmi.food_item_id = f.id
  AND b.code = 'FT-PIA'
  AND f.sku IN ('FT-KITF-23', 'FT-KITF-24', 'FT-GORE-25');

-- Tej is sold only at Bole and Kazanchis.
UPDATE branch_menu_items bmi
SET available = FALSE
FROM branches b, food_items f
WHERE bmi.branch_id = b.branch_id
  AND bmi.food_item_id = f.id
  AND f.sku = 'FT-TEJ-72'
  AND b.code NOT IN ('FT-BOLE', 'FT-KAZ');
