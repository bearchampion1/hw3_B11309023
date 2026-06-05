需求1：在 `ItemDaoTest.kt` 中加入測試（重複 ID 插入會被 Room 忽略）

檔案位置
- 原始測試檔案：`app/src/androidTest/java/com/example/inventory/ItemDaoTest.kt`

內容說明（目的）
- 驗證當嘗試插入兩筆具有相同 `id` 的 `Item` 時，Room 使用的 `OnConflictStrategy.IGNORE` 行為會靜默忽略第二筆，資料庫僅保留先前插入的那筆資料，且不會拋出例外。

範例測試程式碼（此測試已包含於 `ItemDaoTest.kt`）：

```
@Test
@Throws(Exception::class)
fun daoInsert_duplicateId_isIgnoredAndKeepsOriginal() = runBlocking {
    // Insert the original item
    itemDao.insert(item1)

    // Attempt to insert a different item with the same id. Because the
    // DAO uses OnConflictStrategy.IGNORE this insert should be ignored
    // and no exception should be thrown.
    val conflictingItem = Item(1, "Oranges", 99.9, 1)
    itemDao.insert(conflictingItem)

    // Verify the database still contains the original item only
    val allItems = itemDao.getAllItems().first()
    assertEquals(1, allItems.size)
    assertEquals(item1, allItems[0])
    // Also verify getting by id returns the original
    val item = itemDao.getItem(1)
    assertEquals(item1, item.first())
}
```

必要提醒事項
- 這個測試放在 `androidTest`（Instrumentation test）下，因為它會使用 `ApplicationProvider.getApplicationContext()` 與 `Room.inMemoryDatabaseBuilder()`。需在可用的 Android 裝置或 emulator（AVD）上執行。
- 執行指令：
  - 在 Android Studio：右鍵 `ItemDaoTest.kt`，Run（或在 Project 視圖中 Run All Android Tests）。
  - CLI：
```powershell
# 在專案根目錄執行（需有連接的 emulator 或真機）
.\gradlew connectedAndroidTest
```
- 測試使用 in-memory DB（資料只在測試期間存在），且在測試中允許 main thread 查詢（`.allowMainThreadQueries()`），這是測試時的合理做法，但生產程式碼應避免此設定。
