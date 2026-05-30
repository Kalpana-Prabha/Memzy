package com.memeverse.servlet;

import com.memeverse.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "HomeServlet", urlPatterns = {"", "/"})
public class HomeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (AuthService.currentUserId(session) != null) {
            resp.sendRedirect(req.getContextPath() + "/app/feed");
        } else {
            req.getRequestDispatcher("/WEB-INF/jsp/landing.jsp").forward(req, resp);
        }
    }
}
