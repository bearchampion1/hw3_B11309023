package com.example.inventory.ui.item

import androidx.lifecycle.SavedStateHandle
import com.example.inventory.data.Item
import com.example.inventory.data.ItemsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for ItemDetailsViewModel
 *
 * Tests the following scenarios:
 * 1. reduceQuantityByOne() when quantity > 0 updates the repository
 * 2. reduceQuantityByOne() when quantity = 0 does NOT call updateItem()
 * 3. deleteItem() correctly calls itemsRepository.deleteItem()
 */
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
        // Given item with quantity 5 (from setup)
        backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }
        coEvery { itemsRepository.updateItem(any()) } returns Unit

        // When
        viewModel.reduceQuantityByOne()

        // Then - verify updateItem was called with quantity reduced by 1
        coVerify {
            itemsRepository.updateItem(testItem.copy(quantity = 4))
        }
    }

    @Test
    fun `reduceQuantityByOne when quantity is 0 does NOT call updateItem`() = runTest {
        // Given an out-of-stock item (quantity = 0)
        val outOfStockItem = testItem.copy(quantity = 0)
        every { itemsRepository.getItemStream(1) } returns flowOf(outOfStockItem)
        // Re-initialize viewModel to pick up the new flow
        viewModel = ItemDetailsViewModel(savedStateHandle, itemsRepository)
        backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }

        // When
        viewModel.reduceQuantityByOne()

        // Then - verify updateItem is NOT called
        coVerify(exactly = 0) {
            itemsRepository.updateItem(any())
        }
    }

    @Test
    fun `deleteItem calls repository deleteItem`() = runTest {
        // Given
        backgroundScope.launch(testDispatcher) { viewModel.uiState.collect {} }
        coEvery { itemsRepository.deleteItem(any()) } returns Unit

        // When
        viewModel.deleteItem()

        // Then - verify deleteItem was called with the correct item
        coVerify {
            itemsRepository.deleteItem(testItem)
        }
    }
}

