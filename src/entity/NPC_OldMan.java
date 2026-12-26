package entity;

import main.AssetSetter;
import main.GamePanel;
import main.UtilityTool;
import main.Direction;
import main.StoryStage;

import javax.imageio.ImageIO;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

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
    private static final String[] BISCUIT_IS_BACK = {
        "Biscuit! Oh, you silly old dog.\nI thought I had lost you.",
        "Thank you, lad. Keep the sword.\nIt has found its hero.",
        "And the treasure? You just\ncarried mine home."
    };
    private static final String[] PEACE_AND_QUIET = {
        "Biscuit sleeps by the hut again.\nSo do I, thanks to you."
    };

    // At home he strolls in front of his hut and stops at both ends
    private static final int REST_FRAMES = 90;
    private static final int STROLL_TILES = 2;
    private static final Rectangle SMALL_BODY = new Rectangle(8, 16, 32, 28); // fits between the hut and the trees

    private boolean sawSword = false;
    private Direction strollDirection = Direction.RIGHT;

    public NPC_OldMan(GamePanel gp){
        super(gp);

        direction = Direction.DOWN;
        speed = 1;
        getImage();
        if(gp.storyStage == StoryStage.HOME){
            solidArea = new Rectangle(SMALL_BODY);
            solidAreaDefaultX = solidArea.x;
            solidAreaDefaultY = solidArea.y;
        }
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
        walkRandomly();
    }
    // Waits at the crossroads, walks around after the first talk, and strolls at home
    public void update(){
        switch(gp.storyStage){
            case ARRIVED -> {}
            case HOME -> stroll();
            default -> super.update();
        }
    }

    private void stroll(){
        if(actionLockCounter < REST_FRAMES){
            actionLockCounter++;
            spriteNum = 1;
            return;
        }
        direction = strollDirection;
        moveIfFree();
        updateSpriteAnimation();

        int leftEnd = gp.tileSize * AssetSetter.WIZARD_HOME_COL;
        int rightEnd = leftEnd + gp.tileSize * STROLL_TILES;
        boolean atEnd = direction == Direction.LEFT ? worldX <= leftEnd : worldX >= rightEnd;
        if(atEnd || collisionOn){
            strollDirection = strollDirection.getOpposite();
            actionLockCounter = 0;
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
            case DOG_FOUND -> {
                gp.ui.showDialogue(BISCUIT_IS_BACK);
                gp.storyStage = StoryStage.THANKED;
            }
            case HOME -> gp.ui.showDialogue(PEACE_AND_QUIET);
        }
    }

}
