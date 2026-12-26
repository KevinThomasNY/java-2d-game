package entity;

import main.AssetSetter;
import main.Direction;
import main.GamePanel;
import main.StoryStage;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.Queue;

public class NPC_Dog extends Entity{

    private static final int WALK_SPEED = 2;
    private static final int RUN_SPEED = 6; // faster than the player, so he can catch up
    private static final int STEPS_BEHIND = 12;

    private static final String[] WONT_LEAVE = {
        "Woof! Biscuit jumps up and\nlicks your face.",
        "But he won't leave. He keeps\nlooking at the chest."
    };

    private final Queue<Point> playerSteps = new ArrayDeque<>(); // where the player walked, oldest first
    private Point lastPlayerStep;

    public NPC_Dog(GamePanel gp){
        super(gp);

        direction = Direction.RIGHT;
        getImage();
        if(gp.storyStage == StoryStage.DOG_FOUND){
            direction = Direction.UP;
            carryBone();
        }
    }

    public void getImage(){
        up1 = setup("/npc/dog_up_1");
        up2 = setup("/npc/dog_up_2");
        right1 = setup("/npc/dog_right_1");
        right2 = setup("/npc/dog_right_2");
    }

    private void carryBone(){
        down1 = setup("/npc/dog_bone_down_1");
        down2 = setup("/npc/dog_bone_down_2");
        left1 = setup("/npc/dog_bone_left_1");
        left2 = setup("/npc/dog_bone_left_2");
        right1 = setup("/npc/dog_bone_right_1");
        right2 = setup("/npc/dog_bone_right_2");

        solidArea.setSize(0, 0); // never in the player's way
    }

    // Waits by the chest, takes his bone, then follows the player
    public void update(){
        switch(gp.storyStage){
            case BONE_FOUND -> {
                rememberPlayerStep();
                fetchBone();
            }
            case DOG_FOUND -> {
                rememberPlayerStep();
                followPlayer();
            }
        }
    }

    public void speak(){
        gp.ui.showDialogue(WONT_LEAVE);
    }

    private void fetchBone(){
        Point besideChest = new Point(gp.tileSize * (AssetSetter.CHEST_COL - 1), worldY);
        updateSpriteAnimation();
        walkTo(besideChest, WALK_SPEED);
        if(isAt(besideChest)){
            carryBone();
            gp.storyStage = StoryStage.DOG_FOUND;
            gp.playSE(1);
            gp.ui.showMessage("Good boy! Let's go home.");
        }
    }

    private void rememberPlayerStep(){
        Point step = new Point(gp.player.worldX, gp.player.worldY);
        if(!step.equals(lastPlayerStep)){
            playerSteps.add(step);
            lastPlayerStep = step;
        }
    }

    private void followPlayer(){
        if(playerSteps.size() <= STEPS_BEHIND){
            spriteNum = 1;
            return;
        }
        updateSpriteAnimation();
        int distanceLeft = RUN_SPEED;
        while(distanceLeft > 0 && playerSteps.size() > STEPS_BEHIND){
            distanceLeft -= walkTo(playerSteps.peek(), distanceLeft);
            if(isAt(playerSteps.peek())){
                playerSteps.poll();
            }
        }
    }

    /**
     * Walks sideways first, then up or down. Returns how far he walked.
     */
    private int walkTo(Point target, int maxDistance){
        int distanceX = target.x - worldX;
        int distanceY = target.y - worldY;
        if(distanceX != 0){
            direction = distanceX < 0 ? Direction.LEFT : Direction.RIGHT;
        } else if(distanceY != 0){
            direction = distanceY < 0 ? Direction.UP : Direction.DOWN;
        }
        speed = Math.min(maxDistance, Math.abs(distanceX != 0 ? distanceX : distanceY));
        moveInDirection();
        return speed;
    }

    private boolean isAt(Point point){
        return worldX == point.x && worldY == point.y;
    }
}
