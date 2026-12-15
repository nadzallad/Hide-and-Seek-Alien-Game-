/*=========================================================================
   + Filename  : AudioPlayer.java
   + Programmer: Nadzalla Diva Asmara Sutedja
   + Date      : 2025-24-12
   + Email     : nadzallad@upi.edu
   + Description: Utility class for handling audio in the game.
                  Provides methods to play and stop background music (BGM) 
                  and sound effects (SFX). Includes caching for SFX to 
                  avoid reloading files repeatedly, improving performance.

                  Features:
                  - playBGM(path): plays background music in a continuous loop
                  - stopBGM(): stops the currently playing background music
                  - playSFX(path): plays a sound effect once, using cache if available
==========================================================================*/

package util;

import javax.sound.sampled.*;
import java.io.File;
import java.util.HashMap;

public class AudioPlayer {

    // Background music clip
    private static Clip bgmClip;

    // Cache for sound effects to avoid reloading every time
    private static final HashMap<String, Clip> sfxCache = new HashMap<>();

/*
     BACKGROUND MUSIC
*/
    // Play background music from a file path
    public static void playBGM(String path) {
        stopBGM(); // Stop previous BGM if any
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(new File(path));
            bgmClip = AudioSystem.getClip();
            bgmClip.open(ais);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY); // Loop indefinitely
            bgmClip.start();
        } catch (Exception e) {
            System.out.println("BGM error: " + e.getMessage());
        }
    }

    // Stop the currently playing background music
    public static void stopBGM() {
        if (bgmClip != null) {
            bgmClip.stop();
            bgmClip.close();
        }
    }

/*
    SOUND EFFECTS 
*/
    // Play a sound effect from a file path
    public static void playSFX(String path) {
        try {
            Clip clip = sfxCache.get(path); // Check if clip is already loaded
            if (clip == null) {
                AudioInputStream ais = AudioSystem.getAudioInputStream(new File(path));
                clip = AudioSystem.getClip();
                clip.open(ais);
                sfxCache.put(path, clip); // Cache for future use
            }

            // Reset and play the sound
            if (clip.isRunning()) clip.stop(); // Stop if already playing
            clip.setFramePosition(0); // Reset to the beginning
            clip.start();

        } catch (Exception e) {
            System.out.println("SFX error: " + e.getMessage());
        }
    }
}
