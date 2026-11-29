package dao;

import model.Item;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//Loads items from the items table.Also queries the collectible_items_view (MySQL VIEW).

public class ItemDAO
{
    //Get all items that spawn in a specific room.Called by GameEngine when player moves into a room.
    public List<Item> getItemsInRoom(int roomId) throws SQLException
    {
        String sql = "SELECT item_id, item_name, item_type, description, " +
                "       effect_value, icon_file, found_in_room " + "FROM items WHERE found_in_room = ?";

        List<Item> items = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql))
        {
            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
            {
                items.add(ItemFactory.create(rs));   // polymorphic — correct subclass
            }
        }
        return items;
    }

    //Get a single item by ID.
    public Item getItemById(int itemId) throws SQLException
    {
        String sql = "SELECT item_id, item_name, item_type, description, " +
                "       effect_value, icon_file, found_in_room " + "FROM items WHERE item_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql))
        {
            ps.setInt(1, itemId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return ItemFactory.create(rs);
        }
        return null;
    }

    //Get all collectible items using the MySQL VIEW.Returns rows as String[] for display in UI tables.
    public List<String[]> getCollectiblesFromView() throws SQLException
    {
        String sql = "SELECT item_name, item_type, description, found_in, floor_number " + "FROM collectible_items_view";

        List<String[]> rows = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql); ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                rows.add(new String[]{
                        rs.getString("item_name"),
                        rs.getString("item_type"),
                        rs.getString("description"),
                        rs.getString("found_in"),
                        "Floor " + rs.getInt("floor_number")
                });
            }
        }
        return rows;
    }
}