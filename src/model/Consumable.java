package model;

/**
 * Consumable — single-use healing / energy items.
 * Disappears from inventory after use.

 * Items of this type in the game:
 *   - Healing Herb(HEAL_HP, +30 HP)
 *   - Hunter's Flask(RESTORE_ENERGY, +50 EN)
 *   - Waterlogged Antidote(CURE_POISON, +20 HP)
 */
public class Consumable extends Item
{
    public enum ConsumableType
    {
        HEAL_HP, RESTORE_ENERGY, CURE_POISON
    }

    private ConsumableType consumableType;
    private boolean used = false;   // single-use flag

    public Consumable(int itemId, String itemName, String description, int effectValue, String iconFile, int foundInRoom, ConsumableType consumableType)
    {
        super(itemId, itemName, "CONSUMABLE", description, effectValue, iconFile, foundInRoom);
        this.consumableType = consumableType;
    }

    //Override methods
    @Override
    public String use(Player player)
    {
        if (used)
        {
            return getItemName() + " has already been used.";
        }
        used = true;

        switch (consumableType)
        {
            case HEAL_HP:
                player.heal(getEffectValue());
                return "You used " + getItemName() + ".\n" + "Restored " + getEffectValue() + " HP. " + "Health: " + player.getHealth() + "/" + player.getMaxHealth();

            case RESTORE_ENERGY:
                player.restoreEnergy(getEffectValue());
                return "You used " + getItemName() + ".\n" + "Restored " + getEffectValue() + " energy.";

            case CURE_POISON:
                player.heal(getEffectValue());
                return "You used " + getItemName() + ".\n" + "Cured! Restored " + getEffectValue() + " HP.";

            default:
                return "Nothing happened.";
        }
    }

    @Override
    public String getDisplayLabel()
    {
        return getItemName() + (used ? " [USED]" : " [USE]");
    }

    //Getters
    public boolean isUsed()
    {
        return used;
    }
    public ConsumableType getConsumType()
    {
        return consumableType;
    }

    @Override
    public String toString()
    {
        return super.toString() + (used ? " [USED]" : "");
    }
}