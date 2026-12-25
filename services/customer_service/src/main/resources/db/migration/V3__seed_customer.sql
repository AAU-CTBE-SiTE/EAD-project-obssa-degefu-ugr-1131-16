-- Demo profile for the seeded CUSTOMER account (user id 1 in auth-service).
-- New customers still get an empty profile the first time they open it.

INSERT INTO customer_profiles (user_id, full_name, phone) VALUES
(1, 'Hanna Bekele', '0911223344');

INSERT INTO saved_addresses (user_id, label, street_address, sub_city, latitude, longitude, is_default) VALUES
(1, 'Home', 'Bole, behind Edna Mall, house 214', 'Bole', 8.9971, 38.7894, TRUE),
(1, 'Work', 'Kazanchis, near the UNECA back gate', 'Kirkos', 9.0178, 38.7679, FALSE);
