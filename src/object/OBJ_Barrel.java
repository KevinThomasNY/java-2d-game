package object;

import main.GamePanel;

public class OBJ_Barrel extends SuperObject{

    public OBJ_Barrel(GamePanel gp){
        name = "Barrel";
        setup(gp, "/objects/barrel.png", 1, 1);
        collision = true;
    }
}
