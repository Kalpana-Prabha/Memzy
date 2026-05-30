package com.memeverse.dao;

import com.memeverse.model.Meme;
import com.memeverse.model.ReactionType;
import com.memeverse.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MemeDAO {

    public int create(Meme meme) throws SQLException {
        String sql = """
            INSERT INTO memes (user_id, template_id, image_filename, top_text, bottom_text, caption, parent_meme_id)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, meme.getUserId());
            ps.setInt(2, meme.getTemplateId());
            ps.setString(3, meme.getImageFilename());
            ps.setString(4, meme.getTopText());
            ps.setString(5, meme.getBottomText());
            ps.setString(6, meme.getCaption());
            if (meme.getParentMemeId() != null) {
                ps.setInt(7, meme.getParentMemeId());
            } else {
                ps.setNull(7, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Failed to create meme");
    }

    public Optional<Meme> findById(int id, Integer viewerId) throws SQLException {
        List<Meme> memes = findByIds(List.of(id), viewerId);
        return memes.isEmpty() ? Optional.empty() : Optional.of(memes.get(0));
    }

    public List<Meme> findFriendsFeed(int userId, List<Integer> friendIds, int limit) throws SQLException {
        if (friendIds.isEmpty()) {
            return findByUser(userId, userId, limit);
        }
        String placeholders = String.join(",", friendIds.stream().map(id -> "?").toList());
        String sql = """
            SELECT m.*, u.username, u.display_name, t.title AS template_title,
                   pm.username AS parent_author
            FROM memes m
            JOIN users u ON u.id = m.user_id
            JOIN meme_templates t ON t.id = m.template_id
            LEFT JOIN memes parent ON parent.id = m.parent_meme_id
            LEFT JOIN users pm ON pm.id = parent.user_id
            WHERE m.user_id IN (%s) OR m.user_id = ?
            ORDER BY m.created_at DESC LIMIT ?
            """.formatted(placeholders);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = 1;
            for (int fid : friendIds) ps.setInt(i++, fid);
            ps.setInt(i++, userId);
            ps.setInt(i, limit);
            return executeAndEnrich(ps, userId);
        }
    }

    public List<Meme> findCampusTrending(String campusDomain, int limit, Integer viewerId) throws SQLException {
        String sql = """
            SELECT m.*, u.username, u.display_name, t.title AS template_title,
                   pm.username AS parent_author
            FROM memes m
            JOIN users u ON u.id = m.user_id
            JOIN meme_templates t ON t.id = m.template_id
            LEFT JOIN memes parent ON parent.id = m.parent_meme_id
            LEFT JOIN users pm ON pm.id = parent.user_id
            WHERE u.campus_domain = ?
            ORDER BY (
                SELECT COUNT(*) FROM reactions r WHERE r.meme_id = m.id
            ) DESC, m.created_at DESC
            LIMIT ?
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, campusDomain);
            ps.setInt(2, limit);
            return executeAndEnrich(ps, viewerId);
        }
    }

    public List<Meme> findByUser(int userId, Integer viewerId, int limit) throws SQLException {
        String sql = """
            SELECT m.*, u.username, u.display_name, t.title AS template_title,
                   pm.username AS parent_author
            FROM memes m
            JOIN users u ON u.id = m.user_id
            JOIN meme_templates t ON t.id = m.template_id
            LEFT JOIN memes parent ON parent.id = m.parent_meme_id
            LEFT JOIN users pm ON pm.id = parent.user_id
            WHERE m.user_id = ?
            ORDER BY m.created_at DESC LIMIT ?
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            return executeAndEnrich(ps, viewerId);
        }
    }

    private List<Meme> findByIds(List<Integer> ids, Integer viewerId) throws SQLException {
        if (ids.isEmpty()) return List.of();
        String placeholders = String.join(",", ids.stream().map(id -> "?").toList());
        String sql = """
            SELECT m.*, u.username, u.display_name, t.title AS template_title,
                   pm.username AS parent_author
            FROM memes m
            JOIN users u ON u.id = m.user_id
            JOIN meme_templates t ON t.id = m.template_id
            LEFT JOIN memes parent ON parent.id = m.parent_meme_id
            LEFT JOIN users pm ON pm.id = parent.user_id
            WHERE m.id IN (%s)
            """.formatted(placeholders);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = 1;
            for (int id : ids) ps.setInt(i++, id);
            return executeAndEnrich(ps, viewerId);
        }
    }

    private List<Meme> executeAndEnrich(PreparedStatement ps, Integer viewerId) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            List<Meme> memes = new ArrayList<>();
            while (rs.next()) memes.add(mapRow(rs));
            enrichWithReactionsAndComments(memes, viewerId);
            return memes;
        }
    }

    private void enrichWithReactionsAndComments(List<Meme> memes, Integer viewerId) throws SQLException {
        if (memes.isEmpty()) return;
        List<Integer> ids = memes.stream().map(Meme::getId).toList();
        Map<Integer, Map<ReactionType, Integer>> counts = loadReactionCounts(ids);
        Map<Integer, ReactionType> userReactions = viewerId != null ? loadUserReactions(ids, viewerId) : Map.of();
        Map<Integer, Integer> commentCounts = loadCommentCounts(ids);

        for (Meme meme : memes) {
            meme.setReactionCounts(counts.getOrDefault(meme.getId(), new EnumMap<>(ReactionType.class)));
            meme.setUserReaction(userReactions.get(meme.getId()));
            meme.setCommentCount(commentCounts.getOrDefault(meme.getId(), 0));
        }
    }

    private Map<Integer, Map<ReactionType, Integer>> loadReactionCounts(List<Integer> memeIds) throws SQLException {
        String placeholders = String.join(",", memeIds.stream().map(id -> "?").toList());
        String sql = "SELECT meme_id, reaction_type, COUNT(*) AS cnt FROM reactions WHERE meme_id IN (%s) GROUP BY meme_id, reaction_type"
                .formatted(placeholders);
        Map<Integer, Map<ReactionType, Integer>> result = new java.util.HashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = 1;
            for (int id : memeIds) ps.setInt(i++, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int memeId = rs.getInt("meme_id");
                    ReactionType type = ReactionType.valueOf(rs.getString("reaction_type"));
                    result.computeIfAbsent(memeId, k -> new EnumMap<>(ReactionType.class))
                            .put(type, rs.getInt("cnt"));
                }
            }
        }
        return result;
    }

    private Map<Integer, ReactionType> loadUserReactions(List<Integer> memeIds, int userId) throws SQLException {
        String placeholders = String.join(",", memeIds.stream().map(id -> "?").toList());
        String sql = "SELECT meme_id, reaction_type FROM reactions WHERE user_id = ? AND meme_id IN (%s)"
                .formatted(placeholders);
        Map<Integer, ReactionType> result = new java.util.HashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            int i = 2;
            for (int id : memeIds) ps.setInt(i++, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getInt("meme_id"), ReactionType.valueOf(rs.getString("reaction_type")));
                }
            }
        }
        return result;
    }

    private Map<Integer, Integer> loadCommentCounts(List<Integer> memeIds) throws SQLException {
        String placeholders = String.join(",", memeIds.stream().map(id -> "?").toList());
        String sql = "SELECT meme_id, COUNT(*) AS cnt FROM comments WHERE meme_id IN (%s) GROUP BY meme_id"
                .formatted(placeholders);
        Map<Integer, Integer> result = new java.util.HashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = 1;
            for (int id : memeIds) ps.setInt(i++, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.put(rs.getInt("meme_id"), rs.getInt("cnt"));
            }
        }
        return result;
    }

    private Meme mapRow(ResultSet rs) throws SQLException {
        Meme m = new Meme();
        m.setId(rs.getInt("id"));
        m.setUserId(rs.getInt("user_id"));
        m.setAuthorUsername(rs.getString("username"));
        m.setAuthorDisplayName(rs.getString("display_name"));
        m.setTemplateId(rs.getInt("template_id"));
        m.setTemplateTitle(rs.getString("template_title"));
        m.setImageFilename(rs.getString("image_filename"));
        m.setTopText(rs.getString("top_text"));
        m.setBottomText(rs.getString("bottom_text"));
        m.setCaption(rs.getString("caption"));
        int parentId = rs.getInt("parent_meme_id");
        if (!rs.wasNull()) m.setParentMemeId(parentId);
        m.setParentAuthorUsername(rs.getString("parent_author"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) m.setCreatedAt(ts.toLocalDateTime());
        return m;
    }
}
