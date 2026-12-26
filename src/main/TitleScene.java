package main;

import entity.Entity;
import entity.NPC_Dog;

import java.awt.*;

/**
 * The first picture of the game: the name, Biscuit and the keys, over the island.
 */
public class TitleScene {
    private static final String GAME_NAME = "Finding Biscuit";
    private static final String[] KEYS = {"WASD or arrows", "Left click or Space", "Enter", "P  /  M"};
    private static final String[] ACTIONS = {"Walk", "Swing the sword", "Talk and look", "Pause  /  Music"};
    private static final int BLINK_FRAMES = 40;

    private final GamePanel gp;
    private final Entity biscuit;
    private int frame = 0;

    public TitleScene(GamePanel gp){
        this.gp = gp;
        biscuit = new NPC_Dog(gp);
        biscuit.direction = Direction.DOWN;
    }

    public void update(){
        frame++;
        biscuit.updateSpriteAnimation();
    }

    public void draw(Graphics2D g2){
        int nameY = gp.tileSize*2;
        int nameEnd = gp.ui.drawShadowText(GAME_NAME, 72F, nameY);
        int dogSize = gp.tileSize*2;
        g2.drawImage(biscuit.getCurrentSprite(), nameEnd + gp.tileSize/4, nameY - dogSize + gp.tileSize/4, dogSize, dogSize, null);

        drawKeys(g2);
        if(frame / BLINK_FRAMES % 2 == 0){
            gp.ui.drawShadowText("Press Enter to start", 30F, gp.tileSize*4);
        }
    }

    private void drawKeys(Graphics2D g2){
        int x = gp.tileSize*2;
        int y = gp.tileSize*8;
        int lineHeight = gp.tileSize*2/3;
        gp.ui.drawSubWindow(x, y, gp.screenWidth - x*2, lineHeight*(KEYS.length + 1));

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 24F));
        for(int i = 0; i < KEYS.length; i++){
            y += lineHeight;
            g2.drawString(KEYS[i], x + gp.tileSize, y + 8);
            g2.drawString(ACTIONS[i], gp.screenWidth/2 + gp.tileSize, y + 8);
        }
    }
}
