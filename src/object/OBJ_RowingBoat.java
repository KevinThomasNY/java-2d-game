package object;

import main.GamePanel;

public class OBJ_RowingBoat extends SuperObject{

    public OBJ_RowingBoat(GamePanel gp, int stroke){
        name = "Rowing boat";
        setup(gp, "/objects/rowing_" + stroke + ".png", 3, 2);
    }
}
