
-- =====================================================
-- D&D Homebrew Database
-- Starter Data
-- =====================================================
-- Run this script AFTER database_setup.sql.
--
-- This script inserts:
--   3 sample users
--   5 homebrew entries
--   5 abilities
--
-- The sample data is intended for development/testing.
-- =====================================================

USE finalproj_db;


-- -----------------------------------------------------
-- Insert sample users
-- -----------------------------------------------------

INSERT INTO Users (username, email, password_hash)
VALUES
    ('Chloe', 'chloe@example.com', 'sample_hash_001'),
    ('Patrick', 'patrick@example.com', 'sample_hash_002'),
    ('Fran', 'fran@example.com', 'sample_hash_003');


-- -----------------------------------------------------
-- Insert sample homebrew entries
-- -----------------------------------------------------

INSERT INTO Homebrews
    (creator_id, category_id, homebrew_name,
     homebrew_description, is_published)
VALUES
    (
        1,
        1,
        'The Arcane Researcher',
        'A scholar who studies magical phenomena and documents unusual discoveries.',
        TRUE
    ),
    (
        2,
        3,
        'Compass of the Lost',
        'A silver compass that guides its bearer toward a familiar location or object.',
        TRUE
    ),
    (
        1,
        2,
        'Wilderness Instinct',
        'A feat that improves a character''s ability to navigate and survive in natural environments.',
        TRUE
    ),
    (
        3,
        5,
        'Echoing Pulse',
        'A magical pulse that reveals the presence of nearby creatures.',
        TRUE
    ),
    (
        2,
        6,
        'Forgekeeper Tradition',
        'An artificer subclass focused on crafting, reinforcing, and repairing equipment.',
        FALSE
    );


-- -----------------------------------------------------
-- Insert abilities
-- -----------------------------------------------------

INSERT INTO Abilities
    (homebrew_id, ability_name, ability_description, display_order)
VALUES
    (
        1,
        'Arcane Notes',
        'Gain proficiency in Arcana and recall information about previously encountered magical phenomena.',
        1
    ),
    (
        2,
        'Guiding Needle',
        'Once per long rest, the compass can point toward a named familiar location or object on the same plane for one hour.',
        1
    ),
    (
        3,
        'Trailblazer',
        'Gain proficiency in Survival and advantage on checks made to avoid becoming lost in natural environments.',
        1
    ),
    (
        4,
        'Resonant Detection',
        'As an action, detect the presence of creatures within 30 feet for one round without identifying their exact locations.',
        1
    ),
    (
        5,
        'Reinforced Craft',
        'After a long rest, reinforce a nonmagical weapon or piece of armor, granting it a minor benefit until the next long rest.',
        1
    );


-- -----------------------------------------------------
-- Verify inserted data
-- -----------------------------------------------------

SELECT * FROM Users;
SELECT * FROM Categories;
SELECT * FROM Homebrews;
SELECT * FROM Abilities;


-- -----------------------------------------------------
-- Verify relationships with JOIN
-- -----------------------------------------------------

SELECT
    h.homebrew_id,
    h.homebrew_name,
    c.category_name,
    u.username AS creator,
    h.is_published,
    a.ability_name,
    a.ability_description
FROM Homebrews h
JOIN Categories c ON h.category_id = c.category_id
JOIN Users u ON h.creator_id = u.user_id
LEFT JOIN Abilities a ON h.homebrew_id = a.homebrew_id
ORDER BY h.homebrew_id, a.display_order;
