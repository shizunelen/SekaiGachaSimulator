package com.shizunelen.sekaigacha.database;

import com.shizunelen.sekaigacha.model.Card;
import com.shizunelen.sekaigacha.model.GachaResult;

import java.util.List;
import java.util.concurrent.Callable;

public class GachaRepository {

    private final AppDatabase database;

    public GachaRepository(AppDatabase database) {
        this.database = database;
    }

    public PlayerData saveDraw(
            int cost,
            String bannerId,
            List<GachaResult> results
    ) throws Exception {

        return database.runInTransaction(
                (Callable<PlayerData>) () -> {

                    PlayerData player =
                            database.playerDao().getPlayer();

                    if (player == null) {
                        throw new IllegalStateException(
                                "玩家資料尚未建立"
                        );
                    }

                    if (player.crystals < cost) {
                        throw new IllegalStateException(
                                "水晶不足"
                        );
                    }

                    player.crystals -= cost;
                    player.totalPulls += results.size();

                    database.playerDao().update(player);

                    long now = System.currentTimeMillis();

                    String batchId = java.util.UUID.randomUUID().toString();

                    for (GachaResult result : results) {

                        Card card = result.getCard();

                        CardCollection collection =
                                database.collectionDao()
                                        .getCollection(card.getId());

                        if (collection == null) {

                            collection = new CardCollection(
                                    card.getId(), 1, now
                            );

                            database.collectionDao()
                                    .insert(collection);

                        } else {

                            collection.quantity++;

                            database.collectionDao()
                                    .update(collection);
                        }

                        GachaHistory history =
                                new GachaHistory(
                                        card.getId(),
                                        bannerId,
                                        result.getPullNumber(),
                                        result.isGuaranteed(),
                                        now
                                );

                        history.batchId = batchId;

                        database.historyDao().insert(history);
                    }

                    return player;
                }
        );
    }

    public void resetGameData() {
        database.runInTransaction(() -> {
            database.collectionDao().deleteAllCollections();
            database.historyDao().deleteAllHistory();

            PlayerData player = database.playerDao().getPlayer();

            if (player == null) {
                database.playerDao().insert(new PlayerData(30000, 0));
            } else {
                player.crystals = 30000;
                player.totalPulls = 0;
                database.playerDao().update(player);
            }
        });
    }

    public boolean isCollectionComplete() {

        java.util.Set<String> catalogIds =
                new java.util.HashSet<>();

        for (com.shizunelen.sekaigacha.model.Card card :
                com.shizunelen.sekaigacha.model.CardDataManager.getAllCards()) {

            catalogIds.add(card.getId());
        }

        if (catalogIds.isEmpty()) return false;

        java.util.Set<String> ownedIds =
                new java.util.HashSet<>();

        for (CardCollection collection :
                database.collectionDao().getAllCollections()) {

            ownedIds.add(collection.cardId);
        }

        return ownedIds.containsAll(catalogIds);
    }

}