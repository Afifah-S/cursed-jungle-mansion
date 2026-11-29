package engine;

import dao.*;
import exception.*;
import interfaces.GameEventListener;
import model.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Central game logic controller.
 * Includes full puzzle system — item effects, creature combat,vine blocking, relic slot placement, and win condition.
 */
public class GameEngine
{
    // State
    private Player player;
    private Room currentRoom;
    private GameState gameState;
    private boolean gameOver = false;
    private boolean gameWon  = false;

    // DAO references
    private final RoomDAO roomDAO = new RoomDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final SaveDAO saveDAO = new SaveDAO();
    private final ItemDAO itemDAO = new ItemDAO();
    private final PlayerDAO playerDAO = new PlayerDAO();

    // Event listener
    private GameEventListener eventListener;

    public GameEngine(Player player)
    {
        this.player = player;
        this.gameState = new GameState();
    }

    // Initialisation
    public void initGame() throws SQLException
    {
        gameState = new GameState();
        gameOver = false;
        gameWon = false;
        currentRoom = roomDAO.loadRoom(player.getCurrentRoomId());
        loadInventoryFromDB();
        emit("Welcome, " + player.getPlayerName() + "!");
        emit("You awaken in the darkness of the Cursed Jungle Mansion.");
        emit(currentRoom.interact(player));
    }

    private void loadInventoryFromDB() throws SQLException
    {
        player.getInventory().clear();
        List<Item> items = inventoryDAO.loadInventory(player.getPlayerId());
        for (Item item : items)
            player.addItem(item);
    }

    // Movement
    public String move(String direction)
    {
        Integer targetRoomId = currentRoom.getExit(direction.toUpperCase());
        if (targetRoomId == null)
            return "There is no exit to the " + direction + ".";

        try
        {
            Room target = roomDAO.loadRoom(targetRoomId);

            // Puzzle: Ballroom is vine-blocked without knife
            if (target.getRoomId() == 6 && !gameState.isBallroomVinesCut())
            {
                return "The entrance to the Ballroom is completely blocked\n" +
                        "by thick jungle vines. You need something sharp to cut through.";
            }

            // Puzzle: Sealed Chamber needs all relics to be found to be allowed entry
            if (target.getRoomId() == 9)
            {
                if (player.getRelicsFound() < 3)
                {
                    return "The Sealed Chamber remains sealed. " +
                            "Until all three relics are recovered, the darkness within will not relent.";
                }

                boolean hasMasterKey = false;

                for (Item item : player.getInventory())
                {
                    if (item instanceof KeyItem && item.getItemName().contains("Key"))
                    {
                        hasMasterKey = true;
                        break;
                    }
                }

                if (!hasMasterKey)
                {
                    return "The Sealed Chamber is locked. " + "You need the Master Key to open it.";
                }
            }

            // Locked room check (generic)
            if (target.isLocked() && target.getRoomId() != 9)
            {
                boolean hasKey = false;
                for (Item item : player.getInventory())
                {
                    if (item instanceof KeyItem)
                    {
                        KeyItem key = (KeyItem) item;
                        if (key.getUnlocksRoomId() == target.getRoomId() || key.getUnlocksRoomId() == 0)
                        {
                            hasKey = true; break;
                        }
                    }
                }
                if (!hasKey)
                    throw new LockedRoomException(target.getRoomName(), "a key item");
            }

            // Load items in target room
            List<Item> roomItems = itemDAO.getItemsInRoom(targetRoomId);
            for (Item item : roomItems)
            {
                if (!player.hasItem(item.getItemId()))
                    target.addItem(item);
            }

            // Move player
            currentRoom = target;
            player.setCurrentRoomId(currentRoom.getRoomId());
            String roomEvent = currentRoom.interact(player);

            // Puzzle: Library poisons the player
            if (currentRoom.getRoomId() == 5)
            {
                if (!player.isPoisoned())
                {
                    player.setPoisoned(true);
                    player.takeDamage(5);
                    emit("The black water is toxic! You feel a spreading numbness. -5 HP");
                    emit("You need an antidote before the poison worsens.");
                }
            }

            // Puzzle: Ballroom creature attacks without Machete
            if (currentRoom.getRoomId() == 6 && !gameState.isCreatureDefeated())
            {
                player.takeDamage(40);
                emit("The creature lunges from the shadows! -40 HP");
                emit("You need a weapon to defeat it. Equip the Machete and USE it here.");
            }

            // Check death
            if (!player.isAlive())
            {
                gameOver = true;
                emit("You have succumbed to the curse. Game Over.");
            }

            // Sealed Chamber win
            if (currentRoom.getRoomId() == 9 && gameState.areAllRelicsPlaced() && !gameWon)
            {
                gameWon = true;
                player.addScore(500);
                emit("The stone door shudders and swings open!");
                emit("Moonlight floods in. You stagger out into the jungle.");
                emit("*** YOU ESCAPED THE CURSED JUNGLE MANSION! ***");
                emit("Final Score: " + player.getScore());
            }
            return roomEvent;
        }
        catch (RoomNotFoundException e)
        {
            return "Error: " + e.getMessage();
        }
        catch (LockedRoomException e)
        {
            return e.getMessage();
        }
        catch (SQLException e)
        {
            return "Database error: " + e.getMessage();
        }
    }

