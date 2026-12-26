package object;

import main.GamePanel;
import main.StoryStage;

public class OBJ_Well extends SuperObject{

    public OBJ_Well(GamePanel gp){
        name = "Well";
        setup(gp, "/objects/well.png", 2, 3);
        openTop(gp.tileSize / 2);
        collision = true;
    }

    @Override
    public String getDescription(StoryStage stage){
        if(stage == StoryStage.ARRIVED){
            return "An old wishing well. You can't\nthink of a wish yet.";
        }
        return stage.foundDog()
            ? "Your wish came true.\nThank you, old well."
            : "You close your eyes and wish\nthat Biscuit comes home.";
    }
}
