package com.campusreuse.controller;

import com.campusreuse.config.AppConfig;
import com.campusreuse.dao.CategoryDAO;
import com.campusreuse.dao.ListingDAO;
import com.campusreuse.model.Category;
import com.campusreuse.model.Listing;
import com.campusreuse.model.ListingFilter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.TimeZone;

/**
 * Dynamic Technical SEO endpoints for production deployment:
 * - GET /robots.txt   : Crawler directives + Sitemap pointer
 * - GET /sitemap.xml  : Dynamic XML sitemap with static pages, categories, and live AVAILABLE listings
 */
@WebServlet(urlPatterns = {"/robots.txt", "/sitemap.xml"})
public class SeoServlet extends HttpServlet {
    private final ListingDAO listingDAO = new ListingDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String baseUrl = resolveBaseUrl(req);
        if ("/robots.txt".equals(req.getServletPath())) {
            resp.setContentType("text/plain; charset=UTF-8");
            resp.setHeader("Cache-Control", "public, max-age=3600");
            PrintWriter out = resp.getWriter();
            out.println("User-agent: *");
            out.println("Allow: /");
            out.println("Disallow: /admin/");
            out.println("Disallow: /dashboard");
            out.println("Disallow: /my-listings");
            out.println("Disallow: /requests");
            out.println("Disallow: /rentals");
            out.println("Disallow: /messages");
            out.println("Disallow: /notifications");
            out.println("Disallow: /saved");
            out.println("Disallow: /transactions");
            out.println("Disallow: /verification");
            out.println("Disallow: /profile/edit");
            out.println("Disallow: /auth/");
            out.println("Disallow: /api/");
            out.println("Disallow: /health");
            out.println();
            out.println("Sitemap: " + baseUrl + "/sitemap.xml");
            return;
        }

        resp.setContentType("application/xml; charset=UTF-8");
        resp.setHeader("Cache-Control", "public, max-age=1800");
        PrintWriter out = resp.getWriter();
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd");
        iso.setTimeZone(TimeZone.getTimeZone("UTC"));

        out.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        out.println("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">");

        writeUrl(out, baseUrl + "/", "daily", "1.0", null);
        writeUrl(out, baseUrl + "/marketplace", "hourly", "0.9", null);
        writeUrl(out, baseUrl + "/search", "hourly", "0.8", null);
        writeUrl(out, baseUrl + "/help", "monthly", "0.5", null);
        writeUrl(out, baseUrl + "/privacy", "monthly", "0.4", null);
        writeUrl(out, baseUrl + "/terms", "monthly", "0.4", null);
        writeUrl(out, baseUrl + "/refund-policy", "monthly", "0.4", null);
        writeUrl(out, baseUrl + "/cookie-policy", "monthly", "0.4", null);

        try {
            List<Category> cats = categoryDAO.findAllActiveWithCounts();
            for (Category c : cats) {
                writeUrl(out, baseUrl + "/search?category=" + c.getId(), "daily", "0.7", null);
            }

            ListingFilter filter = new ListingFilter();
            filter.setIncludeUnavailable(false);
            filter.setLimit(100);
            List<Listing> live = listingDAO.search(filter);
            for (Listing l : live) {
                String lastMod = l.getUpdatedAt() != null ? iso.format(l.getUpdatedAt())
                        : (l.getCreatedAt() != null ? iso.format(l.getCreatedAt()) : null);
                writeUrl(out, baseUrl + "/listing?id=" + l.getId(), "daily", "0.8", lastMod);
            }
        } catch (Exception ignored) {
            // Still serve valid static URLs even if DB temporarily unreachable
        }

        out.println("</urlset>");
    }

    private void writeUrl(PrintWriter out, String loc, String freq, String priority, String lastMod) {
        out.println("  <url>");
        out.println("    <loc>" + escapeXml(loc) + "</loc>");
        if (lastMod != null) {
            out.println("    <lastmod>" + lastMod + "</lastmod>");
        }
        out.println("    <changefreq>" + freq + "</changefreq>");
        out.println("    <priority>" + priority + "</priority>");
        out.println("  </url>");
    }

    private String resolveBaseUrl(HttpServletRequest req) {
        String configured = AppConfig.getBaseUrl();
        if (configured != null && !configured.isBlank()) {
            return configured.endsWith("/") ? configured.substring(0, configured.length() - 1) : configured;
        }
        return req.getScheme() + "://" + req.getServerName()
                + ((req.getServerPort() == 80 || req.getServerPort() == 443) ? "" : ":" + req.getServerPort())
                + req.getContextPath();
    }

    private String escapeXml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}
