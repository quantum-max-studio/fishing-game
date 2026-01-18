package com.fishaquarium.game.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import com.fishaquarium.game.models.Bubble;
import com.fishaquarium.game.models.Fish;
import com.fishaquarium.game.models.FoodParticle;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Enhanced Aquarium View with premium graphics and smooth animations
 */
public class AquariumView extends View {
    
    private List<Fish> fishes = new ArrayList<>();
    private List<FoodParticle> foodParticles = new ArrayList<>();
    private List<Bubble> bubbles = new ArrayList<>();
    
    // Paints
    private Paint fishBodyPaint;
    private Paint fishFinPaint;
    private Paint fishEyePaint;
    private Paint foodPaint;
    private Paint bubblePaint;
    private Paint bubbleFillPaint;
    private Paint waterPaint;
    private Paint sandPaint;
    private Paint healthBarPaint;
    private Paint healthBarBgPaint;
    private Paint hungerBarPaint;
    private Paint glowPaint;
    private Paint textPaint;
    private Paint shadowPaint;
    
    // Animation state
    private long lastUpdateTime;
    private Random random = new Random();
    private float waveOffset = 0;
    
    // Listener
    private AquariumListener listener;
    private Fish selectedFish = null;
    private long touchStartTime = 0;
    
    // Decorations
    private List<float[]> coralPositions = new ArrayList<>();
    private List<float[]> rockPositions = new ArrayList<>();
    
    public interface AquariumListener {
        void onFishTapped(Fish fish);
        void onFishLongPressed(Fish fish);
        void onFeedRequested(float x, float y);
    }

    public AquariumView(Context context) {
        super(context);
        init();
    }

    public AquariumView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AquariumView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Fish body paint with anti-aliasing
        fishBodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fishBodyPaint.setStyle(Paint.Style.FILL);
        
        fishFinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fishFinPaint.setStyle(Paint.Style.FILL);
        
        fishEyePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fishEyePaint.setColor(Color.WHITE);
        fishEyePaint.setStyle(Paint.Style.FILL);
        
        // Enhanced food paint with gradient
        foodPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        foodPaint.setColor(0xFFFF7043);
        foodPaint.setStyle(Paint.Style.FILL);
        foodPaint.setShadowLayer(4, 0, 2, 0x40000000);
        
        // Bubble paints
        bubblePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bubblePaint.setColor(0x80FFFFFF);
        bubblePaint.setStyle(Paint.Style.STROKE);
        bubblePaint.setStrokeWidth(1.5f);
        
        bubbleFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bubbleFillPaint.setColor(0x20FFFFFF);
        bubbleFillPaint.setStyle(Paint.Style.FILL);
        
        // Water gradient paint
        waterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        
        // Sand paint
        sandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        
        // Health bars
        healthBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        healthBarBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        healthBarBgPaint.setColor(0x60000000);
        healthBarBgPaint.setStyle(Paint.Style.FILL);
        
        hungerBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hungerBarPaint.setColor(0xFF2196F3);
        
        // Glow effect
        glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        
        // Text paint
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        
        // Shadow paint
        shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowPaint.setColor(0x30000000);
        
        lastUpdateTime = System.currentTimeMillis();
        
        // Generate decorations
        generateDecorations();
        