    // Item pickup
    public String takeItem(int itemId)
    {
        Item item = currentRoom.takeItem(itemId);
        if (item == null) return "That item is not in this room.";

        try
        {
            player.addItem(item);
            inventoryDAO.addItem(player.getPlayerId(), itemId);

            String result = "You picked up: " + item.getItemName() + "\n";
            result += item.getDescription();

            if (item instanceof Relic)
            {
                player.incrementRelicsFound();
                player.addScore(100);
                result += "\nRELIC " + player.getRelicsFound() + "/3 collected!";
                if (player.getRelicsFound() == 3)
                {
                    result += "\nAll relics found! Now place them in the Sealed Chamber.";
                }
            }
            return result;
        }
        catch (SQLException e)
        {
            player.removeItem(itemId);
            currentRoom.addItem(item);
            return "Could not pick up item: " + e.getMessage();
        }
    }

    // Item use
    //Each item has a context-sensitive result based on the player's current room and game state.
    public String useItem(int itemId)
    {
        Item item = player.getItem(itemId);
        if (item == null)
            return "You don't have that item.";

        try
        {
            String result = applyItemEffect(item);

            // Remove used consumables from inventory
            if (item instanceof Consumable)
            {
                Consumable c = (Consumable) item;
                if (c.isUsed())
                {
                    player.removeItem(itemId);
                    inventoryDAO.removeItem(player.getPlayerId(), itemId);
                }
            }

            // Update equipped weapon in DB
            if (item instanceof Weapon)
            {
                inventoryDAO.setEquipped(player.getPlayerId(), itemId, true);
            }
            playerDAO.updateStats(player);
            return result;
        }
        catch (SQLException e)
        {
            return "Error using item: " + e.getMessage();
        }
    }

