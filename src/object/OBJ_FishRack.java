package object;

import main.GamePanel;

public class OBJ_FishRack extends SuperObject{

    public OBJ_FishRack(GamePanel gp){
        name = "Fish Rack";
        setup(gp, "/objects/fishrack.png", 2, 1);
        collision = true;
    }
}
