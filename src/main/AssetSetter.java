package main;

import entity.NPC_OldMan;
import object.OBJ_Cave;

public class AssetSetter {
    GamePanel gp;
    public AssetSetter(GamePanel gp){
        this.gp = gp;
    }

    public void setObject(){

        // Determine what objects to load based on the current map
        switch(gp.currentMap) {

            case ISLAND:
                // Only draw the Cave Entrance if we are on the Island
                gp.obj[0] = new OBJ_Cave(gp);
                gp.obj[0].worldX = gp.tileSize * 10;
                gp.obj[0].worldY = gp.tileSize * 10;
                break;

            case CAVE_01:
                // Do NOT draw the cave entrance inside the cave.
                // Leave this empty, or add a chest here later.
                break;
        }
    }

    public void setNPC(){

        switch(gp.currentMap) {

            case ISLAND:
                // Old Man is only on the Island
                gp.npc[0] = new NPC_OldMan(gp);
                gp.npc[0].worldX = gp.tileSize * 21;
                gp.npc[0].worldY = gp.tileSize * 21;
                break;

            case CAVE_01:
                // No NPCs in the cave
                break;
        }
    }
}