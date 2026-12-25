package com.campusreuse.service;

import com.campusreuse.config.AppConfig;
import com.campusreuse.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Hardened file upload service implementing OWASP file upload controls:
 * - Magic-byte signature verification (never trusts client Content-Type or extension)
 * - Strict size caps
 * - Random UUID server-side filenames (prevents path traversal & overwrites)
 * - Re-encoding of product/profile images via ImageIO to strip EXIF/polyglot payloads
 * - Isolation of Student ID verification documents OUTSIDE the public webroot
 */
public class FileUploadService {
    private static final Logger LOG = LoggerFactory.getLogger(FileUploadService.class);

    public static final long MAX_PRODUCT_IMAGE_BYTES = 5L * 1024 * 1024; // 5 MB
    public static final long MAX_STUDENT_ID_BYTES = 6L * 1024 * 1024;    // 6 MB
    private static final int MAX_IMAGE_DIM = 1600;

    public record StoredDocument(String filename, String mimeType, long sizeBytes, String sha256) {}

    public enum DetectedType {
        JPEG("image/jpeg", ".jpg"),
        PNG("image/png", ".png"),
        WEBP("image/webp", ".webp"),
        PDF("application/pdf", ".pdf");

        public final String mimeType;
        public final String ext;

        DetectedType(String mimeType, String ext) {
            this.mimeType = mimeType;
            this.ext = ext;
        }
    }

