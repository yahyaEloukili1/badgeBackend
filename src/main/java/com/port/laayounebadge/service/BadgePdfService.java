package com.port.laayounebadge.service;

import com.lowagie.text.Document;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.*;
import com.port.laayounebadge.entity.Badge;
import com.port.laayounebadge.entity.Personnel;
import com.port.laayounebadge.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Paths;
import javax.imageio.ImageIO;

@Service
@RequiredArgsConstructor
public class BadgePdfService {

    private final QrCodeService qrCodeService;

    // Badge size in points (1 inch = 72 points)
    // CR80 card ratio: 85.6mm x 54mm -> portrait badge: 240 x 340
    private static final int BADGE_W_PT = 240;
    private static final int BADGE_H_PT = 340;

    // High-res rendering scale (4x for sharpness)
    private static final int SCALE = 4;
    private static final int W = BADGE_W_PT * SCALE;  // 960px
    private static final int H = BADGE_H_PT * SCALE;  // 1360px

    // Colors
    private static final Color NAVY      = new Color(13, 37, 82);
    private static final Color NAVY2     = new Color(20, 52, 110);
    private static final Color TEAL      = new Color(0, 160, 145);
    private static final Color TEAL2     = new Color(0, 196, 180);
    private static final Color WHITE     = Color.WHITE;
    private static final Color GRAY_BG   = new Color(245, 247, 250);
    private static final Color GRAY_LINE = new Color(210, 220, 235);
    private static final Color TEXT_DARK = new Color(13, 37, 82);
    private static final Color TEXT_GRAY = new Color(100, 120, 150);

    public byte[] generateBadgePdf(Badge badge) {
        Personnel p = badge.getPersonnel();
        try {
            // 1. Render badge as high-res BufferedImage
            BufferedImage img = renderBadge(p, badge);

            // 2. Convert BufferedImage to PNG bytes
            ByteArrayOutputStream imgOut = new ByteArrayOutputStream();
            ImageIO.write(img, "PNG", imgOut);
            byte[] imgBytes = imgOut.toByteArray();

            // 3. Embed into PDF at badge size
            ByteArrayOutputStream pdfOut = new ByteArrayOutputStream();
            Document doc = new Document(new Rectangle(BADGE_W_PT, BADGE_H_PT), 0, 0, 0, 0);
            PdfWriter writer = PdfWriter.getInstance(doc, pdfOut);
            doc.open();
            Image pdfImg = Image.getInstance(imgBytes);
            pdfImg.scaleAbsolute(BADGE_W_PT, BADGE_H_PT);
            pdfImg.setAbsolutePosition(0, 0);
            writer.getDirectContent().addImage(pdfImg);
            doc.close();

            return pdfOut.toByteArray();
        } catch (Exception e) {
            throw new BadRequestException("Erreur génération badge: " + e.getMessage());
        }
    }

