package main;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MouseHandler extends MouseAdapter {

    GamePanel gp;

    public MouseHandler(GamePanel gp){
        this.gp = gp;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if(e.getButton() == MouseEvent.BUTTON1 && gp.gameState == GameState.PLAY){
            gp.keyH.attackPressed = true;
        }
    }
}
