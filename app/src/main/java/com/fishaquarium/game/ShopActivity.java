package com.fishaquarium.game;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.fishaquarium.game.ads.AdManager;
import com.fishaquarium.game.models.FishSpecies;
import com.fishaquarium.game.models.GameState;

/**
 * Enhanced Shop Activity with better UI
 */
public class ShopActivity extends AppCompatActivity {

    private GameState gameState;
    private AdManager adManager;
    
    private TextView txtCoins;
    private TextView txtFood;
    private TextView txtMedicine;
    private LinearLayout fishShopContainer;
    private LinearLayout itemsShopContainer;
    private LinearLayout rewardsShopContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop);
        
        gameState = new GameState(this);
        adManager = new AdManager(this);
        
        initViews();
        setupShop();
        updateUI();
    }

    private void initViews() {
        txtCoins = findViewById(R.id.txtCoins);
        txtFood = findViewById(R.id.txtFood);
        txtMedicine = findViewById(R.id.txtMedicine);
        fishShopContainer = findViewById(R.id.fishShopContainer);
        itemsShopContainer = findViewById(R.id.itemsShopContainer);
        rewardsShopContainer = findViewById(R.id.rewardsShopContainer);
        
        Button btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void setupShop() {
        // Fish shop
        for (FishSpecies species : FishSpecies.values()) {
            addFishShopItem(species);
        }
        
        // Items shop
        addItemShopItem("🍞", "Fish Food (x10)", "Keep your fish well fed", 50, () -> {
            if (gameState.spendCoins(50)) {
                gameState.addFood(10);
                showPurchaseSuccess("+10 Fish Food! 🍞");
            } else {
                showNotEnoughCoins();
            }
        });
        
        addItemShopItem("💊", "Medicine", "Cure a sick fish", 100, () -> {
            if (gameState.spendCoins(100)) {
                gameState.addMedicine(1);
                showPurchaseSuccess("+1 Medicine! 💊");
            } else {
                showNotEnoughCoins();
            }
        });
        
        addItemShopItem("💊", "Medicine Bundle (x5)", "Prepare for emergencies", 400, () -> {
            if (gameState.spendCoins(400)) {
                gameState.addMedicine(5);
                showPurchaseSuccess("+5 Medicine! 💊💊💊");
            } else {
                showNotEnoughCoins();
            }
        });
        
        addItemShopItem("🍞", "Food Pack (x50)", "Stock up on fish food", 200, () -> {
            if (gameState.spendCoins(200)) {
                gameState.addFood(50);
                showPurchaseSuccess("+50 Fish Food! 🍞🍞🍞");
            } else {
                showNotEnoughCoins();
            }
        });
        
        // Free rewards (separate container)
        addRewardItem("🎬", "Free Coins", "Watch ad for +200 coins", () -> {
            adManager.showAdForCoins(new AdManager.AdRewardListener() {
                @Override
                public void onRewarded(String type, int amount) {
                    gameState.addCoins(amount);
                    runOnUiThread(() -> {
                        showPurchaseSuccess("+200 Coins! 💰💰");
                    });
                }

                @Override
                public void onAdFailedToLoad() {
                    runOnUiThread(() -> showAdNotReady());
                }

                @Override
                public void onAdDismissed() {}
            });
        });
        
        addRewardItem("🎬", "Free Food", "Watch ad for +10 food", () -> {
            adManager.showAdForFood(new AdManager.AdRewardListener() {
                @Override
                public void onRewarded(String type, int amount) {
                    gameState.addFood(amount);
                    runOnUiThread(() -> {
                        showPurchaseSuccess("+10 Food! 🍞");
                    });
                }

                @Override
                public void onAdFailedToLoad() {
                    runOnUiThread(() -> showAdNotReady());
                }

                @Override
                public void onAdDismissed() {}
            });
        });
        
        addRewardItem("🎬", "Free Medicine", "Watch ad for +1 medicine", () -> {
            adManager.showAdForMedicine(new AdManager.AdRewardListener() {
                @Override
                public void onRewarded(String type, int amount) {
                    gameState.addMedicine(amount);
                    runOnUiThread(() -> {
                        showPurchaseSuccess("+1 Medicine! 💊");
                    });
                }

                @Override
                public void onAdFailedToLoad() {
                    runOnUiThread(() -> showAdNotReady());
                }

                @Override
                public void onAdDismissed() {}
            });
        });
    }

    private void addFishShopItem(FishSpecies species) {
        View itemView = LayoutInflater.from(this).inflate(R.layout.item_shop_fish, fishShopContainer, false);
        
        TextView txtName = itemView.findViewById(R.id.txtFishName);
        TextView txtPrice = itemView.findViewById(R.id.txtFishPrice);
        TextView txtValue = itemView.findViewById(R.id.txtFishValue);
        TextView fishEmoji = itemView.findViewById(R.id.fishEmoji);
        View colorView = itemView.findViewById(R.id.fishColor);
        Button btnBuy = itemView.findViewById(R.id.btnBuyFish);
        
        String emoji = getFishEmoji(species);
        
        if (txtName != null) {
            txtName.setText(species.getDisplayName());
        }
        if (fishEmoji != null) {
            fishEmoji.setText(emoji);
        }
        if (txtPrice != null) {
            txtPrice.setText("💰 " + species.getBuyCost());
        }
        if (txtValue != null) {
            txtValue.setText("💰 Sells for " + species.getMinSellPrice() + "-" + species.getMaxSellPrice());
        }
        if (colorView != null) {
            colorView.getBackground().setTint(species.getBaseColor());
        }
        if (btnBuy != null) {
            btnBuy.setOnClickListener(v -> buyFish(species));
        }
        
        fishShopContainer.addView(itemView);
    }

    private void addItemShopItem(String emoji, String name, String description, int price, Runnable onBuy) {
        View itemView = LayoutInflater.from(this).inflate(R.layout.item_shop_item, itemsShopContainer, false);
        
        TextView emojiView = itemView.findViewById(R.id.itemEmoji);
        TextView txtName = itemView.findViewById(R.id.txtItemName);
        TextView txtDesc = itemView.findViewById(R.id.txtItemDesc);
        TextView txtPrice = itemView.findViewById(R.id.txtItemPrice);
        Button btnBuy = itemView.findViewById(R.id.btnBuyItem);
        
        if (emojiView != null) emojiView.setText(emoji);
        if (txtName != null) txtName.setText(name);
        if (txtDesc != null) txtDesc.setText(description);
        if (txtPrice != null) txtPrice.setText("💰 " + price);
        if (btnBuy != null) {
            btnBuy.setText("BUY");
            btnBuy.setOnClickListener(v -> onBuy.run());
        }
        
        itemsShopContainer.addView(itemView);
    }

    private void addRewardItem(String emoji, String name, String description, Runnable onWatch) {
        View itemView = LayoutInflater.from(this).inflate(R.layout.item_shop_item, rewardsShopContainer, false);
        
        TextView emojiView = itemView.findViewById(R.id.itemEmoji);
        TextView txtName = itemView.findViewById(R.id.txtItemName);
        TextView txtDesc = itemView.findViewById(R.id.txtItemDesc);
        TextView txtPrice = itemView.findViewById(R.id.txtItemPrice);
        Button btnBuy = itemView.findViewById(R.id.btnBuyItem);
        
        if (emojiView != null) emojiView.setText(emoji);
        if (txtName != null) txtName.setText(name);
        if (txtDesc != null) txtDesc.setText(description);
        if (txtPrice != null) {
            txtPrice.setText("FREE");
            txtPrice.setTextColor(0xFF4CAF50);
        }
        if (btnBuy != null) {
            btnBuy.setText("WATCH");
            btnBuy.setBackgroundResource(R.drawable.button_reward);
            btnBuy.setOnClickListener(v -> onWatch.run());
        }
        
        rewardsShopContainer.addView(itemView);
    }

    private void buyFish(FishSpecies species) {
        if (gameState.spendCoins(species.getBuyCost())) {
            GameState.FishData fishData = new GameState.FishData(
                species, 1.0f, 100f, 80f, false
            );
            showPurchaseSuccess("Bought " + species.getDisplayName() + "! 🐟\nReturn to aquarium to see it!");
        } else {
            showNotEnoughCoins();
        }
    }

    private String getFishEmoji(FishSpecies species) {
        switch (species) {
            case GOLDFISH: return "🐠";
            case CLOWNFISH: return "🐟";
            case PUFFERFISH: return "🐡";
            case ANGELFISH: return "👼";
            case BETTA: return "🦋";
            default: return "🐟";
        }
    }

    private void updateUI() {
        if (txtCoins != null) {
            txtCoins.setText(String.valueOf(gameState.getCoins()));
        }
        if (txtFood != null) {
            txtFood.setText(" " + gameState.getFood() + " food");
        }
        if (txtMedicine != null) {
            txtMedicine.setText(" " + gameState.getMedicine() + " meds");
        }
    }

    private void showPurchaseSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        updateUI();
    }

    private void showNotEnoughCoins() {
        Toast.makeText(this, "Not enough coins! 💰", Toast.LENGTH_SHORT).show();
    }

    private void showAdNotReady() {
        Toast.makeText(this, "Ad not ready, try again later", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameState.load();
        updateUI();
    }
}
