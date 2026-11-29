package exception;

//Thrown when a player tries to enter a locked room without the key.

public class LockedRoomException extends RuntimeException
{
    private String roomName;
    private String requiredItem;

    public LockedRoomException(String roomName, String requiredItem)
    {
        super("Cannot enter '" + roomName + "'. Requires: " + requiredItem);
        this.roomName = roomName;
        this.requiredItem = requiredItem;
    }

    public String getRoomName()
    {
        return roomName;
    }
    public String getRequiredItem()
    {
        return requiredItem;
    }
}