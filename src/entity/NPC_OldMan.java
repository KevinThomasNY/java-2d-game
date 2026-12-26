package entity;

import main.GamePanel;
import main.UtilityTool;
import main.Direction;
import main.StoryStage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;

public class NPC_OldMan extends Entity{

    private static final String[] ASKS_FOR_HELP = {
        "Hello, lad! Did that little boat\nbring you all this way?",
        "Please help me. My dog Biscuit\nran into the cave, and he has\nnot come back.",
        "Treasure hunters went in there\nlong ago. They still walk around,\nbut they are not alive.",
        "I was a great wizard once. Now\nI can't even outrun a snail.",
        "Take my sword, lad. It's by my\nhut, down the path to the west."
    };
    private static final String[] WHERE_THE_SWORD_IS = {
        "My sword is by the hut, lad.\nWest, then south past the trees."
    };
    private static final String[] FOUND_THE_SWORD = {
        "You found my sword! It suits you\nbetter than me.",
        "Now please, find Biscuit. The cave\nis north of my hut, by the shore."
    };
    private static final String[] PLEASE_HURRY = {
        "Still here, lad? Biscuit hates\nthe dark. Please hurry."
    };

    private boolean sawSword = false;

    public NPC_OldMan(GamePanel gp){
        super(gp);

        direction = Direction.DOWN;
        speed = 1;
        getImage();
    }

    public void getImage(){
        up1 = setup("/npc/oldman_up_1");
        up2 = setup("/npc/oldman_up_2");
        down1 = setup("/npc/oldman_down_1");
        down2 = setup("/npc/oldman_down_2");
        left1 = setup("/npc/oldman_left_1");
        left2 = setup("/npc/oldman_left_2");
        right1 = setup("/npc/oldman_right_1");
        right2 = setup("/npc/oldman_right_2");
    }
    public void setAction(){
        actionLockCounter++;
        if(actionLockCounter == 120){
            Random random = new Random();
            int i = random.nextInt(100)+1;
            if(i <= 25){
                direction = Direction.UP;;
            }
            if(i > 25 && i <= 50){
                direction = Direction.DOWN;
            }
            if(i > 50 && i <= 75){
                direction = Direction.LEFT;
            }
            if(i > 75 && i <= 100){
                direction = Direction.RIGHT;
            }
            actionLockCounter = 0;
        }

    }
    // Waits at the crossroads, and walks around after the first talk
    public void update(){
        if(gp.storyStage != StoryStage.ARRIVED){
            super.update();
        }
    }

    public void speak(){
        super.speak();

        switch(gp.storyStage){
            case ARRIVED -> {
                gp.ui.showDialogue(ASKS_FOR_HELP);
                gp.storyStage = StoryStage.NEEDS_SWORD;
                gp.aSetter.setSword();
            }
            case NEEDS_SWORD -> gp.ui.showDialogue(WHERE_THE_SWORD_IS);
            case HAS_SWORD -> {
                gp.ui.showDialogue(sawSword ? PLEASE_HURRY : FOUND_THE_SWORD);
                sawSword = true;
            }
        }
    }

}
