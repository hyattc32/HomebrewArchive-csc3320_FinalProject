
-- =====================================================
-- D&D Homebrew Database
-- Starter Data
-- =====================================================
-- Run AFTER database_setup.sql.
--
-- Inserts:
--   3 sample users
--   12 homebrew entries
--   12 abilities
--
-- All sample users have NULL email and password_hash.
-- SavedHomebrews is intentionally left empty.
-- =====================================================

USE finalproj_db;


-- -----------------------------------------------------
-- Insert sample users
-- -----------------------------------------------------

INSERT INTO Users (username, email, password_hash)
VALUES
    ('Chloe', NULL, NULL),
    ('User1', NULL, NULL),
    ('User2', NULL, NULL);


-- -----------------------------------------------------
-- Insert sample homebrew entries
-- -----------------------------------------------------

INSERT INTO Homebrews
    (creator_id, category_id, homebrew_name,
     homebrew_description, is_published)
VALUES

    -- BACKGROUNDS

    (
        (SELECT user_id FROM Users WHERE username = 'Chloe'),
        (SELECT category_id FROM Categories WHERE category_name = 'Background'),
        'The Arcane Researcher',
        'A scholar who studies magical phenomena and documents unusual discoveries. Years of research have given them a talent for identifying unfamiliar magical effects.',
        TRUE
    ),
    (
        (SELECT user_id FROM Users WHERE username = 'User1'),
        (SELECT category_id FROM Categories WHERE category_name = 'Background'),
        'The Wandering Cartographer',
        'A traveling mapmaker who has explored forgotten roads, dangerous wilderness, and settlements absent from most maps.',
        FALSE
    ),

    -- FEATS

    (
        (SELECT user_id FROM Users WHERE username = 'User2'),
        (SELECT category_id FROM Categories WHERE category_name = 'Feat'),
        'Wilderness Instinct',
        'You have developed an exceptional ability to navigate and survive in natural environments. You are especially skilled at recognizing signs of nearby creatures and environmental dangers.',
        TRUE
    ),
    (
        (SELECT user_id FROM Users WHERE username = 'Chloe'),
        (SELECT category_id FROM Categories WHERE category_name = 'Feat'),
        'Arcane Resilience',
        'Your repeated exposure to magical forces has strengthened your ability to withstand them, allowing you to better resist certain magical effects.',
        FALSE
    ),

    -- MAGIC ITEMS

    (
        (SELECT user_id FROM Users WHERE username = 'User1'),
        (SELECT category_id FROM Categories WHERE category_name = 'Magic Item'),
        'Compass of the Lost',
        'A silver compass that guides its bearer toward a familiar location or object. Its needle occasionally spins when powerful magic is nearby.',
        TRUE
    ),
    (
        (SELECT user_id FROM Users WHERE username = 'Chloe'),
        (SELECT category_id FROM Categories WHERE category_name = 'Magic Item'),
        'Lantern of Forgotten Stars',
        'An ornate lantern containing a faintly glowing star. Its light reveals hidden markings and faint traces of magical energy.',
        FALSE
    ),

    -- SPECIES

    (
        (SELECT user_id FROM Users WHERE username = 'Chloe'),
        (SELECT category_id FROM Categories WHERE category_name = 'Species'),
        'Ashenborn',
        'A mysterious humanoid species descended from beings who survived an ancient magical catastrophe. Their skin carries subtle patterns resembling cooled embers.',
        TRUE
    ),
    (
        (SELECT user_id FROM Users WHERE username = 'User2'),
        (SELECT category_id FROM Categories WHERE category_name = 'Species'),
        'Mosskin',
        'Small, nature-attuned humanoids who live among ancient forests. Their appearance often incorporates moss, bark-like markings, and other natural features.',
        FALSE
    ),

    -- SPELLS

    (
        (SELECT user_id FROM Users WHERE username = 'User2'),
        (SELECT category_id FROM Categories WHERE category_name = 'Spell'),
        'Echoing Pulse',
        'A magical pulse that reveals the presence of nearby creatures. The caster senses a brief resonance from living beings within range.',
        TRUE
    ),
    (
        (SELECT user_id FROM Users WHERE username = 'User1'),
        (SELECT category_id FROM Categories WHERE category_name = 'Spell'),
        'Starlight Veil',
        'A shimmering veil of starlight surrounds a creature, providing a faint glow and briefly obscuring its appearance in dim environments.',
        FALSE
    ),

    -- SUBCLASSES

    (
        (SELECT user_id FROM Users WHERE username = 'User1'),
        (SELECT category_id FROM Categories WHERE category_name = 'Subclass'),
        'Forgekeeper Tradition',
        'An artificer subclass focused on crafting, reinforcing, and repairing equipment. Forgekeepers specialize in preparing their allies for dangerous expeditions.',
        TRUE
    ),
    (
        (SELECT user_id FROM Users WHERE username = 'Chloe'),
        (SELECT category_id FROM Categories WHERE category_name = 'Subclass'),
        'Way of the Astral Blade',
        'A monk subclass that channels celestial energy into weapon strikes and defensive techniques, drawing power from the stars.',
        TRUE
    );


