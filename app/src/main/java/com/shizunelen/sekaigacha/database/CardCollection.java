package com.shizunelen.sekaigacha.database;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "card_collection")
public class CardCollection {

    @PrimaryKey
    @NonNull
    public String cardId;

    public int quantity;

    public long firstObtainedAt;

    public CardCollection(@NonNull String cardId, int quantity,
                          long firstObtainedAt) {
        this.cardId = cardId;
        this.quantity = quantity;
        this.firstObtainedAt = firstObtainedAt;
    }
}