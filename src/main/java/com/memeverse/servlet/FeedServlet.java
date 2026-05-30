package com.memeverse.servlet;

import com.memeverse.service.AuthService;
import com.memeverse.service.MemeService;
import com.memeverse.util.SessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "FeedServlet", urlPatterns = {"/app/feed"})
public class FeedServlet extends HttpServlet {
    private final MemeService memeService = new MemeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int userId = AuthService.currentUserId(req.getSession());
        try {
            req.setAttribute("memes", memeService.getFriendsFeed(userId, 50));
            req.getRequestDispatcher("/WEB-INF/jsp/feed.jsp").forward(req, resp);
        } catch (SQLException e) {
            req.setAttribute("error", "Could not load feed.");
            req.getRequestDispatcher("/WEB-INF/jsp/feed.jsp").forward(req, resp);
        }
    }
}
