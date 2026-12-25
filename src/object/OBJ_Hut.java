package object;

import main.GamePanel;

public class OBJ_Hut extends SuperObject{

    public OBJ_Hut(GamePanel gp){
        name = "Hut";
        setup(gp, "/objects/hut.png", 3, 3);
        openTop(gp.tileSize / 2);
        collision = true;
    }
}
