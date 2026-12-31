
package com.shizunelen.sekaigacha.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface HistoryDao {

    @Insert
    void insert(GachaHistory history);

    @Query("SELECT * FROM gacha_history ORDER BY timestamp DESC, id DESC")
    List<GachaHistory> getAllHistory();

    @Query("SELECT COUNT(*) FROM gacha_history")
    int getHistoryCount();

    @Query("DELETE FROM gacha_history")
    void deleteAllHistory();
}
