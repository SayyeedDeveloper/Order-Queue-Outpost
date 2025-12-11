package sayyeed.dev.orderqueeoutpost

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

class OrderQueueViewModel : ViewModel() {

    private val orders = (1..50).toList()
    private val orderChannel = Channel<Int>(capacity = 25)
    private val _uiState = MutableStateFlow(OrderQueueState())
    val uiState: StateFlow<OrderQueueState> = _uiState.asStateFlow()
    private var producerJob: Job? = null
    private var consumerJob: Job? = null
    private var queueSize = 0
    private val queueMutex = Mutex()

    fun togglePlayPause() {
        val currentState = _uiState.value
        if (currentState.isRunning) {
            pauseConsumer()
            _uiState.value = currentState.copy(isRunning = false)
        } else {
            // Start/Resume: start both producer and consumer
            if (producerJob == null || producerJob?.isActive == false) {
                startProducer()
            }
            startConsumer()
            _uiState.value = currentState.copy(isRunning = true)
        }
    }

    private fun startProducer() {
        producerJob = viewModelScope.launch {
            for (order in orders) {
                delay(250)

                queueMutex.withLock {
                    queueSize++
                }

                val result = orderChannel.trySend(order)

                updateQueueSize()
            }
        }
    }

    private fun startConsumer() {
        consumerJob = viewModelScope.launch {
            for (order in orderChannel) {
                delay(Random.nextLong(100, 251))

                queueMutex.withLock {
                    queueSize--
                }

                val currentState = _uiState.value
                _uiState.value = currentState.copy(
                    processedCount = currentState.processedCount + 1,
                    queueSize = queueSize.coerceAtLeast(0)
                )
            }
        }
    }

    private fun pauseConsumer() {
        consumerJob?.cancel()
        consumerJob = null
    }

    private fun updateQueueSize() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            queueSize = queueSize.coerceAtLeast(0)
        )
    }

    override fun onCleared() {
        super.onCleared()
        producerJob?.cancel()
        consumerJob?.cancel()
        orderChannel.close()
    }
}
