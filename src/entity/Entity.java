package entity;

import main.GamePanel;
import main.UtilityTool;
import main.Direction;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;

public class Entity {
    private static final int CHANGE_DIRECTION_FRAMES = 120;
    private static final int BLINK_FRAMES = 4;
    private static final int PUSH_FRAMES = 8;
    private static final int PUSH_SPEED = 6;

    GamePanel gp;
    public int worldX, worldY;
    public int speed;

    public BufferedImage up1, up2, down1, down2, left1, left2, right1, right2;
    public Direction direction;

    public int spriteCounter = 0;
    public int spriteNum = 1;

    public Rectangle solidArea = new Rectangle(0,0,48,48);
    public int solidAreaDefaultX, solidAreaDefaultY;
    public boolean collisionOn = false;
    public int actionLockCounter = 0;

    // Fighting
    public int maxLife, life;
    public boolean gone = false;
    protected int safeFrames; // nothing can hurt it for this long after a hit
    protected int safeCounter = 0;
    protected int pushCounter = 0;
    private Direction pushDirection;

    public Entity(GamePanel gp){
        this.gp = gp;
    }
    public void setAction(){}
    public void walkRandomly(){
        actionLockCounter++;
        if(actionLockCounter == CHANGE_DIRECTION_FRAMES){
            Direction[] directions = Direction.values();
            direction = directions[new Random().nextInt(directions.length)];
            actionLockCounter = 0;
        }
    }
    public void speak(){
        direction = gp.player.direction.getOpposite();
        actionLockCounter = 0;
    }
    public void touchPlayer(){}

    /**
     * Takes one life. Returns false when it was still safe from the last hit.
     */
    public boolean takeHit(){
        if(safeCounter > 0){
            return false;
        }
        life--;
        safeCounter = safeFrames;
        return true;
    }

    public void push(Direction direction){
        pushDirection = direction;
        pushCounter = PUSH_FRAMES;
    }

    protected void movePushed(){
        pushCounter--;
        speed = PUSH_SPEED;

        // Slides back without turning around
        Direction facing = direction;
        direction = pushDirection;
        moveIfFree();
        direction = facing;
    }

    protected void updateSafeCounter(){
        if(safeCounter > 0){
            safeCounter--;
        }
    }

    protected boolean isBlinkedOff(){
        return safeCounter / BLINK_FRAMES % 2 == 1;
    }

    public Rectangle getBody(){
        return new Rectangle(worldX + solidArea.x, worldY + solidArea.y, solidArea.width, solidArea.height);
    }

    public void updateSpriteAnimation() {
        spriteCounter++;
        if(spriteCounter > 12){
            spriteNum = (spriteNum == 1) ? 2 : 1;
            spriteCounter = 0;
        }
    }

    public void moveInDirection(){
        switch(direction){
            case UP:
                worldY -= speed;
                break;
            case DOWN:
                worldY += speed;
                break;
            case LEFT:
                worldX -= speed;
                break;
            case RIGHT:
                worldX += speed;
                break;

        }
    }

    //Extract sprite selection logic
    public BufferedImage getCurrentSprite() {
        switch(direction) {
            case UP:
                return spriteNum == 1 ? up1 : up2;
            case DOWN:
                return spriteNum == 1 ? down1 : down2;
            case LEFT:
                return spriteNum == 1 ? left1 : left2;
            case RIGHT:
                return spriteNum == 1 ? right1 : right2;
            default:
                return down1;
        }
    }
    public void update(){
        setAction();
        moveIfFree();
        updateSpriteAnimation();
    }

    protected void moveIfFree(){
        collisionOn = false;
        gp.cChecker.checkTile(this);
        gp.cChecker.checkObject(this, false);
        gp.cChecker.checkEntity(this, gp.monster);
        if(gp.cChecker.checkPlayer(this)){
            touchPlayer();
        }

        // If collision is false, player can move
        if(collisionOn == false){
            moveInDirection();
        }
    }
    public void draw(Graphics2D g2){
        if(isBlinkedOff()){
            return;
        }
        BufferedImage image = null;
        int screenX = worldX - gp.player.worldX + gp.player.screenX;
        int screenY = worldY - gp.player.worldY + gp.player.screenY;
        if (worldX + gp.tileSize > gp.player.worldX - gp.player.screenX && worldX - gp.tileSize < gp.player.worldX + gp.player.screenX && worldY + gp.tileSize > gp.player.worldY - gp.player.screenY && worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {

            image = getCurrentSprite();
            g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
        }
    }

    public BufferedImage setup(String imagePath){
        UtilityTool uTool = new UtilityTool();
        BufferedImage image = null;

        try {
            String fullPath = imagePath + ".png";
        
            // getClassLoader().getResourceAsStream() requires path without leading slash
            java.io.InputStream is = getClass().getClassLoader().getResourceAsStream(fullPath.substring(1));
        
            if (is == null) {
                System.err.println("ERROR: Cannot find image at: " + fullPath);
                return null;
            }
        
            image = ImageIO.read(is);
            image = uTool.scaleImage(image, gp.tileSize, gp.tileSize);
        } catch (IOException e){
            e.printStackTrace();
        }
        return image;
    }
}
