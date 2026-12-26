package entity;

import main.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class Player extends Entity{

    KeyHandler keyH;

    public final int screenX;
    public final int screenY;
    int standCounter;

    public static final int DEFAULT_SPEED = 4;

    private static final int MAX_LIFE = 6; // two for each heart
    private static final int SAFE_FRAMES = 60;

    private static final int SWING_FRAMES = 16;
    private static final int SWORD_REACH = 32;
    private static final int SWING_ANGLE = 100;
    private static final Color SWING_COLOR = new Color(255, 255, 255, 170);

    private BufferedImage swordUp, swordDown, swordLeft, swordRight;
    private int swingCounter = 0;

    public boolean hasKey = false;
    private int lastLockedDoorIndex = -1;

    public Player(GamePanel gp, KeyHandler keyH){
        super(gp);
        this.keyH = keyH;

        screenX = gp.screenWidth/2 - (gp.tileSize/2);
        screenY = gp.screenHeight/2 - (gp.tileSize/2);

        solidArea = new Rectangle();
        solidArea.x = 8;
        solidArea.y = 16;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 32;
        solidArea.height = 32;

        setDefaultValues();
        getPlayerImage();
    }

    public void setDefaultValues(){

        worldX = gp.tileSize * gp.mapManager.getSpawnCol(gp.currentMap);
        worldY = gp.tileSize * gp.mapManager.getSpawnRow(gp.currentMap);
        maxLife = MAX_LIFE;
        safeFrames = SAFE_FRAMES;
        direction = Direction.UP;
        resetForNewMap();
    }

    public void resetForNewMap(){
        speed = DEFAULT_SPEED;
        hasKey = false;
        life = maxLife;
        safeCounter = 0;
        swingCounter = 0;
    }

    public void getPlayerImage(){
        up1 = setup("/player/boy_up_1");
        up2 = setup("/player/boy_up_2");
        down1 = setup("/player/boy_down_1");
        down2 = setup("/player/boy_down_2");
        left1 = setup("/player/boy_left_1");
        left2 = setup("/player/boy_left_2");
        right1 = setup("/player/boy_right_1");
        right2 = setup("/player/boy_right_2");

        swordUp = setup("/objects/sword_up");
        swordDown = setup("/objects/sword_down");
        swordLeft = setup("/objects/sword_left");
        swordRight = setup("/objects/sword_right");
    }

    public void update(){
        updateSafeCounter();

        if(keyH.attackPressed && swingCounter == 0 && gp.storyStage.hasSword()){
            if(isFriendInFront()){
                gp.ui.showMessage("Not near my friends!");
            } else {
                gp.playSE(Sound.SWING);
                swingCounter = SWING_FRAMES;
            }
        }
        keyH.attackPressed = false;

        if(swingCounter > 0){
            swingSword();
            return;
        }

        if(keyH.upPressed == true || keyH.downPressed == true || keyH.leftPressed == true || keyH.rightPressed == true){
            if(keyH.upPressed == true){
                direction = Direction.UP;
            }
            else if(keyH.downPressed == true){
                direction = Direction.DOWN;
            }
            else if(keyH.leftPressed == true){
                direction = Direction.LEFT;
            }
            else if(keyH.rightPressed == true){
                direction = Direction.RIGHT;
            }
            // Check Tile Collision
            collisionOn = false;
            gp.cChecker.checkTile(this);

            // Check Object Collision
            int objIndex = gp.cChecker.checkObject(this, true);
            pickUpObject(objIndex);
            
            //Check Entity Collision
            int npxIndex = gp.cChecker.checkEntity(this, gp.npc);
            interactNPC(npxIndex);
            gp.cChecker.checkEntity(this, gp.monster);
            // If collision is false, player can move
            if(collisionOn == false){
                moveInDirection();
            }
            updateSpriteAnimation();
        } else {
            standCounter++;
            if(standCounter == 20){
            spriteNum = 1;
            standCounter = 0;
            }
            interactNPC(gp.cChecker.checkEntity(this, gp.npc));
        }

    }

    private Rectangle getSwordArea(){
        return new Rectangle(worldX + direction.dx * SWORD_REACH, worldY + direction.dy * SWORD_REACH, gp.tileSize, gp.tileSize);
    }

    // The wizard or Biscuit
    private boolean isFriendInFront(){
        for(Entity friend : gp.npc){
            if(friend != null && getSwordArea().intersects(friend.worldX, friend.worldY, gp.tileSize, gp.tileSize)){
                return true;
            }
        }
        return false;
    }

    private void swingSword(){
        swingCounter--;

        for(Entity monster : gp.monster){
            if(monster != null && getSwordArea().intersects(monster.getBody()) && monster.takeHit()){
                gp.playSE(Sound.HIT);
                monster.push(direction);
            }
        }
    }

    public void pickUpObject(int i){
        if(i != 999){
            String objectName = gp.obj[i].name;

            switch(objectName){
                case "Key":
                    gp.playSE(1);
                    hasKey = true;
                    gp.obj[i] = null;
                    gp.ui.showMessage("You got a key!");
                    break;

                case "Door":
                    if(hasKey == true){
                        gp.playSE(3);
                        gp.obj[i] = null;
                        gp.ui.showMessage("Door opened!");
                    } else {
                        if(lastLockedDoorIndex != i){
                            gp.playSE(5);
                            gp.ui.showMessage("You need a key to open this door!");
                            lastLockedDoorIndex = i;
                        }
                    }
                    break;

                case "Boots":
                    gp.playSE(2);
                    speed = 5;
                    gp.obj[i] = null;
                    gp.ui.showMessage("GOOOOO!");
                    break;

                case "Chest":
                    if(gp.storyStage == StoryStage.HAS_SWORD){
                        gp.playSE(3);
                        gp.storyStage = StoryStage.BONE_FOUND;
                        gp.ui.showDialogue("Just a dusty old bone... So this\nis Biscuit's treasure!");
                    }
                    break;

                case "Sword":
                    gp.playSE(2);
                    gp.storyStage = StoryStage.HAS_SWORD;
                    gp.obj[i] = null;
                    gp.ui.showMessage("You got the sword! Left click to swing.");
                    break;
            }
        } else {
            // No object collision - reset the door tracker
            lastLockedDoorIndex = -1;
        }
    }

    private void interactNPC(int i) {
        if(gp.keyH.enteredPressed == true){
            if(i != 999){
                gp.npc[i].speak();
            } else {
                lookAtObject(gp.cChecker.checkObject(this, true));
            }
        }
        gp.keyH.enteredPressed = false;
    }

    private void lookAtObject(int i) {
        if(i != 999){
            String description = gp.obj[i].getDescription(gp.storyStage);
            if(description != null){
                gp.ui.showDialogue(description);
            }
        }
    }

    public void draw(Graphics2D g2){
        if(swingCounter > 0){
            drawSword(g2);
        }
        if(!isBlinkedOff()){
            BufferedImage image = getCurrentSprite();
            g2.drawImage(image, screenX, screenY, null);
        }
    }

    private void drawSword(Graphics2D g2){
        BufferedImage sword = switch(direction){
            case UP -> swordUp;
            case DOWN -> swordDown;
            case LEFT -> swordLeft;
            case RIGHT -> swordRight;
        };
        g2.drawImage(sword, screenX + direction.dx * SWORD_REACH, screenY + direction.dy * SWORD_REACH, null);

        // White trail that follows the blade
        int middleAngle = switch(direction){
            case RIGHT -> 0;
            case UP -> 90;
            case LEFT -> 180;
            case DOWN -> 270;
        };
        int trail = SWING_ANGLE * (SWING_FRAMES - swingCounter) / SWING_FRAMES;
        int size = gp.tileSize + SWORD_REACH * 2;
        g2.setColor(SWING_COLOR);
        g2.setStroke(new BasicStroke(5));
        g2.drawArc(screenX - SWORD_REACH, screenY - SWORD_REACH, size, size, middleAngle + SWING_ANGLE / 2, -trail);
    }
}
