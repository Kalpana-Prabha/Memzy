package com.memeverse.servlet;

import com.memeverse.model.MemeTemplate;
import com.memeverse.service.AuthService;
import com.memeverse.service.TemplateService;
import com.memeverse.util.FileUploadUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;

@WebServlet(name = "TemplateServlet", urlPatterns = {"/app/templates"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class TemplateServlet extends HttpServlet {
    private final TemplateService templateService = new TemplateService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String search = req.getParameter("q");
        try {
            req.setAttribute("templates", templateService.listTemplates(search));
            req.getRequestDispatcher("/WEB-INF/jsp/templates.jsp").forward(req, resp);
        } catch (SQLException e) {
            req.setAttribute("error", "Could not load templates.");
            req.getRequestDispatcher("/WEB-INF/jsp/templates.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int userId = AuthService.currentUserId(req.getSession());
        String title = req.getParameter("title");
        String tags = req.getParameter("tags");
        Part file = req.getPart("templateImage");

        try {
            Path dir = FileUploadUtil.webappUploadPath(getServletContext().getRealPath("/"), "templates");
            String filename = FileUploadUtil.saveImage(file, dir, "tpl");

            MemeTemplate template = new MemeTemplate();
            template.setUploaderId(userId);
            template.setTitle(title != null ? title.trim() : "Untitled");
            template.setTags(tags != null ? tags.trim() : "");
            template.setFilename(filename);
            templateService.uploadTemplate(template);
            resp.sendRedirect(req.getContextPath() + "/app/templates?uploaded=1");
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        }
    }
}
