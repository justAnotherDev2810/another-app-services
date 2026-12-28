
SET search_path TO app_schema_users_service;

-- add updatedAt column to categories table
ALTER TABLE categories
    ADD COLUMN updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- add updatedAt column to expenses table
ALTER TABLE expenses
    ADD COLUMN updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

