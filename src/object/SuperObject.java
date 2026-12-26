package object;

import main.GamePanel;
import main.StoryStage;
import main.UtilityTool;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class SuperObject {
    public BufferedImage image;
    public String name;
    public boolean collision = false;
    public int worldX, worldY;
    public Rectangle solidArea = new Rectangle(0,0,48,48);
    public int solidAreaDefaultX = 0;
    public int solidAreaDefaultY = 0;
    UtilityTool uTool = new UtilityTool();

    /**
     * Loads the image and sizes the object to cover the given number of tiles.
     */
    void setup(GamePanel gp, String imagePath, int cols, int rows){
        int width = gp.tileSize * cols;
        int height = gp.tileSize * rows;
        try {
            image = ImageIO.read(getClass().getResourceAsStream(imagePath));
            image = uTool.scaleImage(image, width, height);
        } catch (IOException e){
            e.printStackTrace();
        }
        solidArea = new Rectangle(0, 0, width, height);
    }

    /**
     * Makes the top of a tall object not solid, so the player can walk behind it.
     */
    void openTop(int height){
        solidArea.y = height;
        solidArea.height -= height;
        solidAreaDefaultY = height;
    }

    /**
     * What the player reads when he looks at the object, or null when there is nothing to say.
     */
    public String getDescription(StoryStage stage){
        return null;
    }

    public boolean isInFrontOfPlayer(GamePanel gp){
        int playerBottom = gp.player.worldY + gp.tileSize;
        return solidAreaDefaultY > 0 && playerBottom <= worldY + solidAreaDefaultY;
    }

    public void draw(Graphics2D g2, GamePanel gp){
        int screenX = worldX - gp.player.worldX + gp.player.screenX;
        int screenY = worldY - gp.player.worldY + gp.player.screenY;
        if (worldX + image.getWidth() > gp.player.worldX - gp.player.screenX && worldX - gp.tileSize < gp.player.worldX + gp.player.screenX && worldY + image.getHeight() > gp.player.worldY - gp.player.screenY && worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {
            g2.drawImage(image, screenX, screenY, null);
        }
    }
}
