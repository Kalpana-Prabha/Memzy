package com.memeverse.dao;

import com.memeverse.model.ReactionType;
import com.memeverse.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ReactionDAO {

    public void upsert(int memeId, int userId, ReactionType type) throws SQLException {
        String sql = """
            INSERT INTO reactions (meme_id, user_id, reaction_type) VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE reaction_type = VALUES(reaction_type)
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memeId);
            ps.setInt(2, userId);
            ps.setString(3, type.name());
            ps.executeUpdate();
        }
    }

    public void remove(int memeId, int userId) throws SQLException {
        String sql = "DELETE FROM reactions WHERE meme_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memeId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}
