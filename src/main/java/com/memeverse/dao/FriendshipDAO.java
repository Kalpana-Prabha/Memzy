package com.memeverse.dao;

import com.memeverse.model.Friendship;
import com.memeverse.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FriendshipDAO {

    public void sendRequest(int requesterId, int addresseeId) throws SQLException {
        String sql = "INSERT INTO friendships (requester_id, addressee_id, status) VALUES (?, ?, 'PENDING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requesterId);
            ps.setInt(2, addresseeId);
            ps.executeUpdate();
        }
    }

    public Optional<Friendship> findBetween(int userA, int userB) throws SQLException {
        String sql = """
            SELECT f.*, r.username AS requester_username, a.username AS addressee_username,
                   r.display_name AS requester_display, a.display_name AS addressee_display
            FROM friendships f
            JOIN users r ON r.id = f.requester_id
            JOIN users a ON a.id = f.addressee_id
            WHERE (f.requester_id = ? AND f.addressee_id = ?)
               OR (f.requester_id = ? AND f.addressee_id = ?)
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userA);
            ps.setInt(2, userB);
            ps.setInt(3, userB);
            ps.setInt(4, userA);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public void updateStatus(int friendshipId, Friendship.Status status) throws SQLException {
        String sql = "UPDATE friendships SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, friendshipId);
            ps.executeUpdate();
        }
    }

    public List<Friendship> findPendingForUser(int userId) throws SQLException {
        String sql = """
            SELECT f.*, r.username AS requester_username, a.username AS addressee_username,
                   r.display_name AS requester_display, a.display_name AS addressee_display
            FROM friendships f
            JOIN users r ON r.id = f.requester_id
            JOIN users a ON a.id = f.addressee_id
            WHERE f.addressee_id = ? AND f.status = 'PENDING'
            ORDER BY f.created_at DESC
            """;
        return queryList(sql, userId);
    }

    public List<Integer> findAcceptedFriendIds(int userId) throws SQLException {
        String sql = """
            SELECT CASE WHEN requester_id = ? THEN addressee_id ELSE requester_id END AS friend_id
            FROM friendships
            WHERE status = 'ACCEPTED' AND (requester_id = ? OR addressee_id = ?)
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Integer> ids = new ArrayList<>();
                while (rs.next()) ids.add(rs.getInt("friend_id"));
                return ids;
            }
        }
    }

    private List<Friendship> queryList(String sql, int userId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Friendship> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }

    private Friendship mapRow(ResultSet rs) throws SQLException {
        Friendship f = new Friendship();
        f.setId(rs.getInt("id"));
        f.setRequesterId(rs.getInt("requester_id"));
        f.setAddresseeId(rs.getInt("addressee_id"));
        f.setRequesterUsername(rs.getString("requester_username"));
        f.setAddresseeUsername(rs.getString("addressee_username"));
        f.setRequesterDisplayName(rs.getString("requester_display"));
        f.setAddresseeDisplayName(rs.getString("addressee_display"));
        f.setStatus(Friendship.Status.valueOf(rs.getString("status")));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) f.setCreatedAt(ts.toLocalDateTime());
        return f;
    }
}
