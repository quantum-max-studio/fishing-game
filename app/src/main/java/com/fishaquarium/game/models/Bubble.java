package com.fishaquarium.game.models;

/**
 * Represents a bubble in the aquarium for visual effect
 */
public class Bubble {
    private float x, y;
    private float size;
    private float speed;
    private float wobbleOffset;
    private float wobbleAmount;

    public Bubble(float x, float startY, float size) {
        this.x = x;
        this.y = startY;
        this.size = size;
        this.speed = 50f + (float) Math.random() * 50f;
        this.wobbleOffset = (float) (Math.random() * Math.PI * 2);
        this.wobbleAmount = 5f + (float) Math.random() * 10f;
    }

    /**
     * Update bubble position
     */
    public void update(float deltaTime) {
        y -= speed * deltaTime;
        // Wobble side to side
        wobbleOffset += deltaTime * 3f;
    }

    /**
     * Get X position with wobble
     */
    public float getDisplayX() {
        return x + (float) Math.sin(wobbleOffset) * wobbleAmount;
    }

    public float getY() { return y; }
    public float getSize() { return size; }

    /**
     * Check if bubble is off screen
     */
    public boolean isOffScreen() {
        return y < -size;
    }
}