    /**
     * Apply context-sensitive effect based on item type + current room.
     * This is where items actually DO something meaningful.
     */
    private String applyItemEffect(Item item)
    {
        int roomId = currentRoom.getRoomId();

        // KNIFE: cuts ballroom vines
        if (item instanceof Weapon && item.getItemName().contains("Knife"))
        {
            if (roomId == 1 || roomId == 2 || roomId == 3)
            {
                // Must use it near the ballroom corridor
                return "You slash at the air. Nothing useful to cut here.";
            }
            if (roomId == 4 || roomId == 5)
            {
                // Trophy room or library — near the ballroom entrance
                gameState.setBallroomVinesCut(true);
                player.equipWeapon((Weapon) item);
                return "You hack through the thick vines blocking the\n" + "Ballroom entrance. The way is now clear!";
            }
            player.equipWeapon((Weapon) item);
            return "You equipped the Rusted Kitchen Knife. ATK +" + item.getEffectValue();
        }

        // MACHETE: defeats ballroom creature
        if (item instanceof Weapon && item.getItemName().contains("Machete"))
        {
            if (roomId == 6 && !gameState.isCreatureDefeated())
            {
                gameState.setCreatureDefeated(true);
                player.equipWeapon((Weapon) item);
                player.addScore(50);
                return "You swing the machete as the creature charges!\n" + "It shrieks and retreats into the vines.\n" +
                        "The Ballroom is now safe. Score +50";
            }
            if (roomId == 6 && gameState.isCreatureDefeated())
            {
                return "The creature is already defeated. The Ballroom is safe.";
            }
            player.equipWeapon((Weapon) item);
            return "You equipped the Hunter's Machete. ATK +" + item.getEffectValue();
        }

        // TELESCOPE LENS: reveals relic order
        if (item instanceof Weapon && item.getItemName().contains("Lens"))
        {
            if (roomId == 7)
            {
                if (!gameState.isRelicOrderRevealed())
                {
                    gameState.setRelicOrderRevealed(true);
                    player.addScore(50);

                    return "You hold the lens up to the constellation maps.\n" +
                            "The starlight refracts into patterns that match\n" +
                            "the carved symbols on the Sealed Chamber door!\n\n" +
                            "THE CORRECT RELIC ORDER IS:\n" +
                            "  LEFT slot   → Jade Serpent Relic\n" +
                            "  CENTER slot → Bone Mask Relic\n" +
                            "  RIGHT slot  → Crystal Skull Relic\n\n" +
                            "Score +50";
                }
                return "You already discovered the correct relic order.";
            }
            return "You hold the lens up — nothing useful to focus on here.";
        }

        // HEALING HERB: restore HP
        if (item instanceof Consumable && item.getItemName().contains("Herb"))
        {
            Consumable c = (Consumable) item;
            return c.use(player);
        }

        // HUNTER'S FLASK: restore energy
        if (item instanceof Consumable &&
                item.getItemName().contains("Flask")) {
            Consumable c = (Consumable) item;
            return c.use(player);
        }

        // ANTIDOTE: cures library poison
        if (item instanceof Consumable && item.getItemName().contains("Antidote"))
        {
            if (player.isPoisoned())
            {
                player.setPoisoned(false);
                Consumable c = (Consumable) item;
                return c.use(player) + "\nPoison cured! You feel the numbness fade.";
            }
            return "You are not poisoned. Save the antidote for later.";
        }

        // JOURNAL: show clue popup
        if (item instanceof KeyItem && item.getItemName().contains("Journal"))
        {
            gameState.setJournalRead(true);
            // Return special marker — GameFrame will show popup dialog
            return "JOURNAL_READ:" +
                    "Hunter's Journal - Page 47\n\n" +
                    "\"The three cursed relics must be returned to their\n" +
                    "rightful places in the Sealed Chamber above.\n\n" +
                    "The old caretaker's notes read:\n" +
                    "'Serpent guards the left. Bone watches the center.\n" +
                    "Crystal seals the right. Place them true or suffer\n" +
                    "the wrath of the curse.'\n\n" +
                    "I have sketched the chamber layout below...\n" +
                    "[A crude drawing shows: JADE | BONE | CRYSTAL]\"";
        }

        // MASTER KEY: confirms its purpose
        if (item instanceof KeyItem && item.getItemName().contains("Key"))
        {
            return "A large iron key. The markings match the lock " +
                    "on the Sealed Chamber door. This key is required " + "to enter the chamber.";
        }

        // Fallback for any other weapon (equip)
        if (item instanceof Weapon)
        {
            Weapon w = (Weapon) item;
            player.equipWeapon(w);
            return item.use(player);
        }

        // Generic fallback
        return item.use(player);
    }

