
package com.shizunelen.sekaigacha.model;

import java.util.ArrayList;
import java.util.List;

public class CardDataManager {

    // 取得目前所有卡片
    public static List<Card> getAllCards() {

        List<Card> allCards = new ArrayList<>();

        Banner banner = BannerData.createKohaneBirthdayBanner();

        allCards.addAll(banner.getTwoStarCards());
        allCards.addAll(banner.getThreeStarCards());
        allCards.addAll(banner.getBirthdayCards());

        return allCards;
    }

    // 根據 cardId 尋找卡片
    public static Card getCardById(String cardId) {

        for (Card card : getAllCards()) {

            if (card.getId().equals(cardId)) {
                return card;
            }
        }

        return null;
    }
}
