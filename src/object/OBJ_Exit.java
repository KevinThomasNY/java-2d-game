package object;

import main.GamePanel;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_Exit extends SuperObject {

    GamePanel gp;

    public OBJ_Exit(GamePanel gp) {
        this.gp = gp;
        name = "Exit";
        try {
            // You can use a door image or create an exit-specific image
            image = ImageIO.read(getClass().getResourceAsStream("/objects/door.png"));
            image = uTool.scaleImage(image, gp.tileSize, gp.tileSize);
        } catch (IOException e) {
            e.printStackTrace();
        }
        collision = false;
    }
}
