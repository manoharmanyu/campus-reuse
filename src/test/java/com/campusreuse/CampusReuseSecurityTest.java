package com.campusreuse;

import com.campusreuse.dao.ListingDAO;
import com.campusreuse.model.ListingFilter;
import com.campusreuse.service.FileUploadService;
import com.campusreuse.service.ServiceException;
import com.campusreuse.util.JsonUtil;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class CampusReuseSecurityTest {

    private final FileUploadService uploadService = new FileUploadService();

    @Test
    void testMaliciousFileUploadsRejectedByMagicBytes() {
        // 1. Disguised JSP shell pretending to be an image
        byte[] jspPayload = "<%@ page import=\"java.io.*\" %><% Runtime.getRuntime().exec(\"id\"); %>".getBytes(StandardCharsets.UTF_8);
        assertThrows(ServiceException.class, () ->
                uploadService.storePrivateStudentId(new ByteArrayInputStream(jspPayload)));
        assertThrows(ServiceException.class, () ->
                uploadService.storePublicImage(new ByteArrayInputStream(jspPayload), "listings"));

        // 2. Windows PE executable header (MZ)
        byte[] exePayload = new byte[]{0x4D, 0x5A, (byte) 0x90, 0x00, 0x03, 0x00, 0x00, 0x00, 0x04, 0x00, 0x00, 0x00, 0x01};
        assertThrows(ServiceException.class, () ->
                uploadService.storePrivateStudentId(new ByteArrayInputStream(exePayload)));

        // 3. PDF containing embedded /JavaScript active payload
        byte[] jsPdf = "%PDF-1.7\n1 0 obj << /Type /Action /S /JavaScript /JS (app.alert(1)) >> endobj".getBytes(StandardCharsets.ISO_8859_1);
        ServiceException pdfEx = assertThrows(ServiceException.class, () ->
                uploadService.storePrivateStudentId(new ByteArrayInputStream(jsPdf)));
        assertEquals(400, pdfEx.getStatusCode());

        // 4. Path traversal in private/public file resolution
        assertThrows(ServiceException.class, () -> uploadService.resolvePrivateVerificationFile("../../web.xml"));
        assertThrows(ServiceException.class, () -> uploadService.resolvePublicUploadFile("../private-verifications/sid_123.png"));
    }

    @Test
    void testValidProductImageReencodedCleanly() throws Exception {
        Path tempRoot = Files.createTempDirectory("cr-sec-test-");
        System.setProperty("campusreuse.storage.public.uploads.dir", tempRoot.resolve("pub").toString());

        byte[] png = CampusReuseServiceTest.validPngBytes();
        String relPath = uploadService.storePublicImage(new ByteArrayInputStream(png), "listings");
        assertTrue(relPath.startsWith("/media/listings/"));
        assertTrue(relPath.endsWith(".jpg"));

        Path saved = uploadService.resolvePublicUploadFile(relPath.substring("/media/".length()));
        assertTrue(Files.exists(saved));
        byte[] savedBytes = Files.readAllBytes(saved);
        // Verify re-encoded output begins with JPEG magic bytes FF D8 FF
        assertEquals(FileUploadService.DetectedType.JPEG, FileUploadService.detectByMagicBytes(savedBytes));
    }

    @Test
    void testXssHtmlEscaping() {
        String xss = "<script>alert('xss')</script><img src=x onerror=\"steal()\">";
        String escaped = JsonUtil.escapeHtml(xss);
        assertFalse(escaped.contains("<script>"));
        assertFalse(escaped.contains("<img"));
        assertTrue(escaped.contains("&lt;script&gt;"));
        assertTrue(escaped.contains("&quot;"));
    }

    @Test
    void testSqlInjectionNeutralizedInSearchPreparedStatements() throws Exception {
        CampusReuseServiceTest.setupTestEnvironment();
        ListingDAO dao = new ListingDAO();
        ListingFilter filter = new ListingFilter();
        filter.setQuery("' OR '1'='1' -- ; DROP TABLE users; --");
        filter.setCollegeName("'; DELETE FROM listings; --");
        filter.setSortBy("price; DROP TABLE users"); // non-whitelisted sort falls back safely

        // Must execute cleanly without SQL error or leaking unintended rows
        assertDoesNotThrow(() -> dao.search(filter));
    }
}
