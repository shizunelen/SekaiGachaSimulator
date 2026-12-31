
package com.shizunelen.sekaigacha;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.shizunelen.sekaigacha.database.AppDatabase;
import com.shizunelen.sekaigacha.database.PlayerData;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private AppDatabase database;
    private ExecutorService databaseExecutor;

    private TextView txtCrystals;

    private static final int RECHARGE_AMOUNT = 30000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        // Initialize database
        database = AppDatabase.getDatabase(this);
        databaseExecutor = Executors.newSingleThreadExecutor();

        // Crystal TextView
        txtCrystals = findViewById(R.id.txtCrystals);

        // Recharge

        Button btnRecharge = findViewById(R.id.btnRecharge);

        btnRecharge.setOnClickListener(v -> showRechargeConfirmDialog());

        // Edge-to-Edge
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Gacha Button
        Button btnGacha = findViewById(R.id.btnGacha);

        btnGacha.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    GachaActivity.class
            );

            startActivity(intent);
        });

        // Collection Button
        Button btnCollection = findViewById(R.id.btnCollection);

        btnCollection.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    CollectionActivity.class
            );
            startActivity(intent);
        });

        // History Button
        Button btnHistory = findViewById(R.id.btnHistory);

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );
            startActivity(intent);
        });

        // Statistics Button
        Button btnStatistics = findViewById(R.id.btnStatistics);

        btnStatistics.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    StatisticsActivity.class
            );
            startActivity(intent);
        });

        // Reset Button

        Button btnReset = findViewById(R.id.btnReset);

        btnReset.setOnClickListener(v -> showResetConfirmDialog());

        // Info Button

        android.widget.ImageButton btnInfo =
                findViewById(R.id.btnInfo);

        android.graphics.drawable.GradientDrawable infoBackground =
                new android.graphics.drawable.GradientDrawable();

        infoBackground.setShape(
                android.graphics.drawable.GradientDrawable.OVAL
        );

        infoBackground.setColor(
                android.graphics.Color.parseColor("#66547F")
        );

        btnInfo.setBackground(infoBackground);

        btnInfo.setColorFilter(
                android.graphics.Color.WHITE
        );

        btnInfo.setOnClickListener(v -> showAboutDialog());
    }

    // Refresh crystal balance whenever returning to homepage
    @Override
    protected void onResume() {
        super.onResume();
        loadPlayerData();
    }

    private void loadPlayerData() {

        databaseExecutor.execute(() -> {

            PlayerData playerData =
                    database.playerDao().getPlayer();

            // Default balance for a new player
            int crystals = playerData != null
                    ? playerData.crystals
                    : 30000;

            final int finalCrystals = crystals;

            runOnUiThread(() -> {
                txtCrystals.setText(
                        String.format(
                                Locale.getDefault(),
                                "%,d",
                                finalCrystals
                        )
                );
            });
        });
    }

    private void rechargeCrystals() {

        databaseExecutor.execute(() -> {

            PlayerData playerData =
                    database.playerDao().getPlayer();

            if (playerData == null) {

                playerData = new PlayerData(
                        30000 + RECHARGE_AMOUNT, 0
                );

                database.playerDao().insert(playerData);

            } else {

                playerData.crystals += RECHARGE_AMOUNT;

                database.playerDao().update(playerData);
            }

            int newBalance = playerData.crystals;

            runOnUiThread(() -> {

                txtCrystals.setText(
                        String.format(
                                Locale.getDefault(),
                                "%,d",
                                newBalance
                        )
                );

                android.widget.Toast.makeText(
                        MainActivity.this,
                        "儲值成功！獲得 30,000 水晶",
                        android.widget.Toast.LENGTH_SHORT
                ).show();
            });
        });
    }

    private void showRechargeConfirmDialog() {

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("確認儲值")
                .setMessage("確定要儲值 30,000 水晶嗎？")
                .setPositiveButton("確認儲值", (dialog, which) -> {
                    rechargeCrystals();
                })
                .setNegativeButton("取消", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }

    private void showResetConfirmDialog() {

        androidx.appcompat.app.AlertDialog dialog =
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("重置遊戲資料")
                        .setMessage(
                                "確定要重置遊戲資料嗎？\n\n" +
                                        "所有收藏與抽卡紀錄將被清除，" +
                                        "水晶將恢復為 30,000。\n\n" +
                                        "此操作無法復原。"
                        )
                        .setPositiveButton("確認重置", (d, which) ->
                                resetGameData())
                        .setNegativeButton("取消", null)
                        .create();

        dialog.show();

        dialog.getButton(
                android.content.DialogInterface.BUTTON_POSITIVE
        ).setTextColor(
                android.graphics.Color.parseColor("#D32F2F")
        );
    }

    private void resetGameData() {
        databaseExecutor.execute(() -> {
            try {
                new com.shizunelen.sekaigacha.database.GachaRepository(database)
                        .resetGameData();

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    txtCrystals.setText("30,000");

                    android.widget.Toast.makeText(
                            this, "遊戲資料已重置",
                            android.widget.Toast.LENGTH_SHORT
                    ).show();
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    android.widget.Toast.makeText(
                            this, "重置失敗，請稍後再試",
                            android.widget.Toast.LENGTH_SHORT
                    ).show();
                });
            }
        });
    }

    private void showAboutDialog() {

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("ABOUT")
                .setMessage(
                        "Sekai Gacha Simulator\n" +
                                "Version 1.0\n\n" +

                                "【非營利聲明】\n" +
                                "本 APP 為課程學習與交流用途開發，" +
                                "不提供真實金錢交易服務。\n\n" +

                                "【資料來源】\n" +
                                "Moesekai (pjsk.moe)\n" +
                                "提供卡池資料與卡片圖片資源。\n\n" +

                                "【版權聲明】\n" +
                                "Project SEKAI 相關角色、圖片與標誌之權利，" +
                                "歸 SEGA、Colorful Palette、" +
                                "Crypton Future Media 及各相關權利人所有。\n\n" +

                                "本 APP 為非官方作品，" +
                                "與遊戲官方無合作或隸屬關係。"
                )
                .setNeutralButton("Moesekai", (dialog, which) ->
                        openWebPage("https://pjsk.moe/")
                )
                .setNegativeButton("GitHub", (dialog, which) ->
                        openWebPage(
                                "https://github.com/shizunelen/SekaiGachaSimulator"
                        )
                )
                .setPositiveButton("關閉", null)
                .show();
    }

    private void openWebPage(String url) {
        try {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    android.net.Uri.parse(url)
            );

            startActivity(intent);

        } catch (android.content.ActivityNotFoundException e) {
            android.widget.Toast.makeText(
                    this,
                    "找不到可開啟網頁的應用程式",
                    android.widget.Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseExecutor != null) {
            databaseExecutor.shutdown();
        }
    }
}
