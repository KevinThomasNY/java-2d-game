package main;

import entity.Entity;
import entity.MON_Zombie;
import entity.NPC_Dog;
import entity.NPC_OldMan;
import object.OBJ_Barrel;
import object.OBJ_Boat;
import object.OBJ_Bone;
import object.OBJ_Boots;
import object.OBJ_Cave;
import object.OBJ_Chest;
import object.OBJ_DogHouse;
import object.OBJ_Door;
import object.OBJ_Exit;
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

    // Behind the player, when they come home by boat
    private static final int DOG_HOME_COL = 28;
    private static final int DOG_HOME_ROW = 43;

    // Everyone at home, when the story ends
    public static final int WIZARD_HOME_COL = 11;
    private static final int WIZARD_HOME_ROW = 34;
    private static final int DOG_REST_COL = 10;
    private static final int DOG_REST_ROW = 33;
    private static final int BONE_COL = 10;
    private static final int BONE_ROW = 34;

    // Last cave: the way in, Biscuit's treasure and the boat home
    private static final int CAVE_DOOR_COL = 20;
    private static final int CAVE_DOOR_ROW = 16;
    public static final int CHEST_COL = 29;
    private static final int CHEST_ROW = 18;
    private static final int DOG_COL = 27;
    private static final int DOG_ROW = 19;
    private static final int CAVE_BOAT_COL = 26;
    private static final int CAVE_BOAT_ROW = 23;

    GamePanel gp;

    public AssetSetter(GamePanel gp) {
        this.gp = gp;
    }

    public void setObject() {
        switch (gp.currentMap) {
            case ISLAND -> setIslandObjects();
            case CAVE_01, CAVE_02, CAVE_03 -> setMazeObjects();
            case LAST_CAVE -> setLastCaveObjects();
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
        if (gp.storyStage == StoryStage.HOME) {
            placeObject(7, new OBJ_Bone(gp), BONE_COL, BONE_ROW);
        }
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

    private void setLastCaveObjects() {
        placeObject(0, new OBJ_Exit(gp), CAVE_DOOR_COL, CAVE_DOOR_ROW);
        placeObject(1, new OBJ_Chest(gp), CHEST_COL, CHEST_ROW);
        placeObject(2, new OBJ_Boat(gp), CAVE_BOAT_COL, CAVE_BOAT_ROW);
    }

    public void setNPC() {
        switch (gp.currentMap) {
            case ISLAND -> setIslandNPC();
            case LAST_CAVE -> placeNPC(0, new NPC_Dog(gp), DOG_COL, DOG_ROW);
            case CAVE_01, CAVE_02, CAVE_03 -> {
                // No NPCs in the mazes
            }
        }
    }

    private void setIslandNPC() {
        if (gp.storyStage == StoryStage.HOME) {
            placeNPC(0, new NPC_OldMan(gp), WIZARD_HOME_COL, WIZARD_HOME_ROW);
            gp.npc[0].direction = Direction.RIGHT;
            placeNPC(1, new NPC_Dog(gp), DOG_REST_COL, DOG_REST_ROW);
            return;
        }
        placeNPC(0, new NPC_OldMan(gp), WIZARD_COL, WIZARD_ROW);
        if (gp.storyStage == StoryStage.DOG_FOUND) {
            placeNPC(1, new NPC_Dog(gp), DOG_HOME_COL, DOG_HOME_ROW);
        }
    }

    private void placeNPC(int index, Entity npc, int col, int row) {
        npc.worldX = gp.tileSize * col;
        npc.worldY = gp.tileSize * row;
        gp.npc[index] = npc;
    }

    public void setMonster() {
        switch (gp.currentMap) {
            case ISLAND, LAST_CAVE -> {
                // No monsters here
            }
            case CAVE_01, CAVE_02, CAVE_03 -> {
                if (gp.debugMode.zombiesOn) {
                    setZombies();
                }
            }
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
