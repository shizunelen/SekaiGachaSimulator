
package com.shizunelen.sekaigacha.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface PlayerDao {

    @Insert
    void insert(PlayerData player);

    @Update
    void update(PlayerData player);

    @Query("SELECT * FROM player_data WHERE id = 1")
    PlayerData getPlayer();

}
