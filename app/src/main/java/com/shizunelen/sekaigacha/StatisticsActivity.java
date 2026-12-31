package com.shizunelen.sekaigacha;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.shizunelen.sekaigacha.database.AppDatabase;
import com.shizunelen.sekaigacha.database.GachaHistory;
import com.shizunelen.sekaigacha.model.Card;
import com.shizunelen.sekaigacha.model.CardDataManager;
import com.shizunelen.sekaigacha.model.Banner;
import com.shizunelen.sekaigacha.model.BannerData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StatisticsActivity extends AppCompatActivity {

    private AppDatabase database;
    private ExecutorService databaseExecutor;

    private TextView statTotalPulls;
    private TextView statUniqueCards;
    private TextView statGuaranteed;

    private TextView statBirthday;
    private TextView statThreeStar;
    private TextView statTwoStar;
    private TextView statUnknown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_statistics);
        SystemInsets.apply(this);

        database = AppDatabase.getDatabase(this);

        databaseExecutor =
                Executors.newSingleThreadExecutor();

        // 統計摘要

        statTotalPulls =
                findViewById(R.id.statTotalPulls);

        statUniqueCards =
                findViewById(R.id.statUniqueCards);

        statGuaranteed =
                findViewById(R.id.statGuaranteed);

        // 稀有度統計

        statBirthday =
                findViewById(R.id.statBirthday);

        statThreeStar =
                findViewById(R.id.statThreeStar);

        statTwoStar =
                findViewById(R.id.statTwoStar);

        statUnknown =
                findViewById(R.id.statUnknown);

        // 統計卡片圓角

        applyCardBackground(
                findViewById(R.id.summaryCard),
                "#E8DDF3"
        );

        applyCardBackground(
                findViewById(R.id.cardBirthday),
                "#F9E1CB"
        );

        applyCardBackground(
                findViewById(R.id.cardThreeStar),
                "#F5D9EC"
        );

        applyCardBackground(
                findViewById(R.id.cardTwoStar),
                "#D9D9E8"
        );

        loadStatistics();
    }

    private void loadStatistics() {

        databaseExecutor.execute(() -> {

            List<GachaHistory> histories =
                    database.historyDao().getAllHistory();

            // 建立卡片資料索引

            Map<String, Card> cardMap = new HashMap<>();

            for (Card card : CardDataManager.getAllCards()) {
                cardMap.put(card.getId(), card);
            }

            Set<String> uniqueCards = new HashSet<>();

            int birthday = 0;
            int threeStar = 0;
            int twoStar = 0;
            int unknown = 0;
            int guaranteed = 0;

            for (GachaHistory history : histories) {

                uniqueCards.add(history.cardId);

                // 保底觸發次數

                if (history.guaranteed) {
                    guaranteed++;
                }

                Card card = cardMap.get(history.cardId);

                // 無法辨識的卡片

                if (card == null) {
                    unknown++;
                    continue;
                }

                // 生日卡獨立分類

                if ("BIRTHDAY".equals(card.getCardType())) {

                    birthday++;

                } else if (card.getRarity() == 3) {

                    threeStar++;

                } else if (card.getRarity() == 2) {

                    twoStar++;

                } else {

                    unknown++;
                }
            }

            // 固定統計結果供 UI 使用

            final int total = histories.size();
            final int unique = uniqueCards.size();

            final int finalBirthday = birthday;
            final int finalThreeStar = threeStar;
            final int finalTwoStar = twoStar;
            final int finalUnknown = unknown;
            final int finalGuaranteed = guaranteed;

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                // 統計摘要

                statTotalPulls.setText(
                        "總抽卡次數：" + total
                );

                statUniqueCards.setText(
                        "取得卡片種類：" + unique
                );

                statGuaranteed.setText(
                        "保底觸發次數：" + finalGuaranteed
                );

                // 稀有度數量與百分比

                statBirthday.setText(
                        formatRarity(
                                "🎂 生日卡",
                                finalBirthday,
                                total
                        )
                );

                statThreeStar.setText(
                        formatRarity(
                                "★★★ 三星",
                                finalThreeStar,
                                total
                        )
                );

                statTwoStar.setText(
                        formatRarity(
                                "★★ 二星",
                                finalTwoStar,
                                total
                        )
                );

                Banner banner = BannerData.createKohaneBirthdayBanner();

                boolean comparable = true;

                for (GachaHistory history : histories) {
                    if (!banner.getBannerId().equals(history.bannerId)) {
                        comparable = false;
                        break;
                    }
                }

                updateRateBar(
                        R.id.barBirthday,
                        R.id.rateBirthday,
                        finalBirthday,
                        total,
                        banner.getBirthdayRate(),
                        comparable
                );

                updateRateBar(
                        R.id.barThreeStar,
                        R.id.rateThreeStar,
                        finalThreeStar,
                        total,
                        banner.getThreeStarRate(),
                        comparable
                );

                updateRateBar(
                        R.id.barTwoStar,
                        R.id.rateTwoStar,
                        finalTwoStar,
                        total,
                        banner.getTwoStarRate(),
                        comparable
                );

                // 有未識別卡片時才顯示

                if (finalUnknown > 0) {

                    statUnknown.setVisibility(View.VISIBLE);

                    statUnknown.setText(
                            "未識別卡片：" + finalUnknown
                    );

                } else {

                    statUnknown.setVisibility(View.GONE);
                }
            });
        });
    }

    private String formatRarity(
            String name,
            int count,
            int total
    ) {

        double percentage = total == 0
                ? 0
                : count * 100.0 / total;

        return String.format(
                Locale.getDefault(),
                "%s：%d 張（%.2f%%）",
                name,
                count,
                percentage
        );
    }

    private void applyCardBackground(
            View view,
            String color
    ) {

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(
                Color.parseColor(color)
        );

        float radius = 12 * getResources()
                .getDisplayMetrics().density;

        background.setCornerRadius(radius);

        view.setBackground(background);
    }

    private void updateRateBar(
            int barId,
            int rateId,
            int count,
            int total,
            int baseRate,
            boolean comparable
    ) {
        ProgressBar bar = findViewById(barId);
        TextView rate = findViewById(rateId);

        int progress = total == 0
                ? 0
                : (int) Math.round(count * 10000.0 / total);

        bar.setProgress(progress);

        rate.setVisibility(comparable ? View.VISIBLE : View.GONE);

        rate.setText(String.format(
                Locale.getDefault(),
                "目前卡池一般機率：%.2f%%",
                baseRate / 10.0
        ));
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseExecutor != null) {
            databaseExecutor.shutdown();
        }
    }
}