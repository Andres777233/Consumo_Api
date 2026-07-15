package com.example.apiconsumptionapp.viewmodel

import android.app.Application
import androidx.room.Room
import com.example.apiconsumptionapp.data.local.AppDatabase
import com.example.apiconsumptionapp.data.local.PostDao
import com.example.apiconsumptionapp.data.local.PostEntity
import com.example.apiconsumptionapp.model.Post
import com.example.apiconsumptionapp.network.RetrofitApi
import com.example.apiconsumptionapp.network.RetrofitInstance
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val mockApi = mockk<RetrofitApi>()
    private val mockApplication = mockk<Application>(relaxed = true)
    private val mockPostDao = mockk<PostDao>()

    private val fakePosts = listOf(
        Post(userId = 1, id = 1, title = "First Post", body = "Body of first post"),
        Post(userId = 2, id = 2, title = "Second Post", body = "Body of second post")
    )

    private val fakePostEntities = listOf(
        PostEntity(userId = 1, id = 1, title = "First Post", body = "Body of first post"),
        PostEntity(userId = 2, id = 2, title = "Second Post", body = "Body of second post")
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(RetrofitInstance)
        every { RetrofitInstance.api } returns mockApi

        mockkStatic(AppDatabase::class)
        val mockDatabase = mockk<AppDatabase>()
        every { AppDatabase.getInstance(mockApplication) } returns mockDatabase
        every { mockDatabase.postDao() } returns mockPostDao

        coEvery { mockPostDao.getAll() } returns emptyList()
        coEvery { mockPostDao.insertAll(any()) } returns Unit
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(RetrofitInstance)
        unmockkStatic(AppDatabase::class)
    }

    @Test
    fun `fetchPosts exitoso devuelve Success con la lista de posts`() = runTest {
        every { mockApi.getPosts() } returns fakePosts

        val viewModel = PostViewModel(mockApplication)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is UiState.Success)
        assertEquals(2, (state as UiState.Success).posts.size)
        assertEquals("First Post", state.posts[0].title)
        assertEquals("Second Post", state.posts[1].title)
    }

    @Test
    fun `fetchPosts con cache devuelve Success con datos cacheados`() = runTest {
        coEvery { mockPostDao.getAll() } returns fakePostEntities
        every { mockApi.getPosts() } throws RuntimeException("Server error")

        val viewModel = PostViewModel(mockApplication)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is UiState.Success)
        assertEquals(2, (state as UiState.Success).posts.size)
    }

    @Test
    fun `fetchPosts con excepcion sin cache devuelve Error con mensaje`() = runTest {
        coEvery { mockPostDao.getAll() } returns emptyList()
        every { mockApi.getPosts() } throws RuntimeException("Server error")

        val viewModel = PostViewModel(mockApplication)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is UiState.Error)
        assertEquals("Server error", (state as UiState.Error).message)
    }
}
