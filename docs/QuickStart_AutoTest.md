# 自動執行測試 - 快速開始指南

## 推薦：執行 JVM 單元測試（✅ 能自動執行，無需 emulator）

此測試會自動新增一筆 Item（學號 B11309023、價格 100、庫存 10），並確認新增成功。

```powershell
# 在專案根目錄執行
.\gradlew test
```

**測試詳情**
- 檔案：`app/src/test/java/com/example/inventory/ui/item/ItemEntryViewModelTest.kt`
- 測試方法：`saveItem_insertsItemIntoRepository()`
- 預期結果：repository 應接收到 Item(name="B11309023", price=100.0, quantity=10)

---

## （可選）UI End-to-End 測試（需支援的 emulator）

若要執行真實的 UI 操作測試（模擬使用者點擊按鈕、填寫表單、確認結果）：

1. **前置條件**
   - 建立並啟動一個相容的 emulator（推薦：Google APIs 或 Google Play 映像，API >= 21，例如 API 31/33）
   - 或連接一台真機
   - 確認 `adb devices` 顯示該裝置

2. **啟用測試**
   - 開啟 `app/src/androidTest/java/com/example/inventory/ui/ItemEntryE2ETest.kt`
   - 移除類前的 `@Ignore` 註解

3. **執行測試**
```powershell
.\gradlew connectedAndroidTest
```

**測試詳情**
- 檔案：`app/src/androidTest/java/com/example/inventory/ui/ItemEntryE2ETest.kt`
- 測試流程：
  1. 點擊 FloatingActionButton → 進入 Add Item 畫面
  2. 填寫表單：Item Name = "B11309023"，Price = "100"，Quantity = "10"
  3. 點擊 Save
  4. 驗證 Home 列表中出現該學號與庫存文字 "10 in stock"

---

## 常見問題（QA）

**Q: 為什麼 E2E 測試預設被標註 @Ignore？**
- A: 某些 emulator 映像（特別是 API < 21）會因為 Espresso 的 InputManager 反射呼叫失敗而導致整個測試中斷。單元測試更穩定且不受此限制。

**Q: 我可以直接在 CI 中執行這些測試嗎？**
- A: 是的。推薦單元測試（`.\gradlew test`），它在所有環境中都能穩定執行。若要執行 E2E（instrumentation），CI 需要配置合適的 emulator 映像。

**Q: 單元測試會真的往資料庫插入資料嗎？**
- A: 否。單元測試使用 Fake Repository（模擬物件），不會真的操作資料庫。若要測試完整流程（包括資料庫），應執行 E2E 測試（需 emulator）。

---

## 指令速查

| 目的 | 指令 | 所需環境 |
|------|------|--------|
| 執行單元測試（推薦自動執行） | `.\gradlew test` | JDK 17 |
| 執行 E2E UI 測試 | `.\gradlew connectedAndroidTest` | emulator/真機 (API >= 21) |
| 檢查所有編譯錯誤 | `.\gradlew build` | JDK 17 |
| 在 Android Studio 中執行單測 | 右鍵 `ItemEntryViewModelTest.kt` → Run | Android Studio |

