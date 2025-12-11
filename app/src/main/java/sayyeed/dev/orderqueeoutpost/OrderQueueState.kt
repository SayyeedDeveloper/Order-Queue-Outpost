package sayyeed.dev.orderqueeoutpost

data class OrderQueueState(
    val isRunning: Boolean = false,
    val queueSize: Int = 0,
    val queueCapacity: Int = 25,
    val processedCount: Int = 0
) {
    val progress: Float
        get() = queueSize.toFloat() / queueCapacity.toFloat()
}
