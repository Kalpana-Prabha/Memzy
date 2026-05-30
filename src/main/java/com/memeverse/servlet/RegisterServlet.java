package com.memeverse.servlet;

import com.memeverse.service.AuthService;
import com.memeverse.util.SessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String displayName = req.getParameter("displayName");

        try {
            String error = authService.register(username, email, password, displayName);
            if (error != null) {
                req.setAttribute("error", error);
                req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
                return;
            }
            req.getSession().setAttribute(SessionKeys.FLASH_MESSAGE, "Account created! Please log in.");
            resp.sendRedirect(req.getContextPath() + "/login");
        } catch (SQLException e) {
            req.setAttribute("error", mapSqlError(e));
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
        }
    }

    private String mapSqlError(SQLException e) {
        String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase();

        if (message.contains("duplicate entry") && message.contains("username")) {
            return "Username already taken.";
        }
        if (message.contains("duplicate entry") && message.contains("email")) {
            return "Email already registered.";
        }
        if (message.contains("access denied")) {
            return "Database login failed. Check db.properties username/password.";
        }
        if (message.contains("unknown database")) {
            return "Database 'memeverse' not found. Run sql/schema.sql first.";
        }
        if (message.contains("doesn't exist") && message.contains("users")) {
            return "Users table missing. Run sql/schema.sql first.";
        }
        return "Registration failed due to DB issue. Check db.properties and schema setup.";
    }
}
