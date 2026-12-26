package main;

import object.OBJ_Heart;
import object.OBJ_Key;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.text.DecimalFormat;

public class UI {
    private static final int LIFE_PER_HEART = 2;

    GamePanel gp;
    Graphics2D g2;
    Font arial_40, arial_80B;
    private final BufferedImage[] heartImages; // index is the life left in the heart
    public boolean messageOn = false;
    public String message = "";
    int messageCounter = 0;
    public boolean gameFinished = false;
    public String currentDialogue = "";
    private String[] dialoguePages;
    private int dialoguePage;

    double playTime;
    DecimalFormat dFormat = new DecimalFormat("#0.00");

    public UI(GamePanel gp){
        this.gp = gp;
        arial_40 = new Font("Arial", Font.PLAIN, 40);
        arial_80B = new Font("Arial", Font.BOLD, 80);
        OBJ_Key key = new OBJ_Key(gp);
        heartImages = new BufferedImage[]{
            new OBJ_Heart(gp, "empty").image,
            new OBJ_Heart(gp, "half").image,
            new OBJ_Heart(gp, "full").image
        };
    }

    public void showMessage(String text){
        message = text;
        messageOn = true;
        messageCounter = 0;
    }

    /**
     * Opens the dialogue window. Enter turns to the next page.
     */
    public void showDialogue(String... pages){
        dialoguePages = pages;
        dialoguePage = 0;
        currentDialogue = pages[dialoguePage];
        gp.gameState = GameState.DIALOGUE;
    }

    public boolean hasDialogue(){
        return gp.gameState == GameState.DIALOGUE || gp.gameState == GameState.KNOCKED_OUT || gp.gameState == GameState.ROWING;
    }

    public void nextDialogue(){
        dialoguePage++;
        if(dialoguePage < dialoguePages.length){
            currentDialogue = dialoguePages[dialoguePage];
        } else {
            gp.gameState = GameState.PLAY;
        }
    }

    public void draw(Graphics2D g2) {
        this.g2 = g2;

        g2.setFont(arial_40);
        g2.setColor(Color.white);

        if(gp.gameState == GameState.TITLE){
            gp.titleScene.draw(g2);
        }
        if(gp.gameState == GameState.PLAY){
            drawHearts();
            drawMessage();
            if(gp.debugMode.windowOpen){
                drawDebugWindow();
            }
            if(gp.storyStage == StoryStage.HOME){
                drawShadowText("Press R to play again", 24F, gp.screenHeight - gp.tileSize/2);
            }
        }
        if(gp.gameState == GameState.PAUSE){
            drawHearts();
            drawPauseScreen();
        }
        if(hasDialogue()){
            drawDialogueScreen();
        }
        if(gp.gameState == GameState.THE_END){
            drawTheEnd();
        }
    }

    /**
     * Draws the hearts, only in the caves
     */
    private void drawHearts() {
        if(!gp.currentMap.isMaze()) {
            return;
        }
        int hearts = gp.player.maxLife / LIFE_PER_HEART;
        for(int i = 0; i < hearts; i++) {
            int lifeInHeart = Math.max(0, Math.min(gp.player.life - i * LIFE_PER_HEART, LIFE_PER_HEART));
            g2.drawImage(heartImages[lifeInHeart], gp.tileSize/2 + i * gp.tileSize, gp.tileSize/2, null);
        }
    }

    /**
     * Draws temporary messages
     */
    public void drawMessage() {
        if(messageOn) {
            g2.setFont(g2.getFont().deriveFont(30F));
            
            // Center the message horizontally
            int x = getXForCenteredText(message);
            int y = gp.tileSize * 5;
            
            // Optional: Add shadow for better visibility
            g2.setColor(Color.black);
            g2.drawString(message, x + 2, y + 2);
            g2.setColor(Color.white);
            g2.drawString(message, x, y);

            messageCounter++;
            
            if(messageCounter > 120) {
                messageCounter = 0;
                messageOn = false;
            }
        }
    }

    public void drawPauseScreen(){
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 80f));
        String text = "PAUSED";
        int x = getXForCenteredText(text);
        int y = gp.screenHeight/2;

        g2.drawString(text, x, y);
    }

    private void drawTheEnd(){
        drawShadowText("THE END", 80F, gp.tileSize*2);
        drawShadowText(gp.endingScene.getTimeText(), 30F, gp.screenHeight - gp.tileSize);
    }

    /**
     * Draws white text with a black shadow in the middle of the screen. Returns where it ends.
     */
    public int drawShadowText(String text, float size, int y){
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, size));
        int x = getXForCenteredText(text);
        int shadow = Math.max(2, (int)size/20);

        g2.setColor(Color.black);
        g2.drawString(text, x + shadow, y + shadow);
        g2.setColor(Color.white);
        g2.drawString(text, x, y);
        return gp.screenWidth - x;
    }

    private void drawDebugWindow(){
        int lineHeight = gp.tileSize/2;
        String[] lines = gp.debugMode.getLines();
        int height = lineHeight * (lines.length + 1);
        int x = gp.tileSize/2;
        int y = gp.screenHeight - height - gp.tileSize/2;

        drawSubWindow(x, y, gp.tileSize*5, height);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 18F));
        for(String line : lines){
            y += lineHeight;
            g2.drawString(line, x + lineHeight, y + 6);
        }
    }

    public void drawDialogueScreen(){
        // window
        int x = gp.tileSize*2;
        int y = gp.tileSize/2;
        int width = gp.screenWidth - (gp.tileSize*4);
        int height = gp.tileSize*4;

        drawSubWindow(x, y, width, height);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 28F));
        x += gp.tileSize;
        y += gp.tileSize;
        for(String line : currentDialogue.split("\n")){
            g2.drawString(line, x, y);
            y += 40;
        }
    }

    public void drawSubWindow(int x, int y, int width, int height){
        Color c = new Color(0,0,0, 210);;
        g2.setColor(c);
        g2.fillRoundRect(x, y, width, height, 35, 35);

        c = new Color(255, 255, 255);
        g2.setColor(c);
        g2.setStroke(new BasicStroke(5));
        g2.drawRoundRect(x+5, y+5, width-10, height-10, 25, 25);
    }

    public int getXForCenteredText(String text){
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = gp.screenWidth/2 - length/2;
        return x;
    }
}