    private BufferedImage renderBadge(Personnel p, Badge badge) throws Exception {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,        RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,   RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,           RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,       RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        // ── BACKGROUND ───────────────────────────────────────────
        g.setColor(WHITE);
        g.fillRect(0, 0, W, H);

        // ── TOP NAVY HEADER ───────────────────────────────────────
        int headerH = s(105);
        g.setColor(NAVY);
        g.fillRect(0, 0, W, headerH);

        // Wave curve at bottom of header
        drawWaveCurve(g, headerH, NAVY, true);

        // ── ANCHOR ICON ───────────────────────────────────────────
        drawAnchor(g, s(42), s(58), s(36));

        // ── TITLE ─────────────────────────────────────────────────
        g.setColor(WHITE);
        g.setFont(new Font("Arial", Font.BOLD, s(14)));
        g.drawString("PORT DE", s(78), s(38));
        g.drawString("LA\u00C2YOUNE", s(78), s(55));

        // Teal subtitle
        g.setColor(TEAL2);
        g.setFont(new Font("Arial", Font.BOLD, s(8)));
        g.drawString("Badge d'acc\u00e8s", s(78), s(68));

        // Teal underline
        g.setColor(TEAL);
        g.setStroke(new BasicStroke(s(2)));
        g.drawLine(s(78), s(72), s(210), s(72));

        // ── BOTTOM NAVY BLOCK ─────────────────────────────────────
        int bottomH = s(115);
        int bottomY = H - bottomH;
        g.setColor(NAVY);
        g.fillRect(0, bottomY, W, bottomH);

        // Wave curve at top of bottom block
        drawWaveCurve(g, bottomY, NAVY, false);

        // Faded anchor watermark bottom left
        drawFadedAnchor(g, s(32), bottomY + s(55));

        // ── PHOTO ─────────────────────────────────────────────────
        int photoX = s(10);
        int photoY = s(118);
        int photoSz = s(82);

        // White background for photo area
        g.setColor(WHITE);
        g.fillRect(photoX - s(2), photoY - s(2), photoSz + s(4), photoSz + s(4));

        // Load and draw photo
        BufferedImage photoImg = loadSquarePhoto(p.getPhotoPath(), photoSz);
        if (photoImg != null) {
            g.drawImage(photoImg, photoX, photoY, photoSz, photoSz, null);
        } else {
            // Placeholder
            g.setColor(GRAY_BG);
            g.fillRect(photoX, photoY, photoSz, photoSz);
            g.setColor(TEXT_GRAY);
            g.setFont(new Font("Arial", Font.BOLD, s(7)));
            g.drawString("PHOTO", photoX + photoSz/2 - s(12), photoY + photoSz/2);
        }

        // Teal border OVER photo
        g.setColor(TEAL);
        g.setStroke(new BasicStroke(s(2f)));
        g.drawRect(photoX, photoY, photoSz, photoSz);

        // ── INFO ROWS ─────────────────────────────────────────────
        // infoX must be after photo (photoX + photoSz + margin for circle)
        int infoX = s(120);  // well to the right of photo (photo ends at ~10+82=92 scaled)
        int infoStartY = s(132);
        int rowH = s(27);

        drawInfoRow(g, infoX, infoStartY,            "Nom complet :", p.getNomComplet());
        drawInfoRow(g, infoX, infoStartY + rowH,     "CIN :",         p.getCin());
        drawInfoRow(g, infoX, infoStartY + rowH * 2, "Fonction :",    p.getFonction());
        drawInfoRow(g, infoX, infoStartY + rowH * 3, "N\u00b0 d'ordre :", p.getNumOrdre());

        // Separator line
        g.setColor(GRAY_LINE);
        g.setStroke(new BasicStroke(s(0.7f)));
        g.drawLine(s(10), s(220), W - s(10), s(220));

        // ── QR CODE ───────────────────────────────────────────────
        int qrSz = s(78);
        int qrX = (W - qrSz) / 2;
        int qrY = bottomY + s(14);

        // White bg for QR
        g.setColor(WHITE);
        g.fillRoundRect(qrX - s(4), qrY - s(4), qrSz + s(8), qrSz + s(8), s(6), s(6));

        // Teal border
        g.setColor(TEAL);
        g.setStroke(new BasicStroke(s(2f)));
        g.drawRoundRect(qrX - s(4), qrY - s(4), qrSz + s(8), qrSz + s(8), s(6), s(6));

        // QR image
        byte[] qrBytes = qrCodeService.generateQrCodeBytes(badge.getQrToken(), 400, 400);
        BufferedImage qrImg = ImageIO.read(new java.io.ByteArrayInputStream(qrBytes));
        g.drawImage(qrImg, qrX, qrY, qrSz, qrSz, null);

        // ── FOOTER TEXT ───────────────────────────────────────────
        String footer1 = "Acc\u00e8s autoris\u00e9 \u2013 Badge strictement personnel";
        String footer2 = "\u00c0 pr\u00e9senter \u00e0 tout contr\u00f4le";

        g.setColor(WHITE);
        g.setFont(new Font("Arial", Font.BOLD, s(6)));
        FontMetrics fm1 = g.getFontMetrics();
        g.drawString(footer1, (W - fm1.stringWidth(footer1)) / 2, H - s(14));

        g.setColor(TEAL2);
        g.setFont(new Font("Arial", Font.PLAIN, s(5)));
        FontMetrics fm2 = g.getFontMetrics();
        g.drawString(footer2, (W - fm2.stringWidth(footer2)) / 2, H - s(7));

        g.dispose();
        return img;
    }

    private void drawInfoRow(Graphics2D g, int x, int y, String label, String value) {
        // Teal filled circle - positioned to LEFT of text
        int circleSize = s(10);
        int circleX = x - s(16);
        int circleY = y - s(7);
        g.setColor(TEAL);
        g.fillOval(circleX, circleY, circleSize, circleSize);

        // Label (small gray)
        g.setColor(TEXT_GRAY);
        g.setFont(new Font("Arial", Font.PLAIN, s(6)));
        g.drawString(label, x, y);

        // Value (bold dark)
        g.setColor(TEXT_DARK);
        g.setFont(new Font("Arial", Font.BOLD, s(9)));
        g.drawString(value != null ? value : "", x, y + s(11));

        // Dashed separator line
        g.setColor(GRAY_LINE);
        float[] dash = {s(3f), s(2f)};
        g.setStroke(new BasicStroke(s(0.5f), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, dash, 0f));
        g.drawLine(x - s(18), y + s(15), W - s(8), y + s(15));
    }

