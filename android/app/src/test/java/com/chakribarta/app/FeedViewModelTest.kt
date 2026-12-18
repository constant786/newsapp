package com.chakribarta.app

import com.chakribarta.app.data.Notice
import com.chakribarta.app.data.NoticeRepository
import com.chakribarta.app.data.NoticeType
import com.chakribarta.app.ui.FeedViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsInitialEmptyThenShowsNewCardOnRefresh() = runTest(testDispatcher) {
        val fakeRepo = FakeNoticeRepository(
            responses = ArrayDeque(
                listOf(
                    Result.success(emptyList()),
                    Result.success(
                        listOf(
                            Notice(
                                id = "demo-1",
                                headlineBn = "ডেমো বিজ্ঞপ্তি",
                                summaryBn = "ক্রোম থেকে প্রকাশিত ডেমো কার্ড।",
                                agency = "WBPSC",
                                type = NoticeType.RECRUITMENT,
                                deadline = null,
                                officialUrl = "https://psc.wb.gov.in/",
                                isDemo = true,
                                publishedAtMillis = 9999L
                            )
                        )
                    )
                )
            )
        )

        val vm = FeedViewModel(repository = fakeRepo, autoLoad = true)
        advanceUntilIdle()

        assertFalse(vm.uiState.value.isLoading)
        assertTrue(vm.uiState.value.notices.isEmpty())
        assertNull(vm.uiState.value.errorMessage)

        vm.refresh()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.isRefreshing)
        assertEquals(1, vm.uiState.value.notices.size)
        assertEquals("demo-1", vm.uiState.value.notices.first().id)
        assertTrue(vm.uiState.value.notices.first().isDemo)
    }

    @Test
    fun setsErrorStateWhenFetchFails() = runTest(testDispatcher) {
        val fakeRepo = FakeNoticeRepository(
            responses = ArrayDeque(listOf(Result.failure(RuntimeException("Offline"))))
        )

        val vm = FeedViewModel(repository = fakeRepo, autoLoad = true)
        advanceUntilIdle()

        assertFalse(vm.uiState.value.isLoading)
        assertNotNull(vm.uiState.value.errorMessage)
        assertTrue(vm.uiState.value.notices.isEmpty())
    }

    private class FakeNoticeRepository(
        private val responses: ArrayDeque<Result<List<Notice>>>
    ) : NoticeRepository {
        override suspend fun fetchPublishedNotices(forceServer: Boolean): List<Notice> {
            return responses.removeFirst().getOrThrow()
        }
    }
}
