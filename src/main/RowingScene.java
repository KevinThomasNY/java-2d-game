package main;

import object.OBJ_RowingBoat;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * The boat trip home: the sea moves past the boat.
 */
public class RowingScene {
    private static final int WATER = 12;
    private static final int WATER_WITH_WAVES = 13;
    private static final int WAVE_EVERY = 13; // one tile with waves in this many
    private static final int FRAMES_PER_STROKE = 30;

    private final GamePanel gp;
    private final BufferedImage[] boatImages;
    private int distance = 0;

    public RowingScene(GamePanel gp){
        this.gp = gp;
        boatImages = new BufferedImage[]{
            new OBJ_RowingBoat(gp, 1).image,
            new OBJ_RowingBoat(gp, 2).image
        };
    }

    public void update(){
        distance++;
    }

    public void draw(Graphics2D g2){
        for(int col = 0; col < gp.maxScreenCol; col++){
            for(int row = -1; row < gp.maxScreenRow; row++){
                int seaRow = distance / gp.tileSize - row;
                boolean hasWaves = Math.floorMod(col * 7 - seaRow * 5, WAVE_EVERY) == 0;
                BufferedImage water = gp.tileM.tile[hasWaves ? WATER_WITH_WAVES : WATER].image;
                g2.drawImage(water, col * gp.tileSize, row * gp.tileSize + distance % gp.tileSize, null);
            }
        }

        BufferedImage boat = boatImages[distance / FRAMES_PER_STROKE % boatImages.length];
        g2.drawImage(boat, (gp.screenWidth - boat.getWidth()) / 2, gp.screenHeight / 2, null);
    }
}