    private void drawWaveCurve(Graphics2D g, int y, Color color, boolean top) {
        g.setColor(color);
        java.awt.geom.GeneralPath path = new java.awt.geom.GeneralPath();
        if (top) {
            path.moveTo(0, y);
            path.curveTo(W * 0.25, y - s(12), W * 0.75, y + s(12), W, y - s(4));
            path.lineTo(W, y);
            path.lineTo(0, y);
        } else {
            path.moveTo(0, y);
            path.curveTo(W * 0.25, y + s(12), W * 0.75, y - s(12), W, y + s(4));
            path.lineTo(W, y);
            path.lineTo(0, y);
        }
        path.closePath();
        g.fill(path);
    }

    private void drawAnchor(Graphics2D g, int cx, int cy, int sz) {
        g.setColor(WHITE);
        g.setStroke(new BasicStroke(s(2.5f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int r = sz / 5;
        // Ring
        g.drawOval(cx - r, cy - sz/2, r*2, r*2);
        // Shaft
        g.drawLine(cx, cy - sz/2 + r*2, cx, cy + sz/2 - r);
        // Crossbar
        g.drawLine(cx - sz/3, cy - sz/6, cx + sz/3, cy - sz/6);
        // Flukes
        g.drawArc(cx - sz/3, cy + sz/6 - sz/5, sz/3, sz/4, 180, -90);
        g.drawArc(cx, cy + sz/6 - sz/5, sz/3, sz/4, 0, 90);
        // Tips
        g.drawLine(cx - sz/3, cy + sz/6, cx - sz/3 + sz/8, cy + sz/6 - sz/10);
        g.drawLine(cx + sz/3, cy + sz/6, cx + sz/3 - sz/8, cy + sz/6 - sz/10);
        // Teal wave
        g.setColor(TEAL);
        g.setStroke(new BasicStroke(s(2f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        java.awt.geom.GeneralPath wave = new java.awt.geom.GeneralPath();
        wave.moveTo(cx - sz/2, cy + sz/2);
        wave.curveTo(cx - sz/4, cy + sz/2 - s(6), cx, cy + sz/2 + s(6), cx + sz/4, cy + sz/2 - s(4));
        wave.curveTo(cx + sz/3, cy + sz/2 - s(8), cx + sz/2 - s(4), cy + sz/2 + s(2), cx + sz/2, cy + sz/2);
        g.draw(wave);
    }

    private void drawFadedAnchor(Graphics2D g, int cx, int cy) {
        g.setColor(new Color(255, 255, 255, 25));
        g.setStroke(new BasicStroke(s(3f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int sz = s(40);
        int r = sz / 5;
        g.drawOval(cx - r, cy - sz/2, r*2, r*2);
        g.drawLine(cx, cy - sz/2 + r*2, cx, cy + sz/2 - r);
        g.drawLine(cx - sz/3, cy - sz/6, cx + sz/3, cy - sz/6);
        g.drawArc(cx - sz/3, cy + sz/6 - sz/5, sz/3, sz/4, 180, -90);
        g.drawArc(cx, cy + sz/6 - sz/5, sz/3, sz/4, 0, 90);
    }

    private BufferedImage loadSquarePhoto(String photoPath, int size) {
        if (photoPath == null) return null;
        try {
            java.io.File f = resolvePhotoFile(photoPath);
            if (f == null || !f.exists()) return null;
            BufferedImage orig = ImageIO.read(f);
            if (orig == null) return null;
            int w = orig.getWidth(), h = orig.getHeight();
            int sz = Math.min(w, h);
            int x0 = (w - sz) / 2, y0 = (h - sz) / 2;
            BufferedImage cropped = orig.getSubimage(x0, y0, sz, sz);
            BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = result.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING,     RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,  RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(cropped, 0, 0, size, size, null);
            g2.dispose();
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    private java.io.File resolvePhotoFile(String photoPath) {
        if (photoPath == null) return null;
        String norm = photoPath.replace("\\", java.io.File.separator).replace("/", java.io.File.separator);
        java.io.File f1 = new java.io.File(norm);
        if (f1.exists()) return f1;
        java.io.File f2 = new java.io.File(System.getProperty("user.dir"), norm);
        if (f2.exists()) return f2;
        String filename = Paths.get(norm).getFileName().toString();
        java.io.File f3 = new java.io.File(System.getProperty("user.dir"),
                "uploads" + java.io.File.separator + "photos" + java.io.File.separator + filename);
        if (f3.exists()) return f3;
        return null;
    }

    /** Scale a value by SCALE factor */
    private int s(int v) { return v * SCALE; }
    private int s(float v) { return Math.round(v * SCALE); }
}
