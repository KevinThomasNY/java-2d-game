package main;

import entity.NPC_OldMan;
import object.OBJ_Boots;
import object.OBJ_Cave;
import object.OBJ_Door;
import object.OBJ_Key;

public class AssetSetter {
    GamePanel gp;

    public AssetSetter(GamePanel gp) {
        this.gp = gp;
    }

    public void setObject() {
        switch (gp.currentMap) {
            case ISLAND -> setIslandObjects();
            case CAVE_01, CAVE_02, CAVE_03 -> setMazeObjects();
        }
    }

    private void setIslandObjects() {
        gp.obj[0] = new OBJ_Cave(gp);
        gp.obj[0].worldX = gp.tileSize * 10;
        gp.obj[0].worldY = gp.tileSize * 10;
    }

    private void setMazeObjects() {
        if (gp.mapManager.hasExit()) {
            gp.obj[0] = new OBJ_Key(gp);
            gp.obj[0].worldX = gp.tileSize * gp.mapManager.getKeyCol();
            gp.obj[0].worldY = gp.tileSize * gp.mapManager.getKeyRow();
            
            gp.obj[1] = new OBJ_Door(gp);
            gp.obj[1].worldX = gp.tileSize * gp.mapManager.getExitCol();
            gp.obj[1].worldY = gp.tileSize * gp.mapManager.getExitRow();

            gp.obj[2] = new OBJ_Boots(gp);
            gp.obj[2].worldX = gp.tileSize * gp.mapManager.getBootsCol();
            gp.obj[2].worldY = gp.tileSize * gp.mapManager.getBootsRow();
        }
    }

    public void setNPC() {
        switch (gp.currentMap) {
            case ISLAND -> {
                gp.npc[0] = new NPC_OldMan(gp);
                gp.npc[0].worldX = gp.tileSize * 21;
                gp.npc[0].worldY = gp.tileSize * 21;
            }
            case CAVE_01, CAVE_02, CAVE_03 -> {
                // No NPCs in caves
            }
        }
    }
}