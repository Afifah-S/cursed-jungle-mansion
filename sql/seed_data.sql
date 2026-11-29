USE cursed_jungle_mansion;

INSERT INTO rooms(room_name, description, floor_number, bg_image, has_trap, trap_damage, is_locked) VALUES
 
-- Floor 1: The Jungle Entry
('The Foyer',
 'You wake on a cracked marble floor. Jungle vines have burst through the walls. A rusted chandelier hangs above. The air smells of rot and earth.',
 1, 'foyer.png', 0, 0, 0),
 
('The Kitchen',
 'Copper pots hang from hooks thick with cobwebs. A rusted knife glints on the counter. Something skitters beneath the floorboards. Watch your step.',
 1, 'kitchen.png', 1, 15, 0),
 
('The Greenhouse',
 'The walls have been shattered by decades of jungle growth. Strange luminous plants fill every corner. One of them pulses with a faint green light.',
 1, 'greenhouse.png', 0, 0, 0),
 
-- Floor 2: The Haunted Halls
('The Trophy Room',
 'Mounted heads of jungle beasts line the walls. A hunter''s journal lies open on a pedestal. The eyes of the mounted animals seem to follow you.',
 2, 'trophy_room.png', 1, 20, 0),
 
('The Flooded Library',
 'Knee-deep black water covers the floor. Waterlogged books float past you. Something ancient and cursed glows beneath the surface.',
 2, 'library.png', 1, 10, 0),
 
('The Vine-Covered Ballroom',
 'A grand ballroom swallowed by the jungle. Vines hang from the ceiling like a canopy. A creature growls from somewhere in the darkness.',
 2, 'ballroom.png', 0, 0, 0),
 
-- Floor 3: The Cursed Attic
('The Overgrown Observatory',
 'A telescope points through a shattered roof. Stars are visible above. Strange constellation maps are pinned to the walls, all pointing inward.',
 3, 'observatory.png', 0, 0, 0),
 
('The Spirit Gallery',
 'Portraits of the mansion''s former owners line the walls. Their painted eyes move. A cursed relic hangs behind one portrait, pulsing red.',
 3, 'gallery.png', 1, 25, 0),
 
('The Sealed Chamber',
 'The final room. A massive stone door is sealed with three relic-shaped locks. Moonlight streams through a crack above. Freedom lies beyond.',
 3, 'sealed_chamber.png', 0, 0, 1);

INSERT INTO room_connections(from_room_id, to_room_id, direction) VALUES
-- Floor 1 connections
(1, 2, 'EAST'), -- Foyer → Kitchen
(2, 1, 'WEST'), -- Kitchen → Foyer
(1, 3, 'WEST'), -- Foyer → Greenhouse
(3, 1, 'EAST'), -- Greenhouse → Foyer
(1, 4, 'NORTH'), -- Foyer → Trophy Room (up to floor 2)
 
-- Floor 2 connections
(4, 1, 'SOUTH'), -- Trophy Room → Foyer
(4, 5, 'EAST'), -- Trophy Room → Library
(5, 4, 'WEST'), -- Library → Trophy Room
(4, 6, 'WEST'), -- Trophy Room → Ballroom
(6, 4, 'EAST'), -- Ballroom → Trophy Room
(5, 7, 'NORTH'), -- Library → Observatory (up to floor 3)
 
-- Floor 3 connections
(7, 5, 'SOUTH'), -- Observatory → Library
(7, 8, 'EAST'), -- Observatory → Spirit Gallery
(8, 7, 'WEST'), -- Spirit Gallery → Observatory
(7, 9, 'NORTH'), -- Observatory → Sealed Chamber
(9, 7, 'SOUTH'); -- Sealed Chamber → Observatory

INSERT INTO items(item_name, item_type, description, effect_value, icon_file, found_in_room) VALUES
 
-- WEAPONS
('Rusted Kitchen Knife','WEAPON', 'A heavy knife found in the kitchen. Still sharp enough to cut through vines — and worse.',25, 'knife.png',2),
('Hunter''s Machete','WEAPON', 'A well-balanced machete from the trophy room. Cuts through jungle growth and supernatural threats.',35, 'machete.png',4),
('Telescope Lens','WEAPON', 'Removed from the observatory telescope. Focuses light into a blinding beam. Effective on spirits.',40, 'lens.png',7),
 
-- CONSUMABLES
('Healing Herb','CONSUMABLE', 'A luminous plant from the greenhouse. Restores 30 health when consumed.',30, 'herb.png',3),
('Hunter''s Flask','CONSUMABLE', 'A flask of strange amber liquid from the trophy room journal. Restores 50 energy.',50, 'flask.png',4),
('Waterlogged Antidote','CONSUMABLE', 'Salvaged from the flooded library. Cures poison and restores 20 health.',20, 'antidote.png',5),
 
-- RELICS (all 3 must be collected to unlock The Sealed Chamber)
('Jade Serpent Relic','RELIC','A carved jade serpent coiled around a glowing emerald. Ancient jungle magic pulses within it.',100, 'relic_jade.png',3),
('Bone Mask Relic','RELIC','A mask made of interlocked bones. The eye sockets glow faintly red. Taken from the spirit gallery.',100,'relic_bone.png',8),
('Crystal Skull Relic','RELIC','A transparent crystal skull found beneath the library waters. Cold to the touch. Whispers to you.',100,'relic_skull.png',5),
 
-- KEY ITEMS
('Mansion Master Key','KEY_ITEM','A tarnished iron key found in the ballroom. Opens the Sealed Chamber when all relics are placed.',0, 'key.png',6),
('Hunter''s Journal','KEY_ITEM','A leather journal from the trophy room. Contains clues about the relics and room order.',0, 'journal.png',4);

