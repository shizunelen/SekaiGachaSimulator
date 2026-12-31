package com.shizunelen.sekaigacha.model;

public class GachaResult {

    private Card card;
    private int pullNumber;
    private boolean guaranteed;

    public GachaResult(Card card, int pullNumber,
                       boolean guaranteed) {

        this.card = card;
        this.pullNumber = pullNumber;
        this.guaranteed = guaranteed;
    }

    public Card getCard() {
        return card;
    }

    public int getPullNumber() {
        return pullNumber;
    }

    public boolean isGuaranteed() {
        return guaranteed;
    }
}