package com.campusreuse.controller;

import com.campusreuse.dao.ListingDAO;
import com.campusreuse.dao.SavedListingDAO;
import com.campusreuse.model.User;
import com.campusreuse.util.JsonUtil;
import com.campusreuse.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(urlPatterns = {"/saved", "/api/saved/toggle"})
public class SavedListingServlet extends BaseServlet {
    private final SavedListingDAO savedDAO = new SavedListingDAO();
    private final ListingDAO listingDAO = new ListingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User me = requireCurrentUser(req);
            req.setAttribute("savedListings", savedDAO.findSavedByUser(me.getId()));
            req.setAttribute("pageTitle", "Saved Products — Campus Reuse");
            render(req, resp, "saved/index.jsp");
        } catch (Exception e) {
            handleError(req, resp, e, "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User me = requireCurrentUser(req);
            Long listingId = ValidationUtil.parsePositiveLong(req.getParameter("listingId"));
            if (listingId == null || listingDAO.findById(listingId).isEmpty()) {
                JsonUtil.writeError(resp, 404, "Listing not found.");
                return;
            }
            boolean saved = savedDAO.toggle(me.getId(), listingId);
            if ("/api/saved/toggle".equals(req.getServletPath())
                    || "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"))) {
                JsonUtil.writeJson(resp, 200, Map.of("ok", true, "saved", saved));
            } else {
                resp.sendRedirect(req.getContextPath() + "/saved");
            }
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, "Could not update saved state.");
        }
    }
}
