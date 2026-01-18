package com.fishaquarium.game;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.fishaquarium.game.ads.AdManager;
import com.fishaquarium.game.models.Fish;
import com.fishaquarium.game.models.FishSpecies;
import com.fishaquarium.game.models.GameState;
import com.fishaquarium.game.views.AquariumView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Main game activity with aquarium view
 */
public class GameActivity extends AppCompatActivity implements AquariumView.AquariumListener {

    private AquariumView aquariumView;
    private GameState gameState;
    private AdManager adManager;
    
    private TextView txtCoins;
    private TextView txtFood;
    private TextView txtMedicine;
    private TextView txtFishCount;
    
    private Button btnFeed;
    private Button btnShop;
    private Button btnFreeCoins;
    
    private Random random = new Random();
    private boolean pendingDoubleSell = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        
        gameState = new GameState(this);
        adManager = new AdManager(this);
        
        initViews();
        setupButtons();
        loadFish();
        updateUI();
    }

    private void initViews() {
        aquariumView = findViewById(R.id.aquariumView);
        txtCoins = findViewById(R.id.txtCoins);
        txtFood = findViewById(R.id.txtFood);
        txtMedicine = findViewById(R.id.txtMedicine);
        txtFishCount = findViewById(R.id.txtFishCount);
        btnFeed = findViewById(R.id.btnFeed);
        btnShop = findViewById(R.id.btnShop);
        btnFreeCoins = findViewById(R.id.btnFreeCoins);
        
        if (aquariumView != null) {
            aquariumView.setListener(this);
        }
    }

    private void setupButtons() {
        if (btnFeed != null) {
            btnFeed.setOnClickListener(v -> {
                if (gameState.getFood() > 0) {
                    // Drop food in center
                    int centerX = aquariumView.getWidth() / 2;
                    int topY = 250;
                    aquariumView.dropFood(centerX + random.nextInt(200) - 100, topY);
                    gameState.useFood();
                    updateUI();
                } else {
                    showNoFoodDialog();
                }
            });
        }
        
        if (btnShop != null) {
            btnShop.setOnClickListener(v -> {
                saveFishState();
                startActivity(new Intent(this, ShopActivity.class));
            });
        }
        
        if (btnFreeCoins != null) {
            btnFreeCoins.setOnClickListener(v -> {
                adManager.showAdForCoins(new AdManager.AdRewardListener() {
                    @Override
                    public void onRewarded(String type, int amount) {
                        gameState.addCoins(amount);
                        runOnUiThread(() -> {
                            Toast.makeText(GameActivity.this, 
                                "+200 coins!", Toast.LENGTH_SHORT).show();
                            updateUI();
                        });
                    }

                    @Override
                    public void onAdFailedToLoad() {
                        runOnUiThread(() -> {
                            Toast.makeText(GameActivity.this, 
                                "Ad not ready, try again", Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onAdDismissed() {}
                });
            });
        }
    }

    private void loadFish() {
        List<Fish> fishes = gameState.createFishFromData(
            getResources().getDisplayMetrics().widthPixels,
            getResources().getDisplayMetrics().heightPixels
        );
        
        if (fishes.isEmpty()) {
            // Add starter fish
            Fish starterFish = new Fish(FishSpecies.GOLDFISH, 400, 500);
            fishes.add(starterFish);
        }
        
        aquariumView.setFishes(fishes);
    }

    private void saveFishState() {
        gameState.saveFishList(aquariumView.getFishes());
    }

    private void updateUI() {
        if (txtCoins != null) {
            txtCoins.setText("💰 " + gameState.getCoins());
        }
        if (txtFood != null) {
            txtFood.setText("🍞 " + gameState.getFood());
        }
        if (txtMedicine != null) {
            txtMedicine.setText("💊 " + gameState.getMedicine());
        }
        if (txtFishCount != null) {
            txtFishCount.setText("🐟 " + aquariumView.getFishes().size());
        }
    }

    @Override
    public void onFishTapped(Fish fish) {
        if (fish.isSick()) {
            if (gameState.getMedicine() > 0) {
                fish.cure();
                gameState.useMedicine();
                Toast.makeText(this, fish.getSpecies().getDisplayName() + " cured! 💊", 
                    Toast.LENGTH_SHORT).show();
                updateUI();
            } else {
                showNoMedicineDialog();
            }
        } else {
            // Show fish info
            String info = fish.getSpecies().getDisplayName() + 
                "\nHealth: " + (int) fish.getHealth() + "%" +
                "\nHunger: " + (int) fish.getHunger() + "%" +
                "\nSize: " + String.format("%.1fx", fish.getSize()) +
                "\nValue: " + fish.getSellPrice() + " coins";
            Toast.makeText(this, info, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onFishLongPressed(Fish fish) {
        showSellDialog(fish);
    }

    @Override
    public void onFeedRequested(float x, float y) {
        if (gameState.getFood() > 0) {
            aquariumView.dropFood(x, y);
            gameState.useFood();
            updateUI();
        } else {
            showNoFoodDialog();
        }
    }

    private void showSellDialog(Fish fish) {
        int sellPrice = fish.getSellPrice();
        
        new AlertDialog.Builder(this)
            .setTitle("Sell " + fish.getSpecies().getDisplayName() + "?")
            .setMessage("Size: " + String.format("%.1fx", fish.getSize()) + 
                "\nSell for: " + sellPrice + " coins" +
                "\n\n🎬 Watch ad for DOUBLE price!")
            .setPositiveButton("Sell (" + sellPrice + ")", (dialog, which) -> {
                aquariumView.removeFish(fish);
                gameState.addCoins(sellPrice);
                Toast.makeText(this, "Sold for " + sellPrice + " coins! 💰", 
                    Toast.LENGTH_SHORT).show();
                updateUI();
                saveFishState();
            })
            .setNeutralButton("🎬 Double!", (dialog, which) -> {
                adManager.showAdForDoubleSell(new AdManager.AdRewardListener() {
                    @Override
                    public void onRewarded(String type, int amount) {
                        int doublePrice = sellPrice * 2;
                        aquariumView.removeFish(fish);
                        gameState.addCoins(doublePrice);
                        runOnUiThread(() -> {
                            Toast.makeText(GameActivity.this, 
                                "DOUBLE! Sold for " + doublePrice + " coins! 💰💰", 
                                Toast.LENGTH_SHORT).show();
                            updateUI();
                            saveFishState();
                        });
                    }

                    @Override
                    public void onAdFailedToLoad() {
                        runOnUiThread(() -> {
                            Toast.makeText(GameActivity.this, 
                                "Ad not ready", Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onAdDismissed() {}
                });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showNoFoodDialog() {
        new AlertDialog.Builder(this)
            .setTitle("No Food!")
            .setMessage("You're out of fish food.\n\n🎬 Watch ad for FREE food!")
            .setPositiveButton("🎬 Free Food", (dialog, which) -> {
                adManager.showAdForFood(new AdManager.AdRewardListener() {
                    @Override
                    public void onRewarded(String type, int amount) {
                        gameState.addFood(amount);
                        runOnUiThread(() -> {
                            Toast.makeText(GameActivity.this, 
                                "+10 food! 🍞", Toast.LENGTH_SHORT).show();
                            updateUI();
                        });
                    }

                    @Override
                    public void onAdFailedToLoad() {
                        runOnUiThread(() -> {
                            Toast.makeText(GameActivity.this, 
                                "Ad not ready", Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onAdDismissed() {}
                });
            })
            .setNeutralButton("Buy in Shop", (dialog, which) -> {
                saveFishState();
                startActivity(new Intent(this, ShopActivity.class));
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showNoMedicineDialog() {
        new AlertDialog.Builder(this)
            .setTitle("No Medicine!")
            .setMessage("You're out of medicine.\n\n🎬 Watch ad for FREE medicine!")
            .setPositiveButton("🎬 Free Medicine", (dialog, which) -> {
                adManager.showAdForMedicine(new AdManager.AdRewardListener() {
                    @Override
                    public void onRewarded(String type, int amount) {
                        gameState.addMedicine(amount);
                        runOnUiThread(() -> {
                            Toast.makeText(GameActivity.this, 
                                "+1 medicine! 💊", Toast.LENGTH_SHORT).show();
                            updateUI();
                        });
                    }

                    @Override
                    public void onAdFailedToLoad() {
                        runOnUiThread(() -> {
                            Toast.makeText(GameActivity.this, 
                                "Ad not ready", Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onAdDismissed() {}
                });
            })
            .setNeutralButton("Buy in Shop", (dialog, which) -> {
                saveFishState();
                startActivity(new Intent(this, ShopActivity.class));
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveFishState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameState.load();
        updateUI();
    }
}
