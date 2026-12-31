package com.shizunelen.sekaigacha.model;

import java.util.ArrayList;
import java.util.List;

// Data and images: Moesekai (pjsk.moe)
public class BannerData {

    private static Card kohaneCard(
            int id,
            String name,
            int rarity,
            String type,
            String asset
    ) {
        String imageUrl =
                "https://storage.pjsk.moe/sekai-jp-assets/"
                        + "thumbnail/chara/"
                        + asset + "_normal.webp";

        return new Card(
                "sekai_" + id,
                "小豆沢こはね",
                name,
                rarity,
                type,
                imageUrl
        );
    }

    public static Banner createKohaneBirthdayBanner() {

        List<Card> twoStarCards = new ArrayList<>();
        List<Card> threeStarCards = new ArrayList<>();
        List<Card> birthdayCards = new ArrayList<>();

        twoStarCards.add(kohaneCard(
                34, "Vivid BAD SQUAD", 2,
                "NORMAL", "res009_no002"));

        twoStarCards.add(kohaneCard(
                263, "想いをこめたシーグラス", 2,
                "NORMAL", "res009_no010"));

        twoStarCards.add(kohaneCard(
                345, "あったかキャンプスタイル", 2,
                "NORMAL", "res009_no013"));

        twoStarCards.add(kohaneCard(
                444, "プリティブライズメイド", 2,
                "NORMAL", "res009_no018"));

        twoStarCards.add(kohaneCard(
                663, "最後の練習", 2,
                "NORMAL", "res009_no025"));

        twoStarCards.add(kohaneCard(
                732, "Brand New Style", 2,
                "NORMAL", "res009_no028"));

        twoStarCards.add(kohaneCard(
                894, "たくさん話すね！", 2,
                "NORMAL", "res009_no035"));

        threeStarCards.add(kohaneCard(
                35, "セカイで一息", 3,
                "NORMAL", "res009_no003"));

        threeStarCards.add(kohaneCard(
                168, "憂いの夜", 3,
                "NORMAL", "res009_no006"));

        threeStarCards.add(kohaneCard(
                215, "一緒に成長したくて", 3,
                "NORMAL", "res009_no008"));

        threeStarCards.add(kohaneCard(
                466, "レモネードで一休み♪", 3,
                "NORMAL", "res009_no019"));

        threeStarCards.add(kohaneCard(
                554, "クリスマスまで秒読み！", 3,
                "NORMAL", "res009_no022"));

        threeStarCards.add(kohaneCard(
                766, "新しい朝に向けて", 3,
                "NORMAL", "res009_no029"));

        threeStarCards.add(kohaneCard(
                1100, "アメリカンスタイル？", 3,
                "NORMAL", "res009_no042"));

        birthdayCards.add(kohaneCard(
                1344, "Happy Birthday！！2026", 4,
                "BIRTHDAY", "res009_no052"));

        return new Banner(
                "ab_gacha_913",
                "小豆沢こはね HAPPY BIRTHDAY 2026",
                300,
                3000,
                885,
                85,
                30,
                twoStarCards,
                threeStarCards,
                birthdayCards,
                true
        );
    }
}