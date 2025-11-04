package com.sherif.countryCurrency.util;

import com.sherif.countryCurrency.entity.Country;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ImageGenerator {

    public static void generateImage(int countryCount, List<Country> countries, String outputPath) throws IOException {
        int width = 800;
        int height = 600;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        g.drawString("🌍 Country Summary", 20, 40);

        g.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g.drawString("Total countries: " + countryCount, 20, 80);

        g.drawString("Top 5 by GDP:", 20, 120);
        int y = 150;
        for (Country c : countries) {
            g.drawString(c.getName() + " - " + c.getEstimatedGDP(), 40, y);
            y += 25;
        }

        g.setFont(new Font("SansSerif", Font.ITALIC, 16));
        g.drawString("Last refresh: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()), 20, height - 40);

        g.dispose();

        File file = new File(outputPath);
        file.getParentFile().mkdirs(); // ensure cache directory exists
        ImageIO.write(image, "png", file);

    }
}
