需求2：為 `ItemDetailsViewModel` 產生 Unit Test（包含 reduceQuantityByOne 與 deleteItem 的測試）

✅ 檔案已建立
- 位置：`app/src/test/java/com/example/inventory/ui/item/ItemDetailsViewModelTest.kt`

測試涵蓋的場景
- ✅ `reduceQuantityByOne()` 在 `quantity > 0` 時，會呼叫 `itemsRepository.updateItem(...)` 並將數量減 1。
- ✅ `reduceQuantityByOne()` 在 `quantity = 0` 時，不會呼叫 `itemsRepository.updateItem(...)`。
- ✅ `deleteItem()` 會呼叫 `itemsRepository.deleteItem(...)`。

範例測試程式碼（此檔案已在專案中，內容類似以下）：

```
@OptIn(ExperimentalCoroutinesApi::class)
class ItemDetailsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val itemsRepository = mockk<ItemsRepository>()
    private val savedStateHandle = mockk<SavedStateHandle>()
    private lateinit var viewModel: ItemDetailsViewModel

    private val testItem = Item(id = 1, name = "Test Item", price = 10.0, quantity = 5)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { savedStateHandle.get<Int>(ItemDetailsDestination.itemIdArg) } returns 1
        every { itemsRepository.getItemStream(1) } returns flowOf(testItem)
        viewModel = ItemDetailsViewModel(savedStateHandle, itemsRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `reduceQuantityByOne when quantity gt 0 updates repository`() = runTest {
        backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }
        coEvery { itemsRepository.updateItem(any()) } returns Unit

        viewModel.reduceQuantityByOne()

        coVerify {
            itemsRepository.updateItem(testItem.copy(quantity = 4))
        }
    }

    @Test
    fun `reduceQuantityByOne when quantity is 0 does NOT call updateItem`() = runTest {
        val outOfStockItem = testItem.copy(quantity = 0)
        every { itemsRepository.getItemStream(1) } returns flowOf(outOfStockItem)
        viewModel = ItemDetailsViewModel(savedStateHandle, itemsRepository)
        backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }

        viewModel.reduceQuantityByOne()

        coVerify(exactly = 0) { itemsRepository.updateItem(any()) }
    }

    @Test
    fun `deleteItem calls repository deleteItem`() = runTest {
        backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }
        coEvery { itemsRepository.deleteItem(any()) } returns Unit

        viewModel.deleteItem()

        coVerify { itemsRepository.deleteItem(testItem) }
    }
}
```

必要提醒事項
- 這是 JVM 單元測試（放在 `src/test`），可直接在本機或 CI 中以 `./gradlew test` 執行。
- 測試使用 `mockk` 與 Kotlin coroutines 的 `UnconfinedTestDispatcher`/`runTest`，請確保 `build.gradle.kts` 已加入相對應的測試相依（此專案中已有 `io.mockk:mockk` 與 `kotlinx-coroutines-test`）。
- 在 `@Before` 與 `@After` 中切換主執行緒 (Dispatchers.setMain / resetMain) 是必要步驟，確保使用 `@OptIn(ExperimentalCoroutinesApi::class)` 或 `@ExperimentalCoroutinesApi`。
- 若要增加更多測試場景（例如多個同時操作、邊界值測試），請在此檔案中新增對應的 `@Test` 方法。

如何執行
```powershell
# 執行所有 JVM 單元測試
.\gradlew test

# 單獨執行 ItemDetailsViewModelTest
.\gradlew test --tests "com.example.inventory.ui.item.ItemDetailsViewModelTest"
```

