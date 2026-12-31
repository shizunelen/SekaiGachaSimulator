
package com.shizunelen.sekaigacha;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.bumptech.glide.Glide;
import com.shizunelen.sekaigacha.database.AppDatabase;
import com.shizunelen.sekaigacha.database.CardCollection;
import com.shizunelen.sekaigacha.model.Card;
import com.shizunelen.sekaigacha.model.CardDataManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CollectionActivity extends AppCompatActivity {

    private AppDatabase database;
    private ExecutorService databaseExecutor;

    private TextView collectionProgress;
    private GridLayout collectionGrid;

    private android.widget.ProgressBar collectionProgressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_collection);
        SystemInsets.apply(this);

        database = AppDatabase.getDatabase(this);
        databaseExecutor = Executors.newSingleThreadExecutor();

        collectionProgress = findViewById(R.id.collectionProgress);
        collectionGrid = findViewById(R.id.collectionGrid);

        collectionProgressBar =
                findViewById(R.id.collectionProgressBar);

        loadCollection();
    }

    private void loadCollection() {

        databaseExecutor.execute(() -> {

            List<CardCollection> collections =
                    database.collectionDao().getAllCollectionsSorted();

            List<Card> allCards = CardDataManager.getAllCards();

            allCards.sort(
                    java.util.Comparator.comparingInt(this::getCardGroup)
            );

            // 建立 cardId 與持有數量的對應
            Map<String, Integer> ownedCards = new HashMap<>();

            for (CardCollection collection : collections) {
                ownedCards.put(collection.cardId, collection.quantity);
            }

            // 計算已收藏卡片數量
            int ownedCount = 0;

            for (Card card : allCards) {
                if (ownedCards.containsKey(card.getId())) {
                    ownedCount++;
                }
            }

            final int finalOwnedCount = ownedCount;
            final int totalCount = allCards.size();

            runOnUiThread(() -> {

                double percentage = totalCount == 0
                        ? 0
                        : finalOwnedCount * 100.0 / totalCount;

                collectionProgress.setText(
                        String.format(
                                java.util.Locale.getDefault(),
                                "收藏進度　%d / %d（%.1f%%）",
                                finalOwnedCount,
                                totalCount,
                                percentage
                        )
                );

                collectionProgressBar.setMax(Math.max(totalCount, 1));
                collectionProgressBar.setProgress(finalOwnedCount);

                collectionGrid.removeAllViews();

                int previousGroup = -1;

                for (Card card : allCards) {

                    int group = getCardGroup(card);

                    if (group != previousGroup) {
                        TextView heading = new TextView(this);

                        String[] titles = {
                                "🎂 生日卡",
                                "★★★ 三星",
                                "★★ 二星"
                        };

                        heading.setText(titles[group]);
                        heading.setTextSize(20);
                        heading.setTypeface(
                                null,
                                android.graphics.Typeface.BOLD
                        );
                        heading.setTextColor(
                                android.graphics.Color.parseColor("#29253F")
                        );
                        heading.setPadding(8, 24, 8, 12);

                        GridLayout.LayoutParams headingParams =
                                new GridLayout.LayoutParams();

                        headingParams.columnSpec =
                                GridLayout.spec(0, 2);

                        collectionGrid.addView(heading, headingParams);

                        previousGroup = group;
                    }

                    View cardView = LayoutInflater.from(this)
                            .inflate(
                                    R.layout.item_collection_card,
                                    collectionGrid,
                                    false
                            );

                    int color;

                    if ("BIRTHDAY".equals(card.getCardType())) {
                        color = android.graphics.Color.rgb(249, 225, 203);
                    } else if (card.getRarity() == 3) {
                        color = android.graphics.Color.rgb(245, 217, 236);
                    } else {
                        color = android.graphics.Color.rgb(217, 217, 232);
                    }

                    android.graphics.drawable.GradientDrawable background =
                            new android.graphics.drawable.GradientDrawable();

                    background.setColor(color);
                    background.setCornerRadius(
                            12 * getResources().getDisplayMetrics().density
                    );

                    cardView.setBackground(background);

                    ImageView cardImage =
                            cardView.findViewById(R.id.collectionCardImage);

                    TextView cardName =
                            cardView.findViewById(R.id.collectionCardName);

                    TextView cardRarity =
                            cardView.findViewById(R.id.collectionCardRarity);

                    TextView cardQuantity =
                            cardView.findViewById(R.id.collectionCardQuantity);

                    Integer quantity = ownedCards.get(card.getId());

                    boolean isOwned = quantity != null;

                    // 卡片名稱
                    cardName.setText(card.getCardName());

                    // 稀有度星星
                    if ("BIRTHDAY".equals(card.getCardType())) {
                        cardRarity.setText("BIRTHDAY");
                    }
                    else {
                        StringBuilder stars = new StringBuilder();

                        for (int i = 0; i < card.getRarity(); i++) {
                            stars.append("★");
                        }

                        cardRarity.setText(stars.toString());
                    }

                    // 持有數量
                    cardQuantity.setText(
                            "持有：" + (isOwned ? quantity : 0)
                    );

                    // 載入卡片圖片
                    Glide.with(this)
                            .load(card.getImageUrl())
                            .into(cardImage);

                    // 未取得卡片降低圖片透明度
                    cardImage.setAlpha(isOwned ? 1.0f : 0.25f);

                    // 設定網格欄位
                    GridLayout.LayoutParams params =
                            new GridLayout.LayoutParams();

                    params.width = 0;
                    params.height =
                            GridLayout.LayoutParams.WRAP_CONTENT;

                    params.columnSpec =
                            GridLayout.spec(GridLayout.UNDEFINED, 1f);

                    params.setMargins(8, 8, 8, 8);

                    collectionGrid.addView(cardView, params);
                }
            });
        });
    }

    // Category

    private int getCardGroup(Card card) {
        if ("BIRTHDAY".equals(card.getCardType())) {
            return 0;
        }

        if (card.getRarity() == 3) {
            return 1;
        }

        return 2;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseExecutor != null) {
            databaseExecutor.shutdown();
        }
    }
}
