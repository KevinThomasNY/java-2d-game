package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {

    GamePanel gp;
    public boolean upPressed, downPressed, leftPressed, rightPressed, enteredPressed, attackPressed, restartPressed;
    private boolean spaceHeld = false;

    public boolean checkDrawTime = false;

    public KeyHandler(GamePanel gp){
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // Works in every state once the game (and its music) has started
        if(code == KeyEvent.VK_M && gp.gameState != null){
            gp.toggleMusic();
        }

        if(gp.gameState == GameState.PLAY){
            gp.debugMode.pressKey(code);
            if(code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                upPressed = true;
            }
            if(code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN){
                downPressed = true;
            }
            if(code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT){
                leftPressed = true;
            }
            if(code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT){
                rightPressed = true;
            }
            if(code == KeyEvent.VK_P){
                gp.gameState = GameState.PAUSE;
            }
            if(code == KeyEvent.VK_R && gp.storyStage == StoryStage.HOME){
                restartPressed = true;
            }
            if(code == KeyEvent.VK_ENTER){
                enteredPressed = true;
            }
            // A held key repeats itself: only the first press swings the sword
            if(code == KeyEvent.VK_SPACE && !spaceHeld){
                attackPressed = true;
            }

            if(code == KeyEvent.VK_T){
                if(checkDrawTime == false) {
                    checkDrawTime = true;
                } else {
                    checkDrawTime = false;
                }
            }
        }

        else if(gp.gameState == GameState.TITLE){
            if(code == KeyEvent.VK_ENTER){
                gp.gameState = GameState.PLAY;
            }
        }
        else if(gp.gameState == GameState.PAUSE){
            if(code == KeyEvent.VK_P){
                gp.gameState = GameState.PLAY;
            }
        }
        else if(gp.ui.hasDialogue()){
            if(code == KeyEvent.VK_ENTER){
                gp.ui.nextDialogue();
            }
        }

        if(code == KeyEvent.VK_SPACE){
            spaceHeld = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if(code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            upPressed = false;
        }
        if(code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN){
            downPressed = false;
        }
        if(code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT){
            leftPressed = false;
        }
        if(code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT){
            rightPressed = false;
        }
        if(code == KeyEvent.VK_SPACE){
            spaceHeld = false;
        }
    }
}