package com.example.quickhabit.presentation.quotes

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quickhabit.R
import com.example.quickhabit.domain.GetQuotesUseCase
import com.example.quickhabit.domain.RefreshQuotesUseCase
import com.example.quickhabit.domain.analytics.AnalyticsTracker
import com.example.quickhabit.domain.model.Quote
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class QuotesUiState(
    val quotes: List<Quote> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    @StringRes val error: Int? = null,
    // Нет сети, но есть сохранённые цитаты из Room
    val isOffline: Boolean = false
)

class QuotesViewModel(
    getQuotes: GetQuotesUseCase,
    private val refreshQuotes: RefreshQuotesUseCase,
    analytics: AnalyticsTracker
) : ViewModel() {

    private data class RefreshStatus(val isLoading: Boolean = false, @StringRes val error: Int? = null)

    private val refreshStatus = MutableStateFlow(RefreshStatus(isLoading = true))

    // Данные из Room + статус загрузки из сети = одно состояние экрана
    val uiState: StateFlow<QuotesUiState> =
        combine(getQuotes(), refreshStatus) { quotes, status ->
            QuotesUiState(
                quotes = quotes,
                isLoading = status.isLoading && quotes.isEmpty(),
                isRefreshing = status.isLoading && quotes.isNotEmpty(),
                error = if (quotes.isEmpty()) status.error else null,
                isOffline = quotes.isNotEmpty() && status.error != null
            )
        }
            .catch { e ->
                Log.e("QuotesViewModel", "quotes flow failed", e)
                emit(QuotesUiState(isLoading = false, error = R.string.error_read_quotes))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QuotesUiState())

    init {
        analytics.screenView("quotes")
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            refreshStatus.value = RefreshStatus(isLoading = true)
            refreshStatus.value = try {
                refreshQuotes()
                RefreshStatus()
            } catch (e: IOException) {
                RefreshStatus(error = R.string.error_no_connection)
            } catch (e: HttpException) {
                RefreshStatus(error = R.string.error_server)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("QuotesViewModel", "refresh failed", e)
                RefreshStatus(error = R.string.error_load_quotes)
            }
        }
    }
}
