package com.memeverse.dao;

import com.memeverse.model.CampusBattle;
import com.memeverse.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BattleDAO {

    public int create(CampusBattle battle) throws SQLException {
        String sql = """
            INSERT INTO campus_battles (title, theme, campus_domain, created_by, starts_at, ends_at, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, battle.getTitle());
            ps.setString(2, battle.getTheme());
            ps.setString(3, battle.getCampusDomain());
            ps.setInt(4, battle.getCreatedBy());
            ps.setTimestamp(5, Timestamp.valueOf(battle.getStartsAt()));
            ps.setTimestamp(6, Timestamp.valueOf(battle.getEndsAt()));
            ps.setString(7, battle.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Failed to create battle");
    }

    public List<CampusBattle> findByCampus(String campusDomain) throws SQLException {
        refreshBattleStatuses(campusDomain);
        String sql = """
            SELECT b.*, u.username AS creator_username
            FROM campus_battles b JOIN users u ON u.id = b.created_by
            WHERE b.campus_domain = ?
            ORDER BY FIELD(b.status, 'ACTIVE', 'UPCOMING', 'ENDED'), b.starts_at DESC
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, campusDomain);
            try (ResultSet rs = ps.executeQuery()) {
                List<CampusBattle> battles = new ArrayList<>();
                while (rs.next()) battles.add(mapBattle(rs));
                return battles;
            }
        }
    }

    public Optional<CampusBattle> findById(int id) throws SQLException {
        String sql = """
            SELECT b.*, u.username AS creator_username
            FROM campus_battles b JOIN users u ON u.id = b.created_by
            WHERE b.id = ?
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                CampusBattle battle = mapBattle(rs);
                battle.setEntries(findEntries(id, null));
                return Optional.of(battle);
            }
        }
    }

    public List<CampusBattle.BattleEntry> findEntries(int battleId, Integer voterId) throws SQLException {
        String sql = """
            SELECT e.*, u.username, m.image_filename,
                   EXISTS(
                       SELECT 1 FROM battle_votes v
                       WHERE v.entry_id = e.id AND v.voter_id = ?
                   ) AS voted
            FROM battle_entries e
            JOIN users u ON u.id = e.user_id
            JOIN memes m ON m.id = e.meme_id
            WHERE e.battle_id = ?
            ORDER BY e.vote_count DESC, e.entered_at ASC
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, voterId != null ? voterId : -1);
            ps.setInt(2, battleId);
            try (ResultSet rs = ps.executeQuery()) {
                List<CampusBattle.BattleEntry> entries = new ArrayList<>();
                while (rs.next()) {
                    CampusBattle.BattleEntry e = new CampusBattle.BattleEntry();
                    e.setId(rs.getInt("id"));
                    e.setBattleId(rs.getInt("battle_id"));
                    e.setMemeId(rs.getInt("meme_id"));
                    e.setUserId(rs.getInt("user_id"));
                    e.setUsername(rs.getString("username"));
                    e.setImageFilename(rs.getString("image_filename"));
                    e.setVoteCount(rs.getInt("vote_count"));
                    e.setVotedByCurrentUser(rs.getBoolean("voted"));
                    entries.add(e);
                }
                return entries;
            }
        }
    }

    public void enterBattle(int battleId, int memeId, int userId) throws SQLException {
        String sql = "INSERT INTO battle_entries (battle_id, meme_id, user_id) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, battleId);
            ps.setInt(2, memeId);
            ps.setInt(3, userId);
            ps.executeUpdate();
        }
    }

    public boolean vote(int battleId, int entryId, int voterId) throws SQLException {
        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);
            String insertVote = "INSERT INTO battle_votes (battle_id, entry_id, voter_id) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertVote)) {
                ps.setInt(1, battleId);
                ps.setInt(2, entryId);
                ps.setInt(3, voterId);
                ps.executeUpdate();
            }
            String updateCount = "UPDATE battle_entries SET vote_count = vote_count + 1 WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateCount)) {
                ps.setInt(1, entryId);
                ps.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            if (e.getErrorCode() == 1062) return false;
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    private void refreshBattleStatuses(String campusDomain) throws SQLException {
        String activate = """
            UPDATE campus_battles SET status = 'ACTIVE'
            WHERE campus_domain = ? AND status = 'UPCOMING' AND starts_at <= NOW() AND ends_at > NOW()
            """;
        String end = """
            UPDATE campus_battles SET status = 'ENDED'
            WHERE campus_domain = ? AND status IN ('UPCOMING','ACTIVE') AND ends_at <= NOW()
            """;
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(activate)) {
                ps.setString(1, campusDomain);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(end)) {
                ps.setString(1, campusDomain);
                ps.executeUpdate();
            }
        }
    }

    private CampusBattle mapBattle(ResultSet rs) throws SQLException {
        CampusBattle b = new CampusBattle();
        b.setId(rs.getInt("id"));
        b.setTitle(rs.getString("title"));
        b.setTheme(rs.getString("theme"));
        b.setCampusDomain(rs.getString("campus_domain"));
        b.setCreatedBy(rs.getInt("created_by"));
        b.setCreatorUsername(rs.getString("creator_username"));
        b.setStartsAt(rs.getTimestamp("starts_at").toLocalDateTime());
        b.setEndsAt(rs.getTimestamp("ends_at").toLocalDateTime());
        b.setStatus(CampusBattle.Status.valueOf(rs.getString("status")));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) b.setCreatedAt(created.toLocalDateTime());
        return b;
    }
}
