package com.campusreuse.controller;

import com.campusreuse.service.FileUploadService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Safely serves re-encoded public product & profile images from the configured uploads directory.
 * Never serves private student ID documents.
 */
@WebServlet(urlPatterns = {"/media/*"})
public class UploadServeServlet extends BaseServlet {
    private final FileUploadService fileUploadService = new FileUploadService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.isBlank()) {
            resp.sendError(404);
            return;
        }
        try {
            Path file = fileUploadService.resolvePublicUploadFile(pathInfo);
            if (!Files.exists(file) || !Files.isRegularFile(file)) {
                resp.sendError(404);
                return;
            }
            String lower = file.getFileName().toString().toLowerCase();
            String mime = lower.endsWith(".png") ? "image/png" : "image/jpeg";
            resp.setContentType(mime);
            resp.setHeader("Cache-Control", "public, max-age=86400");
            resp.setHeader("X-Content-Type-Options", "nosniff");
            resp.setContentLengthLong(Files.size(file));
            Files.copy(file, resp.getOutputStream());
        } catch (Exception e) {
            resp.sendError(400);
        }
    }
}
