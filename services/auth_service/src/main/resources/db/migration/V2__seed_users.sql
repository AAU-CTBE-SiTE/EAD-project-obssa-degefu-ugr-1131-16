-- Demo accounts for local defense and API checks.
-- Passwords are BCrypt hashes. Plain values are documented for development only:
-- CUSTOMER  customer@ferfertera.et  Customer123!
-- STAFF     staff@ferfertera.et     Staff123!
-- DRIVER    driver@ferfertera.et    Driver123!
-- ADMIN     admin@ferfertera.et     Admin123!

INSERT INTO user_accounts (email, password_hash, role, enabled) VALUES
('customer@ferfertera.et', '$2b$10$7KCRNQK7PRa6cAiqTDJ3geeZVM75VaPJqeE/87PKOCA2sWJfazYFO', 'CUSTOMER', TRUE),
('staff@ferfertera.et', '$2b$10$T/zyjdwwX0O5m2OSNLX3LeBYpE.7W9TVtnQHLevyOevwrPF1wdS9O', 'STAFF', TRUE),
('driver@ferfertera.et', '$2b$10$Lhx3490eT3PlDmvMeJlYfejTL29ezP8UdD0OM1kF6qmJdebPCfL9e', 'DRIVER', TRUE),
('admin@ferfertera.et', '$2b$10$uOVn7fdKavIucslXOgC6seru/pdmqFGawyTiOPuALTxbqtuF9n3ZW', 'ADMIN', TRUE);
