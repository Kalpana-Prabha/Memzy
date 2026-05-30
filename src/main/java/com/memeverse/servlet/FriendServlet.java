package com.memeverse.servlet;

import com.memeverse.service.AuthService;
import com.memeverse.service.FriendService;
import com.memeverse.util.SessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "FriendServlet", urlPatterns = {"/app/friends"})
public class FriendServlet extends HttpServlet {
    private final FriendService friendService = new FriendService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int userId = AuthService.currentUserId(req.getSession());
        String q = req.getParameter("q");
        String campus = (String) req.getSession().getAttribute(SessionKeys.CAMPUS_DOMAIN);
        try {
            req.setAttribute("pending", friendService.pendingRequests(userId));
            if (q != null && !q.isBlank()) {
                req.setAttribute("searchResults", friendService.searchCampusUsers(q, campus));
            }
            req.getRequestDispatcher("/WEB-INF/jsp/friends.jsp").forward(req, resp);
        } catch (SQLException e) {
            req.setAttribute("error", "Could not load friends.");
            req.getRequestDispatcher("/WEB-INF/jsp/friends.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int userId = AuthService.currentUserId(req.getSession());
        String action = req.getParameter("action");

        try {
            switch (action) {
                case "request" -> {
                    String error = friendService.sendRequest(userId, req.getParameter("username"));
                    if (error != null) {
                        req.getSession().setAttribute(SessionKeys.FLASH_ERROR, error);
                    } else {
                        req.getSession().setAttribute(SessionKeys.FLASH_MESSAGE, "Friend request sent!");
                    }
                }
                case "accept" -> friendService.accept(userId, Integer.parseInt(req.getParameter("friendshipId")));
                case "decline" -> friendService.decline(userId, Integer.parseInt(req.getParameter("friendshipId")));
                default -> { }
            }
        } catch (SQLException ignored) {
        }
        resp.sendRedirect(req.getContextPath() + "/app/friends");
    }
}
