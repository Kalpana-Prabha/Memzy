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

@WebServlet(name = "MemeViewServlet", urlPatterns = {"/app/meme", "/app/memes/*"})
public class MemeViewServlet extends HttpServlet {
    private final MemeService memeService = new MemeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            idParam = extractMemeIdFromPath(req);
        }
        if (idParam == null || "create".equalsIgnoreCase(idParam)) {
            resp.sendRedirect(req.getContextPath() + "/app/feed");
            return;
        }

        int memeId;
        try {
            memeId = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        int viewerId = AuthService.currentUserId(req.getSession());
        try {
            var memeOpt = memeService.getMeme(memeId, viewerId);
            if (memeOpt.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("meme", memeOpt.get());
            req.setAttribute("comments", memeService.getComments(memeId));
            req.getRequestDispatcher("/WEB-INF/jsp/meme-view.jsp").forward(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private String extractMemeIdFromPath(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo != null && !pathInfo.isBlank() && !"/".equals(pathInfo)) {
            return pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
        }
        String uri = req.getRequestURI();
        String prefix = req.getContextPath() + "/app/memes/";
        if (uri.startsWith(prefix)) {
            String tail = uri.substring(prefix.length());
            if (!tail.isBlank()) return tail.split("/")[0];
        }
        return null;
    }

    public static String memeUrl(HttpServletRequest req, int memeId) {
        return req.getContextPath() + "/app/meme?id=" + memeId;
    }

    public static String memeCommentsUrl(HttpServletRequest req, int memeId) {
        return memeUrl(req, memeId) + "#comments";
    }
}
