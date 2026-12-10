package com.drivelogix.smoke;

import com.drivelogix.store.DataStore;
import com.drivelogix.service.AuthService;
import com.drivelogix.ui.AppFrame;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/** Launches app, logs in as bob, captures the main screen. */
public final class SmokeMain {
    public static void main(String[] args) throws Exception {
        String role = args.length > 0 ? args[0] : "customer";
        String username = role.equalsIgnoreCase("seller") ? "acme" : "bob";
        String password = role.equalsIgnoreCase("seller") ? "acme123" : "bob123";
        String out = args.length > 1 ? args[1] : "smoke-main-" + role + ".png";

        AppFrame[] frameHolder = new AppFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            AppFrame f = new AppFrame();
            frameHolder[0] = f;
            AuthService auth = new AuthService(DataStore.getInstance());
            f.enterApp(auth.login(username, password));
            f.setVisible(true);
        });
        Thread.sleep(1000);
        Robot robot = new Robot();
        Rectangle r = frameHolder[0].getBounds();
        BufferedImage img = robot.createScreenCapture(r);
        ImageIO.write(img, "png", new File(out));
        System.out.println("WROTE " + out);
        System.exit(0);
    }
}
