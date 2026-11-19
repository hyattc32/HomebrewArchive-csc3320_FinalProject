
-- MySQL Workbench Forward Engineering

-- DROP DATABASE IF EXISTS `finalproj_db`;

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema finalproj_db
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `finalproj_db`
DEFAULT CHARACTER SET utf8mb4;

USE `finalproj_db`;

-- -----------------------------------------------------
-- Table `finalproj_db`.`Users`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `finalproj_db`.`Users` (
  `user_id` INT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `email` VARCHAR(100) NOT NULL,
  `password_hash` VARCHAR(100) NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE INDEX `username_UNIQUE` (`username` ASC) VISIBLE,
  UNIQUE INDEX `email_UNIQUE` (`email` ASC) VISIBLE
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `finalproj_db`.`Categories`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `finalproj_db`.`Categories` (
  `category_id` INT NOT NULL AUTO_INCREMENT,
  `category_name` VARCHAR(50) NOT NULL,
  PRIMARY KEY (`category_id`),
  UNIQUE INDEX `category_name_UNIQUE` (`category_name` ASC) VISIBLE
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `finalproj_db`.`Homebrews`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `finalproj_db`.`Homebrews` (
  `homebrew_id` INT NOT NULL AUTO_INCREMENT,
  `creator_id` INT NOT NULL,
  `category_id` INT NOT NULL,
  `homebrew_name` VARCHAR(100) NOT NULL,
  `homebrew_description` TEXT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_published` BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (`homebrew_id`),
  INDEX `creator_id_idx` (`creator_id` ASC) VISIBLE,
  INDEX `category_id_idx` (`category_id` ASC) VISIBLE,
  CONSTRAINT `fk_creator_id`
    FOREIGN KEY (`creator_id`)
    REFERENCES `finalproj_db`.`Users` (`user_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_homebrews_category_id`
    FOREIGN KEY (`category_id`)
    REFERENCES `finalproj_db`.`Categories` (`category_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `finalproj_db`.`Abilities`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `finalproj_db`.`Abilities` (
  `ability_id` INT NOT NULL AUTO_INCREMENT,
  `homebrew_id` INT NOT NULL,
  `ability_name` VARCHAR(100) NOT NULL,
  `ability_description` TEXT NULL,
  `display_order` INT NULL,
  PRIMARY KEY (`ability_id`),
  INDEX `homebrew_id_idx` (`homebrew_id` ASC) VISIBLE,
  CONSTRAINT `fk_abilities_homebrew_id`
    FOREIGN KEY (`homebrew_id`)
    REFERENCES `finalproj_db`.`Homebrews` (`homebrew_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `finalproj_db`.`SavedHomebrews`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `finalproj_db`.`SavedHomebrews` (
  `user_id` INT NOT NULL,
  `homebrew_id` INT NOT NULL,
  `saved_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`, `homebrew_id`),
  INDEX `homebrew_id_idx` (`homebrew_id` ASC) VISIBLE,
  CONSTRAINT `fk_savedhomebrews_user_id`
    FOREIGN KEY (`user_id`)
    REFERENCES `finalproj_db`.`Users` (`user_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_savedhomebrews_homebrew_id`
    FOREIGN KEY (`homebrew_id`)
    REFERENCES `finalproj_db`.`Homebrews` (`homebrew_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Insert default homebrew categories
-- -----------------------------------------------------
INSERT IGNORE INTO `Categories` (`category_name`)
VALUES
    ('Background'),
    ('Feat'),
    ('Magic Item'),
    ('Species'),
    ('Spell'),
    ('Subclass');

-- -----------------------------------------------------
-- Restore MySQL settings
-- -----------------------------------------------------
SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
