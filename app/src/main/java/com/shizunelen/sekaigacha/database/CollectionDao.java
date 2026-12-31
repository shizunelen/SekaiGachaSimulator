
package com.shizunelen.sekaigacha.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CollectionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(CardCollection collection);

    @Update
    void update(CardCollection collection);

    @Query("SELECT * FROM card_collection")
    List<CardCollection> getAllCollections();

    @Query("SELECT * FROM card_collection WHERE cardId = :cardId")
    CardCollection getCollection(String cardId);

    @Query("SELECT COUNT(*) FROM card_collection")
    int getUniqueCardCount();

    @Query("SELECT * FROM card_collection ORDER BY firstObtainedAt DESC")
    List<CardCollection> getAllCollectionsSorted();

    @Query("DELETE FROM card_collection")
    void deleteAllCollections();
}
