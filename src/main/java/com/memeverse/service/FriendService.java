package com.memeverse.service;

import com.memeverse.dao.FriendshipDAO;
import com.memeverse.dao.UserDAO;
import com.memeverse.model.Friendship;
import com.memeverse.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class FriendService {
    private final FriendshipDAO friendshipDAO = new FriendshipDAO();
    private final UserDAO userDAO = new UserDAO();

    public String sendRequest(int requesterId, String targetUsername) throws SQLException {
        Optional<User> target = userDAO.findByUsername(targetUsername.trim().toLowerCase());
        if (target.isEmpty()) return "User not found.";
        if (target.get().getId() == requesterId) return "You cannot friend yourself.";

        Optional<Friendship> existing = friendshipDAO.findBetween(requesterId, target.get().getId());
        if (existing.isPresent()) {
            return switch (existing.get().getStatus()) {
                case PENDING -> "Friend request already pending.";
                case ACCEPTED -> "Already friends.";
                case DECLINED -> "Request was declined. Try again later.";
            };
        }
        friendshipDAO.sendRequest(requesterId, target.get().getId());
        return null;
    }

    public void accept(int userId, int friendshipId) throws SQLException {
        friendshipDAO.updateStatus(friendshipId, Friendship.Status.ACCEPTED);
    }

    public void decline(int userId, int friendshipId) throws SQLException {
        friendshipDAO.updateStatus(friendshipId, Friendship.Status.DECLINED);
    }

    public List<Friendship> pendingRequests(int userId) throws SQLException {
        return friendshipDAO.findPendingForUser(userId);
    }

    public List<User> searchCampusUsers(String query, String campusDomain) throws SQLException {
        return userDAO.searchByUsername(query, campusDomain, 20);
    }
}
