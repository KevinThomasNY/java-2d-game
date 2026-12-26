package object;

import main.GamePanel;

import java.awt.*;
import java.awt.image.BufferedImage;

public class OBJ_Chest extends SuperObject{
    private final BufferedImage closed, withBone, empty;

    public OBJ_Chest(GamePanel gp){
        name = "Chest";
        withBone = load(gp, "/objects/chest_bone.png");
        empty = load(gp, "/objects/chest_open.png");
        closed = load(gp, "/objects/chest.png");
        collision = true;
    }

    private BufferedImage load(GamePanel gp, String imagePath){
        setup(gp, imagePath, 1, 1);
        return image;
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp){
        image = switch(gp.storyStage){
            case BONE_FOUND -> withBone;
            case DOG_FOUND -> empty;
            default -> closed;
        };
        super.draw(g2, gp);
    }
}