        // Start game loop
        post(gameLoop);
    }

    private void generateDecorations() {
        // Will be done when size is known
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        
        // Generate coral positions
        coralPositions.clear();
        for (int i = 0; i < 6; i++) {
            float x = w * (0.1f + i * 0.15f) + random.nextFloat() * 30 - 15;
            float height = 60 + random.nextFloat() * 80;
            int color = getCoralColor(i);
            coralPositions.add(new float[]{x, height, color});
        }
        
        // Generate rock positions
        rockPositions.clear();
        for (int i = 0; i < 4; i++) {
            float x = w * (0.15f + i * 0.25f) + random.nextFloat() * 40 - 20;
            float size = 30 + random.nextFloat() * 40;
            rockPositions.add(new float[]{x, size});
        }
    }

    private int getCoralColor(int index) {
        int[] colors = {0xFFFF6B6B, 0xFFFFBE76, 0xFF7BED9F, 0xFF70A1FF, 0xFFE056FD, 0xFFFF7F50};
        return colors[index % colors.length];
    }

    private final Runnable gameLoop = new Runnable() {
        @Override
        public void run() {
            long currentTime = System.currentTimeMillis();
            long deltaTime = currentTime - lastUpdateTime;
            lastUpdateTime = currentTime;
            
            update(deltaTime);
            invalidate();
            
            postDelayed(this, 16); // ~60 FPS
        }
    };

    private void update(long deltaTime) {
        float dt = deltaTime / 1000f;
        int width = getWidth();
        int height = getHeight();
        
        if (width == 0 || height == 0) return;
        
        // Wave animation
        waveOffset += dt * 2f;
        
        // Update fish
        for (Fish fish : fishes) {
            fish.update(width, height, deltaTime);
            
            // Check for food
            for (FoodParticle food : foodParticles) {
                if (!food.isEaten() && fish.isNear(food.getX(), food.getY(), 60 * fish.getSize())) {
                    food.eat();
                    fish.feed(20f);
                }
            }
        }
        
        // Remove dead fish
        fishes.removeIf(fish -> !fish.isAlive());
        
        // Update food particles
        for (FoodParticle food : foodParticles) {
            food.update(dt, height);
        }
        foodParticles.removeIf(FoodParticle::shouldRemove);
        
        // Update bubbles
        for (Bubble bubble : bubbles) {
            bubble.update(dt);
        }
        bubbles.removeIf(Bubble::isOffScreen);
        
        // Spawn random bubbles from bottom
        if (random.nextFloat() < 0.03f) {
            float x = random.nextFloat() * width;
            float size = 4 + random.nextFloat() * 12;
            bubbles.add(new Bubble(x, height - 80, size));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        int width = getWidth();
        int height = getHeight();
        
        // Draw water background
        drawWaterBackground(canvas, width, height);
        
        // Draw light rays
        drawLightRays(canvas, width, height);
        
        // Draw sand and rocks
        drawSandAndRocks(canvas, width, height);
        
        // Draw coral/seaweed
        drawCoral(canvas, width, height);
        
        // Draw bubbles behind fish
        for (Bubble bubble : bubbles) {
            drawBubble(canvas, bubble);
        }
        
        // Draw food particles
        for (FoodParticle food : foodParticles) {
            if (!food.isEaten()) {
                drawFood(canvas, food);
            }
        }
        
        // Draw fish with shadow
        for (Fish fish : fishes) {
            drawFishShadow(canvas, fish);
        }
        for (Fish fish : fishes) {
            drawFish(canvas, fish);
        }
    }

    private void drawWaterBackground(Canvas canvas, int width, int height) {
        // Deep ocean gradient
        LinearGradient gradient = new LinearGradient(
            0, 0, 0, height,
            new int[]{0xFF0D1B2A, 0xFF1B4965, 0xFF277DA1, 0xFF3D9BC8},
            new float[]{0f, 0.3f, 0.7f, 1f},
            Shader.TileMode.CLAMP
        );
        waterPaint.setShader(gradient);
        canvas.drawRect(0, 0, width, height, waterPaint);
    }

    private void drawLightRays(Canvas canvas, int width, int height) {
        Paint rayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        
        for (int i = 0; i < 4; i++) {
            float baseX = width * (0.15f + i * 0.25f);
            float offset = (float) Math.sin(waveOffset + i) * 20;
            
            Path ray = new Path();
            ray.moveTo(baseX + offset, 0);
            ray.lineTo(baseX - 80 + offset * 0.5f, height);
            ray.lineTo(baseX + 40 + offset * 0.5f, height);
            ray.close();
            
            RadialGradient rayGradient = new RadialGradient(
                baseX + offset, 0, height,
                0x15FFFFFF, 0x00FFFFFF,
                Shader.TileMode.CLAMP
            );
            rayPaint.setShader(rayGradient);
            canvas.drawPath(ray, rayPaint);
        }
    }

    private void drawSandAndRocks(Canvas canvas, int width, int height) {
        // Sand with gradient
        LinearGradient sandGradient = new LinearGradient(
            0, height - 100, 0, height,
            0xFFDEB887, 0xFFA0826D,
            Shader.TileMode.CLAMP
        );
        sandPaint.setShader(sandGradient);
        
        // Wavy sand top
        Path sandPath = new Path();
        sandPath.moveTo(0, height - 60);
        
        for (int x = 0; x <= width; x += 30) {
            float wave = (float) Math.sin(x * 0.03 + waveOffset * 0.5) * 15;
            sandPath.lineTo(x, height - 70 + wave);
        }
        sandPath.lineTo(width, height);
        sandPath.lineTo(0, height);
        sandPath.close();
        
        canvas.drawPath(sandPath, sandPaint);
        
        // Draw rocks
        Paint rockPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (float[] rock : rockPositions) {
            float x = rock[0];
            float size = rock[1];
            
            // Rock gradient
            RadialGradient rockGradient = new RadialGradient(
                x - size * 0.2f, height - 70 - size * 0.3f, size,
                0xFF8B7355, 0xFF5D4E37,
                Shader.TileMode.CLAMP
            );
            rockPaint.setShader(rockGradient);
            
            // Draw as oval
            canvas.drawOval(x - size, height - 70 - size * 0.4f, 
                           x + size, height - 70 + size * 0.3f, rockPaint);
        }
    }

    private void drawCoral(Canvas canvas, int width, int height) {
        float time = System.currentTimeMillis() / 1000f;
        
        for (float[] coral : coralPositions) {
            float x = coral[0];
            float coralHeight = coral[1];
            int color = (int) coral[2];
            
            Paint coralPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            
            // Sway animation
            float sway = (float) Math.sin(time * 1.5 + x * 0.02) * 10;
            
            // Draw multiple strands
            for (int j = -1; j <= 1; j++) {
                float offsetX = j * 8;
                float strandHeight = coralHeight * (0.7f + Math.abs(j) * 0.15f);
                
                Path coralPath = new Path();
                coralPath.moveTo(x + offsetX, height - 70);
                coralPath.quadTo(
                    x + offsetX + sway, height - 70 - strandHeight / 2,
                    x + offsetX + sway * 0.7f, height - 70 - strandHeight
                );
                coralPath.quadTo(
                    x + offsetX + sway - 8, height - 70 - strandHeight / 2,
                    x + offsetX - 6, height - 70
                );
                coralPath.close();
                
                // Gradient for coral
                LinearGradient coralGradient = new LinearGradient(
                    x, height - 70, x, height - 70 - strandHeight,
                    darkenColor(color, 0.7f), color,
                    Shader.TileMode.CLAMP
                );
                coralPaint.setShader(coralGradient);
                canvas.drawPath(coralPath, coralPaint);
            }
        }
    }

    private void drawBubble(Canvas canvas, Bubble bubble) {
        float x = bubble.getDisplayX();
        float y = bubble.getY();
        float size = bubble.getSize();
        
        // Bubble fill
        canvas.drawCircle(x, y, size, bubbleFillPaint);
        
        // Bubble outline
        canvas.drawCircle(x, y, size, bubblePaint);
        
        // Highlight
        Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        highlightPaint.setColor(0x60FFFFFF);
        canvas.drawCircle(x - size * 0.3f, y - size * 0.3f, size * 0.25f, highlightPaint);
    }

    private void drawFood(Canvas canvas, FoodParticle food) {
        float x = food.getX();
        float y = food.getY();
        
        // Glow effect
        Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setColor(0x40FF7043);
        canvas.drawCircle(x, y, 14, glowPaint);
        
        // Food pellet
        RadialGradient foodGradient = new RadialGradient(
            x - 2, y - 2, 10,
            0xFFFFAB91, 0xFFFF5722,
            Shader.TileMode.CLAMP
        );
        foodPaint.setShader(foodGradient);
        canvas.drawCircle(x, y, 8, foodPaint);
    }

    private void drawFishShadow(Canvas canvas, Fish fish) {
        float x = fish.getX();
        float y = fish.getY() + 30 * fish.getSize();
        float size = fish.getSize();
        
        shadowPaint.setAlpha(40);
        canvas.drawOval(x - 40 * size, y - 10 * size, 
                       x + 40 * size, y + 10 * size, shadowPaint);
    }

    private void drawFish(Canvas canvas, Fish fish) {
        float x = fish.getX();
        float y = fish.getY();
        float size = fish.getSize();
        float baseWidth = 65 * size;
        float baseHeight = 38 * size;
        
        canvas.save();
        canvas.translate(x, y);
        
        // Flip if facing left
        if (!fish.isFacingRight()) {
            canvas.scale(-1, 1);
        }
        
        // Wobble animation
        float wobble = (float) Math.sin(System.currentTimeMillis() / 180.0 + fish.getWobbleOffset()) * 4f;
        canvas.rotate(wobble);
        
        int fishColor = fish.getSpecies().getBaseColor();
        
        // Sick fish gets greenish tint
        if (fish.isSick()) {
            fishColor = blendColors(fishColor, 0xFF90EE90, 0.5f);
        }
        
        // Draw tail with animation
        float tailAngle = fish.getTailAngle();
        drawFishTail(canvas, fishColor, baseWidth, baseHeight, tailAngle);
        
        // Draw body with gradient
        drawFishBody(canvas, fishColor, baseWidth, baseHeight);
        
        // Draw fins
        drawFishFins(canvas, fishColor, baseWidth, baseHeight);
        
        // Draw eye
        drawFishEye(canvas, baseWidth, baseHeight);
        
        // Draw scales pattern
        drawFishScales(canvas, fishColor, baseWidth, baseHeight);
        
        canvas.restore();
        
        // Draw health and hunger bars
        drawFishStats(canvas, fish);
        
        // Draw sick indicator
        if (fish.isSick()) {
            drawSickIndicator(canvas, fish);
        }
    }

    private void drawFishTail(Canvas canvas, int color, float width, float height, float tailAngle) {
        fishFinPaint.setColor(darkenColor(color, 0.75f));
        
        Path tailPath = new Path();
        tailPath.moveTo(-width / 2 + 5, 0);
        tailPath.lineTo(-width / 2 - width * 0.4f, -height * 0.6f + tailAngle);
        tailPath.quadTo(-width / 2 - width * 0.2f, 0, 
                       -width / 2 - width * 0.4f, height * 0.6f + tailAngle);
        tailPath.close();
        
        canvas.drawPath(tailPath, fishFinPaint);
    }

    private void drawFishBody(Canvas canvas, int color, float width, float height) {
        // Body gradient
        RadialGradient bodyGradient = new RadialGradient(
            0, -height * 0.2f, width * 0.8f,
            lightenColor(color, 1.3f), darkenColor(color, 0.8f),
            Shader.TileMode.CLAMP
        );
        fishBodyPaint.setShader(bodyGradient);
        
        RectF bodyRect = new RectF(-width / 2, -height / 2, width / 2, height / 2);
        canvas.drawOval(bodyRect, fishBodyPaint);
        
        // Body shine
        Paint shinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shinePaint.setColor(0x30FFFFFF);
        RectF shineRect = new RectF(-width / 3, -height / 2.2f, width / 4, -height / 8);
        canvas.drawOval(shineRect, shinePaint);
    }

    private void drawFishFins(Canvas canvas, int color, float width, float height) {
        fishFinPaint.setColor(darkenColor(color, 0.85f));
        
        // Dorsal fin
        Path dorsalPath = new Path();
        dorsalPath.moveTo(-width / 5, -height / 2);
        dorsalPath.quadTo(0, -height / 2 - height * 0.5f, width / 5, -height / 2);
        dorsalPath.close();
        canvas.drawPath(dorsalPath, fishFinPaint);
        
        // Pectoral fin with animation
        float finAngle = (float) Math.sin(System.currentTimeMillis() / 150.0) * 10;
        canvas.save();
        canvas.rotate(finAngle, 0, height / 4);
        
        Path pectoralPath = new Path();
        pectoralPath.moveTo(-width / 8, height / 6);
        pectoralPath.quadTo(-width / 4, height / 2 + height * 0.3f, width / 8, height / 3);
        pectoralPath.close();
        canvas.drawPath(pectoralPath, fishFinPaint);
        
        canvas.restore();
    }

    private void drawFishEye(Canvas canvas, float width, float height) {
        float eyeX = width / 4;
        float eyeY = -height / 7;
        float eyeRadius = height / 4.5f;
        
        // Eye white
        canvas.drawCircle(eyeX, eyeY, eyeRadius, fishEyePaint);
        
        // Pupil
        Paint pupilPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pupilPaint.setColor(0xFF1A1A1A);
        canvas.drawCircle(eyeX + eyeRadius / 5, eyeY, eyeRadius / 2, pupilPaint);
        
        // Eye shine
        Paint eyeShinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        eyeShinePaint.setColor(Color.WHITE);
        canvas.drawCircle(eyeX + eyeRadius / 3, eyeY - eyeRadius / 4, eyeRadius / 3.5f, eyeShinePaint);
    }

    private void drawFishScales(Canvas canvas, int color, float width, float height) {
        Paint scalePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        scalePaint.setColor(0x15FFFFFF);
        scalePaint.setStyle(Paint.Style.STROKE);
        scalePaint.setStrokeWidth(1);
        
        // Draw subtle scale pattern
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 4; col++) {
                float scaleX = -width / 4 + col * width / 6 + (row % 2) * width / 12;
                float scaleY = -height / 4 + row * height / 4;
                canvas.drawArc(scaleX - 8, scaleY - 8, scaleX + 8, scaleY + 8, 
                              20, 140, false, scalePaint);
            }
        }
    }

    private void drawFishStats(Canvas canvas, Fish fish) {
        float x = fish.getX();
        float y = fish.getY() - 55 * fish.getSize();
        float barWidth = 55 * fish.getSize();
        float barHeight = 7;
        
        // Health bar background
        RectF bgRect = new RectF(x - barWidth / 2 - 2, y - barHeight / 2 - 2,
                                 x + barWidth / 2 + 2, y + barHeight / 2 + 2);
        canvas.drawRoundRect(bgRect, 6, 6, healthBarBgPaint);
        
        // Health fill
        float healthPercent = fish.getHealth() / 100f;
        int healthColor;
        if (healthPercent > 0.6f) {
            healthColor = 0xFF4CAF50;
        } else if (healthPercent > 0.3f) {
            healthColor = 0xFFFF9800;
        } else {
            healthColor = 0xFFF44336;
        }
        healthBarPaint.setColor(healthColor);
        
        float fillWidth = barWidth * healthPercent;
        RectF healthRect = new RectF(x - barWidth / 2, y - barHeight / 2,
                                     x - barWidth / 2 + fillWidth, y + barHeight / 2);
        canvas.drawRoundRect(healthRect, 4, 4, healthBarPaint);
        
        // Hunger bar (smaller, below)
        float hungerY = y + 12;
        float hungerWidth = 45 * fish.getSize();
        float hungerHeight = 5;
        
        RectF hungerBgRect = new RectF(x - hungerWidth / 2 - 1, hungerY - hungerHeight / 2 - 1,
                                       x + hungerWidth / 2 + 1, hungerY + hungerHeight / 2 + 1);
        canvas.drawRoundRect(hungerBgRect, 4, 4, healthBarBgPaint);
        
        float hungerFill = hungerWidth * (fish.getHunger() / 100f);
        RectF hungerRect = new RectF(x - hungerWidth / 2, hungerY - hungerHeight / 2,
                                     x - hungerWidth / 2 + hungerFill, hungerY + hungerHeight / 2);
        canvas.drawRoundRect(hungerRect, 3, 3, hungerBarPaint);
    }

    private void drawSickIndicator(Canvas canvas, Fish fish) {
        float x = fish.getX();
        float y = fish.getY() - 80 * fish.getSize();
        
        // Pulsing effect
        float pulse = (float) (1 + Math.sin(System.currentTimeMillis() / 150.0) * 0.25);
        
        // Glow behind
        Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setColor(0x4000FF00);
        canvas.drawCircle(x, y, 18 * pulse, glowPaint);
        
        // Sick icon
        textPaint.setTextSize(22 * pulse);
        textPaint.setColor(0xFF00FF00);
        canvas.drawText("☣", x, y + 8, textPaint);
    }

    private int blendColors(int color1, int color2, float ratio) {
        int r1 = Color.red(color1);
        int g1 = Color.green(color1);
        int b1 = Color.blue(color1);
        int r2 = Color.red(color2);
        int g2 = Color.green(color2);
        int b2 = Color.blue(color2);
        
        int r = (int) (r1 + (r2 - r1) * ratio);
        int g = (int) (g1 + (g2 - g1) * ratio);
        int b = (int) (b1 + (b2 - b1) * ratio);
        
        return Color.rgb(r, g, b);
    }

    private int darkenColor(int color, float factor) {
        int r = (int) (Color.red(color) * factor);
        int g = (int) (Color.green(color) * factor);
        int b = (int) (Color.blue(color) * factor);
        return Color.rgb(Math.min(255, r), Math.min(255, g), Math.min(255, b));
    }

    private int lightenColor(int color, float factor) {
        int r = (int) (Color.red(color) * factor);
        int g = (int) (Color.green(color) * factor);
        int b = (int) (Color.blue(color) * factor);
        return Color.rgb(Math.min(255, r), Math.min(255, g), Math.min(255, b));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                touchStartTime = System.currentTimeMillis();
                selectedFish = findFishAt(x, y);
                return true;
                
            case MotionEvent.ACTION_UP:
                long pressDuration = System.currentTimeMillis() - touchStartTime;
                
                if (selectedFish != null) {
                    if (pressDuration > 500) {
                        if (listener != null) {
                            listener.onFishLongPressed(selectedFish);
                        }
                    } else {
                        if (listener != null) {
                            listener.onFishTapped(selectedFish);
                        }
                    }
                } else {
                    // Tap on empty water - drop food (avoid top HUD and bottom buttons)
                    if (listener != null && y > 150 && y < getHeight() - 120) {
                        listener.onFeedRequested(x, y);
                    }
                }
                selectedFish = null;
                return true;
        }
        
        return super.onTouchEvent(event);
    }

    private Fish findFishAt(float x, float y) {
        for (Fish fish : fishes) {
            float fishRadius = 45 * fish.getSize();
            if (fish.isNear(x, y, fishRadius)) {
                return fish;
            }
        }
        return null;
    }

    // Public methods
    public void setFishes(List<Fish> fishes) {
        this.fishes = fishes;
    }

    public List<Fish> getFishes() {
        return fishes;
    }

    public void addFish(Fish fish) {
        fishes.add(fish);
    }

    public void removeFish(Fish fish) {
        fishes.remove(fish);
    }

    public void dropFood(float x, float y) {
        foodParticles.add(new FoodParticle(x, y));
    }

    public void setListener(AquariumListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeCallbacks(gameLoop);
    }
}
