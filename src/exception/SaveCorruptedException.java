package exception;

/**
 * Thrown when a save record is missing or a save transaction fails.
 * Caught in SaveDAO — triggers ROLLBACK.
 */
public class SaveCorruptedException extends Exception
{
    private int slotNumber;

    public SaveCorruptedException(int slotNumber)
    {
        super("Save slot " + slotNumber + " is corrupt or unreadable.");
        this.slotNumber = slotNumber;
    }

    public SaveCorruptedException(int slotNumber, String detail)
    {
        super("Save slot " + slotNumber + " corrupt: " + detail);
        this.slotNumber = slotNumber;
    }

    public int getSlotNumber()
    {
        return slotNumber;
    }
}