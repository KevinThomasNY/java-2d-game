package main;

import entity.MON_Zombie;
import entity.NPC_OldMan;
import object.OBJ_Barrel;
import object.OBJ_Boat;
import object.OBJ_Boots;
import object.OBJ_Cave;
import object.OBJ_DogHouse;
import object.OBJ_Door;
import object.OBJ_FishRack;
import object.OBJ_Hut;
import object.OBJ_Key;
import object.OBJ_Sword;
import object.OBJ_Well;
import object.SuperObject;

public class AssetSetter {
    // Rowboat moored beside the dock
    private static final int BOAT_COL = 29;
    private static final int BOAT_ROW = 42;

    // Fishing corner on the south west shore
    private static final int BARREL_COL = 20;
    private static final int BARREL_ROW = 42;
    private static final int FISH_RACK_COL = 21;
    private static final int FISH_RACK_ROW = 42;

    // Wishing well in the north east square
    private static final int WELL_COL = 37;
    private static final int WELL_ROW = 8;

    // Old wizard's home, kept below the path to the cave
    private static final int HUT_COL = 11;
    private static final int HUT_ROW = 31;
    private static final int DOG_HOUSE_COL = 9;
    private static final int DOG_HOUSE_ROW = 33;

    // Wizard's sword, in front of his door
    private static final int SWORD_COL = 12;
    private static final int SWORD_ROW = 34;

    // Old wizard, waiting at the crossroads
    private static final int WIZARD_COL = 23;
    private static final int WIZARD_ROW = 20;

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

        placeObject(1, new OBJ_Boat(gp), BOAT_COL, BOAT_ROW);
        placeObject(2, new OBJ_Barrel(gp), BARREL_COL, BARREL_ROW);
        placeObject(3, new OBJ_FishRack(gp), FISH_RACK_COL, FISH_RACK_ROW);
        placeObject(4, new OBJ_Well(gp), WELL_COL, WELL_ROW);
        placeObject(5, new OBJ_Hut(gp), HUT_COL, HUT_ROW);
        placeObject(6, new OBJ_DogHouse(gp), DOG_HOUSE_COL, DOG_HOUSE_ROW);
    }

    public void setSword() {
        placeObject(7, new OBJ_Sword(gp), SWORD_COL, SWORD_ROW);
    }

    private void placeObject(int index, SuperObject object, int col, int row) {
        object.worldX = gp.tileSize * col;
        object.worldY = gp.tileSize * row;
        gp.obj[index] = object;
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
                gp.npc[0].worldX = gp.tileSize * WIZARD_COL;
                gp.npc[0].worldY = gp.tileSize * WIZARD_ROW;
            }
            case CAVE_01, CAVE_02, CAVE_03 -> {
                // No NPCs in caves
            }
        }
    }

    public void setMonster() {
        switch (gp.currentMap) {
            case ISLAND -> {
                // No monsters on the island
            }
            case CAVE_01, CAVE_02, CAVE_03 -> setZombies();
        }
    }

    private void setZombies() {
        int index = 0;
        for (int[] position : gp.mapManager.getZombiePositions()) {
            gp.monster[index] = new MON_Zombie(gp);
            gp.monster[index].worldX = gp.tileSize * position[0];
            gp.monster[index].worldY = gp.tileSize * position[1];
            index++;
        }
    }
}
