package main;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;

public class Sound {
    Clip clip;
    URL soundURL[] = new URL[30];

    // Browser version only: index.html sets "web" and plays the sounds
    static final boolean WEB = Boolean.getBoolean("web");
    static native void webSound(String action, int i);
    int webFile;

    public Sound(){
        soundURL[0] = getClass().getResource("/sound/BlueBoyAdventure.wav");
        soundURL[1] = getClass().getResource("/sound/coin.wav");
        soundURL[2] = getClass().getResource("/sound/powerup.wav");
        soundURL[3] = getClass().getResource("/sound/unlock.wav");
        soundURL[4] = getClass().getResource("/sound/fanfare.wav");
        soundURL[5] = getClass().getResource("/sound/chipwall.wav");
    }

    public void setFile(int i){
        if(WEB){ webFile = i; return; }
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
            clip = AudioSystem.getClip();
            clip.open(ais);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void play(){
        if(WEB){ webSound("play", webFile); return; }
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