    /**
     * Detects actual file type from magic header bytes (never trusts client headers/filenames).
     */
    public static DetectedType detectByMagicBytes(byte[] bytes) {
        if (bytes == null || bytes.length < 12) {
            return null;
        }
        // JPEG: FF D8 FF
        if ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF) {
            return DetectedType.JPEG;
        }
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if ((bytes[0] & 0xFF) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47
                && bytes[4] == 0x0D && bytes[5] == 0x0A && bytes[6] == 0x1A && bytes[7] == 0x0A) {
            return DetectedType.PNG;
        }
        // WEBP: RIFF....WEBP
        if (bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
            return DetectedType.WEBP;
        }
        // PDF: %PDF-
        if (bytes[0] == '%' && bytes[1] == 'P' && bytes[2] == 'D' && bytes[3] == 'F' && bytes[4] == '-') {
            return DetectedType.PDF;
        }
        return null;
    }

    /**
     * Validates and stores a Student ID verification document in the PRIVATE directory outside webroot.
     * Supports verified JPEG, PNG, and PDF files only.
     */
    public StoredDocument storePrivateStudentId(InputStream inputStream) throws IOException {
        byte[] raw = readBounded(inputStream, MAX_STUDENT_ID_BYTES);
        if (raw.length == 0) {
            throw new ServiceException(400, "Student ID card document is required.");
        }
        DetectedType detected = detectByMagicBytes(raw);
        if (detected == null || (detected != DetectedType.JPEG && detected != DetectedType.PNG && detected != DetectedType.PDF)) {
            throw new ServiceException(400, "Unsupported Student ID format. Please upload a valid JPG, PNG, or PDF file.");
        }

        // Additional sanity verification for image ID cards
        if (detected == DetectedType.JPEG || detected == DetectedType.PNG) {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(raw));
            if (img == null || img.getWidth() < 50 || img.getHeight() < 50) {
                throw new ServiceException(400, "Uploaded Student ID image is invalid or too small.");
            }
        } else if (detected == DetectedType.PDF) {
            // Reject PDFs containing suspicious embedded JavaScript tokens
            String ascii = new String(raw, java.nio.charset.StandardCharsets.ISO_8859_1);
            if (ascii.contains("/JavaScript") || ascii.contains("/JS") || ascii.contains("/Launch")) {
                throw new ServiceException(400, "Rejected PDF document containing unsupported active content.");
            }
        }

        Path privateDir = AppConfig.getPrivateVerificationsDir();
        Files.createDirectories(privateDir);

        String safeFilename = "sid_" + UUID.randomUUID().toString().replace("-", "") + detected.ext;
        Path target = privateDir.resolve(safeFilename).normalize();
        if (!target.startsWith(privateDir)) {
            throw new ServiceException(400, "Invalid storage path.");
        }

        Files.write(target, raw);
        String sha256 = PasswordUtil.sha256Hex(raw);
        LOG.info("Stored private student ID document {} ({} bytes)", safeFilename, raw.length);
        return new StoredDocument(safeFilename, detected.mimeType, raw.length, sha256);
    }

    /**
     * Validates, re-encodes (stripping EXIF/metadata/polyglot bytes), and stores a public product or profile image.
     * Returns relative path served via /media/...
     */
    public String storePublicImage(InputStream inputStream, String subFolder) throws IOException {
        byte[] raw = readBounded(inputStream, MAX_PRODUCT_IMAGE_BYTES);
        if (raw.length == 0) {
            throw new ServiceException(400, "Image file is empty.");
        }
        DetectedType detected = detectByMagicBytes(raw);
        if (detected == null || (detected != DetectedType.JPEG && detected != DetectedType.PNG)) {
            throw new ServiceException(400, "Only valid JPEG or PNG images are accepted for product and profile photos.");
        }

        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(raw));
        if (decoded == null || decoded.getWidth() < 40 || decoded.getHeight() < 40) {
            throw new ServiceException(400, "Uploaded image appears corrupted or too small.");
        }

        // Re-encode onto a clean RGB canvas (resizing if huge) to eliminate embedded payloads/EXIF
        BufferedImage sanitized = resizeAndSanitize(decoded);

        String cleanSub = "profiles".equals(subFolder) ? "profiles" : "listings";
        Path root = AppConfig.getPublicUploadsDir();
        Path folder = root.resolve(cleanSub).normalize();
        if (!folder.startsWith(root)) {
            throw new ServiceException(400, "Invalid upload directory.");
        }
        Files.createDirectories(folder);

        String safeName = UUID.randomUUID().toString().replace("-", "") + ".jpg";
        Path target = folder.resolve(safeName).normalize();
        if (!target.startsWith(folder)) {
            throw new ServiceException(400, "Invalid target filename.");
        }

        boolean written = ImageIO.write(sanitized, "jpg", target.toFile());
        if (!written) {
            throw new IOException("Failed to re-encode image");
        }
        return "/media/" + cleanSub + "/" + safeName;
    }

    public Path resolvePrivateVerificationFile(String filename) {
        if (filename == null || filename.isBlank() || filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new ServiceException(400, "Invalid document identifier.");
        }
        Path root = AppConfig.getPrivateVerificationsDir();
        Path resolved = root.resolve(filename).normalize();
        if (!resolved.startsWith(root)) {
            throw new ServiceException(403, "Access denied.");
        }
        return resolved;
    }

    public Path resolvePublicUploadFile(String relativePath) {
        if (relativePath == null || relativePath.isBlank() || relativePath.contains("..") || relativePath.contains("\\")) {
            throw new ServiceException(400, "Invalid media path.");
        }
        String trimmed = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;
        Path root = AppConfig.getPublicUploadsDir();
        Path resolved = root.resolve(trimmed).normalize();
        if (!resolved.startsWith(root)) {
            throw new ServiceException(403, "Access denied.");
        }
        return resolved;
    }

    public boolean deletePrivateVerificationFile(String filename) {
        if (filename == null || filename.isBlank()) return false;
        try {
            Path p = resolvePrivateVerificationFile(filename);
            return Files.deleteIfExists(p);
        } catch (Exception e) {
            LOG.warn("Could not delete verification file {}", filename, e);
            return false;
        }
    }

    private BufferedImage resizeAndSanitize(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        int targetW = w;
        int targetH = h;
        if (w > MAX_IMAGE_DIM || h > MAX_IMAGE_DIM) {
            double scale = Math.min((double) MAX_IMAGE_DIM / w, (double) MAX_IMAGE_DIM / h);
            targetW = Math.max(1, (int) Math.round(w * scale));
            targetH = Math.max(1, (int) Math.round(h * scale));
        }
        BufferedImage rgb = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, targetW, targetH);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, targetW, targetH, null);
        g.dispose();
        return rgb;
    }

    private byte[] readBounded(InputStream in, long maxBytes) throws IOException {
        if (in == null) return new byte[0];
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        long total = 0;
        int n;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > maxBytes) {
                throw new ServiceException(413, "Uploaded file exceeds maximum allowed size of " + (maxBytes / (1024 * 1024)) + " MB.");
            }
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }
}
