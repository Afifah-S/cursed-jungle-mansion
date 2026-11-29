package model;

/**
 * KeyItem — story-critical items that unlock doors or provide clues.
 * Stays in inventory permanently. Cannot be consumed.

 * Items of this type in the game:
 *   - Mansion Master Key(unlocks Sealed Chamber room_id=9)
 *   - Hunter's Journal(provides clue text, no unlock)
 */
public class KeyItem extends Item
{

    private int unlocksRoomId;   // 0 = does not unlock any room
    private boolean hasBeenUsed = false;


    public KeyItem(int itemId, String itemName, String description, String iconFile, int foundInRoom, int unlocksRoomId)
    {
        super(itemId, itemName, "KEY_ITEM", description, 0, iconFile, foundInRoom);
        this.unlocksRoomId = unlocksRoomId;
    }

    //Override methods
    @Override
    public String use(Player player)
    {
        if (unlocksRoomId == 0)
        {
            // Journal — just displays its clue text
            return getItemName() + ":\n" + getDescription();
        }
        // Key — actual door-opening is handled by GameEngine
        // when the player tries to enter the locked room
        return "The " + getItemName() + " might be useful near a locked door.";
    }

    @Override
    public String getDisplayLabel()
    {
        return getItemName() + " [KEY]";
    }

    //Getters
    public int  getUnlocksRoomId()
    {
        return unlocksRoomId;
    }
    public void markUsed()
    {
        this.hasBeenUsed = true;
    }
    public boolean hasBeenUsed()
    {
        return hasBeenUsed;
    }
}