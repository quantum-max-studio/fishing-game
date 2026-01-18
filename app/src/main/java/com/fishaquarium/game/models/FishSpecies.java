package com.fishaquarium.game.models;

/**
 * Enum representing different fish species with their properties
 */
public enum FishSpecies {
    GOLDFISH("Goldfish", 100, 150, 300, 0xFFFFD700, 1.0f),
    CLOWNFISH("Clownfish", 300, 450, 900, 0xFFFF6B35, 1.2f),
    PUFFERFISH("Pufferfish", 500, 750, 1500, 0xFF98D8C8, 0.8f),
    ANGELFISH("Angelfish", 1000, 1500, 3000, 0xFFE8A0BF, 1.3f),
    BETTA("Betta", 2000, 3000, 6000, 0xFF9B59B6, 1.1f);

    private final String displayName;
    private final int buyCost;
    private final int minSellPrice;
    private final int maxSellPrice;
    private final int baseColor;
    private final float speedMultiplier;

    FishSpecies(String displayName, int buyCost, int minSellPrice, int maxSellPrice, 
                int baseColor, float speedMultiplier) {
        this.displayName = displayName;
        this.buyCost = buyCost;
        this.minSellPrice = minSellPrice;
        this.maxSellPrice = maxSellPrice;
        this.baseColor = baseColor;
        this.speedMultiplier = speedMultiplier;
    }

    public String getDisplayName() { return displayName; }
    public int getBuyCost() { return buyCost; }
    public int getMinSellPrice() { return minSellPrice; }
    public int getMaxSellPrice() { return maxSellPrice; }
    public int getBaseColor() { return baseColor; }
    public float getSpeedMultiplier() { return speedMultiplier; }

    /**
     * Calculate sell price based on fish size (1.0 to 3.0)
     */
    public int calculateSellPrice(float size) {
        float sizeMultiplier = (size - 1.0f) / 2.0f; // 0.0 to 1.0
        return (int) (minSellPrice + (maxSellPrice - minSellPrice) * sizeMultiplier);
    }
}
