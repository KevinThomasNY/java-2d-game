package main;

import entity.Player;

import java.awt.*;

public class EventHandler {

    GamePanel gp;
    Rectangle eventRect;
    int eventRectDefaultX, eventRectDefaultY;

    public EventHandler(GamePanel gp) {
        this.gp = gp;

        // Create a small 2x2 pixel trigger in the center of the tile
        // Tile size is 48px, so 23 is the center.
        // This ensures you have to walk "into" the object to trigger it.
        eventRect = new Rectangle();
        eventRect.x = 23;
        eventRect.y = 23;
        eventRect.width = 2;
        eventRect.height = 2;
        eventRectDefaultX = eventRect.x;
        eventRectDefaultY = eventRect.y;
    }

    public void checkEvent() {
        switch (gp.currentMap) {
            case ISLAND -> checkIslandEvents();
            case CAVE_01, CAVE_02, CAVE_03 -> checkMazeEvents();
        }
    }

    private void checkIslandEvents() {
        // Cave entrance at (10, 10)
        if (hit(10, 10, "any")) {
            if (gp.storyStage == StoryStage.HAS_SWORD) {
                transitionToMap(MapType.CAVE_01);
            } else {
                gp.ui.showMessage("It's too dangerous without a sword!");
            }
        }
    }

    private void checkMazeEvents() {
        // Check if player reached the exit
        if (gp.mapManager.hasExit()) {
            int exitCol = gp.mapManager.getExitCol();
            int exitRow = gp.mapManager.getExitRow();

            if (hit(exitCol, exitRow, "any")) {
                // Only teleport if player has key (door was opened)
                if (gp.player.hasKey) {
                    gp.player.hasKey = false;
                    
                    MapType nextMap = gp.currentMap.getNextMap();
                    transitionToMap(nextMap);
                }
            }
        }
    }

    /**
     * Handles map transition logic.
     */
    private void transitionToMap(MapType targetMap) {
        // Update current map
        gp.currentMap = targetMap;

        // Load the new map (static or generated)
        gp.mapManager.loadMap(targetMap);

        // Move player to spawn position
        int spawnCol = gp.mapManager.getSpawnCol(targetMap);
        int spawnRow = gp.mapManager.getSpawnRow(targetMap);
        gp.player.worldX = gp.tileSize * spawnCol;
        gp.player.worldY = gp.tileSize * spawnRow;

        // Reset player speed
        gp.player.speed = Player.DEFAULT_SPEED;

        // Clear and reload assets
        clearAssets();
        gp.aSetter.setObject();
        gp.aSetter.setNPC();
        gp.aSetter.setMonster();

        // Show level message (optional)
        if (targetMap.isMaze()) {
            System.out.println("Entering " + targetMap.name() + " - Level " + targetMap.getLevel());
        } else if (targetMap == MapType.ISLAND) {
            System.out.println("Congratulations! You completed all mazes!");
        }
    }

    private void clearAssets() {
        for (int i = 0; i < gp.obj.length; i++) {
            gp.obj[i] = null;
        }
        for (int i = 0; i < gp.npc.length; i++) {
            gp.npc[i] = null;
        }
        for (int i = 0; i < gp.monster.length; i++) {
            gp.monster[i] = null;
        }
    }

    public boolean hit(int col, int row, String reqDirection) {
        boolean hit = false;

        gp.player.solidArea.x = gp.player.worldX + gp.player.solidArea.x;
        gp.player.solidArea.y = gp.player.worldY + gp.player.solidArea.y;

        eventRect.x = col * gp.tileSize + eventRect.x;
        eventRect.y = row * gp.tileSize + eventRect.y;

        if (gp.player.solidArea.intersects(eventRect)) {
            if (gp.player.direction.name().equalsIgnoreCase(reqDirection) || reqDirection.equalsIgnoreCase("any")) {
                hit = true;
            }
        }

        gp.player.solidArea.x = gp.player.solidAreaDefaultX;
        gp.player.solidArea.y = gp.player.solidAreaDefaultY;
        eventRect.x = eventRectDefaultX;
        eventRect.y = eventRectDefaultY;

        return hit;
    }
}