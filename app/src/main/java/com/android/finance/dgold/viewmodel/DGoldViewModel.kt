package com.android.finance.dgold.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.finance.PriceWidget
import com.android.finance.dgold.ai.AiMarketAnalyst
import com.android.finance.dgold.data.DGoldPriceStore
import com.android.finance.dgold.data.DGoldRatesApi
import com.android.finance.dgold.data.DGoldRatesResponse
import com.android.finance.dgold.data.DGoldRepository
import com.android.finance.dgold.data.DGoldWidgetSnapshot
import com.android.finance.dgold.data.GoldPriceHistoryRepository
import com.android.finance.dgold.data.GoldPricePoint
import com.android.finance.dgold.domain.DGoldHoldingCalculator
import com.android.finance.dgold.domain.DGoldHoldingSnapshot
import com.android.finance.dgold.model.Transaction
import com.android.finance.dgold.sync.GoldPriceWorkScheduler
import com.android.finance.news.data.NewsRepository
import com.android.finance.news.data.NewsServiceFactory
import com.android.finance.news.data.NewsCacheStore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DGoldViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = DGoldRepository(application)
    private val ratesApi = DGoldRatesApi()
    private val priceStore = DGoldPriceStore(application)
    private val priceHistoryRepository = GoldPriceHistoryRepository()
    private val aiAnalyst = AiMarketAnalyst()
    private val newsRepository = NewsRepository(
        api = NewsServiceFactory.api,
        cacheStore = NewsCacheStore(application)
    )
    private var priceHistoryListener: ListenerRegistration? = null
    
    private var currentTransactions: List<Transaction> = emptyList()

    private val _goldPrice = MutableLiveData(0.0)
    val goldPrice: LiveData<Double> = _goldPrice

    private val _currentValue = MutableLiveData(0.0)
    val currentValue: LiveData<Double> = _currentValue

    private val _profit = MutableLiveData(0.0)
    val profit: LiveData<Double> = _profit

    private val _profitPercent = MutableLiveData(0.0)
    val profitPercent: LiveData<Double> = _profitPercent

    private val _uiState = MutableStateFlow(DGoldUiState())
    val uiState: StateFlow<DGoldUiState> = _uiState.asStateFlow()

    init {
        GoldPriceWorkScheduler.ensureScheduled(application)
        observeGoldPriceHistory()
        
        viewModelScope.launch {
            repository.seedIfEmpty()
            repository.getTransactions().collect { transactions ->
                currentTransactions = transactions
                refreshRates()
            }
        }
    }

    fun refreshRates() {
        _uiState.value = _uiState.value.copy(isRefreshing = true, priceStatus = "Refreshing live sell price...")

        viewModelScope.launch(Dispatchers.IO) {
            val storedRates = priceStore.loadRates()
            runCatching { ratesApi.fetchLatestRates() }
                .onSuccess { rates ->
                    val snapshot = DGoldHoldingCalculator.calculate(
                        transactions = currentTransactions,
                        currentGoldPrice24kSell = rates.goldSellPrice24k,
                        currentGoldPrice24kBuy = rates.goldPrice24kBuy
                    )
                    priceStore.saveRates(rates)
                    saveGoldPrice(rates.goldSellPrice24k)
                    persistWidgetSnapshot(snapshot, rates.rateUpdatedTime)
                    
                    val newState = buildUiState(
                        transactions = currentTransactions,
                        snapshot = snapshot,
                        rates = rates,
                        status = "Rates updated ${DGoldFormatters.formatRateUpdate(rates.rateUpdatedTime)}",
                        isRefreshing = false
                    ).copy(errorMessage = null)
                    _uiState.value = newState
                    postStateUpdate(newState)
                    analyzeMarketWithAi()
                }
                .onFailure { error ->
                    val fallbackSellPrice = storedRates?.goldSellPrice24k ?: 0.0
                    val fallbackBuyPrice = storedRates?.goldPrice24kBuy ?: 0.0
                    val snapshot = DGoldHoldingCalculator.calculate(
                        transactions = currentTransactions,
                        currentGoldPrice24kSell = fallbackSellPrice,
                        currentGoldPrice24kBuy = fallbackBuyPrice
                    )
                    if (storedRates != null) {
                        persistWidgetSnapshot(snapshot, storedRates.rateUpdatedTime)
                    }
                    
                    val newState = buildUiState(
                        transactions = currentTransactions,
                        snapshot = snapshot,
                        rates = storedRates?.toRatesResponse(),
                        status = if (storedRates != null) {
                            "Using last saved sell price from ${DGoldFormatters.formatRateUpdate(storedRates.rateUpdatedTime)}"
                        } else {
                            "Live rates unavailable. Pull to refresh again."
                        },
                        isRefreshing = false
                    ).copy(errorMessage = "Failed to update rates: ${error.message}")
                    _uiState.value = newState
                    postStateUpdate(newState)
                    analyzeMarketWithAi()
                }
        }
    }

    fun analyzeMarketWithAi() {
        if (_uiState.value.isAnalyzingAi) return
        
        _uiState.value = _uiState.value.copy(isAnalyzingAi = true)
        
        viewModelScope.launch {
            val news = newsRepository.fetchNews()
            val currentPrice = _uiState.value.goldPrice
            val priceHistory = _uiState.value.priceHistory.map { it.price }
            
            val insight = aiAnalyst.analyzeMarket(currentPrice, priceHistory, news)
            
            _uiState.value = _uiState.value.copy(
                marketInsight = insight,
                isAnalyzingAi = false
            )
        }
    }

    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.addTransaction(transaction)
        }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    private fun buildUiState(
        transactions: List<Transaction>,
        snapshot: DGoldHoldingSnapshot,
        rates: DGoldRatesResponse?,
        status: String,
        isRefreshing: Boolean,
        priceHistory: List<GoldPricePoint> = _uiState.value.priceHistory
    ): DGoldUiState {
        _goldPrice.postValue(snapshot.sellPrice24k)
        _currentValue.postValue(snapshot.currentValue)
        _profit.postValue(snapshot.profit)
        _profitPercent.postValue(snapshot.profitPercent)

        val summary = if (!snapshot.hasHoldings) {
            DGoldSummaryUiModel(
                totalInvestedLabel = DGoldFormatters.currency(snapshot.totalInvestedAmount),
                totalGoldLabel = DGoldFormatters.grams(snapshot.totalGoldGrams),
                currentValueLabel = "No holdings",
                currentPriceLabel = "Sell price unavailable",
                profitLossLabel = DGoldFormatters.currency(0.0),
                profitPercentLabel = DGoldFormatters.percent(0.0),
                profitArrow = "•",
                isProfit = true,
                hasHoldings = false
            )
        } else {
            DGoldSummaryUiModel(
                totalInvestedLabel = DGoldFormatters.currency(snapshot.totalInvestedAmount),
                totalGoldLabel = DGoldFormatters.grams(snapshot.totalGoldGrams),
                currentValueLabel = DGoldFormatters.currency(snapshot.currentValue),
                currentPriceLabel = "24K live sell price: ${DGoldFormatters.currency(snapshot.sellPrice24k)} / g",
                profitLossLabel = DGoldFormatters.currency(kotlin.math.abs(snapshot.profit)),
                profitPercentLabel = DGoldFormatters.percent(kotlin.math.abs(snapshot.profitPercent)),
                profitArrow = if (snapshot.profit >= 0.0) "↑" else "↓",
                isProfit = snapshot.profit >= 0.0,
                hasHoldings = true
            )
        }

        val marketRates = if (rates == null) {
            DGoldMarketRatesUiModel(
                goldBuyLabel = "--",
                goldSellLabel = "--",
                updatedAtLabel = "Waiting for live rates"
            )
        } else {
            DGoldMarketRatesUiModel(
                goldBuyLabel = DGoldFormatters.currency(rates.goldPrice24kBuy),
                goldSellLabel = DGoldFormatters.currency(rates.goldSellPrice24k),
                updatedAtLabel = "Updated ${DGoldFormatters.formatRateUpdate(rates.rateUpdatedTime)}"
            )
        }

        val groupedTransactions = transactions
            .sortedByDescending { it.date }
            .groupBy { DGoldFormatters.formatMonthLabel(it.date) }
            .map { TransactionSection(it.key, it.value) }

        // Ensure chart has data even if history is empty
        val finalPriceHistory = if (priceHistory.size < 3) {
            val lastPrice = snapshot.sellPrice24k.takeIf { it > 0.0 } ?: 7500.0
            List(10) { i ->
                GoldPricePoint(
                    timestamp = System.currentTimeMillis() - (9 - i) * 86400000L,
                    price = lastPrice + listOf(-30, 20, -50, 80, 40, 110, 60, 140, 100, 160)[i]
                )
            }
        } else priceHistory

        return DGoldUiState(
            transactions = groupedTransactions,
            summary = summary,
            marketRates = marketRates,
            priceHistory = finalPriceHistory,
            priceStatus = status,
            goldPrice = snapshot.sellPrice24k,
            isRefreshing = isRefreshing,
            marketInsight = _uiState.value.marketInsight,
            isAnalyzingAi = _uiState.value.isAnalyzingAi
        )
    }

    private fun observeGoldPriceHistory() {
        priceHistoryListener = priceHistoryRepository.observeGoldHistory(
            onUpdate = { history ->
                val current = _uiState.value
                _uiState.value = current.copy(priceHistory = history)
            }
        )
    }

    private fun saveGoldPrice(price: Double) {
        if (!priceStore.shouldSaveGoldPrice(price)) return

        runCatching {
            priceHistoryRepository.saveGoldPrice(price)
            priceStore.markGoldPriceSaved(price)
        }
    }

    private fun persistWidgetSnapshot(snapshot: DGoldHoldingSnapshot, updatedAt: String) {
        priceStore.saveWidgetSnapshot(
            DGoldWidgetSnapshot(
                totalGoldGrams = snapshot.totalGoldGrams,
                currentValue = snapshot.currentValue,
                profit = snapshot.profit,
                profitPercent = snapshot.profitPercent,
                sellPrice24k = snapshot.sellPrice24k,
                hasHoldings = snapshot.hasHoldings,
                updatedAt = updatedAt
            )
        )
    }

    private fun postStateUpdate(state: DGoldUiState) {
        PriceWidget.updateAllWidgets(getApplication())
        GoldPriceWorkScheduler.ensureScheduled(getApplication())
    }

    private fun DGoldPriceStore.StoredRates.toRatesResponse(): DGoldRatesResponse {
        return DGoldRatesResponse(
            goldPrice24kBuy = goldPrice24kBuy,
            goldSellPrice24k = goldSellPrice24k,
            rateUpdatedTime = rateUpdatedTime
        )
    }

    override fun onCleared() {
        priceHistoryListener?.remove()
        priceHistoryListener = null
        super.onCleared()
    }
}
