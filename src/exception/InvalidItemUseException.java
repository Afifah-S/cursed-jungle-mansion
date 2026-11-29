package exception;

/**
 * Thrown when a player tries to use an item in an invalid context.
 * e.g. equipping a broken weapon, or using an already-consumed item.
 */
public class InvalidItemUseException extends Exception
{
    private String itemName;
    private String reason;

    public InvalidItemUseException(String itemName, String reason)
    {
        super("Cannot use '" + itemName + "': " + reason);
        this.itemName = itemName;
        this.reason   = reason;
    }

    public String getItemName()
    {
        return itemName;
    }
    public String getReason()
    {
        return reason;
    }
}