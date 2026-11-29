package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Player — the game character controlled by the user.
 * Holds all live game state: health, energy, level, score,
 * current room, and inventory.
 */
public class Player
{
    //Identity
    private int playerId;
    private int userId;
    private String playerName;

    //Stats
    private int health;
    private int maxHealth;
    private int energy;
    private int maxEnergy;
    private int score;
    private int relicsFound;
    private boolean gameComplete;
    private boolean poisoned;

    //State
    private int currentRoomId;
    private Weapon equippedWeapon;   // null = no weapon equipped

    private ArrayList<Item> inventory;

    public Player(int playerId, int userId, String playerName)
    {
        this.playerId = playerId;
        this.userId = userId;
        this.playerName = playerName;
        this.health = 100;
        this.maxHealth = 100;
        this.energy = 100;
        this.maxEnergy = 100;
        this.score = 0;
        this.relicsFound = 0;
        this.gameComplete = false;
        this.poisoned = false;
        this.currentRoomId = 1; // start in The Foyer
        this.inventory = new ArrayList<>();
    }

    //Health methods
    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
    }

    public void heal(int amount)
    {
        health = Math.min(maxHealth, health + amount);
    }

    public boolean isAlive()
    {
        return health > 0;
    }

    //Energy methods
    public void drainEnergy(int amount)
    {
        energy = Math.max(0, energy - amount);
    }

    public void restoreEnergy(int amount)
    {
        energy = Math.min(maxEnergy, energy + amount);
    }

    //Score
    public void addScore(int points)
    {
        score += points;
    }

    public void incrementRelicsFound()
    {
        relicsFound++;
        if (relicsFound >= 3) gameComplete = true;
    }

    //Inventory
    public void addItem(Item item)
    {
        inventory.add(item);
    }

    public boolean removeItem(int itemId)
    {
        return inventory.removeIf(i -> i.getItemId() == itemId);
    }

    public Item getItem(int itemId)
    {
        return inventory.stream().filter(i -> i.getItemId() == itemId).findFirst().orElse(null);
    }

    //Method overloading — hasItem() three different ways

    //Overload 1: check by item name (String)
    public boolean hasItem(String itemName)
    {
        return inventory.stream().anyMatch(i -> i.getItemName().equalsIgnoreCase(itemName));
    }

    //Overload 2: check by item ID (int)
    public boolean hasItem(int itemId)
    {
        return inventory.stream().anyMatch(i -> i.getItemId() == itemId);
    }

    //Overload 3: check by item type string
    public boolean hasItem(String field, String value)
    {
        if ("type".equals(field))
        {
            return inventory.stream().anyMatch(i -> i.getItemType().equalsIgnoreCase(value));
        }
        return false;
    }

    //Count relics using instanceof + casting.
    public int countRelics()
    {
        int count = 0;
        for (Item item : inventory)
        {
            if(item instanceof Relic)
            {
                count++;
            }
        }
        return count;
    }

    //Weapon equip
    public void equipWeapon(Weapon weapon)
    {
        if (weapon == null)
            return;

        if (equippedWeapon != null)
            equippedWeapon.unequip();

        this.equippedWeapon = weapon;
        weapon.equip();
    }

    public int getAttackPower()
    {
        return (equippedWeapon != null && !equippedWeapon.isBroken()) ? equippedWeapon.getEffectValue() : 5;   // base attack with no weapon
    }

    //Getters
    public int getPlayerId()
    {
        return playerId;
    }
    public int getUserId()
    {
        return userId;
    }
    public String getPlayerName()
    {
        return playerName;
    }
    public int getHealth()
    {
        return health;
    }
    public int getMaxHealth()
    {
        return maxHealth;
    }
    public int getEnergy()
    {
        return energy;
    }
    public int getMaxEnergy()
    {
        return maxEnergy;
    }
    public int getScore()
    {
        return score;
    }
    public int getRelicsFound()
    {
        return relicsFound;
    }
    public boolean isGameComplete()
    {
        return gameComplete;
    }
    public boolean isPoisoned()
    {
        return poisoned;
    }
    public int getCurrentRoomId()
    {
        return currentRoomId;
    }
    public Weapon getEquippedWeapon()
    {
        return equippedWeapon;
    }
    public List<Item> getInventory()
    {
        return inventory;
    }

    //Setters (used by SaveDAO when loading game)
    public void setHealth(int h)
    {
        this.health = Math.min(h, maxHealth);
    }
    public void setEnergy(int e)
    {
        this.energy = e;
    }
    public void setMaxEnergy(int e) {this.maxEnergy = e;}
    public void setScore(int s)
    {
        this.score = s;
    }
    public void setRelicsFound(int r)
    {
        this.relicsFound = r;
    }
    public void setCurrentRoomId(int id)
    {
        this.currentRoomId = id;
    }
    public void setGameComplete(boolean g)
    {
        this.gameComplete = g;
    }
    public void setPoisoned(boolean p)
    {
        this.poisoned = p;
    }
    public void setMaxHealth(int m)
    {
        this.maxHealth = m;
    }

    @Override
    public String toString()
    {
        return "Player{" + playerName + " | HP:" + health + "/" + maxHealth + " | EN:" + energy + "/" + maxEnergy + " | Score:" + score + " | Relics:" + relicsFound + "/3}";
    }
}