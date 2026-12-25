package object;

import main.GamePanel;

public class OBJ_Well extends SuperObject{

    public OBJ_Well(GamePanel gp){
        name = "Well";
        setup(gp, "/objects/well.png", 2, 3);
        openTop(gp.tileSize / 2);
        collision = true;
    }
}
