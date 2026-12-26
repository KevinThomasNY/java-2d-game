package object;

import main.GamePanel;
import main.StoryStage;

public class OBJ_FishRack extends SuperObject{

    public OBJ_FishRack(GamePanel gp){
        name = "Fish Rack";
        setup(gp, "/objects/fishrack.png", 2, 1);
        collision = true;
    }

    @Override
    public String getDescription(StoryStage stage){
        return stage.foundDog()
            ? "Now two fish are missing.\nWelcome home, Biscuit."
            : "Fish, drying in the sun. One is\nmissing. There are paw prints.";
    }
}
