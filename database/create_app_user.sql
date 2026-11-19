
-- =====================================================
-- D&D Homebrew Database
-- Application User Setup
-- =====================================================

-- Create a dedicated user for the Java application.
-- Change the password placeholder before executing.

CREATE USER IF NOT EXISTS 'homebrew_app'@'localhost'
IDENTIFIED BY 'CHANGE_THIS_TO_A_SECURE_PASSWORD';

-- Ensure the application user has the necessary permissions.
-- These permissions allow normal database operations
-- without allowing the user to modify the database structure.

GRANT SELECT, INSERT, UPDATE, DELETE
ON finalproj_db.*
TO 'homebrew_app'@'localhost';

-- Display the user's permissions for verification.
SHOW GRANTS FOR 'homebrew_app'@'localhost';
