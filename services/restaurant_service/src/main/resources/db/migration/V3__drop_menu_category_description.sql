-- Category headings are identified by name and display order.
-- The unused description column is removed from menu_categories.
ALTER TABLE menu_categories DROP COLUMN description;
