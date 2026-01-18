package com.fishaquarium.game.ads;

import android.app.Activity;
import android.util.Log;
import androidx.annotation.NonNull;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

/**
 * Manages AdMob rewarded ads
 */
public class AdManager {
    private static final String TAG = "AdManager";
    
    // Production Rewarded Ad Unit ID
    private static final String REWARDED_AD_UNIT_ID = "ca-app-pub-9960453420563772/8331652598";
    
    private final Activity activity;
    private RewardedAd rewardedAd;
    private boolean isLoading = false;
    private AdRewardListener rewardListener;

    public interface AdRewardListener {
        void onRewarded(String type, int amount);
        void onAdFailedToLoad();
        void onAdDismissed();
    }

    public AdManager(Activity activity) {
        this.activity = activity;
        // Initialize Mobile Ads SDK
        MobileAds.initialize(activity, initializationStatus -> {
            Log.d(TAG, "AdMob initialized");
            loadRewardedAd();
        });
    }

    /**
     * Load a rewarded ad
     */
    public void loadRewardedAd() {
        if (isLoading || rewardedAd != null) {
            return;
        }

        isLoading = true;
        AdRequest adRequest = new AdRequest.Builder().build();

        RewardedAd.load(activity, REWARDED_AD_UNIT_ID, adRequest,
            new RewardedAdLoadCallback() {
                @Override
                public void onAdLoaded(@NonNull RewardedAd ad) {
                    Log.d(TAG, "Rewarded ad loaded");
                    rewardedAd = ad;
                    isLoading = false;
                    setupFullScreenCallback();
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                    Log.e(TAG, "Rewarded ad failed to load: " + loadAdError.getMessage());
                    rewardedAd = null;
                    isLoading = false;
                    if (rewardListener != null) {
                        rewardListener.onAdFailedToLoad();
                    }
                }
            });
    }

    private void setupFullScreenCallback() {
        if (rewardedAd == null) return;

        rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                Log.d(TAG, "Rewarded ad dismissed");
                rewardedAd = null;
                loadRewardedAd(); // Preload next ad
                if (rewardListener != null) {
                    rewardListener.onAdDismissed();
                }
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                Log.e(TAG, "Rewarded ad failed to show: " + adError.getMessage());
                rewardedAd = null;
                loadRewardedAd();
            }

            @Override
            public void onAdShowedFullScreenContent() {
                Log.d(TAG, "Rewarded ad showed");
            }
        });
    }

    /**
     * Show rewarded ad for coins
     */
    public void showAdForCoins(AdRewardListener listener) {
        showAd("coins", 200, listener);
    }

    /**
     * Show rewarded ad for food
     */
    public void showAdForFood(AdRewardListener listener) {
        showAd("food", 10, listener);
    }

    /**
     * Show rewarded ad for medicine
     */
    public void showAdForMedicine(AdRewardListener listener) {
        showAd("medicine", 1, listener);
    }

    /**
     * Show rewarded ad for double sell price
     */
    public void showAdForDoubleSell(AdRewardListener listener) {
        showAd("double_sell", 2, listener);
    }

    private void showAd(String rewardType, int rewardAmount, AdRewardListener listener) {
        this.rewardListener = listener;

        if (rewardedAd != null) {
            rewardedAd.show(activity, rewardItem -> {
                Log.d(TAG, "User earned reward: " + rewardType);
                if (listener != null) {
                    listener.onRewarded(rewardType, rewardAmount);
                }
            });
        } else {
            Log.d(TAG, "Rewarded ad not ready");
            if (listener != null) {
                listener.onAdFailedToLoad();
            }
            loadRewardedAd();
        }
    }

    /**
     * Check if ad is ready to show
     */
    public boolean isAdReady() {
        return rewardedAd != null;
    }
}
