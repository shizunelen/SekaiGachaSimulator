
package com.shizunelen.sekaigacha;

import android.os.Bundle;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.ViewGroup;

import android.widget.ImageView;
import android.widget.LinearLayout;

import com.bumptech.glide.Glide;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.shizunelen.sekaigacha.model.Card;
import com.shizunelen.sekaigacha.model.Banner;
import com.shizunelen.sekaigacha.model.BannerData;
import com.shizunelen.sekaigacha.model.GachaResult;
import com.shizunelen.sekaigacha.engine.GachaEngine;
import com.shizunelen.sekaigacha.database.AppDatabase;
import com.shizunelen.sekaigacha.database.PlayerData;
import com.shizunelen.sekaigacha.database.GachaRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GachaActivity extends AppCompatActivity {

    // Gacha System
    private GachaEngine gachaEngine;
    private Banner currentBanner;

    // Crystal
    private int crystals = 30000;

    // Statistics
    private int totalPulls = 0;
    private int count2Star = 0;
    private int count3Star = 0;
    private int countBirthday = 0;

    // UI
    private TextView txtCrystals;

    // Database
    private AppDatabase database;
    private ExecutorService databaseExecutor;
    private boolean dataLoaded = false;

    private GachaRepository repository;
    private boolean saving = false;

    private androidx.appcompat.app.AlertDialog loadingDialog;
    private final android.os.Handler loadingHandler =
            new android.os.Handler(android.os.Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_gacha);
        SystemInsets.apply(this);

        database = AppDatabase.getDatabase(this);

        databaseExecutor = Executors.newSingleThreadExecutor();

        repository = new GachaRepository(database);

        loadPlayerData();

        // Initialize Gacha Engine
        gachaEngine = new GachaEngine();

        // Initialize Banner
        currentBanner =
                BannerData.createKohaneBirthdayBanner();

        TextView txtCurrentBannerName =
                findViewById(R.id.txtCurrentBannerName);

        txtCurrentBannerName.setText(
                currentBanner.getBannerName()
        );

        ImageView imgBanner = findViewById(R.id.imgBanner);

        String bannerUrl =
                "https://storage.pjsk.moe/sekai-jp-assets/"
                        + "gacha/ab_gacha_913/logo/logo.webp";

        Glide.with(this)
                .load(bannerUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(imgBanner);

        // Initialize Info

        TextView txtTwoStarRate =
                findViewById(R.id.txtTwoStarRate);

        TextView txtThreeStarRate =
                findViewById(R.id.txtThreeStarRate);

        TextView txtBirthdayRate =
                findViewById(R.id.txtBirthdayRate);

        txtTwoStarRate.setText(String.format(
                java.util.Locale.getDefault(),
                "%.2f%%",
                currentBanner.getTwoStarRate() / 10.0
        ));

        txtThreeStarRate.setText(String.format(
                java.util.Locale.getDefault(),
                "%.2f%%",
                currentBanner.getThreeStarRate() / 10.0
        ));

        txtBirthdayRate.setText(String.format(
                java.util.Locale.getDefault(),
                "%.2f%%",
                currentBanner.getBirthdayRate() / 10.0
        ));

        // Initialize UI
        txtCrystals = findViewById(R.id.txtGachaCrystals);

        Button btnSingle = findViewById(R.id.btnSingle);
        Button btnTen = findViewById(R.id.btnTen);

        // Single Pull
        btnSingle.setOnClickListener(v -> performSinglePull());

        // Ten Pull
        btnTen.setOnClickListener(v -> performTenPull());

        updateUI();
    }

    // Single Pull
    private void performSinglePull() {
        if (!dataLoaded || saving) return;

        int cost = currentBanner.getSingleCost();

        if (crystals < cost) {
            showMessage("水晶不足！");
            return;
        }

        GachaResult result =
                gachaEngine.drawSingle(currentBanner);

        saveDraw(cost, java.util.Collections.singletonList(result));
    }

    // Ten Pull
    private void performTenPull() {
        if (!dataLoaded || saving) return;

        int cost = currentBanner.getTenPullCost();

        if (crystals < cost) {
            showMessage("水晶不足！");
            return;
        }

        List<GachaResult> results =
                gachaEngine.drawTen(currentBanner);

        saveDraw(cost, results);
    }

    // Update Statistics
    private void updateStatistics(GachaResult result) {

        Card card = result.getCard();

        if ("BIRTHDAY".equals(card.getCardType())) {

            countBirthday++;

        } else if (card.getRarity() == 2) {

            count2Star++;

        } else if (card.getRarity() == 3) {

            count3Star++;
        }
    }

    // Display Results

    private void displayResults(
            List<GachaResult> results,
            boolean justCompleted
        ) {

        // Clear previous results
        android.widget.ScrollView scrollView =
                new android.widget.ScrollView(this);

        GridLayout gridResults = new GridLayout(this);
        gridResults.setColumnCount(results.size() == 1 ? 1 : 2);

        gridResults.setPadding(
                dpToPx(12),
                dpToPx(12),
                dpToPx(12),
                dpToPx(12)
        );

        scrollView.addView(gridResults);

        for (GachaResult result : results) {

            Card card = result.getCard();

            // Card container
            LinearLayout cardLayout = new LinearLayout(this);

            cardLayout.setOrientation(LinearLayout.VERTICAL);
            cardLayout.setGravity(Gravity.CENTER);
            cardLayout.setPadding(
                    dpToPx(8),
                    dpToPx(8),
                    dpToPx(8),
                    dpToPx(8)
            );

            // Background color
            int backgroundColor;

            if ("BIRTHDAY".equals(card.getCardType())) {
                backgroundColor = Color.rgb(249, 225, 203);
            } else if (card.getRarity() == 3) {
                backgroundColor = Color.rgb(245, 217, 236);
            } else {
                backgroundColor = Color.rgb(217, 217, 232);
            }

            GradientDrawable background = new GradientDrawable();
            background.setColor(backgroundColor);
            background.setCornerRadius(dpToPx(12));

            cardLayout.setBackground(background);

            // Card image
            ImageView imageView = new ImageView(this);

            boolean singlePull = results.size() == 1;

            LinearLayout.LayoutParams imageParams =
                    new LinearLayout.LayoutParams(
                            singlePull ? dpToPx(200)
                                    : ViewGroup.LayoutParams.MATCH_PARENT,
                            singlePull ? dpToPx(200) : dpToPx(150)
                    );

            imageView.setLayoutParams(imageParams);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

            imageView.setLayoutParams(imageParams);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

            Glide.with(this)
                    .load(card.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(imageView);

            cardLayout.addView(imageView);

            // Rarity text
            TextView rarityText = new TextView(this);

            String rarity;

            if ("BIRTHDAY".equals(card.getCardType())) {
                rarity = "BIRTHDAY";
            } else {
                rarity = "★".repeat(card.getRarity());
            }

            rarityText.setText(rarity);
            rarityText.setTextSize(16);
            rarityText.setTypeface(null, Typeface.BOLD);
            rarityText.setGravity(Gravity.CENTER);
            rarityText.setTextColor(Color.rgb(65, 50, 75));

            cardLayout.addView(rarityText);

            // Character name
            TextView nameText = new TextView(this);

            nameText.setText(card.getCardName());
            nameText.setTextSize(13);
            nameText.setGravity(Gravity.CENTER);
            nameText.setTextColor(Color.rgb(41, 37, 63));

            cardLayout.addView(nameText);

            // Pull number
            TextView pullText = new TextView(this);

            pullText.setText("第 " + result.getPullNumber() + " 抽");
            pullText.setTextSize(11);
            pullText.setGravity(Gravity.CENTER);
            pullText.setTextColor(Color.DKGRAY);

            cardLayout.addView(pullText);

            // Grid layout parameters
            GridLayout.LayoutParams params =
                    new GridLayout.LayoutParams();

            params.width = 0;
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;

            params.columnSpec =
                    GridLayout.spec(GridLayout.UNDEFINED, 1f);

            params.setMargins(
                    dpToPx(4),
                    dpToPx(4),
                    dpToPx(4),
                    dpToPx(4)
            );

            cardLayout.setLayoutParams(params);

            gridResults.addView(cardLayout);
        }

        androidx.appcompat.app.AlertDialog resultDialog =
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("抽卡結果")
                        .setView(scrollView)
                        .setPositiveButton("確定", null)
                        .create();

        resultDialog.setOnDismissListener(dialog -> {

            if (justCompleted &&
                    !isFinishing() &&
                    !isDestroyed()) {

                showCollectionCompleteDialog();
            }
        });

        resultDialog.show();
    }

    // Convert dp to pixels
    private int dpToPx(int dp) {

        return (int) (
                dp * getResources()
                        .getDisplayMetrics()
                        .density + 0.5f
        );
    }


    // Update UI
    private void updateUI() {
        txtCrystals.setText(
                String.format("%,d", crystals)
        );
    }

    // Toast Message
    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    // Player Data

    private void loadPlayerData() {

        databaseExecutor.execute(() -> {

            PlayerData player = database.playerDao().getPlayer();

            if (player == null) {

                player = new PlayerData(30000, 0);

                database.playerDao().insert(player);
            }

            int savedCrystals = player.crystals;
            int savedPulls = player.totalPulls;

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) return;

                crystals = savedCrystals;
                totalPulls = savedPulls;

                dataLoaded = true;

                updateUI();
            });
        });
    }

    // Save Results

    private void saveDraw(int cost, List<GachaResult> results) {

        saving = true;
        showLoadingDialog();

        String bannerId = currentBanner.getBannerId();

        databaseExecutor.execute(() -> {
            try {
                boolean completeBefore =
                        repository.isCollectionComplete();

                PlayerData player =
                        repository.saveDraw(cost, bannerId, results);

                boolean justCompleted =
                        !completeBefore
                                && repository.isCollectionComplete();

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        closeLoadingDialog();
                        saving = false;
                        return;
                    }

                    crystals = player.crystals;
                    totalPulls = player.totalPulls;

                    for (GachaResult result : results) {
                        updateStatistics(result);
                    }

                    updateUI();

                    loadingHandler.postDelayed(() -> {

                        closeLoadingDialog();
                        saving = false;

                        if (isFinishing() || isDestroyed()) return;

                        displayResults(results, justCompleted);

                    }, 1000);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {

                    closeLoadingDialog();
                    saving = false;
                    dataLoaded = false;

                    if (isFinishing() || isDestroyed()) return;

                    showMessage("儲存失敗，請重新進入抽卡頁面");
                });
            }
        });
    }

    private void showLoadingDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(
                dpToPx(24), dpToPx(24),
                dpToPx(24), dpToPx(24)
        );

        android.widget.ProgressBar spinner =
                new android.widget.ProgressBar(this);

        layout.addView(
                spinner,
                new LinearLayout.LayoutParams(
                        dpToPx(40), dpToPx(40)
                )
        );

        TextView message = new TextView(this);
        message.setText("正在抽卡…");
        message.setTextSize(18);
        message.setTextColor(Color.parseColor("#51446F"));
        message.setPadding(dpToPx(16), 0, 0, 0);

        layout.addView(message);

        loadingDialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setView(layout)
                .setCancelable(false)
                .show();
    }

    private void closeLoadingDialog() {
        if (loadingDialog != null) {
            loadingDialog.dismiss();
            loadingDialog = null;
        }
    }

    private void showCollectionCompleteDialog() {

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("🎉 收藏完成！")
                .setMessage(
                        "恭喜你集齊了所有卡片！\n\n" +
                                "COLLECTION COMPLETE\n" +
                                "收藏進度已達成 100%"
                )
                .setPositiveButton("太好了！", null)
                .show();
    }

    @Override
    protected void onDestroy() {

        loadingHandler.removeCallbacksAndMessages(null);
        closeLoadingDialog();

        if (databaseExecutor != null) {
            databaseExecutor.shutdown();
        }

        super.onDestroy();
    }

}
