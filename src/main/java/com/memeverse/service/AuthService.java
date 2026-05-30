package com.memeverse.service;

import com.memeverse.dao.UserDAO;
import com.memeverse.model.User;
import com.memeverse.util.CampusUtil;
import com.memeverse.util.PasswordUtil;
import com.memeverse.util.SessionKeys;
import jakarta.servlet.http.HttpSession;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public String register(String username, String email, String password, String displayName) throws SQLException {
        username = username == null ? "" : username.trim().toLowerCase();
        email = email == null ? "" : email.trim().toLowerCase();
        displayName = displayName == null ? "" : displayName.trim();

        if (displayName.isBlank()) return "Display name is required.";
        if (username.isBlank()) return "Username is required.";
        if (email.isBlank()) return "Email is required.";
        if (password == null || password.isBlank()) return "Password is required.";

        if (!CampusUtil.isCollegeEmail(email)) {
            return "Use a valid college email ending with .edu or .edu.in.";
        }
        if (username.length() < 3) return "Username must be at least 3 characters.";
        if (password.length() < 8) return "Password must be at least 8 characters.";

        if (userDAO.findByUsername(username).isPresent()) return "Username already taken.";
        if (userDAO.findByEmail(email).isPresent()) return "Email already registered.";

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setCampusDomain(CampusUtil.extractCampusDomain(email));
        user.setDisplayName(displayName);
        userDAO.create(user);
        return null;
    }

    public Optional<User> login(String usernameOrEmail, String password) throws SQLException {
        if (usernameOrEmail == null || usernameOrEmail.isBlank() || password == null) {
            return Optional.empty();
        }

        String credential = usernameOrEmail.trim().toLowerCase();
        Optional<User> userOpt = credential.contains("@")
                ? userDAO.findByEmail(credential)
                : userDAO.findByUsername(credential);
        if (userOpt.isEmpty()) return Optional.empty();
        User user = userOpt.get();
        if (!PasswordUtil.verify(password, user.getPasswordHash())) return Optional.empty();
        return Optional.of(user);
    }

    public void bindSession(HttpSession session, User user) {
        session.setAttribute(SessionKeys.USER_ID, user.getId());
        session.setAttribute(SessionKeys.USERNAME, user.getUsername());
        session.setAttribute(SessionKeys.DISPLAY_NAME, user.getDisplayName());
        session.setAttribute(SessionKeys.CAMPUS_DOMAIN, user.getCampusDomain());
    }

    public static Integer currentUserId(HttpSession session) {
        if (session == null) return null;
        Object id = session.getAttribute(SessionKeys.USER_ID);
        return id instanceof Integer ? (Integer) id : null;
    }
}
