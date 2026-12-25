package com.campusreuse.filter;

import com.campusreuse.dao.UserDAO;
import com.campusreuse.model.Enums;
import com.campusreuse.model.User;
import com.campusreuse.util.SessionUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Strict server-side RBAC filter for /admin/* endpoints.
 * Verifies Role.ADMIN directly against the database.
 */
public class AdminFilter implements Filter {
    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        Long userId = SessionUtil.getCurrentUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        try {
            Optional<User> opt = userDAO.findById(userId);
            if (opt.isEmpty() || opt.get().getRole() != Enums.Role.ADMIN
                    || opt.get().getAccountStatus() == Enums.AccountStatus.SUSPENDED) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.setAttribute("errorTitle", "Administrator Access Required");
                request.setAttribute("errorMessage", "You do not have administrator permissions to view this resource.");
                request.getRequestDispatcher("/WEB-INF/views/errors/403.jsp").forward(request, response);
                return;
            }
            request.setAttribute("currentUser", opt.get());
        } catch (SQLException e) {
            throw new ServletException("Database error during admin authorization", e);
        }

        chain.doFilter(request, response);
    }
}
