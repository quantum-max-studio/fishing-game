package com.fishaquarium.game.models;

/**
 * Represents a food particle in the aquarium
 */
public class FoodParticle {
    private float x, y;
    private float velocityY;
    private boolean eaten;
    private long createdTime;
    private static final float SINK_SPEED = 80f; // pixels per second
    private static final long LIFETIME = 10000; // 10 seconds

    public FoodParticle(float x, float y) {
        this.x = x;
        this.y = y;
        this.velocityY = SINK_SPEED;
        this.eaten = false;
        this.createdTime = System.currentTimeMillis();
    }

    /**
     * Update food particle position
     */
    public void update(float deltaTime, int screenHeight) {
        if (!eaten) {
            y += velocityY * deltaTime;
            // Stop at bottom
            if (y > screenHeight - 150) {
                y = screenHeight - 150;
            }
        }
    }

    /**
     * Check if food should be removed
     */
    public boolean shouldRemove() {
        return eaten || (System.currentTimeMillis() - createdTime > LIFETIME);
    }

    /**
     * Mark as eaten
     */
    public void eat() {
        eaten = true;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public boolean isEaten() { return eaten; }
}
