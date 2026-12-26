package main;

import entity.Entity;
import entity.Player;
import object.SuperObject;
import tile.TileManager;

import javax.swing.JPanel;
import java.awt.*;
import java.util.concurrent.locks.LockSupport;

public class GamePanel extends JPanel implements Runnable {

    //SCREEN SETTINGS
    final int originalTileSize = 16;
    public final int scale = 3;

    public final int tileSize = originalTileSize * scale;
    public final int maxScreenCol = 16;
    public final int maxScreenRow = 12;
    public final int screenWidth = tileSize * maxScreenCol;
    public final int screenHeight = tileSize * maxScreenRow;

    // World Settings
    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;

    public MapType currentMap = MapType.ISLAND;
    public StoryStage storyStage = StoryStage.ARRIVED;

    int FPS = 60;

    TileManager tileM = new TileManager(this);
    public MapManager mapManager = new MapManager(this);
    public KeyHandler keyH = new KeyHandler(this);
    public EventHandler eHandler = new EventHandler(this);
    Sound music = new Sound();
    Sound se = new Sound();

    public CollisionChecker cChecker = new CollisionChecker(this);
    public AssetSetter aSetter = new AssetSetter(this);
    public UI ui = new UI(this);
    RowingScene rowingScene = new RowingScene(this);
    TitleScene titleScene = new TitleScene(this);
    EndingScene endingScene = new EndingScene(this);
    DebugMode debugMode = new DebugMode(this);
    Thread gameThread;
    public Player player = new Player(this,keyH);
    public SuperObject obj[] = new SuperObject[10];
    public Entity npc[] = new Entity[10];
    public Entity monster[] = new Entity[10];

    public GameState gameState;
    public int playFrames = 0; // how long this game has taken, without breaks
    private boolean musicOn = true;
    private int currentMusic;

    public GamePanel(){
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.addMouseListener(new MouseHandler(this));
        this.setFocusable(true);
    }

    public void setupGame(){
        aSetter.setObject();
        aSetter.setNPC();
        aSetter.setMonster();

        playMusic(Sound.ISLAND_MUSIC);
        gameState = GameState.TITLE;
    }

    public void startGameThread(){
        gameThread = new Thread(this);
        gameThread.start();
    }
    
    @Override
    public void run() {

        double drawInterval = 1000000000/FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        while(gameThread != null){

            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;

            lastTime = currentTime;

            if(delta > 1){
                // Update character position
                update();
                // Draw the screen with updated info
                repaint();
                delta--;
            }
            // Short pause so the browser version doesn't freeze
            LockSupport.parkNanos(1_000_000);
        }
    }

    public void update(){
        if(gameState == GameState.TITLE){
            titleScene.update();
        }
        if(gameState == GameState.PLAY){
            playFrames++;
            debugMode.update();
            player.update();
            updateEntities(npc);
            updateEntities(monster);
            eHandler.checkEvent();
        }
        if(gameState == GameState.PAUSE){

        }
        if(gameState == GameState.ROWING){
            rowingScene.update();
        }
        if(gameState == GameState.THE_END){
            updateEntities(npc);
            endingScene.update();
        }
    }

    private void updateEntities(Entity[] entities) {
        for(int i = 0; i < entities.length; i++){
            if(entities[i] != null){
                entities[i].update();
                if(entities[i].gone){
                    entities[i] = null;
                }
            }
        }
    }

    public void paintComponent(Graphics g){

        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;

        long drawStart = startDrawTimer();

        if(gameState == GameState.KNOCKED_OUT){
            player.draw(g2); // alone in the dark
        } else if(gameState == GameState.ROWING){
            rowingScene.draw(g2);
        } else {
            drawGameElements(g2);
        }
        ui.draw(g2);

        endDrawTimer(g2, drawStart);

        g2.dispose();
    }

    private void drawGameElements(Graphics2D g2) {
        tileM.draw(g2);
        drawObjects(g2, false);
        drawEntities(g2, npc);
        drawEntities(g2, monster);
        player.draw(g2);
        tileM.drawWaterOver(g2, player);
        drawObjects(g2, true); // tall objects the player is standing behind
    }

    private void drawObjects(Graphics2D g2, boolean inFrontOfPlayer) {
        for(int i = 0; i < obj.length; i++){
            if(obj[i] != null && obj[i].isInFrontOfPlayer(this) == inFrontOfPlayer){
                obj[i].draw(g2, this);
            }
        }
    }

    private void drawEntities(Graphics2D g2, Entity[] entities) {
        for(Entity entity : entities){
            if(entity != null){
                entity.draw(g2);
                tileM.drawWaterOver(g2, entity);
            }
        }
    }

    private long startDrawTimer() {
        if(keyH.checkDrawTime == true){
            return System.nanoTime();
        }
        return 0;
    }

    private void endDrawTimer(Graphics2D g2, long drawStart) {
        if(keyH.checkDrawTime == true){
            long drawEnd = System.nanoTime();
            long passed = drawEnd - drawStart;

            g2.setColor(Color.white);
            g2.drawString("Draw Time: " + passed, 10, 400);
            System.out.println("Draw Time: "+ passed);
        }
    }

    // The island and the caves each have their own music
    public void playMapMusic(){
        int mapMusic = currentMap.isCave() ? Sound.CAVE_MUSIC : Sound.ISLAND_MUSIC;
        if(mapMusic != currentMusic){
            stopMusic();
            playMusic(mapMusic);
            if(!musicOn){
                stopMusic();
            }
        }
    }

    public void playMusic(int i){
        currentMusic = i;
        music.setFile(i);
        music.play();
        music.loop();
    }
    
    public void stopMusic(){
        music.stop();
    }

    // Carries on from where it stopped, if the player wants music
    public void resumeMusic(){
        if(musicOn){
            music.loop();
        }
    }

    public void toggleMusic(){
        musicOn = !musicOn;
        if(musicOn){
            resumeMusic();
            ui.showMessage("Music on");
        } else {
            stopMusic();
            ui.showMessage("Music off");
        }
    }
    
    public void playSE(int i){
        se.setFile(i);
        se.play();
    }
}
