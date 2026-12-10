package com.drivelogix.smoke;

import com.drivelogix.service.AuthService;
import com.drivelogix.store.DataStore;
import com.drivelogix.ui.AppFrame;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Offscreen smoke test: builds the AppFrame, optionally logs in, lays it out
 * without ever displaying, then paints it directly into a BufferedImage.
 * Verifies the whole UI tree renders without throwing.
 */
public final class OffscreenSmoke {
    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "login";
        String out = args.length > 1 ? args[1] : "smoke-" + mode + ".png";

        JFrame[] holder = new JFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            AppFrame f = new AppFrame();
            if ("customer".equals(mode)) {
                AuthService auth = new AuthService(DataStore.getInstance());
                f.enterApp(auth.login("mustafa", "mustafa123"));
            } else if ("seller".equals(mode)) {
                AuthService auth = new AuthService(DataStore.getInstance());
                f.enterApp(auth.login("admin", "admin123"));
            }
            // Force layout without showing.
            f.pack();
            f.setSize(1180, 760);
            f.doLayout();
            f.validate();
            holder[0] = f;
        });
        // Wait for any pending Swing tasks.
        SwingUtilities.invokeAndWait(() -> {});

        JFrame f = holder[0];
        BufferedImage img = new BufferedImage(f.getWidth(), f.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            SwingUtilities.invokeAndWait(() -> f.getContentPane().paint(g));
        } finally {
            g.dispose();
        }
        ImageIO.write(img, "png", new File(out));
        System.out.println("WROTE " + out + " (" + img.getWidth() + "x" + img.getHeight() + ")");
        System.exit(0);
    }
}
