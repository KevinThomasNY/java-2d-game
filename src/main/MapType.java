package main;

public enum MapType {
    ISLAND(0, false, 0, 0, 0),
    CAVE_01(1, true, 15, 15, 2),
    CAVE_02(2, true, 21, 21, 4),
    CAVE_03(3, true, 31, 31, 7);

    private final int level;
    private final boolean isMaze;
    private final int mazeWidth;
    private final int mazeHeight;
    private final int zombieCount;

    MapType(int level, boolean isMaze, int mazeWidth, int mazeHeight, int zombieCount) {
        this.level = level;
        this.isMaze = isMaze;
        this.mazeWidth = mazeWidth;
        this.mazeHeight = mazeHeight;
        this.zombieCount = zombieCount;
    }

    public int getLevel() { return level; }
    public boolean isMaze() { return isMaze; }
    public int getMazeWidth() { return mazeWidth; }
    public int getMazeHeight() { return mazeHeight; }
    public int getZombieCount() { return zombieCount; }

    public MapType getNextMap() {
        return switch (this) {
            case ISLAND -> CAVE_01;
            case CAVE_01 -> CAVE_02;
            case CAVE_02 -> CAVE_03;
            case CAVE_03 -> ISLAND;  // Back to island after completing all caves
        };
    }

    public boolean isLastCave() {
        return this == CAVE_03;
    }
}
