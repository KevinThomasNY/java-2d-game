package main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Generates random mazes using the Recursive Backtracking algorithm.
 * Then opens a few rooms, so there is space to move around.
 */
public class MazeGenerator {

    private static final int WALL = 40;   // Wall tile index
    private static final int PATH = 39;   // Earth/floor tile index

    // Open rooms
    private static final int TILES_PER_ROOM = 75; // one room for every 75 tiles of maze
    private static final int[] ROOM_WIDTHS = {3, 5};
    private static final int ROOM_HEIGHT = 3;

    // Zombies start at least this many tiles away
    private static final int ZOMBIE_DISTANCE_TO_SPAWN = 7;
    private static final int ZOMBIE_DISTANCE_TO_KEY = 3;

    private final int width;
    private final int height;
    private final int[][] maze;
    private final Random random;

    // Player spawn and exit positions (in world coordinates after toWorldMap)
    private int spawnCol, spawnRow;
    private int exitCol, exitRow;
    private int keyCol, keyRow;
    private int bootsCol, bootsRow;
    private final int zombieCount;
    private final List<int[]> zombiePositions = new ArrayList<>();
    
    // Door position (adjacent to exit, blocking access)
    private int doorCol, doorRow;

    public MazeGenerator(int width, int height, int zombieCount) {
        // Ensure odd dimensions for proper maze generation
        this.width = (width % 2 == 0) ? width + 1 : width;
        this.height = (height % 2 == 0) ? height + 1 : height;
        this.maze = new int[this.width][this.height];
        this.random = new Random();
        this.zombieCount = zombieCount;
    }

