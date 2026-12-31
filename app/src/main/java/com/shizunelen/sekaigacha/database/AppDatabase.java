
package com.shizunelen.sekaigacha.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
        entities = {
                PlayerData.class,
                CardCollection.class,
                GachaHistory.class
        },
        version = 3,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract PlayerDao playerDao();

    public abstract CollectionDao collectionDao();

    public abstract HistoryDao historyDao();

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {

            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `card_collection` (" +
                            "`cardId` TEXT NOT NULL, " +
                            "`quantity` INTEGER NOT NULL, " +
                            "`firstObtainedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`cardId`))"
            );

            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `gacha_history` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`cardId` TEXT NOT NULL, " +
                            "`bannerId` TEXT NOT NULL, " +
                            "`pullNumber` INTEGER NOT NULL, " +
                            "`guaranteed` INTEGER NOT NULL, " +
                            "`timestamp` INTEGER NOT NULL)"
            );
        }
    };

    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE gacha_history ADD COLUMN batchId TEXT"
            );
        }
    };

    public static AppDatabase getDatabase(Context context) {

        if (INSTANCE == null) {

            synchronized (AppDatabase.class) {

                if (INSTANCE == null) {

                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "sekaigacha_database"
                            )
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                            .build();
                }
            }
        }

        return INSTANCE;
    }
}
