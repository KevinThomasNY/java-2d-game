package main;

import java.util.List;

/**
 * Manages map loading, generation, and transitions.
 * Single responsibility: Handle all map-related operations.
 */
public class MapManager {

    // The player arrives on the dock, beside the rowboat
    private static final int ISLAND_SPAWN_COL = 28;
    private static final int ISLAND_SPAWN_ROW = 42;

    // In front of the door he came through
    private static final int LAST_CAVE_SPAWN_COL = 20;
    private static final int LAST_CAVE_SPAWN_ROW = 17;

    private final GamePanel gp;
    private MazeGenerator currentMazeGenerator;

    private int exitCol, exitRow;
    private int keyCol, keyRow;
    private int bootsCol, bootsRow;
    private List<int[]> zombiePositions;

    public MapManager(GamePanel gp) {
        this.gp = gp;
    }

    /**
     * Loads the appropriate map based on MapType.
     */
    public void loadMap(MapType mapType) {
        if (mapType.isMaze()) {
            generateMaze(mapType);
        } else {
            loadStaticMap(mapType);
        }
    }

    /**
     * Generates a random maze for cave levels.
     */
    private void generateMaze(MapType mapType) {
        currentMazeGenerator = new MazeGenerator(
            mapType.getMazeWidth(),
            mapType.getMazeHeight(),
            mapType.getZombieCount()
        );

        int[][] worldMap = currentMazeGenerator.generate(gp.maxWorldCol, gp.maxWorldRow);

        gp.tileM.setMapTiles(worldMap);

        exitCol = currentMazeGenerator.getExitCol();
        exitRow = currentMazeGenerator.getExitRow();
        keyCol = currentMazeGenerator.getKeyCol();
        keyRow = currentMazeGenerator.getKeyRow();
        bootsCol = currentMazeGenerator.getBootsCol();
        bootsRow = currentMazeGenerator.getBootsRow();
        zombiePositions = currentMazeGenerator.getZombiePositions();
    }

    /**
     * Loads a static map from file (for Island and the last cave).
     */
    private void loadStaticMap(MapType mapType) {
        String mapPath = getMapPath(mapType);
        gp.tileM.loadMap(mapPath);
        currentMazeGenerator = null;
    }

    private String getMapPath(MapType mapType) {
        return switch (mapType) {
            case ISLAND -> "/maps/worldV2.txt";
            case LAST_CAVE -> "/maps/lastcave.txt";
            default -> "/maps/worldV2.txt";
        };
    }

    /**
     * Gets the spawn position for the player on the current map.
     */
    public int getSpawnCol(MapType mapType) {
        if (mapType.isMaze() && currentMazeGenerator != null) {
            return currentMazeGenerator.getSpawnCol();
        }
        return mapType.isLastCave() ? LAST_CAVE_SPAWN_COL : ISLAND_SPAWN_COL;
    }

    public int getSpawnRow(MapType mapType) {
        if (mapType.isMaze() && currentMazeGenerator != null) {
            return currentMazeGenerator.getSpawnRow();
        }
        return mapType.isLastCave() ? LAST_CAVE_SPAWN_ROW : ISLAND_SPAWN_ROW;
    }

    public int getExitCol() { return exitCol; }
    public int getExitRow() { return exitRow; }
    public int getKeyCol() { return keyCol; }
    public int getKeyRow() { return keyRow; }
    public int getBootsCol() { return bootsCol; }
    public int getBootsRow() { return bootsRow; }
    public List<int[]> getZombiePositions() { return zombiePositions; }

    public boolean hasExit() {
        return currentMazeGenerator != null;
    }
}
