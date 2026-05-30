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

@WebServlet(name = "ExploreServlet", urlPatterns = {"/app/explore"})
public class ExploreServlet extends HttpServlet {
    private final MemeService memeService = new MemeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int userId = AuthService.currentUserId(req.getSession());
        String campus = (String) req.getSession().getAttribute(SessionKeys.CAMPUS_DOMAIN);
        try {
            req.setAttribute("memes", memeService.getCampusTrending(campus, userId, 30));
            req.setAttribute("campusDomain", campus);
            req.getRequestDispatcher("/WEB-INF/jsp/explore.jsp").forward(req, resp);
        } catch (SQLException e) {
            req.setAttribute("error", "Could not load campus trending.");
            req.getRequestDispatcher("/WEB-INF/jsp/explore.jsp").forward(req, resp);
        }
    }
}
