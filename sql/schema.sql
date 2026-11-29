CREATE DATABASE CURSED_JUNGLE_MANSION;
USE CURSED_JUNGLE_MANSION;

CREATE TABLE users(
	user_id INT AUTO_INCREMENT PRIMARY KEY, 
	username VARCHAR(30) NOT NULL UNIQUE, 
	password_hash VARCHAR(255) NOT NULL, 
	email VARCHAR(30) UNIQUE, 
	created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE players(
	player_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    player_name VARCHAR(50) NOT NULL, 
    health INT NOT NULL DEFAULT 100,
    max_health INT NOT NULL DEFAULT 100,
    energy INT NOT NULL DEFAULT 100,
    max_energy INT NOT NULL DEFAULT 100,
    score INT NOT NULL DEFAULT 0,
    relics_found INT NOT NULL DEFAULT 0,
    game_completed TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY(user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE rooms(
	room_id INT AUTO_INCREMENT PRIMARY KEY,
    room_name VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    floor_number INT NOT NULL,
    bg_image VARCHAR(100),
    has_trap TINYINT(1) NOT NULL DEFAULT 0,
    trap_damage INT NOT NULL DEFAULT 0,
    is_locked TINYINT(1) NOT NULL DEFAULT 0
);

CREATE TABLE room_connections(
    connection_id INT AUTO_INCREMENT PRIMARY KEY,
    from_room_id INT NOT NULL,
    to_room_id INT NOT NULL,
    direction VARCHAR(10) NOT NULL,            
    FOREIGN KEY(from_room_id) REFERENCES rooms(room_id),
    FOREIGN KEY(to_room_id) REFERENCES rooms(room_id),
    UNIQUE KEY unique_exit (from_room_id, direction)
);

CREATE TABLE items(
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(50) NOT NULL,
    item_type ENUM('WEAPON','RELIC','CONSUMABLE','KEY_ITEM') NOT NULL,
    description TEXT,
    effect_value INT NOT NULL DEFAULT 0, 
    icon_file VARCHAR(100),                    
    found_in_room INT,                             
    FOREIGN KEY(found_in_room) REFERENCES rooms(room_id)
);

CREATE TABLE player_inventory(
    inventory_id INT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL,
    item_id INT NOT NULL,
    collected_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_equipped TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY(player_id) REFERENCES players(player_id) ON DELETE CASCADE,
    FOREIGN KEY(item_id) REFERENCES items(item_id),
    UNIQUE KEY one_item_per_player(player_id, item_id)
);

CREATE TABLE save_states(
    save_id INT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL,
    slot_number INT NOT NULL DEFAULT 1, 
    current_room INT NOT NULL,
    health INT NOT NULL,
    energy INT NOT NULL,
    score INT NOT NULL,
    relics_found INT NOT NULL DEFAULT 0,
    saved_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(player_id) REFERENCES players(player_id) ON DELETE CASCADE,
    FOREIGN KEY(current_room) REFERENCES rooms(room_id),
    UNIQUE KEY one_slot_per_player (player_id, slot_number)
);

CREATE OR REPLACE VIEW leaderboard_view AS
    SELECT u.username, p.player_name, p.score, p.relics_found, p.game_completed,
	RANK() OVER(ORDER BY p.score DESC) AS rank_position
    FROM players p JOIN users u ON p.user_id = u.user_id ORDER BY p.score DESC LIMIT 10;
    
CREATE OR REPLACE VIEW collectible_items_view AS
    SELECT i.item_id, i.item_name, i.item_type, i.description, r.room_name AS found_in, r.floor_number
    FROM items i LEFT JOIN rooms r ON i.found_in_room = r.room_id WHERE i.item_type IN ('RELIC', 'KEY_ITEM')
    ORDER BY r.floor_number;
    
DELIMITER $$

CREATE TRIGGER after_relic_collected AFTER INSERT ON player_inventory
FOR EACH ROW
BEGIN
    DECLARE relic_count INT DEFAULT 0;
 
    -- Only act if the inserted item is a RELIC
    IF (SELECT item_type FROM items WHERE item_id = NEW.item_id) = 'RELIC' THEN
 
        -- Count how many relics this player now owns
        SELECT COUNT(*) INTO relic_count FROM player_inventory pi JOIN items i ON pi.item_id = i.item_id
        WHERE pi.player_id = NEW.player_id AND i.item_type = 'RELIC';
 
        -- Update the relics_found counter
        UPDATE players SET relics_found = relic_count WHERE player_id = NEW.player_id;

        -- If all 3 relics found, mark game as completable
        IF relic_count >= 3 THEN
            UPDATE players SET game_completed = 1 WHERE player_id = NEW.player_id;
        END IF;
    END IF;
END$$

CREATE TRIGGER after_save_created AFTER INSERT ON save_states
FOR EACH ROW
BEGIN
    DELETE FROM save_states
    WHERE player_id = NEW.player_id
      AND save_id NOT IN(SELECT save_id FROM(
      SELECT save_id FROM save_states WHERE player_id = NEW.player_id ORDER BY saved_at DESC LIMIT 3) AS keep_saves);
END$$
DELIMITER ;

-- run_history table
-- Stores a record of every completed/reset run per player.
-- Inserted by PlayerDAO.resetForNewGame() before stats are wiped.
-- Allows a player to play multiple times on the same account.
CREATE TABLE IF NOT EXISTS run_history (
    run_id INT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL,
    final_score INT NOT NULL DEFAULT 0,
    relics_found INT NOT NULL DEFAULT 0,
    game_completed TINYINT(1) NOT NULL DEFAULT 0,
    completed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (player_id) REFERENCES players(player_id) ON DELETE CASCADE
);

ALTER TABLE save_states
ADD COLUMN ballroom_vines_cut TINYINT(1) NOT NULL DEFAULT 0,
ADD COLUMN creature_defeated TINYINT(1) NOT NULL DEFAULT 0,
ADD COLUMN relic_order_revealed TINYINT(1) NOT NULL DEFAULT 0,
ADD COLUMN journal_read TINYINT(1) NOT NULL DEFAULT 0,
ADD COLUMN relic_slot_1 INT NOT NULL DEFAULT 0,
ADD COLUMN relic_slot_2 INT NOT NULL DEFAULT 0,
ADD COLUMN relic_slot_3 INT NOT NULL DEFAULT 0;
