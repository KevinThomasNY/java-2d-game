package object;

import main.GamePanel;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_Cave extends SuperObject{

    GamePanel gp;

    public OBJ_Cave(GamePanel gp){
        this.gp = gp;
        name = "Cave";
        try {
            image = ImageIO.read((getClass().getResourceAsStream("/objects/cave.png")));
            // Ensure you assign the result back to 'image' so the scaling applies
            image = uTool.scaleImage(image, gp.tileSize, gp.tileSize);
        } catch (IOException e){
            e.printStackTrace();
        }

        collision = false;
    }
}