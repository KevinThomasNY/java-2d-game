package tile;

import java.awt.image.BufferedImage;

public class Tile {
    public BufferedImage image;
    public BufferedImage waterOverlay; // only for water you can swim in
    public boolean collision = false;
}
