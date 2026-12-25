package com.campusreuse.filter;

import com.campusreuse.model.Enums;
import com.campusreuse.model.User;
import com.campusreuse.util.JsonUtil;
import com.campusreuse.util.SessionUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Server-side enforcement ensuring ONLY students with VERIFIED account status
 * can create/edit listings or initiate marketplace transactions.
 * Cannot be bypassed by manipulating frontend forms or AJAX calls.
 */
public class VerifiedStudentFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        User currentUser = (User) request.getAttribute("currentUser");
        if (currentUser == null || currentUser.getAccountStatus() != Enums.AccountStatus.VERIFIED) {
            String accept = request.getHeader("Accept");
            if ((accept != null && accept.contains("application/json"))
                    || "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))) {
                JsonUtil.writeError(response, 403, "Student verification is required before performing this action.");
                return;
            }
            SessionUtil.setFlashError(request, "Only verified students can publish listings or submit marketplace requests. Please check your verification status.");
            response.sendRedirect(request.getContextPath() + "/verification");
            return;
        }

        chain.doFilter(request, response);
    }
}
