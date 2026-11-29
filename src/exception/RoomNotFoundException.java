package exception;

/**
 * Thrown when a room ID is queried that does not exist in the DB.
 */
public class RoomNotFoundException extends RuntimeException
{
    private int roomId;

    public RoomNotFoundException(int roomId)
    {
        super("Room not found with ID: " + roomId);
        this.roomId = roomId;
    }

    // Overloaded constructor — custom message
    public RoomNotFoundException(int roomId, String message)
    {
        super(message);
        this.roomId = roomId;
    }

    public int getRoomId()
    {
        return roomId;
    }
}