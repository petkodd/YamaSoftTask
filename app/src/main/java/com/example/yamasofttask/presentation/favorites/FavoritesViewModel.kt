
package com.example.yamasofttask.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yamasofttask.common.ui.AppError
import com.example.yamasofttask.common.ui.CommonResult
import com.example.yamasofttask.domain.model.Place
import com.example.yamasofttask.domain.usecase.GetFavoritesUseCase
import com.example.yamasofttask.domain.usecase.ToggleFavoritePlaceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val getFavorites: GetFavoritesUseCase,
    private val toggleFavorite: ToggleFavoritePlaceUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<CommonResult<List<Place>>>(CommonResult.Loading)
    val state: StateFlow<CommonResult<List<Place>>> = _state

    init { refresh() }

    fun refresh(
        swCorner: String = "-125.0,24.0",
        neCorner: String = "-66.0,49.0",
        pageSize: Int = 100
    ) {
        viewModelScope.launch {
            _state.value = CommonResult.Loading
            runCatching { getFavorites(swCorner, neCorner, pageSize) }
                .onSuccess { list ->
                    if (list.isNotEmpty()) {
                        _state.value = CommonResult.Success(list)
                    } else {
                        // fallback to known area around Cincinnati
                        val fallbackSw = "-84.540499,39.079888"
                        val fallbackNe = "-84.494260,39.113254"
                        val retry = runCatching { getFavorites(fallbackSw, fallbackNe, 200) }.getOrDefault(emptyList())
                        if (retry.isNotEmpty()) {
                            _state.value = CommonResult.Success(retry)
                        } else {
                            _state.value = CommonResult.Error(AppError.UnknownError("No favorites found in current regions"))
                        }
                    }
                }
                .onFailure {
                    _state.value = CommonResult.Error(AppError.UnknownError(it.message))
                }
        }
    }

    fun onToggleFavorite(id: Long) {
        viewModelScope.launch {
            val current = state.value
            if (current is CommonResult.Success) {
                val previous = current.data
                val updated = previous.filterNot { it.id == id }
                _state.value = CommonResult.Success(updated)

                runCatching { toggleFavorite(id) }
                    .onFailure {
                        // rollback UI state if DB toggle failed
                        _state.value = CommonResult.Success(previous)
                    }
            } else {
                // If state not ready, just try toggle silently
                runCatching { toggleFavorite(id) }
            }
        }
    }
}
