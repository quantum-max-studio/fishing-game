package com.fishaquarium.game.utils;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/**
 * Utility class for premium UI animations
 */
public class AnimationUtils {

    /**
     * Bounce scale animation for buttons
     */
    public static void bounceScale(View view) {
        view.animate()
            .scaleX(0.85f)
            .scaleY(0.85f)
            .setDuration(80)
            .setInterpolator(new AccelerateInterpolator())
            .withEndAction(() -> {
                view.animate()
                    .scaleX(1.05f)
                    .scaleY(1.05f)
                    .setDuration(100)
                    .setInterpolator(new DecelerateInterpolator())
                    .withEndAction(() -> {
                        view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(80)
                            .start();
                    })
                    .start();
            })
            .start();
    }

    /**
     * Pop in animation for new elements
     */
    public static void popIn(View view) {
        view.setScaleX(0f);
        view.setScaleY(0f);
        view.setAlpha(0f);
        view.setVisibility(View.VISIBLE);
        
        view.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(300)
            .setInterpolator(new OvershootInterpolator(1.5f))
            .start();
    }

    /**
     * Pop out animation for removing elements
     */
    public static void popOut(View view, Runnable onComplete) {
        view.animate()
            .scaleX(0f)
            .scaleY(0f)
            .alpha(0f)
            .setDuration(200)
            .setInterpolator(new AccelerateInterpolator())
            .withEndAction(() -> {
                view.setVisibility(View.GONE);
                if (onComplete != null) {
                    onComplete.run();
                }
            })
            .start();
    }

    /**
     * Slide in from bottom
     */
    public static void slideInFromBottom(View view) {
        view.setTranslationY(view.getHeight() > 0 ? view.getHeight() : 500);
        view.setAlpha(0f);
        view.setVisibility(View.VISIBLE);
        
        view.animate()
            .translationY(0)
            .alpha(1f)
            .setDuration(400)
            .setInterpolator(new DecelerateInterpolator(2f))
            .start();
    }

    /**
     * Slide out to bottom
     */
    public static void slideOutToBottom(View view, Runnable onComplete) {
        view.animate()
            .translationY(view.getHeight())
            .alpha(0f)
            .setDuration(300)
            .setInterpolator(new AccelerateInterpolator())
            .withEndAction(() -> {
                view.setVisibility(View.GONE);
                if (onComplete != null) {
                    onComplete.run();
                }
            })
            .start();
    }

    /**
     * Pulse animation (for notifications, new items)
     */
    public static void pulse(View view) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.15f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.15f, 1f);
        
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.setDuration(400);
        set.setInterpolator(new AccelerateDecelerateInterpolator());
        set.start();
    }

    /**
     * Shake animation (for errors, invalid actions)
     */
    public static void shake(View view) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationX", 
            0, 15, -15, 12, -12, 8, -8, 4, -4, 0);
        animator.setDuration(400);
        animator.start();
    }

    /**
     * Coin collect animation (moves to a target position)
     */
    public static void coinCollect(View coin, float targetX, float targetY, Runnable onComplete) {
        float startX = coin.getX();
        float startY = coin.getY();
        
        ObjectAnimator moveX = ObjectAnimator.ofFloat(coin, "x", startX, targetX);
        ObjectAnimator moveY = ObjectAnimator.ofFloat(coin, "y", startY, targetY);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(coin, "scaleX", 1f, 0.3f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(coin, "scaleY", 1f, 0.3f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(coin, "alpha", 1f, 0f);
        
        AnimatorSet set = new AnimatorSet();
        set.playTogether(moveX, moveY, scaleX, scaleY, alpha);
        set.setDuration(500);
        set.setInterpolator(new AccelerateInterpolator(1.5f));
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
        set.start();
    }

    /**
     * Fade transition between two views
     */
    public static void crossfade(View fadeIn, View fadeOut, int duration) {
        fadeIn.setAlpha(0f);
        fadeIn.setVisibility(View.VISIBLE);
        
        fadeIn.animate()
            .alpha(1f)
            .setDuration(duration)
            .start();
        
        fadeOut.animate()
            .alpha(0f)
            .setDuration(duration)
            .withEndAction(() -> fadeOut.setVisibility(View.GONE))
            .start();
    }

    /**
     * Ripple effect simulation for custom views
     */
    public static void ripple(View view, float centerX, float centerY) {
        // Scale from center point
        view.setPivotX(centerX);
        view.setPivotY(centerY);
        
        view.animate()
            .scaleX(1.1f)
            .scaleY(1.1f)
            .setDuration(100)
            .withEndAction(() -> {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(150)
                    .start();
            })
            .start();
    }

    /**
     * Float animation (gentle up and down)
     */
    public static ValueAnimator createFloatAnimation(View view, float amplitude, long duration) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(duration);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        
        float startY = view.getTranslationY();
        animator.addUpdateListener(animation -> {
            float value = (float) animation.getAnimatedValue();
            view.setTranslationY(startY + (float) Math.sin(value * Math.PI) * amplitude);
        });
        
        return animator;
    }

    /**
     * Glow pulse animation (for icons)
     */
    public static ValueAnimator createGlowAnimation(View view, float minAlpha, float maxAlpha, long duration) {
        ValueAnimator animator = ValueAnimator.ofFloat(minAlpha, maxAlpha);
        animator.setDuration(duration);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.addUpdateListener(animation -> {
            view.setAlpha((float) animation.getAnimatedValue());
        });
        
        return animator;
    }
}
