package com.memeverse.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Serves CSS/JS when Jetty dev mode does not expose static files reliably. */
@WebServlet(name = "StaticResourceServlet", urlPatterns = {"/css/*", "/js/*"})
public class StaticResourceServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String servletPath = req.getServletPath(); // /css or /js
        String pathInfo = req.getPathInfo();     // /style.css
        if (pathInfo == null || pathInfo.contains("..")) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String relative = servletPath.substring(1) + pathInfo; // css/style.css
        Path file = webappRoot().resolve(relative.replace('/', java.io.File.separatorChar));

        if (!Files.isRegularFile(file)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String contentType = contentTypeFor(relative);
        resp.setContentType(contentType);
        resp.setContentLengthLong(Files.size(file));
        Files.copy(file, resp.getOutputStream());
    }

    private Path webappRoot() {
        Path dev = Paths.get(System.getProperty("user.dir"), "src", "main", "webapp");
        if (Files.isDirectory(dev)) {
            return dev;
        }
        String realPath = getServletContext().getRealPath("/");
        if (realPath != null) {
            return Paths.get(realPath);
        }
        return dev;
    }

    private String contentTypeFor(String path) {
        if (path.endsWith(".css")) return "text/css; charset=UTF-8";
        if (path.endsWith(".js")) return "application/javascript; charset=UTF-8";
        return "application/octet-stream";
    }
}
