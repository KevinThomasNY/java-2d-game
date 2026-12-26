package object;

import main.GamePanel;

public class OBJ_Heart extends SuperObject{

    public OBJ_Heart(GamePanel gp, String state){
        name = "Heart";
        setup(gp, "/objects/heart_" + state + ".png", 1, 1);
    }
}
