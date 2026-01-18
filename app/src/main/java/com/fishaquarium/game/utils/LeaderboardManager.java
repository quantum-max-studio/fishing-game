package com.fishaquarium.game.utils;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.android.gms.games.PlayGames;
import com.google.android.gms.games.PlayGamesSdk;
import com.google.android.gms.games.GamesSignInClient;
import com.google.android.gms.games.LeaderboardsClient;

/**
 * Manages Google Play Games Services for leaderboards
 */
public class LeaderboardManager {
    
    private static final String TAG = "LeaderboardManager";
    
    // Leaderboard IDs - Replace with your actual leaderboard IDs from Play Console
    public static final String LEADERBOARD_TOTAL_COINS = "CgkI_your_leaderboard_id";
    public static final String LEADERBOARD_FISH_SOLD = "CgkI_your_leaderboard_id2";
    public static final String LEADERBOARD_BIGGEST_FISH = "CgkI_your_leaderboard_id3";
    
    private static LeaderboardManager instance;
    private Activity activity;
    private boolean isSignedIn = false;
    private LeaderboardsClient leaderboardsClient;
    
    // Local stats (saved even if not signed in)
    private static final String PREFS_NAME = "leaderboard_stats";
    private long totalCoinsEarned = 0;
    private int fishSold = 0;
    private float biggestFishSize = 0;

    private LeaderboardManager() {}

    public static synchronized LeaderboardManager getInstance() {
        if (instance == null) {
            instance = new LeaderboardManager();
        }
        return instance;
    }

    /**
     * Initialize Play Games SDK
     */
    public void init(Activity activity) {
        this.activity = activity;
        
        try {
            PlayGamesSdk.initialize(activity);
            signIn();
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize Play Games: " + e.getMessage());
        }
        
        loadLocalStats();
    }

    /**
     * Sign in to Google Play Games
     */
    public void signIn() {
        if (activity == null) return;
        
        GamesSignInClient gamesSignInClient = PlayGames.getGamesSignInClient(activity);
        
        gamesSignInClient.isAuthenticated().addOnCompleteListener(task -> {
            isSignedIn = task.isSuccessful() && task.getResult().isAuthenticated();
            
            if (isSignedIn) {
                Log.d(TAG, "Already signed in to Play Games");
                leaderboardsClient = PlayGames.getLeaderboardsClient(activity);
                syncScores();
            } else {
                // Attempt to sign in
                gamesSignInClient.signIn().addOnCompleteListener(signInTask -> {
                    if (signInTask.isSuccessful()) {
                        isSignedIn = true;
                        leaderboardsClient = PlayGames.getLeaderboardsClient(activity);
                        Log.d(TAG, "Signed in to Play Games");
                        syncScores();
                    } else {
                        Log.d(TAG, "Play Games sign in failed (user may have declined)");
                    }
                });
            }
        });
    }

    /**
     * Sync local scores to leaderboard
     */
    private void syncScores() {
        if (!isSignedIn || leaderboardsClient == null) return;
        
        if (totalCoinsEarned > 0) {
            submitScore(LEADERBOARD_TOTAL_COINS, totalCoinsEarned);
        }
        if (fishSold > 0) {
            submitScore(LEADERBOARD_FISH_SOLD, fishSold);
        }
        if (biggestFishSize > 0) {
            submitScore(LEADERBOARD_BIGGEST_FISH, (long)(biggestFishSize * 100));
        }
    }

    /**
     * Add coins to total and submit
     */
    public void addCoinsEarned(int coins) {
        totalCoinsEarned += coins;
        saveLocalStats();
        submitScore(LEADERBOARD_TOTAL_COINS, totalCoinsEarned);
    }

    /**
     * Record a fish sale
     */
    public void recordFishSold(float fishSize) {
        fishSold++;
        if (fishSize > biggestFishSize) {
            biggestFishSize = fishSize;
            submitScore(LEADERBOARD_BIGGEST_FISH, (long)(biggestFishSize * 100));
        }
        saveLocalStats();
        submitScore(LEADERBOARD_FISH_SOLD, fishSold);
    }

    /**
     * Submit score to leaderboard
     */
    private void submitScore(String leaderboardId, long score) {
        if (!isSignedIn || leaderboardsClient == null) return;
        
        leaderboardsClient.submitScore(leaderboardId, score);
        Log.d(TAG, "Submitted score " + score + " to " + leaderboardId);
    }

    /**
     * Show leaderboard UI
     */
    public void showLeaderboard(String leaderboardId) {
        if (!isSignedIn || leaderboardsClient == null || activity == null) {
            Log.d(TAG, "Cannot show leaderboard - not signed in");
            return;
        }
        
        leaderboardsClient.getLeaderboardIntent(leaderboardId)
            .addOnSuccessListener(intent -> {
                activity.startActivityForResult(intent, 9004);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to show leaderboard: " + e.getMessage());
            });
    }

    /**
     * Show all leaderboards
     */
    public void showAllLeaderboards() {
        if (!isSignedIn || leaderboardsClient == null || activity == null) {
            Log.d(TAG, "Cannot show leaderboards - not signed in");
            return;
        }
        
        leaderboardsClient.getAllLeaderboardsIntent()
            .addOnSuccessListener(intent -> {
                activity.startActivityForResult(intent, 9004);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to show leaderboards: " + e.getMessage());
            });
    }

    /**
     * Check if signed in
     */
    public boolean isSignedIn() {
        return isSignedIn;
    }

    /**
     * Get local stats
     */
    public long getTotalCoinsEarned() { return totalCoinsEarned; }
    public int getFishSold() { return fishSold; }
    public float getBiggestFishSize() { return biggestFishSize; }

    /**
     * Save stats locally
     */
    private void saveLocalStats() {
        if (activity == null) return;
        
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
            .putLong("totalCoins", totalCoinsEarned)
            .putInt("fishSold", fishSold)
            .putFloat("biggestFish", biggestFishSize)
            .apply();
    }

    /**
     * Load stats from local storage
     */
    private void loadLocalStats() {
        if (activity == null) return;
        
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        totalCoinsEarned = prefs.getLong("totalCoins", 0);
        fishSold = prefs.getInt("fishSold", 0);
        biggestFishSize = prefs.getFloat("biggestFish", 0);
    }
}