    /**
     * Generates a new maze and returns it as a world map.
     */
    public int[][] generate(int worldWidth, int worldHeight) {
        // Fill with walls
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                maze[x][y] = WALL;
            }
        }

        // Start carving from (1,1)
        carve(1, 1);
        openRooms();

        // Set spawn point (top-left area)
        spawnCol = 1;
        spawnRow = 1;
        maze[spawnCol][spawnRow] = PATH;

        // Set exit point (bottom-right area)
        exitCol = width - 2;
        exitRow = height - 2;
        maze[exitCol][exitRow] = PATH;

        ensureExitAccessible();
        placeItems();

        return toWorldMap(worldWidth, worldHeight);
    }

    private void openRooms() {
        int roomCount = width * height / TILES_PER_ROOM;

        for (int i = 0; i < roomCount; i++) {
            int roomWidth = ROOM_WIDTHS[random.nextInt(ROOM_WIDTHS.length)];
            int roomCol = randomRoomStart(width, roomWidth);
            int roomRow = randomRoomStart(height, ROOM_HEIGHT);

            for (int x = roomCol; x < roomCol + roomWidth; x++) {
                for (int y = roomRow; y < roomRow + ROOM_HEIGHT; y++) {
                    maze[x][y] = PATH;
                }
            }
        }
    }

    /**
     * Rooms start on a corridor (odd numbers) and stay clear of the exit side.
     */
    private int randomRoomStart(int mazeSize, int roomSize) {
        return 1 + 2 * random.nextInt((mazeSize - 1 - roomSize) / 2);
    }

    private void placeItems() {
        // Find the door position (the tile adjacent to exit that connects to the rest of the maze)
        findDoorPosition();
        
        // Use BFS to find all tiles reachable from spawn WITHOUT passing through the door
        java.util.Set<Long> reachableWithoutDoor = findReachableTilesWithoutDoor();
        
        // Collect valid path tiles for item placement
        java.util.List<int[]> validTiles = new java.util.ArrayList<>();

        for (int x = 1; x < width - 1; x++) {
            for (int y = 1; y < height - 1; y++) {
                if (maze[x][y] == PATH) {
                    // Skip spawn, exit, and door positions
                    if ((x == spawnCol && y == spawnRow) ||
                            (x == exitCol && y == exitRow) ||
                            (x == doorCol && y == doorRow)) {
                        continue;
                    }
                    
                    // Only include tiles reachable without passing through the door
                    if (reachableWithoutDoor.contains(posToKey(x, y))) {
                        validTiles.add(new int[]{x, y});
                    }
                }
            }
        }

        // Place key
        if (!validTiles.isEmpty()) {
            int[] keyPos = validTiles.get(random.nextInt(validTiles.size()));
            keyCol = keyPos[0];
            keyRow = keyPos[1];
            validTiles.removeIf(pos -> pos[0] == keyCol && pos[1] == keyRow);
        } else {
            // Fallback: place key at spawn if no valid tiles (shouldn't happen)
            keyCol = spawnCol;
            keyRow = spawnRow;
        }

        // Place boots
        if (!validTiles.isEmpty()) {
            int[] bootsPos = validTiles.get(random.nextInt(validTiles.size()));
            bootsCol = bootsPos[0];
            bootsRow = bootsPos[1];
        } else {
            // Fallback: place boots at spawn
            bootsCol = spawnCol;
            bootsRow = spawnRow;
        }

        placeZombies(validTiles);
    }

    private void placeZombies(List<int[]> validTiles) {
        validTiles.removeIf(pos -> distance(pos, spawnCol, spawnRow) < ZOMBIE_DISTANCE_TO_SPAWN
                || distance(pos, keyCol, keyRow) < ZOMBIE_DISTANCE_TO_KEY);
        Collections.shuffle(validTiles, random);

        int count = Math.min(zombieCount, validTiles.size());
        zombiePositions.addAll(validTiles.subList(0, count));
    }

    private int distance(int[] pos, int col, int row) {
        return Math.abs(pos[0] - col) + Math.abs(pos[1] - row);
    }
    
    /**
     * Finds the door position - the tile adjacent to exit that leads to the maze.
     */
    private void findDoorPosition() {
        doorCol = exitCol;
        doorRow = exitRow;
        
        for (Direction dir : Direction.values()) {
            int adjX = exitCol + dir.dx;
            int adjY = exitRow + dir.dy;
            if (isInBounds(adjX, adjY) && maze[adjX][adjY] == PATH) {
                doorCol = adjX;
                doorRow = adjY;
                return;
            }
        }
    }
    
    /**
     * Uses BFS to find all tiles reachable from spawn without passing through the door tile.
     */
    private java.util.Set<Long> findReachableTilesWithoutDoor() {
        java.util.Set<Long> visited = new java.util.HashSet<>();
        java.util.Queue<int[]> queue = new java.util.LinkedList<>();
        
        queue.add(new int[]{spawnCol, spawnRow});
        visited.add(posToKey(spawnCol, spawnRow));
        
        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int x = current[0];
            int y = current[1];
            
            for (Direction dir : Direction.values()) {
                int nx = x + dir.dx;
                int ny = y + dir.dy;
                
                // Skip if out of bounds, already visited, is a wall, or is the door position
                if (!isInBounds(nx, ny)) continue;
                if (visited.contains(posToKey(nx, ny))) continue;
                if (maze[nx][ny] != PATH) continue;
                if (nx == doorCol && ny == doorRow) continue;  // Don't pass through door
                
                visited.add(posToKey(nx, ny));
                queue.add(new int[]{nx, ny});
            }
        }
        
        return visited;
    }
    
    /**
     * Converts x,y coordinates to a unique long key for set storage.
     */
    private long posToKey(int x, int y) {
        return ((long) x << 32) | (y & 0xFFFFFFFFL);
    }

    private void carve(int x, int y) {
        maze[x][y] = PATH;

        List<Direction> directions = new ArrayList<>(List.of(Direction.values()));
        Collections.shuffle(directions, random);

        for (Direction dir : directions) {
            int nx = x + dir.dx * 2;
            int ny = y + dir.dy * 2;

            if (isInBounds(nx, ny) && maze[nx][ny] == WALL) {
                maze[x + dir.dx][y + dir.dy] = PATH;
                carve(nx, ny);
            }
        }
    }

    private boolean isInBounds(int x, int y) {
        return x > 0 && x < width - 1 && y > 0 && y < height - 1;
    }

    private void ensureExitAccessible() {
        if (maze[exitCol][exitRow] == WALL) {
            maze[exitCol][exitRow] = PATH;
        }

        for (Direction dir : Direction.values()) {
            int adjX = exitCol + dir.dx;
            int adjY = exitRow + dir.dy;
            if (isInBounds(adjX, adjY) && maze[adjX][adjY] == PATH) {
                return; // Exit already accessible
            }
        }

        // Carve access to exit
        for (Direction dir : Direction.values()) {
            int adjX = exitCol + dir.dx;
            int adjY = exitRow + dir.dy;
            if (isInBounds(adjX, adjY)) {
                maze[adjX][adjY] = PATH;
                break;
            }
        }
    }

    private int[][] toWorldMap(int worldWidth, int worldHeight) {
        int[][] worldMap = new int[worldWidth][worldHeight];

        // Fill entire world with walls
        for (int x = 0; x < worldWidth; x++) {
            for (int y = 0; y < worldHeight; y++) {
                worldMap[x][y] = WALL;
            }
        }

        // Center the maze in the world
        int offsetX = (worldWidth - width) / 2;
        int offsetY = (worldHeight - height) / 2;

        // Copy maze into world
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (offsetX + x >= 0 && offsetX + x < worldWidth &&
                    offsetY + y >= 0 && offsetY + y < worldHeight) {
                    worldMap[offsetX + x][offsetY + y] = maze[x][y];
                }
            }
        }

        // Update spawn and exit to world coordinates
        spawnCol += offsetX;
        spawnRow += offsetY;
        exitCol += offsetX;
        exitRow += offsetY;
        keyCol += offsetX;
        keyRow += offsetY;
        bootsCol += offsetX;
        bootsRow += offsetY;
        for (int[] pos : zombiePositions) {
            pos[0] += offsetX;
            pos[1] += offsetY;
        }

        return worldMap;
    }

    public int getSpawnCol() { return spawnCol; }
    public int getSpawnRow() { return spawnRow; }
    public int getExitCol() { return exitCol; }
    public int getExitRow() { return exitRow; }
    public int getKeyCol() { return keyCol; }
    public int getKeyRow() { return keyRow; }
    public int getBootsCol() { return bootsCol; }
    public int getBootsRow() { return bootsRow; }
    public List<int[]> getZombiePositions() { return zombiePositions; }

    private enum Direction {
        UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

        final int dx, dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
    }
}
