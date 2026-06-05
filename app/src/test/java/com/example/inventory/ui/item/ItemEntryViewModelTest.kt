package com.example.inventory.ui.item

import com.example.inventory.data.Item
import com.example.inventory.data.ItemsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ItemEntryViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: ItemEntryViewModel
    private lateinit var fakeRepo: FakeItemsRepository

    @Before
    fun setup() {
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeItemsRepository()
        viewModel = ItemEntryViewModel(fakeRepo)
    }

    @After
    fun tearDown() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    @Test
    fun saveItem_insertsItemIntoRepository() = runTest {
        val studentId = "B11309023"
        val price = "100"
        val quantity = "10"

        // Update UI state as if user filled the form
        viewModel.updateUiState(ItemDetails(name = studentId, price = price, quantity = quantity))

        // Call saveItem (suspend)
        viewModel.saveItem()

        // Verify repository received expected item
        val expected = Item(id = 0, name = studentId, price = 100.0, quantity = 10)
        assertEquals(expected, fakeRepo.lastInserted)
    }

    private class FakeItemsRepository : ItemsRepository {
        val state = MutableStateFlow<List<Item>>(emptyList())
        var lastInserted: Item? = null

        override fun getAllItemsStream(): Flow<List<Item>> = state

        override fun getItemStream(id: Int): Flow<Item?> = flowOf(null)

        override suspend fun insertItem(item: Item) {
            lastInserted = item
            state.value = state.value + item
        }

        override suspend fun deleteItem(item: Item) {
            state.value = state.value - item
        }

        override suspend fun updateItem(item: Item) {
            state.value = state.value.map { if (it.id == item.id) item else it }
        }
    }
}



