package com.memeverse.dao;

import com.memeverse.model.Comment;
import com.memeverse.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentDAO {

    public int create(int memeId, int userId, String body) throws SQLException {
        String sql = "INSERT INTO comments (meme_id, user_id, body) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, memeId);
            ps.setInt(2, userId);
            ps.setString(3, body);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Failed to create comment");
    }

    public List<Comment> findByMeme(int memeId) throws SQLException {
        String sql = """
            SELECT c.*, u.username, u.display_name
            FROM comments c JOIN users u ON u.id = c.user_id
            WHERE c.meme_id = ? ORDER BY c.created_at ASC
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memeId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Comment> list = new ArrayList<>();
                while (rs.next()) {
                    Comment c = new Comment();
                    c.setId(rs.getInt("id"));
                    c.setMemeId(rs.getInt("meme_id"));
                    c.setUserId(rs.getInt("user_id"));
                    c.setAuthorUsername(rs.getString("username"));
                    c.setAuthorDisplayName(rs.getString("display_name"));
                    c.setBody(rs.getString("body"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) c.setCreatedAt(ts.toLocalDateTime());
                    list.add(c);
                }
                return list;
            }
        }
    }
}
