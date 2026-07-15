package com.example.apiconsumptionapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apiconsumptionapp.data.local.AppDatabase
import com.example.apiconsumptionapp.data.local.toDomain
import com.example.apiconsumptionapp.data.local.toEntity
import com.example.apiconsumptionapp.model.Post
import com.example.apiconsumptionapp.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed class UiState {
    object Loading : UiState()
    data class Success(val posts: List<Post>) : UiState()
    data class Error(val message: String) : UiState()
}

class PostViewModel(application: Application) : AndroidViewModel(application) {

    private val postDao = AppDatabase.getInstance(application).postDao()

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    init {
        fetchPosts()
    }

    fun fetchPosts() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            val cachedPosts = postDao.getAll().map { it.toDomain() }
            if (cachedPosts.isNotEmpty()) {
                _uiState.value = UiState.Success(cachedPosts)
            }

            try {
                val posts = RetrofitInstance.api.getPosts()
                postDao.insertAll(posts.map { it.toEntity() })
                _uiState.value = UiState.Success(posts)
            } catch (e: UnknownHostException) {
                if (cachedPosts.isEmpty()) {
                    _uiState.value = UiState.Error("Sin conexión a internet. Verifica tu red.")
                }
            } catch (e: SocketTimeoutException) {
                if (cachedPosts.isEmpty()) {
                    _uiState.value = UiState.Error("Tiempo de espera agotado. Intenta de nuevo.")
                }
            } catch (e: Exception) {
                if (cachedPosts.isEmpty()) {
                    _uiState.value = UiState.Error(e.message ?: "Error desconocido")
                }
            }
        }
    }
}
