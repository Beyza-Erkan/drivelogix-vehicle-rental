package com.drivelogix.ui.components;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

/**
 * Loads vehicle images by key or file path.
 *
 * <p>Lookup order:
 * <ol>
 *   <li>Absolute/relative file path stored in {@code imageKey}</li>
 *   <li>Classpath resource: {@code /img/<key>} or {@code /img/<key>.(jpg|jpeg|png|gif)}</li>
 *   <li>Development folder: {@code src/img/<key>} or {@code src/img/<key>.(jpg|jpeg|png|gif)}</li>
 *   <li>Generated placeholder fallback</li>
 * </ol>
 */
public final class ImageLoader {

    private static final String[] EXTENSIONS = {"", ".jpg", ".jpeg", ".png", ".gif"};
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private ImageLoader() {}

    public static BufferedImage load(String key, int width, int height) {
        String safeKey = (key == null || key.isBlank()) ? "vehicle" : key.trim();
        String cacheKey = safeKey + "@" + width + "x" + height;
        BufferedImage cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        BufferedImage raw = tryRead(safeKey);
        BufferedImage img = raw == null ? placeholder(safeKey, width, height) : scale(raw, width, height);
        CACHE.put(cacheKey, img);
        return img;
    }

    private static BufferedImage tryRead(String key) {
        try {
            BufferedImage fromPath = readFileIfPresent(new File(key));
            if (fromPath != null) return fromPath;

            for (String candidate : candidates(key)) {
                URL url = ImageLoader.class.getResource("/img/" + candidate);
                if (url != null) {
                    BufferedImage img = ImageIO.read(url);
                    if (img != null) return img;
                }
            }

            for (String candidate : candidates(key)) {
                BufferedImage img = readFileIfPresent(new File("src/img", candidate));
                if (img != null) return img;
            }
        } catch (IOException ignored) {
            // fall through to placeholder
        }
        return null;
    }

    private static String[] candidates(String key) {
        String[] out = new String[EXTENSIONS.length];
        boolean hasKnownExtension = key.toLowerCase().matches(".*\\.(jpg|jpeg|png|gif)$");
        for (int i = 0; i < EXTENSIONS.length; i++) {
            out[i] = hasKnownExtension ? key : key + EXTENSIONS[i];
        }
        return out;
    }

    private static BufferedImage readFileIfPresent(File file) throws IOException {
        if (file.isFile() && file.canRead()) {
            return ImageIO.read(file);
        }
        return null;
    }

    private static BufferedImage scale(BufferedImage src, int width, int height) {
        BufferedImage out = newImage(width, height);
        Graphics2D g = out.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            double scale = Math.min(
                    width / (double) src.getWidth(),
                    height / (double) src.getHeight());
            int drawW = Math.max(1, (int) Math.round(src.getWidth() * scale));
            int drawH = Math.max(1, (int) Math.round(src.getHeight() * scale));
            int x = (width - drawW) / 2;
            int y = (height - drawH) / 2;
            g.drawImage(src, x, y, drawW, drawH, null);
        } finally {
            g.dispose();
        }
        return out;
    }

    private static BufferedImage placeholder(String key, int width, int height) {
        BufferedImage out = newImage(width, height);
        Graphics2D g = out.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = colorFor(key);
            g.setColor(base.darker());
            g.fillRect(0, 0, width, height);
            g.setColor(base);
            int bodyW = (int) (width * 0.75);
            int bodyH = (int) (height * 0.35);
            int bodyX = (width - bodyW) / 2;
            int bodyY = height / 2 - bodyH / 4;
            g.fillRoundRect(bodyX, bodyY, bodyW, bodyH, 24, 24);
            int roofW = (int) (bodyW * 0.55);
            int roofH = (int) (bodyH * 0.7);
            g.fillRoundRect(bodyX + (bodyW - roofW) / 2,
                    bodyY - roofH + 6, roofW, roofH, 20, 20);
            g.setColor(new Color(20, 20, 20));
            int wheelR = bodyH / 2;
            g.fillOval(bodyX + bodyW / 6 - wheelR / 2,
                    bodyY + bodyH - wheelR / 2, wheelR, wheelR);
            g.fillOval(bodyX + bodyW - bodyW / 6 - wheelR / 2,
                    bodyY + bodyH - wheelR / 2, wheelR, wheelR);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.75f));
            g.setColor(Color.WHITE);
            g.setFont(Theme.FONT_SMALL);
            g.drawString(key, 8, height - 10);
        } finally {
            g.dispose();
        }
        return out;
    }

    private static BufferedImage newImage(int w, int h) {
        if (GraphicsEnvironment.isHeadless()) {
            return new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
        }
        return new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
    }

    private static Color colorFor(String key) {
        int h = Math.abs(key.hashCode());
        float hue = (h % 360) / 360.0f;
        return Color.getHSBColor(hue, 0.45f, 0.85f);
    }

    public static Dimension defaultSize() {
        return new Dimension(Theme.CARD_WIDTH - 2 * Theme.PAD, 140);
    }

    static void drawCentered(Graphics g, BufferedImage img, int x, int y, int w, int h) {
        if (g instanceof Graphics2D g2) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        }
        g.drawImage(img, x, y, w, h, null);
    }
}
