package object;

import main.GamePanel;
import main.StoryStage;

public class OBJ_Barrel extends SuperObject{

    public OBJ_Barrel(GamePanel gp){
        name = "Barrel";
        setup(gp, "/objects/barrel.png", 1, 1);
        collision = true;
    }

    @Override
    public String getDescription(StoryStage stage){
        return "Rain water. A blue haired lad\nlooks back at you.";
    }
}
