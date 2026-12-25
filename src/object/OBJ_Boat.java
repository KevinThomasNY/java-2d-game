package object;

import main.GamePanel;

public class OBJ_Boat extends SuperObject{

    public OBJ_Boat(GamePanel gp){
        name = "Boat";
        setup(gp, "/objects/boat.png", 2, 2);
    }
}
