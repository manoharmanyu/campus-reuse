package com.campusreuse.controller;

import com.campusreuse.dao.CategoryDAO;
import com.campusreuse.dao.ListingDAO;
import com.campusreuse.dao.SavedListingDAO;
import com.campusreuse.dao.UserDAO;
import com.campusreuse.model.Enums;
import com.campusreuse.model.Listing;
import com.campusreuse.model.ListingFilter;
import com.campusreuse.util.SessionUtil;
import com.campusreuse.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(urlPatterns = {"/marketplace", "/search"})
public class MarketplaceServlet extends BaseServlet {
    private final ListingDAO listingDAO = new ListingDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final UserDAO userDAO = new UserDAO();
    private final SavedListingDAO savedDAO = new SavedListingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            ListingFilter filter = new ListingFilter();
            filter.setQuery(ValidationUtil.trimToNull(req.getParameter("q")));
            filter.setCategoryId(ValidationUtil.parsePositiveInt(req.getParameter("category")));

            String typeRaw = ValidationUtil.trimToNull(req.getParameter("type"));
            if (typeRaw != null) {
                try {
                    filter.setListingType(Enums.ListingType.valueOf(typeRaw.toUpperCase()));
                } catch (IllegalArgumentException ignored) {}
            }

            String condRaw = ValidationUtil.trimToNull(req.getParameter("condition"));
            if (condRaw != null) {
                try {
                    filter.setCondition(Enums.ProductCondition.valueOf(condRaw.toUpperCase()));
                } catch (IllegalArgumentException ignored) {}
            }

            filter.setMinPrice(ValidationUtil.parseNonNegativeDecimal(req.getParameter("minPrice")));
            filter.setMaxPrice(ValidationUtil.parseNonNegativeDecimal(req.getParameter("maxPrice")));
            filter.setCollegeName(ValidationUtil.trimToNull(req.getParameter("college")));
            filter.setCampus(ValidationUtil.trimToNull(req.getParameter("campus")));

            String sortRaw = ValidationUtil.trimToNull(req.getParameter("sort"));
            if ("price_asc".equals(sortRaw) || "price_desc".equals(sortRaw) || "newest".equals(sortRaw)) {
                filter.setSortBy(sortRaw);
            }

            // Default marketplace view strictly shows AVAILABLE items only; opt-in toggle shows archived/unavailable
            filter.setIncludeUnavailable("true".equalsIgnoreCase(req.getParameter("includeUnavailable")));
            filter.setLimit(48);

            List<Listing> listings = listingDAO.search(filter);
            Long currentUid = SessionUtil.getCurrentUserId(req);
            if (currentUid != null) {
                for (Listing l : listings) {
                    l.setSavedByCurrentUser(savedDAO.isSaved(currentUid, l.getId()));
                }
            }

            req.setAttribute("listings", listings);
            req.setAttribute("filter", filter);
            req.setAttribute("categories", categoryDAO.findAllActiveWithCounts());
            req.setAttribute("colleges", userDAO.findDistinctColleges());
            req.setAttribute("conditions", Enums.ProductCondition.values());
            req.setAttribute("listingTypes", Enums.ListingType.values());

            boolean isSearchRoute = "/search".equals(req.getServletPath());
            req.setAttribute("isSearchPage", isSearchRoute);
            req.setAttribute("pageTitle", isSearchRoute ? "Search Marketplace — Campus Reuse" : "Marketplace — Campus Reuse");
            render(req, resp, isSearchRoute ? "marketplace/search.jsp" : "marketplace/index.jsp");
        } catch (SQLException e) {
            log.error("Marketplace discovery query failed", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
