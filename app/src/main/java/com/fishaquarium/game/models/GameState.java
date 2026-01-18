package com.fishaquarium.game.models;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages game state persistence
 */
public class GameState {
    private static final String PREFS_NAME = "fish_aquarium_prefs";
    private static final String KEY_COINS = "coins";
    private static final String KEY_FOOD = "food";
    private static final String KEY_MEDICINE = "medicine";
    private static final String KEY_FISH_DATA = "fish_data";
    
    private int coins;
    private int food;
    private int medicine;
    private List<FishData> fishDataList;
    
    private final SharedPreferences prefs;
    private final Gson gson;
    
    // Default starting values
    private static final int DEFAULT_COINS = 500;
    private static final int DEFAULT_FOOD = 20;
    private static final int DEFAULT_MEDICINE = 2;

    public GameState(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        load();
    }

    /**
     * Load game state from storage
     */
    public void load() {
        coins = prefs.getInt(KEY_COINS, DEFAULT_COINS);
        food = prefs.getInt(KEY_FOOD, DEFAULT_FOOD);
        medicine = prefs.getInt(KEY_MEDICINE, DEFAULT_MEDICINE);
        
        String fishJson = prefs.getString(KEY_FISH_DATA, null);
        if (fishJson != null) {
            Type listType = new TypeToken<ArrayList<FishData>>(){}.getType();
            fishDataList = gson.fromJson(fishJson, listType);
        } else {
            fishDataList = new ArrayList<>();
            // Add starter fish
            fishDataList.add(new FishData(FishSpecies.GOLDFISH, 1.0f, 100f, 80f, false));
        }
    }

    /**
     * Save game state to storage
     */
    public void save() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_COINS, coins);
        editor.putInt(KEY_FOOD, food);
        editor.putInt(KEY_MEDICINE, medicine);
        editor.putString(KEY_FISH_DATA, gson.toJson(fishDataList));
        editor.apply();
    }

    /**
     * Save current fish list
     */
    public void saveFishList(List<Fish> fishes) {
        fishDataList.clear();
        for (Fish fish : fishes) {
            fishDataList.add(new FishData(
                fish.getSpecies(),
                fish.getSize(),
                fish.getHealth(),
                fish.getHunger(),
                fish.isSick()
            ));
        }
        save();
    }

    /**
     * Create fish objects from saved data
     */
    public List<Fish> createFishFromData(int screenWidth, int screenHeight) {
        List<Fish> fishes = new ArrayList<>();
        for (FishData data : fishDataList) {
            Fish fish = new Fish(data.species, 
                100 + (float) Math.random() * (screenWidth - 200),
                300 + (float) Math.random() * (screenHeight - 500));
            // Note: We can't directly set size/health/hunger, so fish starts fresh
            // In a full implementation, we'd add setters or a constructor
            fishes.add(fish);
        }
        return fishes;
    }

    // Coins
    public int getCoins() { return coins; }
    public void addCoins(int amount) { coins += amount; save(); }
    public boolean spendCoins(int amount) {
        if (coins >= amount) {
            coins -= amount;
            save();
            return true;
        }
        return false;
    }

    // Food
    public int getFood() { return food; }
    public void addFood(int amount) { food += amount; save(); }
    public boolean useFood() {
        if (food > 0) {
            food--;
            save();
            return true;
        }
        return false;
    }

    // Medicine
    public int getMedicine() { return medicine; }
    public void addMedicine(int amount) { medicine += amount; save(); }
    public boolean useMedicine() {
        if (medicine > 0) {
            medicine--;
            save();
            return true;
        }
        return false;
    }

    /**
     * Reset game to default state
     */
    public void reset() {
        coins = DEFAULT_COINS;
        food = DEFAULT_FOOD;
        medicine = DEFAULT_MEDICINE;
        fishDataList.clear();
        fishDataList.add(new FishData(FishSpecies.GOLDFISH, 1.0f, 100f, 80f, false));
        save();
    }

    /**
     * Inner class to store fish data for persistence
     */
    public static class FishData {
        public FishSpecies species;
        public float size;
        public float health;
        public float hunger;
        public boolean isSick;

        public FishData(FishSpecies species, float size, float health, float hunger, boolean isSick) {
            this.species = species;
            this.size = size;
            this.health = health;
            this.hunger = hunger;
            this.isSick = isSick;
        }
    }
}
