package dao;

import exception.RoomNotFoundException;
import model.*;
import java.sql.*;

//Loads Room objects from the rooms and room_connections tables.
public class RoomDAO
{
    //Load a single room by ID from the database.Also loads its exits from room_connections.
    // @throws RoomNotFoundException if the roomId does not exist

    public Room loadRoom(int roomId) throws SQLException
    {
        String sql = "SELECT * FROM rooms WHERE room_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql))
        {
            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();

            if (!rs.next())
            {
                throw new RoomNotFoundException(roomId);   // custom exception
            }

            // Build Room from ResultSet
            Room room = new Room(
                    rs.getInt("room_id"),
                    rs.getString("room_name"),
                    rs.getString("description"),
                    rs.getInt("floor_number"),
                    rs.getString("bg_image"),
                    rs.getInt("has_trap")  == 1,
                    rs.getInt("trap_damage"),
                    rs.getInt("is_locked") == 1
            );

            loadExits(room);// populate the exits HashMap
            return room;
        }
    }

    //Load exits for a room from room_connections table.Populates room.exits HashMap: "NORTH" → 4 etc.

    private void loadExits(Room room) throws SQLException
    {
        String sql = "SELECT direction, to_room_id " + "FROM room_connections WHERE from_room_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql))
        {
            ps.setInt(1, room.getRoomId());
            ResultSet rs = ps.executeQuery();
            while (rs.next())
            {
                room.addExit(rs.getString("direction"), rs.getInt("to_room_id"));
            }
        }
    }
}


//Reads an item row from a ResultSet and constructs the correct Item subclass using the item_type column.
class ItemFactory
{
    public static Item create(ResultSet rs) throws SQLException
    {
        int id   = rs.getInt("item_id");
        String name = rs.getString("item_name");
        String type = rs.getString("item_type");
        String desc = rs.getString("description");
        int val  = rs.getInt("effect_value");
        String icon = rs.getString("icon_file");
        int room = rs.getInt("found_in_room");

        switch (type)
        {
            case "WEAPON":
                return new Weapon(id, name, desc, val, icon, room, 10);

            case "RELIC":
                return new Relic(id, name, desc, val, icon, room, true);

            case "CONSUMABLE":
                // Determine consumable type from effect value range
                Consumable.ConsumableType cType;
                if (val >= 40)       cType = Consumable.ConsumableType.RESTORE_ENERGY;
                else if (val <= 20)  cType = Consumable.ConsumableType.CURE_POISON;
                else                 cType = Consumable.ConsumableType.HEAL_HP;
                return new Consumable(id, name, desc, val, icon, room, cType);

            case "KEY_ITEM":
                // unlocksRoomId = 9 for the Master Key, 0 for Journal
                int unlocksRoom = name.contains("Key") ? 9 : 0;
                return new KeyItem(id, name, desc, icon, room, unlocksRoom);

            default:
                throw new IllegalArgumentException("Unknown item type: " + type);
        }
    }
}