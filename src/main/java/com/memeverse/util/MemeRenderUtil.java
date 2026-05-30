package com.memeverse.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MemeRenderUtil {
    private MemeRenderUtil() {}

    public static void renderMeme(Path templateFile, Path outputFile, String topText, String bottomText)
            throws IOException {
        BufferedImage base = ImageIO.read(templateFile.toFile());
        if (base == null) {
            throw new IOException("Could not read template image");
        }

        BufferedImage canvas = new BufferedImage(base.getWidth(), base.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.drawImage(base, 0, 0, null);

        drawMemeText(g, canvas.getWidth(), canvas.getHeight(), topText, true);
        drawMemeText(g, canvas.getWidth(), canvas.getHeight(), bottomText, false);

        g.dispose();
        Files.createDirectories(outputFile.getParent());
        ImageIO.write(canvas, "png", outputFile.toFile());
    }

    private static void drawMemeText(Graphics2D g, int width, int height, String text, boolean top) {
        if (text == null || text.isBlank()) return;

        int fontSize = Math.max(24, width / 14);
        Font font = new Font("Arial Black", Font.BOLD, fontSize);
        g.setFont(font);

        String upper = text.trim().toUpperCase();
        FontMetrics fm = g.getFontMetrics();
        int padding = 20;
        int maxWidth = width - (padding * 2);

        java.util.List<String> lines = wrapLines(upper, fm, maxWidth);
        int lineHeight = fm.getHeight() + 6;
        int blockHeight = lines.size() * lineHeight;
        int y = top ? padding + fm.getAscent() : height - padding - blockHeight + fm.getAscent();

        for (String line : lines) {
            int x = (width - fm.stringWidth(line)) / 2;
            g.setFont(font);
            g.setColor(Color.BLACK);
            for (int dx = -2; dx <= 2; dx++) {
                for (int dy = -2; dy <= 2; dy++) {
                    g.drawString(line, x + dx, y + dy);
                }
            }
            g.setColor(Color.WHITE);
            g.drawString(line, x, y);
            y += lineHeight;
        }
    }

    private static java.util.List<String> wrapLines(String text, FontMetrics fm, int maxWidth) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            String test = line.isEmpty() ? word : line + " " + word;
            if (fm.stringWidth(test) > maxWidth && !line.isEmpty()) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }
}
