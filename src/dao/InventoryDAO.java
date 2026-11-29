package dao;

import model.Item;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//CRUD operations for the player_inventory table.

public class InventoryDAO
{
    /**
     * Insert an item into the player's inventory.
     * After this INSERT, the MySQL TRIGGER after_relic_collected
     * fires automatically if the item is a RELIC — it updates
     * players.relics_found and players.game_complete.
     */
    public void addItem(int playerId, int itemId) throws SQLException
    {
        String sql = "INSERT INTO player_inventory (player_id, item_id) " + "VALUES (?, ?)";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql))
        {
            ps.setInt(1, playerId);
            ps.setInt(2, itemId);
            ps.executeUpdate();
            // MySQL TRIGGER fires here automatically
        }
    }

    //Load the full inventory for a player.Uses a JOIN between player_inventory and items.
    public List<Item> loadInventory(int playerId) throws SQLException
    {
        String sql = "SELECT i.item_id, i.item_name, i.item_type, i.description, " +
                        "       i.effect_value, i.icon_file, i.found_in_room, pi.is_equipped " +
                        "FROM player_inventory pi " +
                        "JOIN items i ON pi.item_id = i.item_id " +
                        "WHERE pi.player_id = ? " +
                        "ORDER BY pi.collected_at ASC";

        List<Item> inventory = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql))
        {
            ps.setInt(1, playerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
            {
                Item item = ItemFactory.create(rs);
                if (rs.getInt("is_equipped") == 1) item.equip();
                inventory.add(item);
            }
        }
        return inventory;
    }

    //Remove an item from a player's inventory.Called when a Consumable is used up.
    public void removeItem(int playerId, int itemId) throws SQLException
    {
        String sql = "DELETE FROM player_inventory " + "WHERE player_id = ? AND item_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql))
        {
            ps.setInt(1, playerId);
            ps.setInt(2, itemId);
            ps.executeUpdate();
        }
    }

    //Update is_equipped flag for a weapon.
    public void setEquipped(int playerId, int itemId, boolean equipped) throws SQLException
    {
        String sql = "UPDATE player_inventory SET is_equipped = ? " + "WHERE player_id = ? AND item_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql))
        {
            ps.setInt(1, equipped ? 1 : 0);
            ps.setInt(2, playerId);
            ps.setInt(3, itemId);
            ps.executeUpdate();
        }
    }
}