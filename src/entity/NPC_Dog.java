package entity;

import main.AssetSetter;
import main.Direction;
import main.GamePanel;
import main.Sound;
import main.StoryStage;

import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Queue;

public class NPC_Dog extends Entity{

    private static final int WALK_SPEED = 2;
    private static final int RUN_SPEED = 6; // faster than the player, so he can catch up
    private static final int STEPS_BEHIND = 12;

    // While he waits, he looks at the chest and then back at you
    private static final int LOOK_AT_CHEST_FRAMES = 150;
    private static final int LOOK_AT_YOU_FRAMES = 90;
    private static final int BARK_TILES = 3; // how close you are when he barks

    private static final String[] WONT_LEAVE = {
        "Woof! Biscuit jumps up and\nlicks your face.",
        "But he won't leave. He keeps\nlooking at the chest."
    };
    private static final String[] HAPPY_AT_HOME = {
        "Biscuit drops the bone at your\nfeet. Then he takes it back."
    };

    private BufferedImage wagLeft, wagRight; // he stands still and wags his tail
    private boolean walking = false;
    private boolean barked = false;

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
        down1 = setup("/npc/dog_down_1");
        down2 = setup("/npc/dog_down_2");
        right1 = setup("/npc/dog_right_1");
        right2 = setup("/npc/dog_right_2");
        wagRight = setup("/npc/dog_wag_right");
    }

    private void carryBone(){
        down1 = setup("/npc/dog_bone_down_1");
        down2 = setup("/npc/dog_bone_down_2");
        left1 = setup("/npc/dog_bone_left_1");
        left2 = setup("/npc/dog_bone_left_2");
        right1 = setup("/npc/dog_bone_right_1");
        right2 = setup("/npc/dog_bone_right_2");
        wagLeft = setup("/npc/dog_bone_wag_left");
        wagRight = setup("/npc/dog_bone_wag_right");

        solidArea.setSize(0, 0); // never in the player's way
    }

    // Waits by the chest, takes his bone, follows the player, then rests at home
    public void update(){
        updateSpriteAnimation();
        switch(gp.storyStage){
            case HAS_SWORD -> waitForHelp();
            case BONE_FOUND -> {
                rememberPlayerStep();
                fetchBone();
            }
            case DOG_FOUND -> {
                rememberPlayerStep();
                followPlayer();
            }
            case HOME -> direction = Direction.DOWN;
        }
    }

    public void speak(){
        gp.playSE(Sound.BARK);
        gp.ui.showDialogue(gp.storyStage == StoryStage.HOME ? HAPPY_AT_HOME : WONT_LEAVE);
    }

    @Override
    public BufferedImage getCurrentSprite(){
        if(!walking && spriteNum == 2 && direction == Direction.LEFT){
            return wagLeft;
        }
        if(!walking && spriteNum == 2 && direction == Direction.RIGHT){
            return wagRight;
        }
        return super.getCurrentSprite();
    }

    private void waitForHelp(){
        if(!barked && isPlayerClose()){
            barked = true;
            gp.playSE(Sound.BARK);
            gp.ui.showMessage("Woof!");
            actionLockCounter = LOOK_AT_CHEST_FRAMES; // turns around to you
        }
        actionLockCounter = (actionLockCounter + 1) % (LOOK_AT_CHEST_FRAMES + LOOK_AT_YOU_FRAMES);
        direction = actionLockCounter < LOOK_AT_CHEST_FRAMES ? Direction.RIGHT : Direction.DOWN;
    }

    private boolean isPlayerClose(){
        return Point.distance(worldX, worldY, gp.player.worldX, gp.player.worldY) <= gp.tileSize * BARK_TILES;
    }

    private void fetchBone(){
        Point besideChest = new Point(gp.tileSize * (AssetSetter.CHEST_COL - 1), worldY);
        walking = true;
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
        walking = playerSteps.size() > STEPS_BEHIND;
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
