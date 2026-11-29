package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//Complex SQL queries for the leaderboard and stats panels.
public class LeaderboardDAO
{
    //Top 10 players by score — reads from leaderboard_view.
    public List<String[]> getTopPlayers() throws SQLException
    {
        String sql = "SELECT rank_position, username, player_name, " +
                "       score, relics_found, game_completed " + "FROM leaderboard_view";

        List<String[]> rows = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql); ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                rows.add(new String[]{
                        String.valueOf(rs.getInt("rank_position")),
                        rs.getString("username"),
                        rs.getString("player_name"),
                        String.valueOf(rs.getInt("score")),
                        rs.getInt("relics_found") + "/3",
                        rs.getInt("game_completed") == 1 ? "YES" : "NO"
                });
            }
        }
        return rows;
    }

    //Players with score above the global average.
    public List<String[]> getAboveAveragePlayers() throws SQLException
    {
        String sql = "SELECT u.username, p.score " +
                        "FROM players p " +
                        "JOIN users u ON p.user_id = u.user_id " +
                        "WHERE p.score > (SELECT AVG(score) FROM players) " +
                        "ORDER BY p.score DESC";

        List<String[]> rows = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql); ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                rows.add(new String[]{
                        rs.getString("username"),
                        String.valueOf(rs.getInt("score")),
                });
            }
        }
        return rows;
    }

    //Global game statistics.
    public String[] getGlobalStats() throws SQLException {
        String sql = "SELECT COUNT(*) AS total_players, " +
                        "AVG(score) AS avg_score, " +
                        "SUM(game_completed) AS total_completions, " +
                        "MAX(score) AS highest_score " +
                        "FROM players";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql); ResultSet rs = ps.executeQuery())
        {
            if (rs.next())
            {
                return new String[]{
                        String.valueOf(rs.getInt("total_players")),
                        String.format("%.1f", rs.getDouble("avg_score")),
                        String.valueOf(rs.getInt("total_completions")),
                        String.valueOf(rs.getInt("highest_score"))
                };
            }
        }
        return new String[]{"0", "0.0", "0", "0"};
    }
}