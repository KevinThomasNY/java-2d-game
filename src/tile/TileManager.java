package tile;

import entity.Entity;
import main.GamePanel;
import main.UtilityTool;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class TileManager {
    GamePanel gp;
    public Tile[] tile;
    public int mapTileNum[][];

    public TileManager(GamePanel gp) {
        this.gp = gp;

        tile = new Tile[80];
        mapTileNum = new int[gp.maxWorldCol][gp.maxWorldRow];

        getTileImage();
        loadMap("/maps/worldV2.txt");
    }

    /**
     * Sets the map tiles directly from a 2D array (for generated mazes).
     */
    public void setMapTiles(int[][] tiles) {
        for (int col = 0; col < gp.maxWorldCol && col < tiles.length; col++) {
            for (int row = 0; row < gp.maxWorldRow && row < tiles[col].length; row++) {
                mapTileNum[col][row] = tiles[col][row];
            }
        }
    }

    public void getTileImage() {
            //Placeholder
            setup(0, "grass00", false);
            setup(1, "grass00", false);
            setup(2, "grass00", false);
            setup(3, "grass00", false);
            setup(4, "grass00", false);
            setup(5, "grass00", false);
            setup(6, "grass00", false);
            setup(7, "grass00", false);
            setup(8, "grass00", false);
            setup(9, "grass00", false);

            setup(10, "grass00", false);
            setup(11, "grass01", false);
            setup(12, "water00", true);
            setup(13, "water01", true);
            setup(14, "water02", true);
            setup(15, "water03", true);
            setup(16, "water04", true);
            setup(17, "water05", true);
            setup(18, "water06", true);
            setup(19, "water07", true);
            setup(20, "water08", true);
            setup(21, "water09", true);
            setup(22, "water10", true);
            setup(23, "water11", true);
            setup(24, "water12", true);
            setup(25, "water13", true);
            setup(26, "road00", false);
            setup(27, "road01", false);
            setup(28, "road02", false);
            setup(29, "road03", false);
            setup(30, "road04", false);
            setup(31, "road05", false);
            setup(32, "road06", false);
            setup(33, "road07", false);
            setup(34, "road08", false);
            setup(35, "road09", false);
            setup(36, "road10", false);
            setup(37, "road11", false);
            setup(38, "road12", false);
            setup(39, "earth", false);
            setup(40, "wall", true);
            setup(41, "tree", true);
            setup(42, "dock00", false);
            setup(43, "dock01", false);
            setup(44, "dock02", false);
            setup(45, "dock03", false);
            setup(46, "water14", true);
            setup(47, "water15", true);

            // Pond: same images as the sea, but you can swim in it
            setupSwimmable(48, "water02");
            setupSwimmable(49, "water03");
            setupSwimmable(50, "water04");
            setupSwimmable(51, "water05");
            setupSwimmable(52, "water00");
            setupSwimmable(53, "water06");
            setupSwimmable(54, "water07");
            setupSwimmable(55, "water08");
            setupSwimmable(56, "water09");

            // Last cave
            setup(57, "torch", true);
            setup(58, "earth01", false);
            setup(59, "cavedock", false);
            setup(60, "cavewater02", true);
            setup(61, "cavewater03", true);
            setup(62, "cavewater04", true);
            setup(63, "cavewater05", true);
            setup(64, "cavewater06", true);
            setup(65, "cavewater12", true);
            setup(66, "cavewater13", true);
    }

    private void setupSwimmable(int index, String imageName) {
        setup(index, imageName, false);
        tile[index].waterOverlay = new UtilityTool().createWaterOverlay(tile[index].image);
    }

    public void setup(int index, String imageName, boolean collision) {
        UtilityTool uTool = new UtilityTool();

        try {
            tile[index] = new Tile();
            tile[index].image = ImageIO.read(getClass().getClassLoader().getResourceAsStream("tiles/" + imageName + ".png"));
            tile[index].image = uTool.scaleImage(tile[index].image, gp.tileSize, gp.tileSize);
            tile[index].collision = collision;
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    public void loadMap(String filePath) {
        try {
            InputStream is = getClass().getResourceAsStream(filePath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));

            int col = 0;
            int row = 0;

            while (col < gp.maxWorldCol && row < gp.maxWorldRow) {
                String line = br.readLine();
                while (col < gp.maxWorldCol) {
                    String numbers[] = line.split(" ");
                    int num = Integer.parseInt(numbers[col]);

                    mapTileNum[col][row] = num;
                    col++;
                }
                if (col == gp.maxWorldCol) {
                    col = 0;
                    row++;
                }
            }
            br.close();
        } catch (Exception e) {

        }
    }

    /**
     * Draws see-through water over the lower half of an entity that is swimming.
     */
    public void drawWaterOver(Graphics2D g2, Entity entity) {
        int waterLine = entity.worldY + gp.tileSize / 2;
        int right = entity.worldX + gp.tileSize - 1;
        int bottom = entity.worldY + gp.tileSize - 1;
        int offsetX = gp.player.screenX - gp.player.worldX;
        int offsetY = gp.player.screenY - gp.player.worldY;

        Shape oldClip = g2.getClip();
        g2.clipRect(entity.worldX + offsetX, waterLine + offsetY, gp.tileSize, gp.tileSize / 2);
        for (int col = entity.worldX / gp.tileSize; col <= right / gp.tileSize; col++) {
            for (int row = waterLine / gp.tileSize; row <= bottom / gp.tileSize; row++) {
                BufferedImage water = tile[mapTileNum[col][row]].waterOverlay;
                if (water != null) {
                    g2.drawImage(water, col * gp.tileSize + offsetX, row * gp.tileSize + offsetY, null);
                }
            }
        }
        g2.setClip(oldClip);
    }

    public void draw(Graphics2D g2) {
        int worldCol = 0;
        int worldRow = 0;

        while (worldCol < gp.maxWorldCol && worldRow < gp.maxWorldRow) {
            int tileNum = mapTileNum[worldCol][worldRow];

            int worldX = worldCol * gp.tileSize;
            int worldY = worldRow * gp.tileSize;
            int screenX = worldX - gp.player.worldX + gp.player.screenX;
            int screenY = worldY - gp.player.worldY + gp.player.screenY;
            if (worldX + gp.tileSize > gp.player.worldX - gp.player.screenX && worldX - gp.tileSize < gp.player.worldX + gp.player.screenX && worldY + gp.tileSize > gp.player.worldY - gp.player.screenY && worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {
                g2.drawImage(tile[tileNum].image, screenX, screenY, null);
            }
            worldCol++;


            if (worldCol == gp.maxWorldCol) {
                worldCol = 0;
                worldRow++;
            }
        }
    }
}