    //Relic placement (called by SealedChamberPanel)
    /**
     * Place a relic from inventory into a slot on the Sealed Chamber door.
     * Returns the result message and damage amount (if wrong placement).
     */
    public String placeRelicInSlot(int slotIndex, int itemId)
    {
        if (currentRoom.getRoomId() != 9)
        {
            return "You are not in the Sealed Chamber.";
        }
        if (!player.hasItem(itemId))
        {
            return "You don't have that relic.";
        }
        if (!gameState.isRelicOrderRevealed())
        {
            return "The relic slots are impossible to decipher. " + "Use the Telescope Lens in the Observatory first.";
        }

        String result = gameState.placeRelic(slotIndex, itemId);

        // Wrong placement — deal damage
        if (result.contains("curse surges"))
        {
            player.takeDamage(20);
            emit("WRONG PLACEMENT! -20 HP. Current HP: " + player.getHealth());
            if (!player.isAlive())
            {
                gameOver = true;
                emit("The curse has consumed you. Game Over.");
            }
        }

        // All correctly placed — win
        if (gameState.areAllRelicsPlaced() && !gameWon)
        {
            gameWon = true;
            player.addScore(500);
            emit("All three relics glow in unison!");
            emit("The stone door shudders and slides open!");
            emit("*** YOU ESCAPED THE CURSED JUNGLE MANSION! ***");
            emit("Final Score: " + player.getScore());
        }

        try
        {
            playerDAO.updateStats(player);
        }
        catch (Exception ignored) {}
        return result;
    }

    // Look
    public String look()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("\n[ ").append(currentRoom.getRoomName()).append(" — Floor ").append(currentRoom.getFloorNumber())
                .append(" ]\n");
        sb.append(currentRoom.getDescription()).append("\n");

        // Puzzle hints based on current room
        if (currentRoom.getRoomId() == 4 && !gameState.isBallroomVinesCut())
        {
            sb.append("\nHint: The Ballroom corridor is vine-blocked.\n");
            sb.append("A sharp blade could cut through from the Trophy Room.\n");
        }
        if (currentRoom.getRoomId() == 6 && !gameState.isCreatureDefeated())
        {
            sb.append("\nWarning: A creature lurks here! Equip a weapon!\n");
        }
        if (currentRoom.getRoomId() == 5 && player.isPoisoned())
        {
            sb.append("\nYou feel the library water's poison spreading. Find an antidote!\n");
        }
        if (currentRoom.getRoomId() == 9)
        {
            int placed = gameState.getCorrectPlacements();
            sb.append("\nThe three relic slots wait in the stone door: ").append(placed).append("/3 correctly placed.\n");
            if (!gameState.isRelicOrderRevealed())
            {
                sb.append("You need the Telescope Lens to know the correct order.\n");
            }
        }

        if (currentRoom.hasItems())
        {
            sb.append("Items here: ");
            currentRoom.getItemsInRoom().forEach(i -> sb.append(i.getItemName()).append("  "));
            sb.append("\n");
        }
        else
        {
            sb.append("No items here.\n");
        }
        sb.append("Exits: ").append(currentRoom.getExits().keySet());
        return sb.toString();
    }

    // Save / Load
    public void saveGame(int slot) throws Exception
    {
        saveDAO.saveGame(player, gameState, slot);
        emit("Game saved to slot " + slot + ".");
    }

    public void loadGame(int slot) throws Exception
    {
        int roomId = saveDAO.loadGame(player, gameState, slot);;
        currentRoom = roomDAO.loadRoom(roomId);
        player.getInventory().clear();
        loadInventoryFromDB();
        emit("Game loaded from slot " + slot + ".");
        emit(look());
    }

    // Event
    public void setEventListener(GameEventListener l)
    {
        eventListener = l;
    }
    private void emit(String msg)
    {
        if (eventListener != null)
            eventListener.onEvent(msg);
    }

    //Getters
    public Player getPlayer()
    {
        return player;
    }
    public Room getCurrentRoom()
    {
        return currentRoom;
    }
    public GameState getGameState()
    {
        return gameState;
    }
    public boolean isGameOver()
    {
        return gameOver;
    }
    public boolean isGameWon()
    {
        return gameWon;
    }
}
