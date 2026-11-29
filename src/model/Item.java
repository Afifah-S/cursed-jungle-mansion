package model;

public abstract class Item
{
    //Private fields (encapsulation)
    private int itemId;
    private String itemName;
    private String itemType;      // "WEAPON" | "RELIC" | "CONSUMABLE" | "KEY_ITEM"
    private String description;
    private int effectValue;   // damage / heal / score bonus
    private String iconFile;      // filename in assets/icons/
    private int foundInRoom;   // room_id where item spawns
    private boolean equipped;

    // Constructor
    public Item(int itemId, String itemName, String itemType, String description, int effectValue, String iconFile, int foundInRoom)
    {
        this.itemId = itemId;
        this.itemName = itemName;
        this.itemType = itemType;
        this.description = description;
        this.effectValue = effectValue;
        this.iconFile = iconFile;
        this.foundInRoom = foundInRoom;
        this.equipped = false;
    }

    // Abstract methods
    // Each subclass must provide its own implementation of these

    //What happens when this item is used? Returns a message string shown in the event log.
    public abstract String use(Player player);

    //Short label shown on the inventory button.
    public abstract String getDisplayLabel();

    //Concrete methods shared by all subclasses

    //Can this item be equipped? Only Weapon overrides this to true.
    public boolean canEquip()
    {
        return false;
    }
    public void equip()
    {
        this.equipped = true;
    }
    public void unequip()
    {
        this.equipped = false;
    }

    //Getters
    public int     getItemId()
    {
        return itemId;
    }
    public String  getItemName()
    {
        return itemName;
    }
    public String  getItemType()
    {
        return itemType;
    }
    public String  getDescription()
    {
        return description;
    }
    public int     getEffectValue()
    {
        return effectValue;
    }
    public String  getIconFile()
    {
        return iconFile;
    }
    public int     getFoundInRoom()
    {
        return foundInRoom;
    }
    public boolean isEquipped()
    {
        return equipped;
    }

    //Setters
    public void setDescription(String d)
    {
        this.description = d;
    }
    public void setEffectValue(int v)
    {
        this.effectValue = v;
    }

    @Override
    public String toString()
    {
        return "[" + itemType + "] " + itemName + " (effect: " + effectValue + ")" + (equipped ? " [EQUIPPED]" : "");
    }
}