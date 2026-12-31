package com.shizunelen.sekaigacha.engine;

import com.shizunelen.sekaigacha.model.Card;
import com.shizunelen.sekaigacha.model.Banner;
import com.shizunelen.sekaigacha.model.GachaResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GachaEngine {

    private static final int RATE_BASE = 1000;

    private final Random random = new Random();

    // Single Pull
    public GachaResult drawSingle(Banner banner) {

        return drawOne(banner, 1, false);
    }

    // Ten Pull
    public List<GachaResult> drawTen(Banner banner) {

        List<GachaResult> results = new ArrayList<>();

        boolean hasThreeStarOrHigher = false;

        for (int i = 1; i <= 9; i++) {

            GachaResult result = drawOne(
                    banner, i, false
            );

            results.add(result);

            Card card = result.getCard();

            if (card.getRarity() >= 3
                    || "BIRTHDAY".equals(card.getCardType())) {

                hasThreeStarOrHigher = true;
            }
        }

        boolean guaranteed =
                banner.hasGuaranteedThreeStar()
                        && !hasThreeStarOrHigher;

        GachaResult lastResult = drawOne(
                banner, 10, guaranteed
        );

        results.add(lastResult);

        return results;
    }

    // Single Card Randomization
    private GachaResult drawOne(
            Banner banner,
            int pullNumber,
            boolean guaranteed) {

        validateBanner(banner);

        int roll = random.nextInt(RATE_BASE);

        int twoStarRate = banner.getTwoStarRate();

        int threeStarRate =
                banner.getTwoStarRate()
                        + banner.getThreeStarRate();

        Card selectedCard;

        if (guaranteed) {

            // Guaranteed 3-star or above
            if (roll < threeStarRate) {

                selectedCard = getRandomCard(
                        banner.getThreeStarCards()
                );

            } else {

                selectedCard = getRandomCard(
                        banner.getBirthdayCards()
                );
            }

        } else {

            if (roll < twoStarRate) {

                selectedCard = getRandomCard(
                        banner.getTwoStarCards()
                );

            } else if (roll < threeStarRate) {

                selectedCard = getRandomCard(
                        banner.getThreeStarCards()
                );

            } else {

                selectedCard = getRandomCard(
                        banner.getBirthdayCards()
                );
            }
        }

        return new GachaResult(
                selectedCard,
                pullNumber,
                guaranteed
        );
    }

    // Random Card Selection
    private Card getRandomCard(List<Card> cards) {

        int index = random.nextInt(cards.size());

        return cards.get(index);
    }

    // Validate Banner Settings
    private void validateBanner(Banner banner) {

        if (banner == null) {
            throw new IllegalArgumentException(
                    "Banner cannot be null"
            );
        }

        int totalRate =
                banner.getTwoStarRate()
                        + banner.getThreeStarRate()
                        + banner.getBirthdayRate();

        if (totalRate != RATE_BASE) {
            throw new IllegalArgumentException(
                    "Total gacha rate must equal 1000"
            );
        }

        if (banner.getTwoStarCards().isEmpty()
                || banner.getThreeStarCards().isEmpty()
                || banner.getBirthdayCards().isEmpty()) {

            throw new IllegalArgumentException(
                    "Card pool cannot be empty"
            );
        }
    }
}