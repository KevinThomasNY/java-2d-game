package object;

import main.GamePanel;

public class OBJ_Sword extends SuperObject{

    public OBJ_Sword(GamePanel gp){
        name = "Sword";
        setup(gp, "/objects/sword.png", 1, 1);
    }
}
