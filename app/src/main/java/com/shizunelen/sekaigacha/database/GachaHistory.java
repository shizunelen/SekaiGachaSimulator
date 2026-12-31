
package com.shizunelen.sekaigacha.database;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "gacha_history")
public class GachaHistory {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String cardId;

    @NonNull
    public String bannerId;

    @androidx.annotation.Nullable
    public String batchId;

    public int pullNumber;

    public boolean guaranteed;

    public long timestamp;

    public GachaHistory(
            @NonNull String cardId,
            @NonNull String bannerId,
            int pullNumber,
            boolean guaranteed,
            long timestamp) {

        this.cardId = cardId;
        this.bannerId = bannerId;
        this.pullNumber = pullNumber;
        this.guaranteed = guaranteed;
        this.timestamp = timestamp;
    }
}
