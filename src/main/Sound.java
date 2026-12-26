package main;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;

public class Sound {
    public static final int ISLAND_MUSIC = 0;
    public static final int FANFARE = 4;
    public static final int SWING = 6;
    public static final int HIT = 7;
    public static final int HURT = 8;
    public static final int CAVE_MUSIC = 9;
    public static final int BARK = 10;
    public static final int FAR_BARK = 11;
    public static final int[] GROANS = {12, 13, 14, 15};
    public static final int ZOMBIE_FALL = 16;

    Clip clip;
    Clip clips[] = new Clip[30]; // opened once, then played again and again
    URL soundURL[] = new URL[30];

    // Browser version only: index.html sets "web" and plays the sounds
    static final boolean WEB = Boolean.getBoolean("web");
    static native void webSound(String action, int i);
    int webFile;

    public Sound(){
        soundURL[ISLAND_MUSIC] = getClass().getResource("/sound/BlueBoyAdventure.wav");
        soundURL[1] = getClass().getResource("/sound/coin.wav");
        soundURL[2] = getClass().getResource("/sound/powerup.wav");
        soundURL[3] = getClass().getResource("/sound/unlock.wav");
        soundURL[FANFARE] = getClass().getResource("/sound/fanfare.wav");
        soundURL[5] = getClass().getResource("/sound/chipwall.wav");
        soundURL[SWING] = getClass().getResource("/sound/swing.wav");
        soundURL[HIT] = getClass().getResource("/sound/hit.wav");
        soundURL[HURT] = getClass().getResource("/sound/hurt.wav");
        soundURL[CAVE_MUSIC] = getClass().getResource("/sound/caves.wav");
        soundURL[BARK] = getClass().getResource("/sound/bark.wav");
        soundURL[FAR_BARK] = getClass().getResource("/sound/farbark.wav");
        soundURL[12] = getClass().getResource("/sound/groan.wav");
        soundURL[13] = getClass().getResource("/sound/groan2.wav");
        soundURL[14] = getClass().getResource("/sound/groan3.wav");
        soundURL[15] = getClass().getResource("/sound/groan4.wav");
        soundURL[ZOMBIE_FALL] = getClass().getResource("/sound/zombiefall.wav");
    }

    public void setFile(int i){
        if(WEB){ webFile = i; return; }
        try {
            if(clips[i] == null){
                AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
                clips[i] = AudioSystem.getClip();
                clips[i].open(ais);
            }
            clip = clips[i];
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void play(){
        if(WEB){ webSound("play", webFile); return; }
        clip.setFramePosition(0);
        clip.start();
    }
    public void loop(){
        if(WEB){ webSound("loop", webFile); return; }
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }
    public void stop(){
        if(WEB){ webSound("stop", webFile); return; }
        clip.stop();
    }
}
