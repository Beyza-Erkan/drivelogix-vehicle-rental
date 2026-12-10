package com.drivelogix.smoke;

import com.drivelogix.ui.AppFrame;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/** Launches the app, captures one screenshot, exits. For dev verification only. */
public final class SmokeShot {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AppFrame f = new AppFrame();
            f.setVisible(true);
        });
        Thread.sleep(800);
        Robot robot = new Robot();
        // Try to capture the active window via screen bounds of the first window
        java.awt.Window[] windows = java.awt.Window.getWindows();
        java.awt.Window target = null;
        for (java.awt.Window w : windows) {
            if (w instanceof AppFrame && w.isVisible()) {
                target = w;
                break;
            }
        }
        if (target == null) {
            System.err.println("No AppFrame visible");
            System.exit(2);
        }
        Rectangle r = target.getBounds();
        BufferedImage img = robot.createScreenCapture(r);
        File out = new File("smoke-login.png");
        ImageIO.write(img, "png", out);
        System.out.println("WROTE " + out.getAbsolutePath());
        System.exit(0);
    }
}
