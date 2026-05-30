package com.memeverse.dao;

import com.memeverse.model.MemeTemplate;
import com.memeverse.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TemplateDAO {

    public List<MemeTemplate> findAll(String search) throws SQLException {
        String sql = """
            SELECT t.*, u.username AS uploader_name
            FROM meme_templates t
            JOIN users u ON u.id = t.uploader_id
            WHERE (? IS NULL OR t.title LIKE ? OR t.tags LIKE ?)
            ORDER BY t.use_count DESC, t.created_at DESC
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = search == null || search.isBlank() ? null : "%" + search.trim() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                List<MemeTemplate> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }

    public Optional<MemeTemplate> findById(int id) throws SQLException {
        String sql = """
            SELECT t.*, u.username AS uploader_name
            FROM meme_templates t JOIN users u ON u.id = t.uploader_id
            WHERE t.id = ?
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public int create(MemeTemplate template) throws SQLException {
        String sql = "INSERT INTO meme_templates (uploader_id, title, filename, tags) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, template.getUploaderId());
            ps.setString(2, template.getTitle());
            ps.setString(3, template.getFilename());
            ps.setString(4, template.getTags());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Failed to create template");
    }

    public void incrementUseCount(int templateId) throws SQLException {
        String sql = "UPDATE meme_templates SET use_count = use_count + 1 WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, templateId);
            ps.executeUpdate();
        }
    }

    private MemeTemplate mapRow(ResultSet rs) throws SQLException {
        MemeTemplate t = new MemeTemplate();
        t.setId(rs.getInt("id"));
        t.setUploaderId(rs.getInt("uploader_id"));
        t.setUploaderName(rs.getString("uploader_name"));
        t.setTitle(rs.getString("title"));
        t.setFilename(rs.getString("filename"));
        t.setTags(rs.getString("tags"));
        t.setUseCount(rs.getInt("use_count"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) t.setCreatedAt(ts.toLocalDateTime());
        return t;
    }
}
