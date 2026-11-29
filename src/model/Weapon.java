package model;

/**
 * Weapon — subclass of Item.
 * Can be equipped to increase attack power.
 * Has durability — breaks after too many uses.

 * Items of this type in the game:
 *   - Rusted Kitchen Knife(ATK 25, durability 10)
 *   - Hunter's Machete(ATK 35, durability 12)
 *   - Telescope Lens(ATK 40, durability 8)
 */
public class Weapon extends Item
{

    private int durability;
    private int maxDurability;

    public Weapon(int itemId, String itemName, String description, int effectValue, String iconFile, int foundInRoom, int durability)
    {// super() calls the Item constructor
        super(itemId, itemName, "WEAPON", description, effectValue, iconFile, foundInRoom);
        this.durability    = durability;
        this.maxDurability = durability;
    }

    //Overridden methods
    //Using a weapon equips it as the player's active weapon.Returns a message for the event log.
    @Override
    public String use(Player player)
    {
        if (durability <= 0)
        {
            return getItemName() + " is broken and cannot be equipped.";
        }
        player.equipWeapon(this);
        return "You equipped the " + getItemName() + ". Attack power: +" + getEffectValue() + " | Durability: " + durability + "/" + maxDurability;
    }

    @Override
    public boolean canEquip()
    {
        return durability > 0;   // can only equip if not broken
    }

    @Override
    public String getDisplayLabel()
    {
        return getItemName() + " [ATK " + getEffectValue() + "]" + (durability <= 0 ? " BROKEN" : "");
    }

    //Weapon-specific methods
    public void reduceDurability()
    {
        if (durability > 0) durability--;
    }

    public boolean isBroken()
    {
        return durability <= 0;
    }

    //Getters
    public int getDurability()
    {
        return durability;
    }
    public int getMaxDurability()
    {
        return maxDurability;
    }

    @Override
    public String toString()
    {
        return super.toString() + " | Durability: " + durability + "/" + maxDurability;
    }
}