-- -----------------------------------------------------
-- Insert abilities
-- -----------------------------------------------------

INSERT INTO Abilities
    (homebrew_id, ability_name, ability_description, display_order)
VALUES
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'The Arcane Researcher'),
        'Arcane Notes',
        'Gain proficiency in Arcana and recall information about previously encountered magical phenomena.',
        1
    ),
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'The Wandering Cartographer'),
        'Unfamiliar Territory',
        'You can identify landmarks and natural features that help you determine your approximate location when traveling.',
        1
    ),
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'Wilderness Instinct'),
        'Trailblazer',
        'Gain proficiency in Survival and advantage on checks made to avoid becoming lost in natural environments.',
        1
    ),
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'Arcane Resilience'),
        'Magical Fortitude',
        'You have learned to recognize and withstand magical influences, improving your ability to resist certain magical effects.',
        1
    ),
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'Compass of the Lost'),
        'Guiding Needle',
        'Once per long rest, the compass can point toward a named familiar location or object on the same plane for one hour.',
        1
    ),
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'Lantern of Forgotten Stars'),
        'Revealing Light',
        'The lantern reveals hidden magical markings within its light radius.',
        1
    ),
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'Ashenborn'),
        'Ember Resistance',
        'Your connection to ancient flames grants you resistance to environmental heat and minor fire-related effects.',
        1
    ),
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'Mosskin'),
        'Forest Dweller',
        'You are naturally adapted to forest environments and can move through nonmagical difficult terrain caused by plants more easily.',
        1
    ),
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'Echoing Pulse'),
        'Resonant Detection',
        'As an action, detect the presence of creatures within 30 feet for one round without identifying their exact locations.',
        1
    ),
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'Starlight Veil'),
        'Celestial Shroud',
        'Create a faint veil of starlight around yourself or an ally, providing a brief visual concealment in dim light.',
        1
    ),
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'Forgekeeper Tradition'),
        'Reinforced Craft',
        'After a long rest, reinforce a nonmagical weapon or piece of armor, granting it a minor benefit until the next long rest.',
        1
    ),
    (
        (SELECT homebrew_id FROM Homebrews WHERE homebrew_name = 'Way of the Astral Blade'),
        'Astral Strike',
        'Channel celestial energy through your weapon to briefly enhance the damage of a successful strike.',
        1
    );


-- -----------------------------------------------------
-- Verify inserted data
-- -----------------------------------------------------

SELECT * FROM Users;
SELECT * FROM Categories;
SELECT * FROM Homebrews;
SELECT * FROM Abilities;
SELECT * FROM SavedHomebrews;


-- -----------------------------------------------------
-- Verify homebrew details and relationships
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
