package com.memeverse.servlet;

import com.memeverse.service.AuthService;
import com.memeverse.service.MemeService;
import com.memeverse.util.SessionKeys;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "CommentServlet", urlPatterns = {"/app/comments"})
public class CommentServlet extends HttpServlet {
    private final MemeService memeService = new MemeService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int userId = AuthService.currentUserId(req.getSession());
        String memeIdParam = req.getParameter("memeId");
        String body = req.getParameter("body");

        if (memeIdParam == null || memeIdParam.isBlank()) {
            req.getSession().setAttribute(SessionKeys.FLASH_ERROR, "Invalid meme.");
            resp.sendRedirect(req.getContextPath() + "/app/feed");
            return;
        }

        int memeId = Integer.parseInt(memeIdParam);

        try {
            if (body == null || body.trim().isBlank()) {
                req.getSession().setAttribute(SessionKeys.FLASH_ERROR, "Comment cannot be empty.");
            } else {
                memeService.addComment(memeId, userId, body);
                req.getSession().setAttribute(SessionKeys.FLASH_MESSAGE, "Comment posted!");
            }
        } catch (SQLException e) {
            req.getSession().setAttribute(SessionKeys.FLASH_ERROR, "Could not save comment. Try again.");
        }

        resp.sendRedirect(MemeViewServlet.memeCommentsUrl(req, memeId));
    }
}
