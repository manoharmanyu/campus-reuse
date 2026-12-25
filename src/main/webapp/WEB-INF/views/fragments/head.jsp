<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="<c:out value='${csrfToken}'/>">
    <meta name="ctx-path" content="${pageContext.request.contextPath}">

    <!-- Primary SEO Meta Tags -->
    <title><c:out value="${not empty pageTitle ? pageTitle : 'Campus Reuse — Student Marketplace'}"/></title>
    <meta name="description" content="<c:out value='${not empty seoDescription ? seoDescription : "Buy, sell, rent, or give away college essentials exclusively with verified campus students. Zero platform fees."}'/>">
    <meta name="keywords" content="campus marketplace, college reuse, buy sell rent student items, university textbooks, campus bicycle rental, student giveaway, campus reuse">
    <meta name="robots" content="<c:out value='${not empty seoRobots ? seoRobots : "index, follow"}'/>">
    <meta name="theme-color" content="#123C2F">
    <c:if test="${not empty seoCanonicalUrl}">
        <link rel="canonical" href="<c:out value='${seoCanonicalUrl}'/>">
    </c:if>

    <!-- Open Graph / Social Sharing SEO -->
    <meta property="og:site_name" content="Campus Reuse">
    <meta property="og:type" content="<c:out value='${not empty seoOgType ? seoOgType : "website"}'/>">
    <meta property="og:title" content="<c:out value='${not empty pageTitle ? pageTitle : "Campus Reuse — Give It Another Life. Keep It Within Campus."}'/>">
    <meta property="og:description" content="<c:out value='${not empty seoDescription ? seoDescription : "Student-exclusive campus marketplace to buy, rent, or give away items within your college."}'/>">
    <c:if test="${not empty seoCanonicalUrl}">
        <meta property="og:url" content="<c:out value='${seoCanonicalUrl}'/>">
    </c:if>
    <c:if test="${not empty seoOgImage}">
        <meta property="og:image" content="<c:out value='${seoOgImage}'/>">
    </c:if>

    <!-- Twitter Card SEO -->
    <meta name="twitter:card" content="summary_large_image">
    <meta name="twitter:title" content="<c:out value='${not empty pageTitle ? pageTitle : "Campus Reuse — Student Marketplace"}'/>">
    <meta name="twitter:description" content="<c:out value='${not empty seoDescription ? seoDescription : "Buy, rent, or give away campus essentials with verified college students."}'/>">
    <c:if test="${not empty seoOgImage}">
        <meta name="twitter:image" content="<c:out value='${seoOgImage}'/>">
    </c:if>

    <!-- Brand Favicon & Web App Manifest -->
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/images/favicon.svg">
    <link rel="manifest" href="${pageContext.request.contextPath}/manifest.webmanifest">

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@500;700&family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet"
          integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH"
          crossorigin="anonymous">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"
          rel="stylesheet"
          integrity="sha384-XGjxtQfXaH2tnPFa9x+ruJTuLE3Aa6LhHSWRr1XeTyhezb4abCG4ccI5AkVDxqC+"
          crossorigin="anonymous">
    <link href="${pageContext.request.contextPath}/assets/css/campus-reuse.css" rel="stylesheet">
</head>
<body>
<a href="#main-content" class="skip-link">Skip to main content</a>
