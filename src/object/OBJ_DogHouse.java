package object;

import main.GamePanel;
import main.StoryStage;

public class OBJ_DogHouse extends SuperObject{

    public OBJ_DogHouse(GamePanel gp){
        name = "Dog House";
        setup(gp, "/objects/doghouse.png", 1, 1);
        collision = true;
    }

    @Override
    public String getDescription(StoryStage stage){
        if(stage == StoryStage.ARRIVED){
            return "A small dog house. BISCUIT is\nwritten above the door.";
        }
        return stage.foundDog()
            ? "Biscuit's house. It smells of\nwet dog again."
            : "Biscuit's house. It is empty,\nand his blanket is cold.";
    }
}
