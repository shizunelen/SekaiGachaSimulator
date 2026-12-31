# Sekai Gacha Simulator

以《Project SEKAI》生日卡池為主題的 Android 抽卡模擬器。使用 Java、Android XML 與 Room 開發，支援單抽、十連抽、收藏圖鑑、歷史紀錄與統計分析。

本作品為課程專題與非官方模擬器，水晶為虛擬資源，不提供真實付款功能。

## 目錄

- [開發理念](#開發理念)
- [功能特色](#功能特色)
- [功能需求與完成方式](#功能需求與完成方式)
- [畫面與操作](#畫面與操作)
- [技術與架構](#技術與架構)
- [建置與執行](#建置與執行)
- [限制與未來規劃](#限制與未來規劃)
- [資料來源與版權](#資料來源與版權)

## 開發理念

高中時，我第一次嘗試製作 App 介面，使用 Dart 開發抽卡模擬器原型。當時的重點是探索單抽、十連抽與卡片結果的畫面呈現，尚未建立完整的 App 架構。

本次專題將該原型延伸為 Java Android App，加入分層的抽卡邏輯、本機資料保存與較完整的操作流程。除了模擬抽卡，也希望讓使用者能追蹤收藏進度、回顧每次抽卡，以及比較實際出卡比例與卡池的一般機率。

高中原型見 [GACHA-SIMULATOR](https://github.com/shizunelen/GACHA-SIMULATOR)。

## 功能特色

- **單抽與十連抽**：消耗模擬水晶，透過卡池機率抽選。
- **十連保底**：前九抽未取得三星或生日卡時，第十抽使用保底抽選。
- **抽卡演出**：顯示等待視窗，接著呈現卡片結果。
- **收藏圖鑑**：依生日卡、三星、二星分類，顯示持有數與進度條，集滿時提供恭喜提示。
- **批次歷史**：依時間由新到舊顯示抽屜，展開後查看該次卡片，並以標籤顯示稀有度數量。
- **統計分析**：顯示抽數、卡片種類、保底觸發次數、稀有度比例與進度條。
- **資料保存**：以 Room 保存水晶、收藏與歷史紀錄。
- **模擬儲值與重置**：透過確認對話框補充水晶或清除遊戲進度。

## 功能需求與完成方式

| 需求 | 目前實作 |
| --- | --- |
| 單抽 | 每次消耗 300 水晶，取得一張卡 |
| 十連抽 | 每次消耗 3,000 水晶，取得十張卡 |
| 一般抽卡機率 | 二星 88.5%、三星 8.5%、生日卡 3% |
| 水晶管理 | 初始 30,000，支援補充 30,000 模擬水晶 |
| 收藏 | 依稀有度分類，顯示卡面名稱、數量與收藏進度 |
| 歷史 | 以單次抽卡操作為批次，支援展開與收合 |
| 統計 | 從歷史紀錄計算數量、比例與保底觸發次數 |
| 保存與重置 | 使用 Room 保存進度，並提供確認後重置 |

表中的機率為一般抽選設定。十連保底的抽選規則會影響整體結果分布。

## 畫面與操作

1. **首頁**：查看水晶餘額，進入抽卡、收藏、歷史或統計頁。右下角 INFO 按鈕可查看作品資訊。
2. **GACHA**：查看卡池名稱、圖片與一般機率，選擇單抽或十連抽。等待視窗結束後，查看抽卡結果。
3. **COLLECTION**：查看各稀有度卡片、持有數量與收藏進度。
4. **HISTORY**：點選時間標題展開抽卡批次，點選後可收合。
5. **STATISTICS**：查看累計抽數、保底與稀有度統計。
6. **儲值／重置**：確認後補充模擬水晶，或清除收藏與歷史並恢復初始進度。重置無法復原。

## 技術與架構

| 技術 | 用途 |
| --- | --- |
| Java | 抽卡邏輯與畫面控制 |
| Android XML | 頁面布局與元件 |
| Room | 本機資料庫與交易 |
| Glide | 遠端卡片與卡池圖片載入 |
| RecyclerView | 歷史批次清單 |
| Gradle | 依賴管理與建置 |

主要類別如下。

- `MainActivity`、`GachaActivity`、`CollectionActivity`、`HistoryActivity`、`StatisticsActivity` 負責頁面與操作。
- `Card`、`Banner`、`BannerData`、`GachaResult` 描述卡片、卡池及抽卡結果。
- `GachaEngine` 執行機率抽選與十連保底判斷。
- `GachaRepository` 與 Room DAO 處理水晶、收藏及歷史的儲存與重置。

抽卡頁呼叫引擎產生結果，再由 Repository 透過 Room 交易更新玩家資料、收藏與歷史紀錄。

## 建置與執行

### 使用 Android Studio

1. 取得本專案，使用 Android Studio 開啟包含 `settings.gradle.kts` 的根目錄。
2. 等待 Gradle 同步完成，依專案設定安裝所需 Android SDK。
3. 選擇 `app` 模組及 Android 模擬器或實體裝置。
4. 執行 App。專案的最低 Android API 等級為 24。

### 產生測試 APK

在 Windows 的專案根目錄執行

~~~powershell
.\gradlew.bat assembleDebug
~~~

一般輸出位置為 `app/build/outputs/apk/debug/app-debug.apk`。產生後請在測試裝置實際安裝並啟動，確認最終 APK 可以執行。

圖片使用遠端資源，載入圖片時需要網路。卡池設定與玩家進度保存在本機。

## 限制與未來規劃

目前以小豆沢こはね HAPPY BIRTHDAY 2026 單一卡池為主，共 15 張卡。卡片資料以程式內設定的快照提供，App 尚未自動同步外部資料庫。

未來希望加入多卡池選擇，讓使用者自行選擇卡池，並讓各卡池支援獨立的卡片、費用與機率設定。也可延伸依日期篩選、依卡池統計及更完整的抽卡演出。

## 資料來源與版權

- [Moesekai (pjsk.moe)](https://pjsk.moe/) 提供卡池資料、卡片資訊與圖片資源。
- [Moesekai GitHub](https://github.com/StarMoe-org/Moesekai) 為資料來源專案。
- [GACHA-SIMULATOR](https://github.com/shizunelen/GACHA-SIMULATOR) 為高中時期的 Dart 原型。
- [SekaiGachaSimulator](https://github.com/shizunelen/SekaiGachaSimulator) 為本次 Android 專題。

本作品僅供課程學習與交流，與遊戲官方無合作或隸屬關係。《Project SEKAI》相關角色、圖片與標誌之權利歸 SEGA、Colorful Palette、Crypton Future Media 及各相關權利人所有。
