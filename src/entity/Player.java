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
        speed = DEFAULT_SPEED;
        direction = Direction.UP;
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
    }

    public void update(){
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

                case "Sword":
                    gp.playSE(2);
                    gp.storyStage = StoryStage.HAS_SWORD;
                    gp.obj[i] = null;
                    gp.ui.showMessage("You got the wizard's sword!");
                    break;
            }
        } else {
            // No object collision - reset the door tracker
            lastLockedDoorIndex = -1;
        }
    }

    private void interactNPC(int i) {
        if(i != 999){
            if(gp.keyH.enteredPressed == true){
                gp.npc[i].speak();
            }
        }
        gp.keyH.enteredPressed = false;
    }

    public void draw(Graphics2D g2){
        BufferedImage image = getCurrentSprite();
        g2.drawImage(image, screenX, screenY, null);
    }
}
