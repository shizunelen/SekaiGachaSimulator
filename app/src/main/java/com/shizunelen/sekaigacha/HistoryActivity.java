
package com.shizunelen.sekaigacha;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import androidx.core.view.WindowCompat;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.shizunelen.sekaigacha.database.AppDatabase;
import com.shizunelen.sekaigacha.database.GachaHistory;
import com.shizunelen.sekaigacha.model.Card;
import com.shizunelen.sekaigacha.model.CardDataManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

public class HistoryActivity extends AppCompatActivity {

    private AppDatabase database;
    private ExecutorService databaseExecutor;

    private RecyclerView historyRecyclerView;
    private TextView historyCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_history);
        SystemInsets.apply(this);

        database = AppDatabase.getDatabase(this);
        databaseExecutor = Executors.newSingleThreadExecutor();

        historyRecyclerView = findViewById(R.id.historyRecyclerView);
        historyCount = findViewById(R.id.historyCount);

        historyRecyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        loadHistory();
    }

    private void loadHistory() {
        databaseExecutor.execute(() -> {

            List<GachaHistory> histories =
                    database.historyDao().getAllHistory();

            // 依 ID 由小到大，還原抽卡順序
            List<GachaHistory> ordered =
                    new ArrayList<>(histories);

            ordered.sort(
                    Comparator.comparingInt(h -> h.id)
            );

            Map<String, HistoryBatch> grouped =
                    new LinkedHashMap<>();

            GachaHistory previous = null;
            String legacyKey = null;

            for (GachaHistory history : ordered) {

                String key;

                if (history.batchId != null) {
                    key = "batch:" + history.batchId;

                    legacyKey = null;

                } else {

                    // 舊紀錄是否接續上一張
                    boolean continues =
                            previous != null
                                    && previous.batchId == null
                                    && previous.timestamp == history.timestamp
                                    && previous.bannerId.equals(history.bannerId)
                                    && previous.id + 1 == history.id
                                    && previous.pullNumber + 1
                                    == history.pullNumber;

                    if (!continues || legacyKey == null) {
                        legacyKey = "legacy:" + history.id;
                    }

                    key = legacyKey;
                }

                HistoryBatch batch = grouped.get(key);

                if (batch == null) {
                    batch = new HistoryBatch();
                    grouped.put(key, batch);
                }

                batch.cards.add(history);
                previous = history;
            }

            List<HistoryBatch> batches =
                    new ArrayList<>(grouped.values());

            // 最新批次排在最上方
            batches.sort((a, b) -> {
                int timeComparison = Long.compare(
                        b.getTimestamp(),
                        a.getTimestamp()
                );

                if (timeComparison != 0) {
                    return timeComparison;
                }

                return Integer.compare(
                        b.cards.get(0).id,
                        a.cards.get(0).id
                );
            });

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) return;

                historyCount.setText(
                        "累計抽卡：" + histories.size() + " 次"
                );

                historyRecyclerView.setAdapter(
                        new HistoryAdapter(batches)
                );
            });
        });
    }

    private class HistoryAdapter
            extends RecyclerView.Adapter<
            HistoryAdapter.HistoryViewHolder> {

        private final List<HistoryBatch> batches;
        private int expandedPosition = -1;

        HistoryAdapter(List<HistoryBatch> batches) {
            this.batches = batches;
        }

        @Override
        public HistoryViewHolder onCreateViewHolder(
                android.view.ViewGroup parent,
                int viewType
        ) {

            View view = LayoutInflater
                    .from(parent.getContext())
                    .inflate(
                            R.layout.item_history,
                            parent,
                            false
                    );

            return new HistoryViewHolder(view);
        }

        @Override
        public void onBindViewHolder(
                HistoryViewHolder holder,
                int position
        ) {

            HistoryBatch batch = batches.get(position);

            int cardCount = batch.cards.size();
            int birthdayCount = batch.getBirthdayCount();

            // 標題顯示時間
            SimpleDateFormat format = new SimpleDateFormat(
                    "yyyy/MM/dd HH:mm:ss",
                    Locale.getDefault()
            );

            holder.title.setText(
                    format.format(new Date(batch.getTimestamp()))
            );

            int birthday = 0;
            int threeStar = 0;
            int twoStar = 0;

            for (GachaHistory history : batch.cards) {

                Card card = CardDataManager.getCardById(
                        history.cardId
                );

                if (card == null) continue;

                if ("BIRTHDAY".equals(card.getCardType())) {
                    birthday++;

                } else if (card.getRarity() == 3) {
                    threeStar++;

                } else if (card.getRarity() == 2) {
                    twoStar++;
                }
            }

            // RecyclerView 會重用畫面，先清除舊標籤
            holder.rarityTags.removeAllViews();

            addRarityTag(
                    holder.rarityTags,
                    "🎂",
                    birthday,
                    "#F9E1CB"
            );

            addRarityTag(
                    holder.rarityTags,
                    "★★★",
                    threeStar,
                    "#F5D9EC"
            );

            addRarityTag(
                    holder.rarityTags,
                    "★★",
                    twoStar,
                    "#D9D9E8"
            );

            String drawerColor;

            if (birthday > 0) {
                drawerColor = "#F9E1CB"; // 生日卡
            } else if (threeStar > 0) {
                drawerColor = "#F5D9EC"; // 三星
            } else if (twoStar > 0) {
                drawerColor = "#D9D9E8"; // 二星
            } else {
                drawerColor = "#E8DDF3"; // 無法辨識
            }

            GradientDrawable background = new GradientDrawable();
            background.setColor(Color.parseColor(drawerColor));
            background.setCornerRadius(dp(12));

            holder.itemView.setBackground(background);

            // 展開狀態
            boolean expanded =
                    position == expandedPosition;

            holder.details.setVisibility(
                    expanded ? View.VISIBLE : View.GONE
            );

            holder.arrow.setText(
                    expanded ? "▴" : "▾"
            );

            holder.details.removeAllViews();

            if (expanded) {

                for (GachaHistory history : batch.cards) {

                    addCardDetail(
                            holder.details,
                            history
                    );
                }
            }

            // 點擊標題展開或收合
            holder.header.setOnClickListener(v -> {

                int clicked =
                        holder.getBindingAdapterPosition();

                if (clicked == RecyclerView.NO_POSITION) {
                    return;
                }

                int previous = expandedPosition;

                expandedPosition =
                        previous == clicked ? -1 : clicked;

                if (previous != RecyclerView.NO_POSITION) {
                    notifyItemChanged(previous);
                }

                if (expandedPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(expandedPosition);
                }
            });
        }

        @Override
        public int getItemCount() {
            return batches.size();
        }

        class HistoryViewHolder
                extends RecyclerView.ViewHolder {

            View header;
            TextView title;
            TextView arrow;
            LinearLayout details;
            LinearLayout rarityTags;

            HistoryViewHolder(View itemView) {
                super(itemView);

                header = itemView.findViewById(R.id.historyHeader);

                title = itemView.findViewById(R.id.historyBatchTitle);

                arrow = itemView.findViewById(R.id.historyArrow);

                details = itemView.findViewById(R.id.historyBatchDetails);

                rarityTags = itemView.findViewById(R.id.historyRarityTags);
            }
        }
    }

    private static class HistoryBatch {

        final List<GachaHistory> cards = new ArrayList<>();

        long getTimestamp() {
            return cards.get(0).timestamp;
        }

        int getBirthdayCount() {
            int count = 0;

            for (GachaHistory history : cards) {
                Card card = CardDataManager.getCardById(
                        history.cardId
                );

                if (card != null &&
                        "BIRTHDAY".equals(card.getCardType())) {
                    count++;
                }
            }

            return count;
        }
    }

    private int dp(int value) {
        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    private void addCardDetail(
            LinearLayout parent,
            GachaHistory history
    ) {

        Card card = CardDataManager.getCardById(
                history.cardId
        );

        LinearLayout row = new LinearLayout(this);

        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        ImageView image = new ImageView(this);

        row.addView(
                image,
                new LinearLayout.LayoutParams(
                        dp(56), dp(56)
                )
        );

        image.setScaleType(
                ImageView.ScaleType.CENTER_CROP
        );

        if (card != null) {

            Glide.with(this)
                    .load(card.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(image);
        } else {

            image.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );
        }

        TextView info = new TextView(this);

        String name = card != null
                ? card.getCardName()
                : "未知卡片：" + history.cardId;

        String rarity = "";

        if (card != null) {

            if ("BIRTHDAY".equals(card.getCardType())) {
                rarity = "🎂 BIRTHDAY";
            } else if (card.getRarity() == 3) {
                rarity = "★★★";
            } else if (card.getRarity() == 2) {
                rarity = "★★";
            }
        }

        info.setText(
                history.pullNumber + ". " + name
                        + "\n" + rarity
        );

        info.setTextColor(
                Color.parseColor("#29253F")
        );

        info.setTextSize(14);
        info.setPadding(dp(12), 0, 0, 0);

        row.addView(
                info,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                )
        );

        parent.addView(row);
    }

    private void addRarityTag(
            LinearLayout parent,
            String label,
            int count,
            String color
    ) {
        if (count <= 0) return;

        TextView tag = new TextView(this);

        tag.setText(label + " " + count);
        tag.setTextSize(13);
        tag.setTextColor(Color.parseColor("#29253F"));

        tag.setPadding(
                dp(10), dp(5), dp(10), dp(5)
        );

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(Color.parseColor(color));
        background.setCornerRadius(dp(12));

        background.setStroke(
                dp(1),
                Color.parseColor("#79639C")
        );

        tag.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMarginEnd(dp(6));

        parent.addView(tag, params);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseExecutor != null) {
            databaseExecutor.shutdown();
        }
    }
}
