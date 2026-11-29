package dao;

import model.Player;
import java.security.MessageDigest;
import java.sql.*;

//All database operations for users and players tables.
public class PlayerDAO
{
    /**
     * Register a new user and player in one ACID transaction.
     * If either INSERT fails, ROLLBACK undoes both.
     * @return the newly created Player object
     * @throws SQLException if username already exists or DB error
     */
    public Player register(String username, String password, String playerName) throws SQLException
    {
        Connection con = DBConnection.getConnection();
        con.setAutoCommit(false);   //BEGIN TRANSACTION

        try
        {
            String passwordHash = hashPassword(password);

            //INSERT into users
            String insertUser = "INSERT INTO users (username, password_hash) VALUES (?, ?)";
            try(PreparedStatement ps1 = con.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS)) {
                ps1.setString(1, username);
                ps1.setString(2, passwordHash);
                ps1.executeUpdate();

                // Get the auto-generated user_id
                try (ResultSet keys1 = ps1.getGeneratedKeys()) {
                    if (!keys1.next()) throw new SQLException("Failed to get user_id");
                    int userId = keys1.getInt(1);
                    ps1.close();

                    //INSERT into players
                    String insertPlayer = "INSERT INTO players (user_id, player_name) VALUES (?, ?)";
                    PreparedStatement ps2 = con.prepareStatement(insertPlayer, Statement.RETURN_GENERATED_KEYS);
                    ps2.setInt(1, userId);
                    ps2.setString(2, playerName);
                    ps2.executeUpdate();

                    ResultSet keys2 = ps2.getGeneratedKeys();
                    if (!keys2.next()) throw new SQLException("Failed to get player_id");
                    int playerId = keys2.getInt(1);
                    ps2.close();

                    con.commit();
                    con.setAutoCommit(true);
                    System.out.println("[DB] Registered: " + username);
                    return new Player(playerId, userId, playerName);
                }
            }
        }
        catch(SQLException e)
        {
            try
            {
                con.rollback();
            }
            catch(SQLException rollbackError)
            {
                e.addSuppressed(rollbackError);
            }

            con.setAutoCommit(true);
            throw e;
        }
    }

    /**
     * Login — verify credentials, return Player if valid.
     * Uses JOIN query to get user + player data in one query.
     * @return Player if credentials are correct, null if not
     */
    public Player login(String username, String password) throws SQLException
    {
        String hash = hashPassword(password);

        // JOIN users + players in a single SELECT
        String sql = "SELECT p.player_id, p.user_id, p.player_name, " +
                        "p.health, p.max_health, p.energy, p.max_energy, " +
                        "p.score, p.relics_found, p.game_completed " +
                        "FROM users u " +
                        "JOIN players p ON u.user_id = p.user_id " +
                        "WHERE u.username = ? AND u.password_hash = ?";

        try(Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, username);
            ps.setString(2, hash);
            try(ResultSet rs = ps.executeQuery())
            {
                if (!rs.next()) return null;   // credentials not found

                // Build Player object from ResultSet
                Player player = new Player(
                        rs.getInt("player_id"),
                        rs.getInt("user_id"),
                        rs.getString("player_name")
                );
                player.setHealth(rs.getInt("health"));
                player.setMaxHealth(rs.getInt("max_health"));
                player.setEnergy(rs.getInt("energy"));
                player.setMaxEnergy(rs.getInt("max_energy"));
                player.setScore(rs.getInt("score"));
                player.setRelicsFound(rs.getInt("relics_found"));
                player.setGameComplete(rs.getInt("game_completed") == 1);
                return player;
            }
        }
    }

    //Update player stats after game events. Called by GameEngine periodically and after room events.
    public void updateStats(Player player) throws SQLException
    {
        String sql = "UPDATE players SET health=?, energy=?, " + "score=?, relics_found=?, game_completed=? " +
                        "WHERE player_id=?";

        try(Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, player.getHealth());
            ps.setInt(2, player.getEnergy());
            ps.setInt(3, player.getScore());
            ps.setInt(4, player.getRelicsFound());
            ps.setInt(5, player.isGameComplete() ? 1 : 0);
            ps.setInt(6, player.getPlayerId());
            ps.executeUpdate();
        }
    }

    /**
     * Reset a player's stats for a new run.
     * Saves the current run to run_history first, then clears
     * inventory, save states, and resets all stats to defaults.
     */
    public void resetForNewGame(Player player) throws SQLException
    {
        Connection con = DBConnection.getConnection();
        con.setAutoCommit(false); // BEGIN TRANSACTION

        try
        {
            // Step 1: Save current run to run_history
            // Preserves the player's score/relics for historical records
            try (PreparedStatement ps = con.prepareStatement("INSERT INTO run_history " +
                            "(player_id, final_score, relics_found, game_completed) " +
                            "SELECT player_id, score, relics_found, game_completed " +
                            "FROM players WHERE player_id = ?"))
            {
                ps.setInt(1, player.getPlayerId());
                ps.executeUpdate();
            }

            //Step 2: Clear player's inventory
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM player_inventory WHERE player_id = ?"))
            {
                ps.setInt(1, player.getPlayerId());
                ps.executeUpdate();
            }

            //Step 3: Clear all save states
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM save_states WHERE player_id = ?"))
            {
                ps.setInt(1, player.getPlayerId());
                ps.executeUpdate();
            }

            //Step 4: Reset player stats to defaults
            try (PreparedStatement ps = con.prepareStatement("UPDATE players SET " +
                            "health=100, max_health=100, energy=100, max_energy=100, " +
                            "score=0, relics_found=0, game_completed=0 " +
                            "WHERE player_id = ?"))
            {
                ps.setInt(1, player.getPlayerId());
                ps.executeUpdate();
            }

            con.commit();
            con.setAutoCommit(true);
            System.out.println("[DB] New game started for: " + player.getPlayerName());

            // Also reset the in-memory Player object
            // So the UI reflects the new state immediately without re-login
            player.setHealth(100);
            player.setMaxHealth(100);
            player.setEnergy(100);
            player.setMaxEnergy(100);
            player.setScore(0);
            player.setRelicsFound(0);
            player.setGameComplete(false);
            player.setCurrentRoomId(1);
            player.getInventory().clear();

        }
        catch(SQLException e)
        {
            try
            {
                con.rollback();
            }
            catch(SQLException rollbackError)
            {
                e.addSuppressed(rollbackError);
            }

            con.setAutoCommit(true);
            throw e;
        }
    }

    //Get all past runs for a player from run_history.Used by the New Game dialog to show their previous scores.
    public java.util.List<String[]> getRunHistory(int playerId) throws SQLException
    {
        String sql = "SELECT final_score, relics_found, game_completed, completed_at " + "FROM run_history "
                + "WHERE player_id = ? " + "ORDER BY completed_at DESC";

        java.util.List<String[]> history = new java.util.ArrayList<>();
        try(Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, playerId);
            ResultSet rs = ps.executeQuery();
            int run = 1;
            while (rs.next())
            {
                history.add(new String[]{
                        "Run " + run++,
                        String.valueOf(rs.getInt("final_score")),
                        rs.getInt("relics_found") + "/3",
                        rs.getInt("game_completed") == 1 ? "Escaped!" : "Did not escape",
                        rs.getString("completed_at")
                });
            }
        }
        return history;
    }

    //SHA-256 password hashing — stores a 64-char hex string.
    private String hashPassword(String password)
    {
        try
        {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes)
            {
                sb.append(String.format("%02x", b));// convert each byte to 2-char hex
            }
            return sb.toString();// 64-character hex string
        }
        catch (Exception e)
        {
            throw new RuntimeException("Password hashing failed: " + e.getMessage());
        }
    }
}