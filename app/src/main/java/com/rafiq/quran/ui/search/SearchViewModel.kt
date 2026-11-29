package com.rafiq.quran.ui.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// النتائج تأتي من QuranSearch.kt الموجود. النص العثماني يُعرض كما هو دون أي تعديل.
data class SearchResultItem(
    val surahNumber: Int,
    val surahName: String,
    val ayah: Int,
    val page: Int,
    val juz: Int,
    val ayahText: String
)

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Success(val results: List<SearchResultItem>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

class SearchViewModel(
    private val searchFn: suspend (String) -> List<SearchResultItem>
) : ViewModel() {

    var query by mutableStateOf("")
        private set
    var state by mutableStateOf<SearchUiState>(SearchUiState.Idle)
        private set
    var selectedIndex by mutableIntStateOf(0)
        private set

    private var job: Job? = null

    fun onQueryChange(value: String) {
        query = value
        job?.cancel()
        val q = value.trim()
        if (q.length < 2) {
            state = SearchUiState.Idle
            return
        }
        job = viewModelScope.launch {
            delay(300)
            state = SearchUiState.Loading
            state = try {
                val results = withContext(Dispatchers.Default) { searchFn(q) }
                selectedIndex = 0
                SearchUiState.Success(results)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SearchUiState.Error("تعذر البحث. حاول مرة أخرى.")
            }
        }
    }

    fun clear() {
        job?.cancel()
        query = ""
        state = SearchUiState.Idle
        selectedIndex = 0
    }

    fun select(index: Int) {
        selectedIndex = index
    }
}

class SearchViewModelFactory(
    private val searchFn: suspend (String) -> List<SearchResultItem>
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            "Unsupported ViewModel class: ${modelClass.name}"
        }
        @Suppress("UNCHECKED_CAST")
        return SearchViewModel(searchFn) as T
    }
}
