package com.memeverse.servlet;

import com.memeverse.service.AuthService;
import com.memeverse.service.BattleService;
import com.memeverse.util.SessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@WebServlet(name = "BattleServlet", urlPatterns = {"/app/battles", "/app/battles/*"})
public class BattleServlet extends HttpServlet {
    private final BattleService battleService = new BattleService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String campus = (String) req.getSession().getAttribute(SessionKeys.CAMPUS_DOMAIN);
        String path = req.getPathInfo();

        try {
            if (path == null || path.equals("/")) {
                req.setAttribute("battles", battleService.listForCampus(campus));
                req.setAttribute("campusDomain", campus);
                req.getRequestDispatcher("/WEB-INF/jsp/battles.jsp").forward(req, resp);
            } else {
                int battleId = Integer.parseInt(path.substring(1));
                int voterId = AuthService.currentUserId(req.getSession());
                battleService.getBattle(battleId, voterId).ifPresentOrElse(
                        b -> {
                            req.setAttribute("battle", b);
                            try {
                                req.getRequestDispatcher("/WEB-INF/jsp/battle-detail.jsp").forward(req, resp);
                            } catch (ServletException | IOException e) {
                                throw new RuntimeException(e);
                            }
                        },
                        () -> {
                            try {
                                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                );
            }
        } catch (SQLException | NumberFormatException e) {
            req.setAttribute("error", "Could not load battles.");
            req.getRequestDispatcher("/WEB-INF/jsp/battles.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int userId = AuthService.currentUserId(req.getSession());
        String campus = (String) req.getSession().getAttribute(SessionKeys.CAMPUS_DOMAIN);
        String action = req.getParameter("action");

        try {
            switch (action) {
                case "create" -> {
                    String title = req.getParameter("title");
                    String theme = req.getParameter("theme");
                    int days = Integer.parseInt(req.getParameter("durationDays"));
                    LocalDateTime start = LocalDateTime.now();
                    LocalDateTime end = start.plusDays(days);
                    battleService.createBattle(title, theme, campus, userId, start, end);
                    req.getSession().setAttribute(SessionKeys.FLASH_MESSAGE, "Campus battle created!");
                }
                case "enter" -> {
                    int battleId = Integer.parseInt(req.getParameter("battleId"));
                    int memeId = Integer.parseInt(req.getParameter("memeId"));
                    battleService.enter(battleId, memeId, userId);
                    req.getSession().setAttribute(SessionKeys.FLASH_MESSAGE, "Entered battle!");
                }
                case "vote" -> {
                    int battleId = Integer.parseInt(req.getParameter("battleId"));
                    int entryId = Integer.parseInt(req.getParameter("entryId"));
                    boolean ok = battleService.vote(battleId, entryId, userId);
                    if (!ok) {
                        req.getSession().setAttribute(SessionKeys.FLASH_ERROR, "You already voted in this battle.");
                    }
                }
                default -> { }
            }
        } catch (SQLException | DateTimeParseException | NumberFormatException ignored) {
        }

        String battleId = req.getParameter("battleId");
        if (battleId != null && "vote".equals(action)) {
            resp.sendRedirect(req.getContextPath() + "/app/battles/" + battleId);
        } else if (battleId != null && "enter".equals(action)) {
            resp.sendRedirect(req.getContextPath() + "/app/battles/" + battleId);
        } else {
            resp.sendRedirect(req.getContextPath() + "/app/battles");
        }
    }
}
