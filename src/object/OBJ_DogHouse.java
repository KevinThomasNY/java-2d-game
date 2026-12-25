package object;

import main.GamePanel;

public class OBJ_DogHouse extends SuperObject{

    public OBJ_DogHouse(GamePanel gp){
        name = "Dog House";
        setup(gp, "/objects/doghouse.png", 1, 1);
        collision = true;
    }
}
