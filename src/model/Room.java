package model;

import interfaces.Interactable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Room — one location in the mansion.
 * Loaded from the rooms table in MySQL by RoomDAO.
 * Exits loaded from room_connections table.
 */
public class Room implements Interactable
{
    //Fields
    private int roomId;
    private String roomName;
    private String description;
    private int floorNumber;
    private String bgImage;// filename e.g. "foyer.png"
    private boolean hasTrap;
    private int trapDamage;
    private boolean isLocked;
    private boolean trapTriggered;// trap only fires once

    // HashMap<direction, destinationRoomId>
    // e.g. "NORTH" -> 4
    private HashMap<String, Integer> exits;

    // Items currently visible in this room
    private ArrayList<Item> itemsInRoom;

    public Room(int roomId, String roomName, String description, int floorNumber, String bgImage, boolean hasTrap, int trapDamage, boolean isLocked)
    {
        this.roomId = roomId;
        this.roomName = roomName;
        this.description = description;
        this.floorNumber = floorNumber;
        this.bgImage = bgImage;
        this.hasTrap = hasTrap;
        this.trapDamage = trapDamage;
        this.isLocked = isLocked;
        this.trapTriggered = false;
        this.exits = new HashMap<>();
        this.itemsInRoom = new ArrayList<>();
    }

    //Called by GameEngine when player enters this room.Returns the event text shown in the log panel.
    @Override
    public String interact(Player player)
    {
        StringBuilder log = new StringBuilder();
        log.append("You enter ").append(roomName).append(".\n");
        log.append(description).append("\n");

        // Fire trap if present and not yet triggered
        if (hasTrap && !trapTriggered)
        {
            player.takeDamage(trapDamage);
            trapTriggered = true;
            log.append("\n⚠ TRAP! You take ").append(trapDamage).append(" damage! HP: ").append(player.getHealth()).append("\n");
        }

        // List items in room
        if (!itemsInRoom.isEmpty())
        {
            log.append("\nItems you can see: ");
            for (Item item : itemsInRoom)
            {
                log.append(item.getItemName()).append("  ");
            }
            log.append("\n");
        }
        else
        {
            log.append("\nThere is nothing here to pick up.\n");
        }
        // List available exits
        log.append("Exits available: ").append(exits.keySet());
        return log.toString();
    }

    @Override
    public String getInteractLabel()
    {
        return "Enter " + roomName;
    }

    //Exit management
    public void    addExit(String direction, int toRoomId)
    {
        exits.put(direction.toUpperCase(), toRoomId);
    }

    public Integer getExit(String direction)
    {
        return exits.get(direction.toUpperCase());   // null if no exit that way
    }

    public Map<String, Integer> getExits()
    {
        return exits;
    }

    //Item management
    public void addItem(Item item)
    {
        itemsInRoom.add(item);
    }

    public Item takeItem(int itemId)
    {
        Item found = itemsInRoom.stream().filter(i -> i.getItemId() == itemId).findFirst().orElse(null);
        if (found != null) itemsInRoom.remove(found);
        return found;
    }

    public List<Item> getItemsInRoom()
    {
        return itemsInRoom;
    }
    public boolean hasItems()
    {
        return !itemsInRoom.isEmpty();
    }

    //Lock
    public void unlock()
    {
        this.isLocked = false;
    }

    //Getters
    public int getRoomId()
    {
        return roomId;
    }
    public String getRoomName()
    {
        return roomName;
    }
    public String getDescription()
    {
        return description;
    }
    public int getFloorNumber()
    {
        return floorNumber;
    }
    public String getBgImage()
    {
        return bgImage;
    }
    public boolean hasTrap()
    {
        return hasTrap;
    }
    public int getTrapDamage()
    {
        return trapDamage;
    }
    public boolean isLocked()
    {
        return isLocked;
    }

    @Override
    public String toString()
    {
        return "Room{id=" + roomId + ", name='" + roomName + "', floor=" + floorNumber + (isLocked ? ", LOCKED" : "") + ", exits=" + exits.keySet() + "}";
    }
}