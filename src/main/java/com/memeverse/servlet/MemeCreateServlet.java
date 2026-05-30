package com.memeverse.servlet;

import com.memeverse.model.Meme;
import com.memeverse.model.MemeTemplate;
import com.memeverse.service.AuthService;
import com.memeverse.service.MemeService;
import com.memeverse.service.TemplateService;
import com.memeverse.util.FileUploadUtil;
import com.memeverse.util.SessionKeys;
import com.memeverse.util.MemeRenderUtil;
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
import java.util.Optional;
import java.util.UUID;

@WebServlet(name = "MemeCreateServlet", urlPatterns = {"/app/memes/create"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class MemeCreateServlet extends HttpServlet {
    private final MemeService memeService = new MemeService();
    private final TemplateService templateService = new TemplateService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String templateId = req.getParameter("templateId");
        String remixId = req.getParameter("remixMemeId");
        try {
            if (templateId != null) {
                templateService.getTemplate(Integer.parseInt(templateId))
                        .ifPresent(t -> req.setAttribute("selectedTemplate", t));
            }
            if (remixId != null) {
                memeService.getMeme(Integer.parseInt(remixId), AuthService.currentUserId(req.getSession()))
                        .ifPresent(m -> req.setAttribute("remixMeme", m));
            }
            req.setAttribute("templates", templateService.listTemplates(null));
            req.getRequestDispatcher("/WEB-INF/jsp/meme-create.jsp").forward(req, resp);
        } catch (SQLException e) {
            req.setAttribute("error", "Could not load editor.");
            req.getRequestDispatcher("/WEB-INF/jsp/meme-create.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int userId = AuthService.currentUserId(req.getSession());
        String templateIdParam = req.getParameter("templateId");
        String topText = req.getParameter("topText");
        String bottomText = req.getParameter("bottomText");
        String caption = req.getParameter("caption");
        String parentParam = req.getParameter("parentMemeId");

        if (templateIdParam == null || templateIdParam.isBlank()) {
            req.setAttribute("error", "Please select a template.");
            doGet(req, resp);
            return;
        }

        int templateId = Integer.parseInt(templateIdParam);

        try {
            Optional<MemeTemplate> templateOpt = templateService.getTemplate(templateId);
            if (templateOpt.isEmpty()) {
                req.setAttribute("error", "Invalid template selected.");
                doGet(req, resp);
                return;
            }

            MemeTemplate template = templateOpt.get();
            Path memeDir = FileUploadUtil.webappUploadPath(getServletContext().getRealPath("/"), "memes");
            Path templateDir = FileUploadUtil.webappUploadPath(getServletContext().getRealPath("/"), "templates");
            String filename = "meme_" + UUID.randomUUID().toString().substring(0, 8) + ".png";
            Path outputFile = memeDir.resolve(filename);

            Part memeImage = req.getPart("memeImage");
            if (memeImage != null && memeImage.getSize() > 0) {
                filename = FileUploadUtil.saveImage(memeImage, memeDir, "meme");
            } else {
                Path templateFile = templateDir.resolve(template.getFilename());
                if (!templateFile.toFile().exists()) {
                    req.setAttribute("error", "Template image file missing. Re-upload template.");
                    doGet(req, resp);
                    return;
                }
                MemeRenderUtil.renderMeme(
                        templateFile,
                        memeDir.resolve(filename),
                        topText != null ? topText : "",
                        bottomText != null ? bottomText : ""
                );
            }

            Meme meme = new Meme();
            meme.setUserId(userId);
            meme.setTemplateId(templateId);
            meme.setImageFilename(filename);
            meme.setTopText(topText != null ? topText : "");
            meme.setBottomText(bottomText != null ? bottomText : "");
            meme.setCaption(caption != null ? caption : "");
            if (parentParam != null && !parentParam.isBlank()) {
                meme.setParentMemeId(Integer.parseInt(parentParam));
            }

            int memeId = memeService.createMeme(meme);
            req.getSession().setAttribute(SessionKeys.FLASH_MESSAGE, "Meme posted! (#" + memeId + ")");
            resp.sendRedirect(req.getContextPath() + "/app/feed");
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage() != null ? e.getMessage() : "Could not create meme.");
            doGet(req, resp);
        }
    }
}
