package main;

/**
 * "THE END" over everyone at home. After the fanfare the player can walk around again.
 */
public class EndingScene {
    private static final int FANFARE_FRAMES = 300;

    private final GamePanel gp;
    private int framesLeft;
    private int time, bestTime; // in frames

    public EndingScene(GamePanel gp){
        this.gp = gp;
    }

    public void start(){
        framesLeft = FANFARE_FRAMES;
        time = gp.playFrames;
        bestTime = bestTime == 0 ? time : Math.min(time, bestTime);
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

    public String getTimeText(){
        return "Your time " + toMinutes(time) + "    Best " + toMinutes(bestTime);
    }

    private String toMinutes(int frames){
        int seconds = frames / gp.FPS;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
