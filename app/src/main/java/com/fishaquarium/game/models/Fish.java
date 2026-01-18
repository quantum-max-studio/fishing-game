package com.fishaquarium.game.models;

import java.util.Random;
import java.util.UUID;

/**
 * Represents a single fish in the aquarium
 */
public class Fish {
    private final String id;
    private final FishSpecies species;
    
    // State
    private float health;      // 0-100
    private float hunger;      // 0-100 (100 = full)
    private float size;        // 1.0 to 3.0
    private boolean isSick;
    
    // Position and movement
    private float x, y;
    private float targetX, targetY;
    private float swimSpeed;
    private boolean facingRight;
    private float tailAngle;
    private float tailSpeed;
    
    // Animation
    private float wobbleOffset;
    private long lastUpdateTime;
    
    private static final Random random = new Random();

    public Fish(FishSpecies species, float startX, float startY) {
        this.id = UUID.randomUUID().toString();
        this.species = species;
        this.health = 100f;
        this.hunger = 80f;
        this.size = 1.0f;
        this.isSick = false;
        this.x = startX;
        this.y = startY;
        this.swimSpeed = 1.5f + random.nextFloat() * 1.5f;
        this.swimSpeed *= species.getSpeedMultiplier();
        this.facingRight = random.nextBoolean();
        this.tailAngle = 0;
        this.tailSpeed = 3f + random.nextFloat() * 2f;
        this.wobbleOffset = random.nextFloat() * 360f;
        this.lastUpdateTime = System.currentTimeMillis();
        pickNewTarget(800, 1200); // Default screen size, will be updated
    }

    /**
     * Update fish state (called every frame)
     */
    public void update(int screenWidth, int screenHeight, long deltaTime) {
        float dt = deltaTime / 1000f;
        
        // Decrease hunger over time
        hunger -= dt * 2f; // Loses 2 hunger per second
        if (hunger < 0) hunger = 0;
        
        // If very hungry, lose health
        if (hunger < 20) {
            health -= dt * 5f;
        }
        
        // If sick, lose health faster
        if (isSick) {
            health -= dt * 3f;
        }
        
        // Random chance to get sick (if not already)
        if (!isSick && random.nextFloat() < 0.0001f) { // 0.01% per frame
            isSick = true;
        }
        
        // Clamp health
        if (health < 0) health = 0;
        if (health > 100) health = 100;
        
        // Movement towards target
        float dx = targetX - x;
        float dy = targetY - y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        
        if (distance > 10) {
            float moveX = (dx / distance) * swimSpeed * dt * 100;
            float moveY = (dy / distance) * swimSpeed * dt * 100;
            x += moveX;
            y += moveY;
            facingRight = dx > 0;
        } else {
            // Pick new target
            pickNewTarget(screenWidth, screenHeight);
        }
        
        // Animate tail
        tailAngle = (float) Math.sin(System.currentTimeMillis() / 100.0 * tailSpeed) * 15f;
        
        // Keep fish in bounds
        float fishWidth = 80 * size;
        float fishHeight = 50 * size;
        x = Math.max(fishWidth / 2, Math.min(screenWidth - fishWidth / 2, x));
        y = Math.max(fishHeight / 2 + 200, Math.min(screenHeight - fishHeight / 2 - 150, y));
    }

    /**
     * Pick a new random target position
     */
    public void pickNewTarget(int screenWidth, int screenHeight) {
        float padding = 100 * size;
        targetX = padding + random.nextFloat() * (screenWidth - padding * 2);
        targetY = 250 + random.nextFloat() * (screenHeight - 450);
    }

    /**
     * Feed the fish
     */
    public void feed(float amount) {
        hunger = Math.min(100, hunger + amount);
        // Grow when well-fed
        if (hunger > 80 && size < 3.0f) {
            size += 0.02f;
            if (size > 3.0f) size = 3.0f;
        }
    }

    /**
     * Cure the fish from sickness
     */
    public void cure() {
        isSick = false;
        health = Math.min(100, health + 30);
    }

    /**
     * Move towards food position
     */
    public void moveToFood(float foodX, float foodY) {
        targetX = foodX;
        targetY = foodY;
    }

    /**
     * Check if fish is near a point
     */
    public boolean isNear(float px, float py, float radius) {
        float dx = x - px;
        float dy = y - py;
        return Math.sqrt(dx * dx + dy * dy) < radius;
    }

    /**
     * Calculate current sell price based on size
     */
    public int getSellPrice() {
        return species.calculateSellPrice(size);
    }

    /**
     * Check if fish is alive
     */
    public boolean isAlive() {
        return health > 0;
    }

    // Getters
    public String getId() { return id; }
    public FishSpecies getSpecies() { return species; }
    public float getHealth() { return health; }
    public float getHunger() { return hunger; }
    public float getSize() { return size; }
    public boolean isSick() { return isSick; }
    public float getX() { return x; }
    public float getY() { return y; }
    public boolean isFacingRight() { return facingRight; }
    public float getTailAngle() { return tailAngle; }
    public float getWobbleOffset() { return wobbleOffset; }
    
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }
}
