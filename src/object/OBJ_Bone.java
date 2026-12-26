package object;

import main.GamePanel;

public class OBJ_Bone extends SuperObject{

    public OBJ_Bone(GamePanel gp){
        name = "Bone";
        setup(gp, "/objects/bone.png", 1, 1);
    }
}
