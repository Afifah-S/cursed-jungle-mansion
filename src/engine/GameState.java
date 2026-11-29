package engine;

/**
 * Tracks all puzzle flags and game conditions.
 * Held by GameEngine and checked during movement and item use.
 */
public class GameState
{
    // Puzzle flags
    // True once the Knife has been used to cut ballroom vines
    private boolean ballroomVinesCut = false;

    //True once the Machete has been used to defeat the creature
    private boolean creatureDefeated = false;

    //True once the Lens has been used in the Observatory
    private boolean relicOrderRevealed = false;

    //True once the Journal has been read
    private boolean journalRead = false;

    /**
     * The correct relic placement order revealed by the Telescope Lens
     * and hinted at in the Hunter's Journal.
     * Slot indices: 0 = WEST, 1 = CENTRAL, 2 = EAST
     * Values: 7 = Jade Relic, 8 = Bone Relic, 9 = Crystal Relic
     * (matching item IDs from seed_data.sql)
     */
    public static final int[] CORRECT_RELIC_ORDER = {7, 8, 9};
    // WEST slot = Jade Serpent Relic  (item_id 7)
    // CENTRAL slot = Bone Mask Relic   (item_id 8)
    // EAST slot = Crystal Skull Relic(item_id 9)

    /**
     * Tracks what the player has placed in each relic slot.
     * 0 = empty, otherwise = item_id of placed relic.
     * Index 0 = WEST, 1 = CENTRAL, 2 = EAST.
     */
    private int[] relicSlots = {0, 0, 0};

    //Count of correctly placed relics (out of 3)
    private int correctPlacements = 0;

    //Relic slot management
    /**
     * Attempt to place a relic in a slot.
     * Returns the result message and updates state accordingly.
     * slotIndex 0=LEFT, 1=CENTER, 2=RIGHT
     * @return message to show the player
     */
    public String placeRelic(int slotIndex, int itemId)
    {
        if (slotIndex < 0 || slotIndex > 2)
        {
            return "Invalid slot.";
        }
        if (relicSlots[slotIndex] != 0)
        {
            return "This slot already has a relic placed in it.";
        }

        relicSlots[slotIndex] = itemId;

        if (CORRECT_RELIC_ORDER[slotIndex] == itemId)
        {
            correctPlacements++;
            return "The relic settles into the slot with a deep resonant click. " + "Correct placement! (" + correctPlacements + "/3)";
        }
        else
        {
            // Wrong slot — deal damage, remove from slot
            relicSlots[slotIndex] = 0;
            return "The relic rejects the slot. A curse surges through you! -20 HP";
        }
    }

    //Remove a relic from a slot (player takes it back)
    public int removeRelicFromSlot(int slotIndex)
    {
        int itemId = relicSlots[slotIndex];
        if (itemId != 0)
        {
            if (CORRECT_RELIC_ORDER[slotIndex] == itemId)
            {
                correctPlacements = Math.max(0, correctPlacements - 1);
            }
            relicSlots[slotIndex] = 0;
        }
        return itemId;
    }

    //True when all 3 relics are correctly placed
    public boolean areAllRelicsPlaced()
    {
        return correctPlacements >= 3;
    }

    // Get the relic item_id in a slot (0 = empty)
    public int getRelicInSlot(int slotIndex)
    {
        return relicSlots[slotIndex];
    }
    public void setRelicSlots(int[] slots)
    {
        if (slots != null && slots.length == 3)
        {
            this.relicSlots = slots.clone();
            correctPlacements = 0;

            for (int i = 0; i < 3; i++)
            {
                if (relicSlots[i] == CORRECT_RELIC_ORDER[i])
                {
                    correctPlacements++;
                }
            }
        }
    }

    // Getters / setters
    public boolean isBallroomVinesCut()
    {
        return ballroomVinesCut;
    }
    public boolean isCreatureDefeated()
    {
        return creatureDefeated;
    }
    public boolean isRelicOrderRevealed()
    {
        return relicOrderRevealed;
    }
    public boolean isJournalRead()
    {
        return journalRead;
    }
    public int[] getRelicSlots()
    {
        return relicSlots;
    }
    public int getCorrectPlacements()
    {
        return correctPlacements;
    }

    public void setBallroomVinesCut(boolean v)
    {
        ballroomVinesCut = v;
    }
    public void setCreatureDefeated(boolean v)
    {
        creatureDefeated = v;
    }
    public void setRelicOrderRevealed(boolean v)
    {
        relicOrderRevealed = v;
    }
    public void setJournalRead(boolean v)
    {
        journalRead = v;
    }
}