package com.campusreuse.controller;

import com.campusreuse.config.AppConfig;
import com.campusreuse.dao.UserDAO;
import com.campusreuse.model.Enums;
import com.campusreuse.model.User;
import com.campusreuse.service.AuthService;
import com.campusreuse.service.ServiceException;
import com.campusreuse.util.PasswordUtil;
import com.campusreuse.util.SessionUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Optional;

/**
 * Direct-press Google OAuth 2.0 / OpenID Connect login & registration flow.
 * Endpoints:
 *   GET  /auth/google           -> Redirects directly to Google Accounts OAuth consent screen
 *   GET  /auth/google/callback  -> Validates state, exchanges code server-side, logs in or routes to ID upload
 *   GET/POST /auth/google/complete -> Completes mandatory Student ID verification for brand-new Google users
 */
@WebServlet(urlPatterns = {"/auth/google", "/auth/google/callback", "/auth/google/complete"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 512,
        maxFileSize = 6L * 1024 * 1024,
        maxRequestSize = 8L * 1024 * 1024
)
public class GoogleAuthServlet extends BaseServlet {
    private static final String SESSION_OAUTH_STATE = "GOOGLE_OAUTH_STATE";
    private static final String SESSION_PENDING_SUB = "GOOGLE_PENDING_SUB";
    private static final String SESSION_PENDING_EMAIL = "GOOGLE_PENDING_EMAIL";
    private static final String SESSION_PENDING_NAME = "GOOGLE_PENDING_NAME";

    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = new AuthService();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/auth/google" -> initiateGoogleOAuth(req, resp);
            case "/auth/google/callback" -> handleGoogleCallback(req, resp);
            case "/auth/google/complete" -> {
                HttpSession s = req.getSession(false);
                if (s == null || s.getAttribute(SESSION_PENDING_SUB) == null) {
                    resp.sendRedirect(req.getContextPath() + "/login");
                    return;
                }
                req.setAttribute("googleEmail", s.getAttribute(SESSION_PENDING_EMAIL));
                req.setAttribute("googleName", s.getAttribute(SESSION_PENDING_NAME));
                req.setAttribute("pageTitle", "Complete Student Verification — Google Sign-In");
                render(req, resp, "auth/google-complete.jsp");
            }
            default -> resp.sendError(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"/auth/google/complete".equals(req.getServletPath())) {
            resp.sendError(405);
            return;
        }
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(SESSION_PENDING_SUB) == null) {
            SessionUtil.setFlashError(req, "Google sign-in session expired. Please click Continue with Google again.");
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String sub = (String) session.getAttribute(SESSION_PENDING_SUB);
        String email = (String) session.getAttribute(SESSION_PENDING_EMAIL);
        String name = (String) session.getAttribute(SESSION_PENDING_NAME);

        try {
            String ageConsent = req.getParameter("ageConsent");
            if (!"on".equalsIgnoreCase(ageConsent) && !"true".equalsIgnoreCase(ageConsent)) {
                throw new ServiceException(400, "Please confirm age eligibility and policy agreement.");
            }
            Part idCardPart = req.getPart("studentIdCard");
            if (idCardPart == null || idCardPart.getSize() == 0) {
                throw new ServiceException(400, "Uploading your Student ID card is compulsory.");
            }
            String submittedName = req.getParameter("fullName");
            try (InputStream idStream = idCardPart.getInputStream()) {
                User created = authService.registerGoogleStudent(
                        sub,
                        (submittedName != null && !submittedName.isBlank()) ? submittedName : name,
                        email,
                        req.getParameter("mobileNumber"),
                        req.getParameter("collegeName"),
                        req.getParameter("department"),
                        req.getParameter("courseDegree"),
                        req.getParameter("academicYear"),
                        req.getParameter("studentRollNumber"),
                        idStream
                );
                SessionUtil.establishLoginSession(req, created);
                SessionUtil.setFlashSuccess(req, "Signed in with Google! Your Student ID is now pending administrator verification.");
                resp.sendRedirect(req.getContextPath() + "/verification");
            }
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("googleEmail", email);
            req.setAttribute("googleName", name);
            render(req, resp, "auth/google-complete.jsp");
        } catch (Exception e) {
            log.error("Google registration completion failed", e);
            req.setAttribute("error", "Could not complete Google student registration. Please try again.");
            req.setAttribute("googleEmail", email);
            req.setAttribute("googleName", name);
            render(req, resp, "auth/google-complete.jsp");
        }
    }

    private void initiateGoogleOAuth(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!AppConfig.isGoogleOAuthConfigured()) {
            SessionUtil.setFlashError(req,
                    "Google OAuth is ready to activate: set google.client.id and google.client.secret in config.properties (or CAMPUS_REUSE_GOOGLE_CLIENT_ID / CAMPUS_REUSE_GOOGLE_CLIENT_SECRET) with redirect URI "
                            + buildRedirectUri(req));
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String state = PasswordUtil.generateSecureToken(24);
        String nonce = PasswordUtil.generateSecureToken(16);
        req.getSession(true).setAttribute(SESSION_OAUTH_STATE, state);

        String authUrl = "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id=" + urlEnc(AppConfig.getGoogleClientId())
                + "&redirect_uri=" + urlEnc(buildRedirectUri(req))
                + "&response_type=code"
                + "&scope=" + urlEnc("openid email profile")
                + "&state=" + urlEnc(state)
                + "&nonce=" + urlEnc(nonce)
                + "&prompt=select_account";
        resp.sendRedirect(authUrl);
    }

    private void handleGoogleCallback(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String error = req.getParameter("error");
        if (error != null && !error.isBlank()) {
            SessionUtil.setFlashError(req, "Google sign-in was cancelled or denied.");
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        HttpSession session = req.getSession(false);
        String expectedState = session != null ? (String) session.getAttribute(SESSION_OAUTH_STATE) : null;
        String returnedState = req.getParameter("state");
        String code = req.getParameter("code");

        if (session != null) session.removeAttribute(SESSION_OAUTH_STATE);

        if (expectedState == null || returnedState == null || code == null || code.isBlank()
                || !MessageDigest.isEqual(expectedState.getBytes(StandardCharsets.UTF_8), returnedState.getBytes(StandardCharsets.UTF_8))) {
            SessionUtil.setFlashError(req, "Invalid Google OAuth state token. Please try signing in again.");
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            // 1. Exchange authorization code for access token server-side
            String tokenForm = "code=" + urlEnc(code)
                    + "&client_id=" + urlEnc(AppConfig.getGoogleClientId())
                    + "&client_secret=" + urlEnc(AppConfig.getGoogleClientSecret())
                    + "&redirect_uri=" + urlEnc(buildRedirectUri(req))
                    + "&grant_type=authorization_code";

            HttpRequest tokenReq = HttpRequest.newBuilder()
                    .uri(URI.create("https://oauth2.googleapis.com/token"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(tokenForm))
                    .build();

            HttpResponse<String> tokenResp = httpClient.send(tokenReq, HttpResponse.BodyHandlers.ofString());
            if (tokenResp.statusCode() != 200) {
                log.warn("Google token exchange failed with status {}", tokenResp.statusCode());
                SessionUtil.setFlashError(req, "Google authentication failed during token verification.");
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            JsonObject tokenJson = JsonParser.parseString(tokenResp.body()).getAsJsonObject();
            String accessToken = tokenJson.get("access_token").getAsString();

            // 2. Fetch verified user profile from Google OpenID Connect userinfo endpoint
            HttpRequest infoReq = HttpRequest.newBuilder()
                    .uri(URI.create("https://openidconnect.googleapis.com/v1/userinfo"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", "Bearer " + accessToken)
                    .GET()
                    .build();
            HttpResponse<String> infoResp = httpClient.send(infoReq, HttpResponse.BodyHandlers.ofString());
            if (infoResp.statusCode() != 200) {
                SessionUtil.setFlashError(req, "Could not retrieve verified profile from Google.");
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            JsonObject profile = JsonParser.parseString(infoResp.body()).getAsJsonObject();
            String googleSub = profile.get("sub").getAsString();
            String email = profile.get("email").getAsString().trim().toLowerCase();
            boolean emailVerified = profile.has("email_verified") && profile.get("email_verified").getAsBoolean();
            String fullName = profile.has("name") ? profile.get("name").getAsString() : email.split("@")[0];

            if (!emailVerified) {
                SessionUtil.setFlashError(req, "Your Google account email must be verified to sign in.");
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            // 3. Match existing user by google_id or email
            Optional<User> existing = userDAO.findByGoogleId(googleSub);
            if (existing.isEmpty()) {
                existing = userDAO.findByCollegeEmail(email);
                if (existing.isPresent()) {
                    userDAO.linkGoogleId(existing.get().getId(), googleSub);
                }
            }

            if (existing.isPresent()) {
                User user = existing.get();
                if (user.getAccountStatus() == Enums.AccountStatus.SUSPENDED) {
                    SessionUtil.setFlashError(req, "This account has been suspended.");
                    resp.sendRedirect(req.getContextPath() + "/login");
                    return;
                }
                SessionUtil.establishLoginSession(req, user);
                SessionUtil.setFlashSuccess(req, "Signed in with Google as " + user.getFullName() + "!");
                resp.sendRedirect(req.getContextPath() + (user.getRole() == Enums.Role.ADMIN ? "/admin/dashboard" : "/dashboard"));
                return;
            }

            // 4. New Google user -> route to streamlined Student ID upload step
            HttpSession fresh = req.getSession(true);
            fresh.setAttribute(SESSION_PENDING_SUB, googleSub);
            fresh.setAttribute(SESSION_PENDING_EMAIL, email);
            fresh.setAttribute(SESSION_PENDING_NAME, fullName);
            resp.sendRedirect(req.getContextPath() + "/auth/google/complete");

        } catch (Exception e) {
            log.error("Google OAuth callback error", e);
            SessionUtil.setFlashError(req, "Google authentication encountered an error. Please try again.");
            resp.sendRedirect(req.getContextPath() + "/login");
        }
    }

    private String buildRedirectUri(HttpServletRequest req) {
        String configured = AppConfig.getBaseUrl();
        if (configured != null && !configured.isBlank()) {
            String base = configured.endsWith("/") ? configured.substring(0, configured.length() - 1) : configured;
            return base + "/auth/google/callback";
        }
        return req.getScheme() + "://" + req.getServerName()
                + ((req.getServerPort() == 80 || req.getServerPort() == 443) ? "" : ":" + req.getServerPort())
                + req.getContextPath() + "/auth/google/callback";
    }

    private String urlEnc(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }
}
