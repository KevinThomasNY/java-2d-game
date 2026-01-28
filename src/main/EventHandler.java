package main;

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

        // --- CHECK EVENTS BASED ON CURRENT MAP ---

        if (gp.currentMap == MapType.ISLAND) {
            // Logic for the Main World (ISLAND)
            // If player hits the Cave Entrance at (10, 10)
            if (hit(10, 10, "any") == true) {
                teleport(MapType.CAVE_01, "/maps/world01.txt", 10, 12);
            }
        }
        else if (gp.currentMap == MapType.CAVE_01) {
            // Logic for inside the Cave
        }
    }

    public boolean hit(int col, int row, String reqDirection) {
        boolean hit = false;

        // 1. Get player's current solid area world position
        gp.player.solidArea.x = gp.player.worldX + gp.player.solidArea.x;
        gp.player.solidArea.y = gp.player.worldY + gp.player.solidArea.y;

        // 2. Get event rect's world position (based on the tile col/row passed in)
        eventRect.x = col * gp.tileSize + eventRect.x;
        eventRect.y = row * gp.tileSize + eventRect.y;

        // 3. Check if player's solid area intersects with event rect
        if (gp.player.solidArea.intersects(eventRect)) {
            if (gp.player.direction.name().equalsIgnoreCase(reqDirection) || reqDirection.contentEquals("any")) {
                hit = true;
            }
        }

        // 4. Reset world x/y data to defaults (CRITICAL cleanup step)
        // If you don't do this, the collision box moves forever
        gp.player.solidArea.x = gp.player.solidAreaDefaultX;
        gp.player.solidArea.y = gp.player.solidAreaDefaultY;
        eventRect.x = eventRectDefaultX;
        eventRect.y = eventRectDefaultY;

        return hit;
    }

    public void teleport(MapType targetMap, String mapPath, int col, int row) {

        // 1. UPDATE STATE: Switch the map Enum
        gp.currentMap = targetMap;

        // 2. LOAD MAP: Load the new tile text file
        gp.tileM.loadMap(mapPath);

        // 3. MOVE PLAYER: Teleport player to new coordinates
        gp.player.worldX = gp.tileSize * col;
        gp.player.worldY = gp.tileSize * row;

        // 4. CLEAR OLD ASSETS (Crucial Fix)
        // We must remove the Old Man and Cave Entrance from the array
        // otherwise they will appear in the new map.
        for(int i = 0; i < gp.obj.length; i++) {
            gp.obj[i] = null;
        }
        for(int i = 0; i < gp.npc.length; i++) {
            gp.npc[i] = null;
        }

        // 5. LOAD NEW ASSETS
        // AssetSetter will check 'gp.currentMap' and load the correct items
        gp.aSetter.setObject();
        gp.aSetter.setNPC();
    }
}