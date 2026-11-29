package dao;

import exception.SaveCorruptedException;
import model.Player;
import java.sql.*;
import engine.GameState;

//Save and load game state with full ACID transaction.
public class SaveDAO
{
    /**
     * Save complete game state in one atomic transaction.
     * Steps inside the transaction:
     *   1. DELETE old save record for this slot
     *   2. INSERT new save_states record
     *   3. UPDATE players table stats
     * If ANY step throws an exception → ROLLBACK (state preserved)
     * If ALL steps succeed            → COMMIT  (state updated)
     * @throws SaveCorruptedException if transaction fails
     */
    public void saveGame(Player player, GameState gameState, int slot)
            throws SaveCorruptedException, SQLException
    {
        try(Connection con = DBConnection.getConnection())
        {
            con.setAutoCommit(false);

            try
            {
                //Delete old save in this slot
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM save_states " +
                        "WHERE player_id = ? AND slot_number = ?"))
                {
                    ps.setInt(1, player.getPlayerId());
                    ps.setInt(2, slot);
                    ps.executeUpdate();
                }

                //Insert new save_states record
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO save_states " +
                        "(player_id, slot_number, current_room, health, " + " energy, score, relics_found," +
                        "ballroom_vines_cut, creature_defeated," + "relic_order_revealed, journal_read," +
                        "relic_slot_1, relic_slot_2, relic_slot_3)" +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"))
                {
                    ps.setInt(1, player.getPlayerId());
                    ps.setInt(2, slot);
                    ps.setInt(3, player.getCurrentRoomId());
                    ps.setInt(4, player.getHealth());
                    ps.setInt(5, player.getEnergy());
                    ps.setInt(6, player.getScore());
                    ps.setInt(7, player.getRelicsFound());
                    ps.setBoolean(8, gameState.isBallroomVinesCut());
                    ps.setBoolean(9, gameState.isCreatureDefeated());
                    ps.setBoolean(10, gameState.isRelicOrderRevealed());
                    ps.setBoolean(11, gameState.isJournalRead());

                    int[] slots = gameState.getRelicSlots();

                    ps.setInt(12, slots[0]);
                    ps.setInt(13, slots[1]);
                    ps.setInt(14, slots[2]);
                    ps.executeUpdate();
                    // MySQL TRIGGER after_save_created fires here —
                    // deletes oldest saves keeping only 3 per player
                }

                //Update players table
                try (PreparedStatement ps = con.prepareStatement("UPDATE players SET health=?, energy=?, score=?, " + "relics_found=?, game_completed=? " + "WHERE player_id=?"))
                {
                    ps.setInt(1, player.getHealth());
                    ps.setInt(2, player.getEnergy());
                    ps.setInt(3, player.getScore());
                    ps.setInt(4, player.getRelicsFound());
                    ps.setInt(5, player.isGameComplete() ? 1 : 0);
                    ps.setInt(6, player.getPlayerId());
                    ps.executeUpdate();
                }

                con.commit();
                con.setAutoCommit(true);
                System.out.println("[DB] Game saved to slot " + slot);

            }
            catch (SQLException e)
            {
                try
                {
                    con.rollback();
                }
                catch (SQLException rollbackException)
                {
                    e.addSuppressed(rollbackException);
                }

                con.setAutoCommit(true);
                throw new SaveCorruptedException(slot, e.getMessage());
            }
        }
    }

    /**
     * Load game state from a save slot.
     * Restores player's room, health, energy, score, relics.
     * @return the roomId the player was in when they saved
     * @throws SaveCorruptedException if no save found in this slot
     */
    public int loadGame(Player player, GameState gameState, int slot)
            throws SaveCorruptedException, SQLException
    {
        String sql = "SELECT current_room, health, energy, score, relics_found, " +
                "ballroom_vines_cut, creature_defeated, relic_order_revealed, " +
                "journal_read, relic_slot_1, relic_slot_2, relic_slot_3 " +
                "FROM save_states " + "WHERE player_id = ? AND slot_number = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql))
        {
            ps.setInt(1, player.getPlayerId());
            ps.setInt(2, slot);
            try(ResultSet rs = ps.executeQuery())
            {
                if (!rs.next())
                {
                    throw new SaveCorruptedException(slot, "No save found in slot " + slot);
                }

                // Restore player state from the saved snapshot
                player.setHealth(rs.getInt("health"));
                player.setEnergy(rs.getInt("energy"));
                player.setScore(rs.getInt("score"));
                player.setRelicsFound(rs.getInt("relics_found"));
                gameState.setBallroomVinesCut(rs.getBoolean("ballroom_vines_cut"));
                gameState.setCreatureDefeated(rs.getBoolean("creature_defeated"));
                gameState.setRelicOrderRevealed(rs.getBoolean("relic_order_revealed"));
                gameState.setJournalRead(rs.getBoolean("journal_read"));
                gameState.setRelicSlots(new int[]{
                        rs.getInt("relic_slot_1"),
                        rs.getInt("relic_slot_2"),
                        rs.getInt("relic_slot_3")
                });

                int roomId = rs.getInt("current_room");
                player.setCurrentRoomId(roomId);
                return roomId;
            }
        }
    }
}