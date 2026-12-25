package main;

import java.awt.*;
import java.awt.image.BufferedImage;

public class UtilityTool {
    private static final int WATER_ALPHA = 165; // 0 = invisible, 255 = solid

    public BufferedImage scaleImage(BufferedImage original, int width, int height){

        BufferedImage scaledImage = new BufferedImage(width, height, original.getType());
        Graphics2D g2 = scaledImage.createGraphics();
        g2.drawImage(original, 0, 0, width, height, null);
        g2.dispose();

        return scaledImage;
    }

    /**
     * Copies only the blue water pixels of a tile and makes them see-through.
     */
    public BufferedImage createWaterOverlay(BufferedImage tileImage){
        BufferedImage overlay = new BufferedImage(tileImage.getWidth(), tileImage.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int x = 0; x < tileImage.getWidth(); x++){
            for(int y = 0; y < tileImage.getHeight(); y++){
                Color color = new Color(tileImage.getRGB(x, y));
                boolean isWater = color.getBlue() > color.getGreen() && color.getBlue() > color.getRed();
                if(isWater){
                    overlay.setRGB(x, y, new Color(color.getRed(), color.getGreen(), color.getBlue(), WATER_ALPHA).getRGB());
                }
            }
        }
        return overlay;
    }
}
