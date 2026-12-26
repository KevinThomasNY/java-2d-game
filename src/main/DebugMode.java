package main;

import java.awt.event.KeyEvent;
import java.util.Arrays;

/**
 * Only for testing the game: jumps to any part of the story and turns the zombies off.
 */
public class DebugMode {

    // index.html turns it off on the public website
    private static final boolean ALLOWED = !"false".equals(System.getProperty("debug"));
    private static final int WINDOW_KEY = KeyEvent.VK_0;
    private static final int ZOMBIES_KEY = KeyEvent.VK_Z;
    private static final int FIRST_JUMP_KEY = KeyEvent.VK_1;

    // Key 1 is the first one, key 2 the second one...
    private enum Jump {
        START("Start", MapType.ISLAND, StoryStage.ARRIVED),
        MAZE_1("Maze 1", MapType.CAVE_01, StoryStage.HAS_SWORD),
        MAZE_2("Maze 2", MapType.CAVE_02, StoryStage.HAS_SWORD),
        MAZE_3("Maze 3", MapType.CAVE_03, StoryStage.HAS_SWORD),
        LAST_CAVE("Last cave", MapType.LAST_CAVE, StoryStage.HAS_SWORD),
        BISCUIT_IS_BACK("Home with Biscuit", MapType.ISLAND, StoryStage.DOG_FOUND),
        THE_END("The end", MapType.ISLAND, StoryStage.THANKED);

        private final String label;
        private final MapType map;
        private final StoryStage stage;

        Jump(String label, MapType map, StoryStage stage) {
            this.label = label;
            this.map = map;
            this.stage = stage;
        }
    }

    private final GamePanel gp;
    public boolean windowOpen = false;
    public boolean zombiesOn = true;

    // Keys can come in the middle of a frame, so these wait for update()
    private Jump nextJump;
    private boolean zombiesChanged = false;

    public DebugMode(GamePanel gp){
        this.gp = gp;
    }

    public void pressKey(int code){
        if(!ALLOWED){
            return;
        }
        if(code == WINDOW_KEY){
            windowOpen = !windowOpen;
        }
        if(!windowOpen){
            return;
        }
        int jumpIndex = code - FIRST_JUMP_KEY;
        if(jumpIndex >= 0 && jumpIndex < Jump.values().length){
            nextJump = Jump.values()[jumpIndex];
        }
        if(code == ZOMBIES_KEY){
            zombiesOn = !zombiesOn;
            zombiesChanged = true;
        }
    }

    public void update(){
        if(nextJump != null){
            gp.storyStage = nextJump.stage;
            gp.eHandler.transitionToMap(nextJump.map);
            nextJump = null;
        }
        if(zombiesChanged){
            Arrays.fill(gp.monster, null);
            gp.aSetter.setMonster();
            zombiesChanged = false;
        }
    }

    public String[] getLines(){
        Jump[] jumps = Jump.values();
        String[] lines = new String[jumps.length + 3];
        lines[0] = "DEBUG (0 to close)";
        for(int i = 0; i < jumps.length; i++){
            lines[i + 1] = (i + 1) + "  " + jumps[i].label;
        }
        lines[jumps.length + 1] = "Z  Zombies: " + (zombiesOn ? "on" : "off");
        lines[jumps.length + 2] = "Your position: " + gp.player.worldX / gp.tileSize + ", " + gp.player.worldY / gp.tileSize;
        return lines;
    }
}
