package com.drivelogix.smoke;

import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

/** Sanity-check that an image has non-trivial color variation (i.e., not all one color). */
public final class CheckImage {
    public static void main(String[] args) throws Exception {
        for (String path : args) {
            BufferedImage img = ImageIO.read(new File(path));
            int distinct = 0;
            java.util.HashSet<Integer> set = new java.util.HashSet<>();
            int step = Math.max(1, (img.getWidth() * img.getHeight()) / 5000);
            int counted = 0;
            for (int y = 0; y < img.getHeight(); y += 4) {
                for (int x = 0; x < img.getWidth(); x += 4) {
                    counted++;
                    if (counted % step != 0) continue;
                    set.add(img.getRGB(x, y));
                    if (set.size() > 200) break;
                }
                if (set.size() > 200) break;
            }
            distinct = set.size();
            System.out.printf("%s: %dx%d, sampledDistinctColors=%d%n",
                    path, img.getWidth(), img.getHeight(), distinct);
        }
    }
}
