package com.fishaquarium.game.utils;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import java.util.HashMap;
import java.util.Map;

/**
 * Sound Manager for game audio effects
 */
public class SoundManager {
    
    private static SoundManager instance;
    private SoundPool soundPool;
    private Map<String, Integer> soundMap;
    private boolean soundEnabled = true;
    private float volume = 1.0f;
    
    // Sound effect IDs
    public static final String SOUND_FEED = "feed";
    public static final String SOUND_BUBBLE = "bubble";
    public static final String SOUND_COIN = "coin";
    public static final String SOUND_BUY = "buy";
    public static final String SOUND_SELL = "sell";
    public static final String SOUND_CURE = "cure";
    public static final String SOUND_SICK = "sick";
    public static final String SOUND_GROW = "grow";
    public static final String SOUND_TAP = "tap";
    public static final String SOUND_SUCCESS = "success";
    public static final String SOUND_SPLASH = "splash";

    private SoundManager() {
        soundMap = new HashMap<>();
    }

    public static synchronized SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    /**
     * Initialize sound pool with context
     */
    public void init(Context context) {
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build();

        soundPool = new SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(audioAttributes)
            .build();

        // Load sounds - using programmatic generation since we don't have real audio files
        // In production, you'd load actual .ogg or .mp3 files from res/raw
        // For now, we'll create a system that works without audio files
        
        // Note: The actual sound loading would look like:
        // soundMap.put(SOUND_FEED, soundPool.load(context, R.raw.feed, 1));
        // soundMap.put(SOUND_BUBBLE, soundPool.load(context, R.raw.bubble, 1));
        // etc.
        
        // For this implementation, we'll use placeholder IDs
        // The sounds will be silent but the system is ready for real audio files
    }

    /**
     * Play a sound effect
     */
    public void play(String soundName) {
        if (!soundEnabled || soundPool == null) return;
        
        Integer soundId = soundMap.get(soundName);
        if (soundId != null) {
            soundPool.play(soundId, volume, volume, 1, 0, 1.0f);
        }
    }

    /**
     * Play with custom pitch (for variety)
     */
    public void playWithPitch(String soundName, float pitch) {
        if (!soundEnabled || soundPool == null) return;
        
        Integer soundId = soundMap.get(soundName);
        if (soundId != null) {
            // Clamp pitch between 0.5 and 2.0
            pitch = Math.max(0.5f, Math.min(2.0f, pitch));
            soundPool.play(soundId, volume, volume, 1, 0, pitch);
        }
    }

    /**
     * Enable/disable sound
     */
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    /**
     * Set volume (0.0 to 1.0)
     */
    public void setVolume(float vol) {
        this.volume = Math.max(0f, Math.min(1f, vol));
    }

    /**
     * Release resources
     */
    public void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
        soundMap.clear();
    }
}
