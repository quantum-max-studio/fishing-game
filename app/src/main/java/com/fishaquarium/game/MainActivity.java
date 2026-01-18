package com.fishaquarium.game;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.fishaquarium.game.models.GameState;

/**
 * Enhanced Main Activity with animations
 */
public class MainActivity extends AppCompatActivity {

    private GameState gameState;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        gameState = new GameState(this);
        
        // Show splash for 2 seconds then reveal menu with animation
        handler.postDelayed(this::showMenuWithAnimation, 2000);
    }

    private void showMenuWithAnimation() {
        View splashView = findViewById(R.id.splashContainer);
        View menuView = findViewById(R.id.menuContainer);
        
        if (splashView != null) {
            // Fade out splash
            AlphaAnimation fadeOut = new AlphaAnimation(1f, 0f);
            fadeOut.setDuration(400);
            fadeOut.setFillAfter(true);
            fadeOut.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    splashView.setVisibility(View.GONE);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            splashView.startAnimation(fadeOut);
        }
        
        if (menuView != null) {
            menuView.setVisibility(View.VISIBLE);
            
            // Fade in + scale up menu
            AnimationSet animSet = new AnimationSet(true);
            animSet.setInterpolator(new AccelerateDecelerateInterpolator());
            
            AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
            fadeIn.setDuration(500);
            
            ScaleAnimation scaleUp = new ScaleAnimation(
                0.9f, 1f, 0.9f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
            );
            scaleUp.setDuration(500);
            
            animSet.addAnimation(fadeIn);
            animSet.addAnimation(scaleUp);
            menuView.startAnimation(animSet);
        }
        
        setupButtons();
        updateStats();
    }

    private void setupButtons() {
        Button playButton = findViewById(R.id.btnPlay);
        Button shopButton = findViewById(R.id.btnShop);
        Button resetButton = findViewById(R.id.btnReset);
        
        if (playButton != null) {
            playButton.setOnClickListener(v -> {
                animateButtonClick(v);
                handler.postDelayed(() -> {
                    startActivity(new Intent(this, GameActivity.class));
                }, 150);
            });
        }
        
        if (shopButton != null) {
            shopButton.setOnClickListener(v -> {
                animateButtonClick(v);
                handler.postDelayed(() -> {
                    startActivity(new Intent(this, ShopActivity.class));
                }, 150);
            });
        }
        
        if (resetButton != null) {
            resetButton.setOnClickListener(v -> {
                gameState.reset();
                updateStats();
                // Show confirmation
                v.animate().alpha(0.5f).setDuration(100).withEndAction(() -> {
                    v.animate().alpha(1f).setDuration(100).start();
                }).start();
            });
        }
    }

    private void animateButtonClick(View v) {
        v.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(80)
            .withEndAction(() -> {
                v.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(80)
                    .start();
            })
            .start();
    }

    private void updateStats() {
        TextView coinsText = findViewById(R.id.txtCoins);
        TextView infoText = findViewById(R.id.txtFishCount);
        
        if (coinsText != null) {
            coinsText.setText("💰 " + gameState.getCoins());
        }
        
        if (infoText != null) {
            infoText.setText("🐟 1 fish  |  🍞 " + gameState.getFood() + " food  |  💊 " + gameState.getMedicine() + " medicine");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameState.load();
        updateStats();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
