package entity;

import main.Direction;
import main.GamePanel;
import main.Sound;

import java.awt.Rectangle;
import java.util.Random;

/**
 * A treasure hunter who never came out of the cave.
 */
public class MON_Zombie extends Entity{

    private static final int MAX_LIFE = 2;
    private static final int SAFE_FRAMES = 20;
    private static final int WALK_SPEED = 1;
    private static final int CHASE_SPEED = 2;
    private static final int QUIET_FRAMES = 300; // groans again if he hasn't seen the player for this long
    private static final int NOTICE_STEPS = 5; // how many tiles away he notices the player

    private static int lastGroan = 0; // shared, so two zombies never groan the same one after the other
    private int groanCounter = 0;

    public MON_Zombie(GamePanel gp){
        super(gp);

        // Same body as the player, so he fits through the corridors
        solidArea = new Rectangle(gp.player.solidArea);
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        maxLife = MAX_LIFE;
        life = maxLife;
        safeFrames = SAFE_FRAMES;

        direction = Direction.DOWN;
        getImage();
    }

    public void getImage(){
        up1 = setup("/monster/zombie_up_1");
        up2 = setup("/monster/zombie_up_2");
        down1 = setup("/monster/zombie_down_1");
        down2 = setup("/monster/zombie_down_2");
        left1 = setup("/monster/zombie_left_1");
        left2 = setup("/monster/zombie_left_2");
        right1 = setup("/monster/zombie_right_1");
        right2 = setup("/monster/zombie_right_2");
    }

    public void update(){
        updateSafeCounter();

        if(pushCounter > 0){
            movePushed();
        } else if(life > 0){
            super.update();
        } else if(safeCounter == 0){
            gone = true; // has finished blinking
        }
    }

    @Override
    public boolean takeHit(){
        boolean hit = super.takeHit();
        if(hit && life == 0){
            gp.playSE(Sound.ZOMBIE_FALL);
        }
        return hit;
    }

    public void touchPlayer(){
        if(life > 0 && gp.player.takeHit()){
            gp.playSE(Sound.HURT);
        }
    }

    public void setAction(){
        Direction wayToPlayer = gp.cChecker.findWay(this, gp.player, NOTICE_STEPS);

        if(wayToPlayer == null){
            groanCounter = Math.max(0, groanCounter - 1);
            speed = WALK_SPEED;
            walkRandomly();
        } else {
            if(groanCounter == 0){
                groan();
            }
            groanCounter = QUIET_FRAMES;
            speed = CHASE_SPEED;
            chase(wayToPlayer);
        }
    }

    // Any groan but the last one
    private void groan(){
        int otherGroans = Sound.GROANS.length - 1;
        lastGroan = (lastGroan + 1 + new Random().nextInt(otherGroans)) % Sound.GROANS.length;
        gp.playSE(Sound.GROANS[lastGroan]);
    }

    private void chase(Direction wayToPlayer){
        direction = wayToPlayer;

        // Caught on a corner: step to the middle of the tile first
        collisionOn = false;
        gp.cChecker.checkTile(this);
        if(collisionOn){
            direction = gp.cChecker.getWayToTileCenter(this, wayToPlayer);
        }
    }
}
