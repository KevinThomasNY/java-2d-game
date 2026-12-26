package object;

import main.GamePanel;
import main.GameState;
import main.StoryStage;

import java.awt.*;

public class OBJ_Hut extends SuperObject{
    // The smoke, in pixels of the hut picture
    private static final int CHIMNEY_X = 35;
    private static final int CHIMNEY_Y = 1;
    private static final int SMOKE_HEIGHT = 15;
    private static final int THICK_HEIGHT = 5; // above this the smoke is only one pixel wide
    private static final int SMOKE_RGB = 0xE1E1D7;
    private static final int SMOKE_ALPHA = 127;
    private static final double WAVE_SIZE = 0.55;
    private static final double SWAY_SPEED = 0.05;
    private static final double SWAY_BOTTOM = 0.3;
    private static final double SWAY_TOP = 2.1;
    private static final double WIND = 2.5; // how far the top drifts to the right

    private int smokeFrame = 0;

    public OBJ_Hut(GamePanel gp){
        name = "Hut";
        setup(gp, "/objects/hut.png", 3, 3);
        openTop(gp.tileSize / 2);
        collision = true;
    }

    @Override
    public String getDescription(StoryStage stage){
        if(stage == StoryStage.ARRIVED){
            return "Nobody is home, but the light\nis on.";
        }
        return stage.foundDog()
            ? "The light is on, and something\nsmells good. Dinner for three!"
            : "Nobody is home. The light is on,\nso Biscuit can find his way.";
    }

    @Override
    public void draw(Graphics2D g2, GamePanel gp){
        super.draw(g2, gp);
        if(gp.gameState != GameState.PAUSE){
            smokeFrame++;
        }
        drawSmoke(g2, gp);
    }

    /**
     * A thin line of smoke that sways, drifts to the right and fades as it rises.
     */
    private void drawSmoke(Graphics2D g2, GamePanel gp){
        int screenX = worldX - gp.player.worldX + gp.player.screenX;
        int screenY = worldY - gp.player.worldY + gp.player.screenY;
        for(int i = 0; i < SMOKE_HEIGHT; i++){
            double rise = (double) i / SMOKE_HEIGHT; // 0 at the chimney, almost 1 at the top
            double sway = SWAY_BOTTOM + (SWAY_TOP - SWAY_BOTTOM) * rise;
            double wave = Math.sin(i * WAVE_SIZE - smokeFrame * SWAY_SPEED);
            int x = CHIMNEY_X + (int) Math.round(wave * sway + WIND * rise);
            int y = CHIMNEY_Y - 1 - i;
            int width = i < THICK_HEIGHT ? 2 : 1;
            int alpha = (int) (SMOKE_ALPHA * (1 - rise));

            g2.setColor(new Color(alpha << 24 | SMOKE_RGB, true));
            g2.fillRect(screenX + x * gp.scale, screenY + y * gp.scale, width * gp.scale, gp.scale);
        }
    }
}
