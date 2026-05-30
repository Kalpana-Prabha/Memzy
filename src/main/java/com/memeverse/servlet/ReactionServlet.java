package com.memeverse.servlet;

import com.memeverse.model.ReactionType;
import com.memeverse.service.AuthService;
import com.memeverse.service.MemeService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "ReactionServlet", urlPatterns = {"/app/reactions"})
public class ReactionServlet extends HttpServlet {
    private final MemeService memeService = new MemeService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int userId = AuthService.currentUserId(req.getSession());
        int memeId = Integer.parseInt(req.getParameter("memeId"));
        String type = req.getParameter("type");
        String redirect = safeRedirect(req, req.getParameter("redirect"), memeId);

        try {
            if (type == null || type.isBlank()) {
                memeService.removeReaction(memeId, userId);
            } else {
                memeService.react(memeId, userId, ReactionType.fromString(type));
            }
        } catch (SQLException | IllegalArgumentException ignored) {
        }
        resp.sendRedirect(redirect);
    }

    private String safeRedirect(HttpServletRequest req, String redirect, int memeId) {
        String ctx = req.getContextPath();
        if (redirect != null && redirect.startsWith(ctx) && !redirect.contains("WEB-INF")) {
            return redirect;
        }
        return ctx + "/app/feed";
    }
}
