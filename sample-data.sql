-- AssetWatch Demo Seed Data (Run after Hibernate creates tables in assetwatch_db)
-- Passwords (BCrypt):
--   admin@assetwatch.com -> admin123
--   rahul@assetwatch.com -> user123
--   priya@assetwatch.com -> user123

USE assetwatch_db;

-- 1. Users (1 Admin: Satyam Admin + 2 Employees: Rahul Verma, Priya Sharma)
INSERT INTO login_details
(created_on, last_updated, first_name, last_name, email, password, role, department, status)
VALUES
(CURDATE(), NOW(), 'Satyam', 'Admin', 'admin@assetwatch.com',
 '$2a$10$jfGy0ObLinlkCY/3zznHhuTAy.BkET9S.zdRygKZmdKj/DwiMUy7u', 'ROLE_ADMIN', 'IT', b'1'),
(CURDATE(), NOW(), 'Rahul', 'Verma', 'rahul@assetwatch.com',
 '$2a$10$YZ9vtNSTBbzr0Atzzsw7tujOELEerBt2idc5MzNNZ.vPUrvQjInpK', 'ROLE_USER', 'SALES', b'1'),
(CURDATE(), NOW(), 'Priya', 'Sharma', 'priya@assetwatch.com',
 '$2a$10$5KacYLPPZQUZTzfk.PRY.u3BkrKw624KzU8mg0Cn1D83GWnv3vTh6', 'ROLE_USER', 'FINANCE', b'1');

-- 2. Assets (includes AVAILABLE, ASSIGNED, UNDER_REPAIR, RETIRED, and an expiring warranty)
INSERT INTO assets
(created_on, last_updated, asset_name, serial_no, category, cost, purchase_date, warranty_expiry, asset_status, status)
VALUES
(CURDATE(), NOW(), 'ThinkPad X1 Carbon', 'SN-TPX1-1001', 'LAPTOP', 125000.0,
 DATE_SUB(CURDATE(), INTERVAL 350 DAY), DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'AVAILABLE', b'1'),
(CURDATE(), NOW(), 'MacBook Pro 14', 'SN-MAC-1002', 'LAPTOP', 165000.0,
 DATE_SUB(CURDATE(), INTERVAL 180 DAY), DATE_ADD(CURDATE(), INTERVAL 185 DAY), 'ASSIGNED', b'1'),
(CURDATE(), NOW(), 'Dell UltraSharp 27', 'SN-DELL-1003', 'MONITOR', 18000.0,
 DATE_SUB(CURDATE(), INTERVAL 400 DAY), DATE_ADD(CURDATE(), INTERVAL 22 DAY), 'UNDER_REPAIR', b'1'),
(CURDATE(), NOW(), 'iPhone 15 Work', 'SN-IPH-1004', 'MOBILE', 75000.0,
 DATE_SUB(CURDATE(), INTERVAL 90 DAY), DATE_ADD(CURDATE(), INTERVAL 275 DAY), 'AVAILABLE', b'1'),
(CURDATE(), NOW(), 'HP EliteDesk 800', 'SN-HP-1005', 'DESKTOP', 62000.0,
 DATE_SUB(CURDATE(), INTERVAL 900 DAY), DATE_SUB(CURDATE(), INTERVAL 100 DAY), 'RETIRED', b'1');

-- 3. Asset Assignments (1 ACTIVE assignment to Rahul -> Offboarding BLOCKED; Priya has none -> CLEARED)
INSERT INTO asset_assignments
(created_on, last_updated, asset_id, user_id, assign_date, return_date, condition_note, assignment_status)
VALUES
(CURDATE(), NOW(),
 (SELECT id FROM assets WHERE serial_no = 'SN-MAC-1002'),
 (SELECT user_id FROM login_details WHERE email = 'rahul@assetwatch.com'),
 DATE_SUB(CURDATE(), INTERVAL 20 DAY), NULL, 'Issued for Sales client demos', 'ACTIVE'),
(CURDATE(), NOW(),
 (SELECT id FROM assets WHERE serial_no = 'SN-TPX1-1001'),
 (SELECT user_id FROM login_details WHERE email = 'priya@assetwatch.com'),
 DATE_SUB(CURDATE(), INTERVAL 60 DAY), DATE_SUB(CURDATE(), INTERVAL 15 DAY), 'Returned in good condition', 'RETURNED');

-- 4. Repair Logs (Dell Monitor cost = 18000; repairs = 5500 + 6000 = 11500 > 50% of 18000!)
INSERT INTO repair_logs
(created_on, last_updated, asset_id, issue, vendor_name, vendor_contact, sent_date, resolve_date, repair_cost, repair_status)
VALUES
(CURDATE(), NOW(),
 (SELECT id FROM assets WHERE serial_no = 'SN-DELL-1003'),
 'Power supply board replacement', 'QuickFix IT Care', '9876543210',
 DATE_SUB(CURDATE(), INTERVAL 45 DAY), DATE_SUB(CURDATE(), INTERVAL 35 DAY), 5500.0, 'RESOLVED'),
(CURDATE(), NOW(),
 (SELECT id FROM assets WHERE serial_no = 'SN-DELL-1003'),
 'Display backlight panel flickering', 'QuickFix IT Care', '9876543210',
 DATE_SUB(CURDATE(), INTERVAL 5 DAY), NULL, 6000.0, 'IN_PROGRESS');
