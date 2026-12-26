package main;

/**
 * "THE END" over everyone at home. After the fanfare the player can walk around again.
 */
public class EndingScene {
    private static final int FANFARE_FRAMES = 300;

    private final GamePanel gp;
    private int framesLeft;

    public EndingScene(GamePanel gp){
        this.gp = gp;
    }

    public void start(){
        framesLeft = FANFARE_FRAMES;
        gp.gameState = GameState.THE_END;
        gp.stopMusic();
        gp.playSE(Sound.FANFARE);
    }

    public void update(){
        framesLeft--;
        if(framesLeft == 0){
            gp.gameState = GameState.PLAY;
            gp.resumeMusic();
        }
    }
}
