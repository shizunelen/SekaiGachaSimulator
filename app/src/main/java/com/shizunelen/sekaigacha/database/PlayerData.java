
package com.shizunelen.sekaigacha.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "player_data")
public class PlayerData {

    @PrimaryKey
    public int id = 1;

    public int crystals;

    public int totalPulls;

    public PlayerData(int crystals, int totalPulls) {
        this.crystals = crystals;
        this.totalPulls = totalPulls;
    }
}
