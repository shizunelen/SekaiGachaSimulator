package com.shizunelen.sekaigacha.model;

public class Card {

    private String id;
    private String characterName;
    private String cardName;
    private int rarity;
    private String cardType;
    private String imageUrl;

    public Card(String id, String characterName,
                String cardName, int rarity,
                String cardType, String imageUrl) {

        this.id = id;
        this.characterName = characterName;
        this.cardName = cardName;
        this.rarity = rarity;
        this.cardType = cardType;
        this.imageUrl = imageUrl;
    }

    public String getId() {
        return id;
    }

    public String getCharacterName() {
        return characterName;
    }

    public String getCardName() {
        return cardName;
    }

    public int getRarity() {
        return rarity;
    }

    public String getCardType() {
        return cardType;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}

